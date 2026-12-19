package com.hctits.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hctits.common.api.PageResult;
import com.hctits.common.api.ResultCode;
import com.hctits.common.exception.BusinessException;
import com.hctits.dto.ArticleQueryDTO;
import com.hctits.entity.Article;
import com.hctits.mapper.ArticleMapper;
import com.hctits.service.ArticleService;
import com.hctits.vo.ArticleDetailVO;
import com.hctits.vo.ArticleSummaryVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 文章业务实现。
 */
@Service
public class ArticleServiceImpl implements ArticleService {

    private static final int PUBLISHED_STATUS = 1;
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;

    private final ArticleMapper articleMapper;

    public ArticleServiceImpl(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<ArticleSummaryVO> getArticleList(ArticleQueryDTO query) {
        ArticleQueryDTO queryParam = query == null ? new ArticleQueryDTO() : query;
        int pageNo = queryParam.getPage() == null ? DEFAULT_PAGE : queryParam.getPage();
        int pageSize = queryParam.getSize() == null ? DEFAULT_SIZE : queryParam.getSize();

        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, PUBLISHED_STATUS);
        String keyword = queryParam.getKeyword() == null ? "" : queryParam.getKeyword().trim();
        if (!keyword.isEmpty()) {
            String pattern = "%" + escapeLike(keyword) + "%";
            wrapper.and(w -> w.apply("title LIKE {0} ESCAPE '!'", pattern)
                    .or()
                    .apply("summary LIKE {0} ESCAPE '!'", pattern));
        }
        wrapper.orderByDesc(Article::getPublishedAt).orderByDesc(Article::getId);

        Page<Article> articlePage = articleMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<ArticleSummaryVO> records = new ArrayList<>();
        for (Article article : articlePage.getRecords()) {
            records.add(toArticleSummaryVO(article));
        }
        return PageResult.of(records, articlePage.getTotal(), articlePage.getCurrent(), articlePage.getSize());
    }

    @Override
    @Transactional
    public ArticleDetailVO getArticleDetail(Long id) {
        Article article = articleMapper.selectOne(new LambdaQueryWrapper<Article>()
                .eq(Article::getId, id)
                .eq(Article::getStatus, PUBLISHED_STATUS));
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在");
        }

        int updated = articleMapper.incrementViewCount(id);
        if (updated == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在");
        }
        article.setViewCount((article.getViewCount() == null ? 0 : article.getViewCount()) + 1);
        return toArticleDetailVO(article);
    }

    private String escapeLike(String keyword) {
        return keyword.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }

    private ArticleSummaryVO toArticleSummaryVO(Article article) {
        ArticleSummaryVO vo = new ArticleSummaryVO();
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setSummary(article.getSummary());
        vo.setCoverUrl(article.getCoverUrl());
        vo.setViewCount(article.getViewCount());
        vo.setPublishedAt(article.getPublishedAt());
        return vo;
    }

    private ArticleDetailVO toArticleDetailVO(Article article) {
        ArticleDetailVO vo = new ArticleDetailVO();
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setSummary(article.getSummary());
        vo.setCoverUrl(article.getCoverUrl());
        vo.setViewCount(article.getViewCount());
        vo.setPublishedAt(article.getPublishedAt());
        vo.setContent(article.getContent());
        vo.setCreatedAt(article.getCreatedAt());
        vo.setUpdatedAt(article.getUpdatedAt());
        return vo;
    }
}
