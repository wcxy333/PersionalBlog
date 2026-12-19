package com.hctits.controller;

import com.hctits.common.api.PageResult;
import com.hctits.common.api.Result;
import com.hctits.dto.ArticleQueryDTO;
import com.hctits.service.ArticleService;
import com.hctits.vo.ArticleDetailVO;
import com.hctits.vo.ArticleSummaryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.Positive;

/**
 * 文章接口。
 */
@RestController
@RequestMapping("/api/articles")
@Validated
@Tag(name = "文章接口", description = "文章列表和文章详情相关接口")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    @Operation(summary = "获取文章列表", description = "分页查询已发布文章，支持按标题或摘要关键字搜索")
    public Result<PageResult<ArticleSummaryVO>> getArticleList(@ParameterObject @Valid ArticleQueryDTO query) {
        return Result.success(articleService.getArticleList(query));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取文章详情", description = "查询已发布文章详情，并增加文章浏览量")
    public Result<ArticleDetailVO> getArticleDetail(
            @Parameter(description = "文章ID", example = "1", required = true)
            @PathVariable("id") @Positive(message = "文章ID必须为正整数") Long id) {
        return Result.success(articleService.getArticleDetail(id));
    }
}
