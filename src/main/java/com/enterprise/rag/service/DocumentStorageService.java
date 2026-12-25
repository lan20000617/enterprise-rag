package com.enterprise.rag.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Component
public class DocumentStorageService {

    private final Path rootDirectory;

    public DocumentStorageService(@Value("${app.upload.dir:uploads/knowledge-documents}") String uploadDir) {
        this.rootDirectory = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String store(Long knowledgeBaseId, String extension, byte[] bytes) {
        try {
            Path directory = rootDirectory.resolve(String.valueOf(knowledgeBaseId)).normalize();
            if (!directory.startsWith(rootDirectory)) {
                throw new IllegalStateException("非法的文件存储目录");
            }
            Files.createDirectories(directory);
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            Path target = directory.resolve(fileName).normalize();
            Files.write(target, bytes);
            return rootDirectory.relativize(target).toString().replace('\\', '/');
        } catch (IOException ex) {
            throw new IllegalStateException("文件存储失败，请检查上传目录权限", ex);
        }
    }

    public void delete(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            Path target = rootDirectory.resolve(relativePath).normalize();
            if (!target.startsWith(rootDirectory)) {
                log.warn("拒绝删除非法上传路径: {}", relativePath);
                return;
            }
            Files.deleteIfExists(target);
        } catch (IOException ex) {
            log.warn("删除上传文件失败: {}", relativePath, ex);
        }
    }
}
