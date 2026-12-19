package com.hctits.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

/**
 * 文章列表查询参数。
 */
@Schema(description = "文章列表查询参数")
public class ArticleQueryDTO {

    @Schema(description = "页码，从 1 开始", example = "1", defaultValue = "1")
    @Min(value = 1, message = "页码必须大于等于1")
    private Integer page = 1;

    @Schema(description = "每页数量，范围 1-50", example = "10", defaultValue = "10")
    @Min(value = 1, message = "每页数量必须大于等于1")
    @Max(value = 50, message = "每页数量不能超过50")
    private Integer size = 10;

    @Schema(description = "关键字，按标题或摘要模糊搜索", example = "Spring")
    @Size(max = 100, message = "关键字长度不能超过100")
    private String keyword;

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
