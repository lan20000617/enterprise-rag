package com.enterprise.rag.service;

import com.enterprise.rag.entity.KnowledgeChunk;
import com.enterprise.rag.entity.KnowledgeDocument;
import com.enterprise.rag.mapper.KnowledgeBaseMapper;
import com.enterprise.rag.mapper.KnowledgeChunkMapper;
import com.enterprise.rag.mapper.KnowledgeDocumentMapper;
import com.enterprise.rag.service.embedding.EmbeddingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class KnowledgeDocumentService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("txt", "pdf", "doc", "docx");
    private static final long MAX_FILE_SIZE = 20L * 1024 * 1024;
    private static final int MAX_ERROR_MESSAGE_LENGTH = 1000;
    private static final String STATUS_PROCESSING = "PROCESSING";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_FAILED = "FAILED";

    private final KnowledgeDocumentMapper knowledgeDocumentMapper;
    private final KnowledgeBaseMapper knowledgeBaseMapper;
    private final KnowledgeChunkMapper knowledgeChunkMapper;
    private final DocumentStorageService documentStorageService;
    private final DocumentTextExtractor documentTextExtractor;
    private final TextChunkSplitter textChunkSplitter;
    private final EmbeddingService embeddingService;
    private final ObjectMapper objectMapper;

    @Transactional
    public KnowledgeDocument create(KnowledgeDocument document) {
        if (document == null) {
            throw new IllegalArgumentException("文档信息不能为空");
        }
        validateRequiredFields(document);
        requireKnowledgeBase(document.getKnowledgeBaseId());
        if (knowledgeDocumentMapper.selectByFileHash(document.getKnowledgeBaseId(), document.getFileHash()) != null) {
            throw new IllegalStateException("知识库中已存在相同文件哈希的文档");
        }
        if (document.getChunkCount() == null) {
            document.setChunkCount(0);
        }
        if (document.getStatus() == null || document.getStatus().isBlank()) {
            document.setStatus("PENDING");
        }
        LocalDateTime now = LocalDateTime.now();
        if (document.getCreatedAt() == null) {
            document.setCreatedAt(now);
        }
        if (document.getUpdatedAt() == null) {
            document.setUpdatedAt(now);
        }
        document.setId(null);
        knowledgeDocumentMapper.insert(document);
        return document;
    }

    @Transactional
    public KnowledgeDocument upload(Long knowledgeBaseId, MultipartFile file, Long createdBy) {
        requireKnowledgeBase(knowledgeBaseId);
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小不能超过20MB");
        }
        String originalFileName = sanitizeFileName(file.getOriginalFilename());
        String extension = resolveExtension(originalFileName);

        byte[] bytes;
        try {
            file.getSize();
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new IllegalArgumentException("读取上传文件失败", ex);
        }
        if (bytes.length == 0) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        if (bytes.length > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小不能超过20MB");
        }

        String fileHash = sha256(bytes);
        if (knowledgeDocumentMapper.selectByFileHash(knowledgeBaseId, fileHash) != null) {
            throw new IllegalStateException("知识库中已存在相同文件哈希的文档");
        }

        String storedPath = documentStorageService.store(knowledgeBaseId, extension, bytes);
        try {
            LocalDateTime now = LocalDateTime.now();
            KnowledgeDocument document = new KnowledgeDocument();
            document.setKnowledgeBaseId(knowledgeBaseId);
            document.setFileName(originalFileName);
            document.setFilePath(storedPath);
            document.setFileSize((long) bytes.length);
            document.setFileType(extension);
            document.setFileHash(fileHash);
            document.setChunkCount(0);
            document.setStatus(STATUS_PROCESSING);
            document.setCreatedBy(createdBy);
            document.setCreatedAt(now);
            document.setUpdatedAt(now);
            knowledgeDocumentMapper.insert(document);

            processDocument(document, bytes, extension);
            return document;
        } catch (RuntimeException ex) {
            documentStorageService.delete(storedPath);
            throw ex;
        }
    }

    public KnowledgeDocument getById(Long id) {
        return requireDocument(id);
    }

    public List<KnowledgeDocument> getByKnowledgeBaseId(Long knowledgeBaseId) {
        requireKnowledgeBase(knowledgeBaseId);
        return knowledgeDocumentMapper.selectByKnowledgeBaseId(knowledgeBaseId);
    }

    public KnowledgeDocument getByFileHash(Long knowledgeBaseId, String fileHash) {
        requireId(knowledgeBaseId, "知识库ID");
        if (fileHash == null || fileHash.isBlank()) {
            throw new IllegalArgumentException("文件哈希不能为空");
        }
        return knowledgeDocumentMapper.selectByFileHash(knowledgeBaseId, fileHash);
    }

    @Transactional
    public KnowledgeDocument update(KnowledgeDocument document) {
        if (document == null) {
            throw new IllegalArgumentException("文档信息不能为空");
        }
        requireId(document.getId(), "文档ID");
        KnowledgeDocument existing = requireDocument(document.getId());
        if (document.getKnowledgeBaseId() == null) {
            document.setKnowledgeBaseId(existing.getKnowledgeBaseId());
        }
        if (document.getFileName() == null) {
            document.setFileName(existing.getFileName());
        }
        if (document.getFilePath() == null) {
            document.setFilePath(existing.getFilePath());
        }
        if (document.getFileSize() == null) {
            document.setFileSize(existing.getFileSize());
        }
        if (document.getFileHash() == null) {
            document.setFileHash(existing.getFileHash());
        }
        if (document.getChunkCount() == null) {
            document.setChunkCount(existing.getChunkCount());
        }
        if (document.getStatus() == null) {
            document.setStatus(existing.getStatus());
        }
        validateRequiredFields(document);
        requireKnowledgeBase(document.getKnowledgeBaseId());
        KnowledgeDocument sameHash = knowledgeDocumentMapper.selectByFileHash(
                document.getKnowledgeBaseId(), document.getFileHash());
        if (sameHash != null && !sameHash.getId().equals(document.getId())) {
            throw new IllegalStateException("知识库中已存在相同文件哈希的文档");
        }
        if (document.getUpdatedAt() == null) {
            document.setUpdatedAt(LocalDateTime.now());
        }
        int rows = knowledgeDocumentMapper.updateById(document);
        if (rows == 0) {
            throw new IllegalStateException("文档修改失败，文档不存在: id=" + document.getId());
        }
        return document;
    }

    @Transactional
    public void updateStatus(KnowledgeDocument document) {
        if (document == null) {
            throw new IllegalArgumentException("文档状态信息不能为空");
        }
        requireId(document.getId(), "文档ID");
        if (document.getStatus() == null || document.getStatus().isBlank()) {
            throw new IllegalArgumentException("文档状态不能为空");
        }
        requireDocument(document.getId());
        int rows = knowledgeDocumentMapper.updateStatus(document);
        if (rows == 0) {
            throw new IllegalStateException("文档状态更新失败，文档不存在: id=" + document.getId());
        }
    }

    @Transactional
    public void delete(Long id) {
        KnowledgeDocument document = requireDocument(id);
        knowledgeChunkMapper.deleteByDocumentId(id);
        int rows = knowledgeDocumentMapper.deleteById(id);
        if (rows == 0) {
            throw new IllegalStateException("文档删除失败，文档不存在: id=" + id);
        }
        documentStorageService.delete(document.getFilePath());
    }

    @Transactional
    public void deleteByKnowledgeBaseId(Long knowledgeBaseId) {
        requireKnowledgeBase(knowledgeBaseId);
        List<KnowledgeDocument> documents = knowledgeDocumentMapper.selectByKnowledgeBaseId(knowledgeBaseId);
        if (documents != null) {
            for (KnowledgeDocument document : documents) {
                knowledgeChunkMapper.deleteByDocumentId(document.getId());
                documentStorageService.delete(document.getFilePath());
            }
        }
        knowledgeDocumentMapper.deleteByKnowledgeBaseId(knowledgeBaseId);
    }

    private void processDocument(KnowledgeDocument document, byte[] bytes, String extension) {
        String text;
        List<String> chunkContents;
        try {
            text = documentTextExtractor.extract(bytes, extension);
            chunkContents = textChunkSplitter.split(text);
            if (chunkContents.isEmpty()) {
                throw new IllegalArgumentException("未能从文档中提取到有效文本");
            }
        } catch (Exception ex) {
            markFailed(document, ex);
            return;
        }

        knowledgeChunkMapper.deleteByDocumentId(document.getId());
        LocalDateTime now = LocalDateTime.now();
        int chunkIndex = 0;
        for (String content : chunkContents) {
            //向量化
            List<Double> embed = embeddingService.embed(content);
            KnowledgeChunk chunk = new KnowledgeChunk();
            chunk.setDocumentId(document.getId());
            chunk.setChunkIndex(chunkIndex++);
            chunk.setContent(content);
            chunk.setEmbedding(objectMapper.writeValueAsString(embed));
            chunk.setTokenCount(textChunkSplitter.estimateTokenCount(content));
            chunk.setCreatedAt(now);
            knowledgeChunkMapper.insert(chunk);
        }

        document.setChunkCount(chunkContents.size());
        document.setStatus(STATUS_COMPLETED);
        document.setErrorMessage(null);
        document.setUpdatedAt(LocalDateTime.now());
        int rows = knowledgeDocumentMapper.updateProcessingResult(document);
        if (rows == 0) {
            throw new IllegalStateException("文档处理结果更新失败，文档不存在: id=" + document.getId());
        }
    }

    private void markFailed(KnowledgeDocument document, Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.isBlank()) {
            message = "文档解析失败";
        }
        if (message.length() > MAX_ERROR_MESSAGE_LENGTH) {
            message = message.substring(0, MAX_ERROR_MESSAGE_LENGTH);
        }
        document.setChunkCount(0);
        document.setStatus(STATUS_FAILED);
        document.setErrorMessage(message);
        document.setUpdatedAt(LocalDateTime.now());
        knowledgeDocumentMapper.updateProcessingResult(document);
    }

    private String sanitizeFileName(String originalFilename) {
        String name = originalFilename == null ? "" : originalFilename;
        name = name.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.trim();
        if (name.isEmpty()) {
            name = "document";
        }
        if (name.length() > 255) {
            int dot = name.lastIndexOf('.');
            String extension = dot > 0 ? name.substring(dot) : "";
            if (extension.length() > 20) {
                extension = "";
            }
            name = name.substring(0, 255 - extension.length()) + extension;
        }
        return name;
    }

    private String resolveExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            throw new IllegalArgumentException("文件缺少扩展名，仅支持 TXT、PDF、DOC、DOCX");
        }
        String extension = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("不支持的文件格式，仅支持 TXT、PDF、DOC、DOCX");
        }
        return extension;
    }

    private String sha256(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("无法计算文件哈希", ex);
        }
    }

    private KnowledgeDocument requireDocument(Long id) {
        requireId(id, "文档ID");
        KnowledgeDocument document = knowledgeDocumentMapper.selectById(id);
        if (document == null) {
            throw new IllegalStateException("文档不存在: id=" + id);
        }
        return document;
    }

    private void requireKnowledgeBase(Long knowledgeBaseId) {
        requireId(knowledgeBaseId, "知识库ID");
        if (knowledgeBaseMapper.selectById(knowledgeBaseId) == null) {
            throw new IllegalStateException("知识库不存在: id=" + knowledgeBaseId);
        }
    }

    private void validateRequiredFields(KnowledgeDocument document) {
        requireId(document.getKnowledgeBaseId(), "知识库ID");
        if (document.getFileName() == null || document.getFileName().isBlank()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        if (document.getFilePath() == null || document.getFilePath().isBlank()) {
            throw new IllegalArgumentException("文件路径不能为空");
        }
        if (document.getFileSize() == null) {
            throw new IllegalArgumentException("文件大小不能为空");
        }
        if (document.getFileSize() < 0) {
            throw new IllegalArgumentException("文件大小不能为负数");
        }
        if (document.getFileHash() == null || document.getFileHash().isBlank()) {
            throw new IllegalArgumentException("文件哈希不能为空");
        }
    }

    private void requireId(Long id, String name) {
        if (id == null) {
            throw new IllegalArgumentException(name + "不能为空");
        }
    }
}
