package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.dto.UploadRequest;
import com.flyqy.outdoorllm.entity.KnowledgeDoc;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface KnowledgeService {
    /** 上传并解析文档 */
    KnowledgeDoc uploadDocument(MultipartFile file, UploadRequest req);

    /** 获取所有文档列表 */
    List<KnowledgeDoc> listDocuments();

    /** 获取文档详情 */
    KnowledgeDoc getDocument(Long id);

    /** 删除文档 */
    void deleteDocument(Long id);

    /** 获取文档切片列表 */
    List<String> getChunks(Long docId);
}
