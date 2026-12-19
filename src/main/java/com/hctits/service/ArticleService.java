package com.hctits.service;

import com.hctits.common.api.PageResult;
import com.hctits.dto.ArticleQueryDTO;
import com.hctits.vo.ArticleDetailVO;
import com.hctits.vo.ArticleSummaryVO;

/**
 * 文章业务接口。
 */
public interface ArticleService {

    /**
     * 分页查询已发布文章。
     *
     * @param query 查询参数
     * @return 分页结果
     */
    PageResult<ArticleSummaryVO> getArticleList(ArticleQueryDTO query);

    /**
     * 查询已发布文章详情并增加浏览量。
     *
     * @param id 文章 ID
     * @return 文章详情
     */
    ArticleDetailVO getArticleDetail(Long id);
}
