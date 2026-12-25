package com.enterprise.rag.mapper;

import com.enterprise.rag.entity.KnowledgeDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface KnowledgeDocumentMapper {

    /**
     * 新增文档
     */
    int insert(KnowledgeDocument document);

    /**
     * 根据文档ID查询文档
     */
    KnowledgeDocument selectById(Long id);

    /**
     * 根据知识库ID查询文档列表
     */
    List<KnowledgeDocument> selectByKnowledgeBaseId(Long knowledgeBaseId);

    /**
     * 根据知识库ID和文件摘要查询文档
     */
    KnowledgeDocument selectByFileHash(@Param("knowledgeBaseId") Long knowledgeBaseId,
                                       @Param("fileHash") String fileHash);

    /**
     * 根据ID修改文档
     */
    int updateById(KnowledgeDocument document);

    /**
     * 更新文档处理状态及错误信息
     */
    int updateStatus(KnowledgeDocument document);

    /**
     * 更新文档处理结果（状态、错误信息、切片数量、更新时间）
     */
    int updateProcessingResult(KnowledgeDocument document);

    /**
     * 根据ID删除文档
     */
    int deleteById(Long id);

    /**
     * 根据知识库ID删除文档
     */
    int deleteByKnowledgeBaseId(Long knowledgeBaseId);
}
