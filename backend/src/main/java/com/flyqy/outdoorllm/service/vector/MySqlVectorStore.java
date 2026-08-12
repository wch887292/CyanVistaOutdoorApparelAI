package com.flyqy.outdoorllm.service.vector;

import com.flyqy.outdoorllm.entity.DocChunk;
import com.flyqy.outdoorllm.repository.DocChunkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 默认向量存储：把向量直接存入 MySQL(doc_chunk.embedding_json)，检索时进程内做余弦相似度。
 * 优点：零外部依赖、无需 GPU，MVP 开箱即用；缺点：大数据量下检索性能弱于专用向量库。
 * 启用 milvus profile 后由 {@link MilvusVectorStore} 接管。
 */
@Slf4j
@Service
@Profile("!milvus")
@RequiredArgsConstructor
public class MySqlVectorStore implements VectorStore {

    private final DocChunkRepository chunkRepository;

    @Override
    public String upsert(Long chunkId, float[] vector, String category) {
        DocChunk c = chunkRepository.findById(chunkId).orElse(null);
        if (c == null) return null;
        c.setEmbeddingJson(VectorUtils.toJson(vector));
        chunkRepository.save(c);
        return chunkId.toString();
    }

    @Override
    public void delete(Long chunkId) {
        // 切片行随文档删除一并删除，向量字段一并清除，无需单独处理
    }

    @Override
    public List<SearchHit> search(float[] queryVector, int topK, String category) {
        List<DocChunk> chunks = (category == null || category.isBlank())
                ? chunkRepository.findAll()
                : chunkRepository.findByDocCategory(category);

        List<SearchHit> hits = new ArrayList<>();
        for (DocChunk c : chunks) {
            float[] vec = VectorUtils.fromJson(c.getEmbeddingJson());
            if (vec == null) continue;
            float score = VectorUtils.cosine(queryVector, vec);
            if (score > 0f) hits.add(new SearchHit(c.getId(), score));
        }
        hits.sort(Comparator.comparingDouble(SearchHit::getScore).reversed());
        return hits.size() > topK ? hits.subList(0, topK) : hits;
    }

    @Override
    public boolean available() {
        return true;
    }
}
