package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.dto.UploadRequest;
import com.flyqy.outdoorllm.entity.DocChunk;
import com.flyqy.outdoorllm.entity.KnowledgeDoc;
import com.flyqy.outdoorllm.repository.DocChunkRepository;
import com.flyqy.outdoorllm.repository.KnowledgeDocRepository;
import com.flyqy.outdoorllm.service.vector.VectorStore;
import com.flyqy.outdoorllm.util.DocumentParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 知识库管理：文档上传 → Tika 解析 → 段落切片 → Ollama 向量化 → 向量库入库。
 * 向量写入通过 {@link VectorStore} 抽象完成：默认 MySQL，milvus profile 下为 Milvus。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeServiceImpl implements KnowledgeService {

    private final KnowledgeDocRepository docRepository;
    private final DocChunkRepository chunkRepository;
    private final DocumentParser documentParser;
    private final EmbeddingService embeddingService;
    private final VectorStore vectorStore;

    @Value("${app.upload-dir:/app/uploads/documents}")
    private String uploadDir;

    private static final int CHUNK_MAX_CHARS = 800;

    @Override
    @Transactional
    public KnowledgeDoc uploadDocument(MultipartFile file, UploadRequest req) {
        KnowledgeDoc doc = new KnowledgeDoc();
        doc.setName(req.getName() != null ? req.getName() : file.getOriginalFilename());
        doc.setCategory(req.getCategory());
        doc.setFileType(getFileExtension(file.getOriginalFilename()));
        doc.setFileSize(file.getSize());
        doc.setStatus("pending");

        try {
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
            String fileName = System.nanoTime() + "_" + file.getOriginalFilename();
            Path target = dir.resolve(fileName);
            file.transferTo(target.toFile());
            doc.setFilePath(target.toString());

            String text = documentParser.extractText(file);
            if (text.isBlank()) {
                doc.setStatus("failed");
                doc.setErrorMsg("文档未提取到文本内容，可能为非文本格式或扫描件");
                return docRepository.save(doc);
            }

            doc = docRepository.save(doc);
            List<String> chunks = splitChunks(text);
            List<DocChunk> entities = new ArrayList<>();
            for (int i = 0; i < chunks.size(); i++) {
                DocChunk c = new DocChunk();
                c.setDocId(doc.getId());
                c.setChunkIndex(i);
                c.setContent(chunks.get(i));
                c.setTokenCount(chunks.get(i).length());
                entities.add(c);
            }
            List<DocChunk> saved = chunkRepository.saveAll(entities);

            // 向量化 + 入库（向量库类型由 profile 决定）
            for (DocChunk c : saved) {
                try {
                    float[] vec = embeddingService.embed(c.getContent());
                    if (vec != null) {
                        vectorStore.upsert(c.getId(), vec, doc.getCategory());
                    }
                } catch (Exception e) {
                    log.warn("切片 {} 向量化/入库失败，忽略: {}", c.getId(), e.getMessage());
                }
            }

            doc.setStatus("completed");
            doc.setChunkCount(saved.size());
        } catch (IOException e) {
            log.error("文档上传失败", e);
            doc.setStatus("failed");
            doc.setErrorMsg(e.getMessage());
        }
        return docRepository.save(doc);
    }

    @Override
    public List<KnowledgeDoc> listDocuments() {
        return docRepository.findAll();
    }

    @Override
    public KnowledgeDoc getDocument(Long id) {
        return docRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void deleteDocument(Long id) {
        KnowledgeDoc doc = docRepository.findById(id).orElse(null);
        if (doc != null) {
            try {
                Files.deleteIfExists(Paths.get(doc.getFilePath()));
            } catch (IOException e) {
                log.warn("删除文件失败: {}", doc.getFilePath(), e);
            }
            for (DocChunk c : chunkRepository.findByDocId(id)) {
                try {
                    vectorStore.delete(c.getId());
                } catch (Exception e) {
                    log.warn("删除向量失败: {}", c.getId(), e);
                }
            }
            chunkRepository.deleteByDocId(id);
            docRepository.delete(doc);
        }
    }

    @Override
    public List<String> getChunks(Long docId) {
        return chunkRepository.findByDocId(docId).stream()
                .map(DocChunk::getContent)
                .collect(Collectors.toList());
    }

    private List<String> splitChunks(String text) {
        String[] paras = text.split("\\n\\s*\\n");
        List<String> cleaned = Arrays.stream(paras)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        List<String> chunks = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for (String p : cleaned) {
            if (sb.length() > 0 && sb.length() + p.length() > CHUNK_MAX_CHARS) {
                chunks.add(sb.toString().trim());
                sb.setLength(0);
            }
            sb.append(p).append("\n");
        }
        if (sb.length() > 0) {
            chunks.add(sb.toString().trim());
        }
        if (chunks.isEmpty() && !text.isBlank()) {
            chunks.add(text.trim());
        }
        return chunks;
    }

    private String getFileExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        }
        return "unknown";
    }
}
