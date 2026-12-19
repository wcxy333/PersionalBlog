package com.hctits.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 个人主页数据。
 */
@Schema(description = "个人主页数据")
public class HomeVO {

    @Schema(description = "个人主页公开资料")
    private SiteProfileVO site;

    @Schema(description = "统计信息")
    private StatisticsVO statistics;

    @Schema(description = "最新文章列表")
    private List<ArticleSummaryVO> latestArticles;

    public SiteProfileVO getSite() {
        return site;
    }

    public void setSite(SiteProfileVO site) {
        this.site = site;
    }

    public StatisticsVO getStatistics() {
        return statistics;
    }

    public void setStatistics(StatisticsVO statistics) {
        this.statistics = statistics;
    }

    public List<ArticleSummaryVO> getLatestArticles() {
        return latestArticles;
    }

    public void setLatestArticles(List<ArticleSummaryVO> latestArticles) {
        this.latestArticles = latestArticles;
    }

    /**
     * 首页统计信息。
     */
    @Schema(description = "首页统计信息")
    public static class StatisticsVO {

        @Schema(description = "已发布文章数量", example = "12")
        private Long articleCount;

        public StatisticsVO() {
        }

        public StatisticsVO(Long articleCount) {
            this.articleCount = articleCount;
        }

        public Long getArticleCount() {
            return articleCount;
        }

        public void setArticleCount(Long articleCount) {
            this.articleCount = articleCount;
        }
    }
}
