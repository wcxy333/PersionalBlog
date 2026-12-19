package com.hctits.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hctits.entity.Article;
import com.hctits.entity.SiteProfile;
import com.hctits.mapper.ArticleMapper;
import com.hctits.mapper.SiteProfileMapper;
import com.hctits.service.HomeService;
import com.hctits.vo.ArticleSummaryVO;
import com.hctits.vo.HomeVO;
import com.hctits.vo.SiteProfileVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 个人主页业务实现。
 */
@Service
public class HomeServiceImpl implements HomeService {

    private static final int PUBLISHED_STATUS = 1;
    private static final int LATEST_ARTICLE_LIMIT = 5;

    private final SiteProfileMapper siteProfileMapper;
    private final ArticleMapper articleMapper;

    public HomeServiceImpl(SiteProfileMapper siteProfileMapper, ArticleMapper articleMapper) {
        this.siteProfileMapper = siteProfileMapper;
        this.articleMapper = articleMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public HomeVO getHome() {
        SiteProfile profile = querySiteProfile();
        SiteProfileVO siteVO = toSiteProfileVO(profile);

        Long articleCount = articleMapper.selectCount(new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, PUBLISHED_STATUS));

        List<Article> latestArticles = articleMapper.selectList(new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, PUBLISHED_STATUS)
                .orderByDesc(Article::getPublishedAt)
                .orderByDesc(Article::getId)
                .last("LIMIT " + LATEST_ARTICLE_LIMIT));

        List<ArticleSummaryVO> latestArticleVOs = new ArrayList<>();
        for (Article article : latestArticles) {
            latestArticleVOs.add(toArticleSummaryVO(article));
        }

        HomeVO homeVO = new HomeVO();
        homeVO.setSite(siteVO);
        homeVO.setStatistics(new HomeVO.StatisticsVO(articleCount == null ? 0L : articleCount));
        homeVO.setLatestArticles(latestArticleVOs);
        return homeVO;
    }

    private SiteProfile querySiteProfile() {
        List<SiteProfile> profiles = siteProfileMapper.selectList(new LambdaQueryWrapper<SiteProfile>()
                .orderByAsc(SiteProfile::getId)
                .last("LIMIT 1"));
        return profiles == null || profiles.isEmpty() ? null : profiles.get(0);
    }

    private SiteProfileVO toSiteProfileVO(SiteProfile profile) {
        SiteProfileVO vo = new SiteProfileVO();
        if (profile == null) {
            return vo;
        }
        vo.setNickname(profile.getNickname());
        vo.setAvatarUrl(profile.getAvatarUrl());
        vo.setBio(profile.getBio());
        vo.setGithubUrl(profile.getGithubUrl());
        return vo;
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
}
