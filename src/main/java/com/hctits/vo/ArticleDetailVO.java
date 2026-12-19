package com.hctits.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 文章详情。
 */
@Schema(description = "文章详情")
public class ArticleDetailVO extends ArticleSummaryVO {

    @Schema(description = "Markdown 正文", example = "# 文章标题\n\n这里是 Markdown 正文")
    private String content;

    @Schema(description = "创建时间", example = "2026-12-19T09:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间", example = "2026-12-19T09:30:00")
    private LocalDateTime updatedAt;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
