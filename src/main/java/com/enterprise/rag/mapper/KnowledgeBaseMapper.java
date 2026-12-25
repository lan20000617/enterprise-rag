package com.enterprise.rag.mapper;

import com.enterprise.rag.entity.KnowledgeBase;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface KnowledgeBaseMapper {

    /**
     * 新增知识库
     */
    int insert(KnowledgeBase knowledgeBase);

    /**
     * 根据知识库ID查询知识库
     */
    KnowledgeBase selectById(Long id);

    /**
     * 根据ID修改知识库
     */
    int updateById(KnowledgeBase knowledgeBase);

    /**
     * 根据ID删除知识库
     */
    int deleteById(Long id);

    /**
     * 查询所有知识库
     */
    List<KnowledgeBase> selectAll();
}
