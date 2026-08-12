package com.flyqy.outdoorllm.controller;

import com.flyqy.outdoorllm.dto.ApiResponse;
import com.flyqy.outdoorllm.dto.KnowledgeDocVO;
import com.flyqy.outdoorllm.dto.UploadRequest;
import com.flyqy.outdoorllm.entity.KnowledgeDoc;
import com.flyqy.outdoorllm.service.KnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<?> upload(@RequestParam("file") MultipartFile file,
                                  @RequestParam("name") String name,
                                  @RequestParam("category") String category) {
        UploadRequest req = new UploadRequest();
        req.setName(name);
        req.setCategory(category);
        KnowledgeDoc doc = knowledgeService.uploadDocument(file, req);
        KnowledgeDocVO vo = toVO(doc);
        return ApiResponse.success(vo);
    }

    @GetMapping("/list")
    public ApiResponse<List<KnowledgeDocVO>> list() {
        List<KnowledgeDoc> docs = knowledgeService.listDocuments();
        List<KnowledgeDocVO> vos = docs.stream().map(this::toVO).collect(Collectors.toList());
        return ApiResponse.success(vos);
    }

    @GetMapping("/{id}")
    public ApiResponse<KnowledgeDocVO> get(@PathVariable Long id) {
        KnowledgeDoc doc = knowledgeService.getDocument(id);
        return doc != null ? ApiResponse.success(toVO(doc)) : ApiResponse.error(404, "文档不存在");
    }

    @GetMapping("/{id}/chunks")
    public ApiResponse<List<String>> getChunks(@PathVariable Long id) {
        return ApiResponse.success(knowledgeService.getChunks(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        knowledgeService.deleteDocument(id);
        return ApiResponse.success(null);
    }

    private KnowledgeDocVO toVO(KnowledgeDoc doc) {
        KnowledgeDocVO vo = new KnowledgeDocVO();
        vo.setId(doc.getId());
        vo.setName(doc.getName());
        vo.setFileType(doc.getFileType());
        vo.setFileSize(doc.getFileSize());
        vo.setCategory(doc.getCategory());
        vo.setChunkCount(doc.getChunkCount());
        vo.setStatus(doc.getStatus());
        vo.setErrorMsg(doc.getErrorMsg());
        vo.setCreatedAt(doc.getCreatedAt());
        return vo;
    }
}
