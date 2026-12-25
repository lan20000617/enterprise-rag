package com.enterprise.rag.mapper;

import com.enterprise.rag.entity.KnowledgeChunk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface KnowledgeChunkMapper {

    /**
     * 新增文档切片
     */
    int insert(KnowledgeChunk chunk);

    /**
     * 根据切片ID查询切片
     */
    KnowledgeChunk selectById(Long id);

    /**
     * 根据文档ID查询切片列表
     */
    List<KnowledgeChunk> selectByDocumentId(Long documentId);

    /**
     * 根据文档ID和切片序号查询切片列表
     */
    List<KnowledgeChunk> selectByDocumentIdAndIndex(@Param("documentId") Long documentId,
                                                    @Param("chunkIndex") Integer chunkIndex);

    /**
     * 根据ID修改切片
     */
    int updateById(KnowledgeChunk chunk);

    /**
     * 根据ID删除切片
     */
    int deleteById(Long id);

    /**
     * 根据文档ID删除切片
     */
    int deleteByDocumentId(Long documentId);

    /**
     * 按知识库 ID 查询切片
     */
    List<KnowledgeChunk> selectByKnowledgeId(Long knowledgeBaseId);
}
