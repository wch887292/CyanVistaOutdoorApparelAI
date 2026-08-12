package com.flyqy.outdoorllm.util;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 文档文本提取工具：基于 Apache Tika，统一支持 PDF / Word / Excel / TXT / MD / HTML 等格式。
 */
@Component
public class DocumentParser {

    private final Tika tika = new Tika();

    public String extractText(MultipartFile file) throws IOException {
        try (InputStream is = file.getInputStream()) {
            String text = tika.parseToString(is);
            return text == null ? "" : text;
        } catch (TikaException e) {
            throw new IOException("文档内容解析失败: " + e.getMessage(), e);
        }
    }
}
