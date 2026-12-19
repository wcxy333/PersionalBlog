package com.hctits.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 文章列表项。
 */
@Schema(description = "文章列表项")
public class ArticleSummaryVO {

    @Schema(description = "文章 ID", example = "1")
    private Long id;

    @Schema(description = "文章标题", example = "文章标题")
    private String title;

    @Schema(description = "文章摘要", example = "文章摘要")
    private String summary;

    @Schema(description = "封面图地址", example = "/images/cover.jpg")
    private String coverUrl;

    @Schema(description = "浏览量", example = "20")
    private Integer viewCount;

    @Schema(description = "发布时间", example = "2026-12-19T10:00:00")
    private LocalDateTime publishedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }
}
