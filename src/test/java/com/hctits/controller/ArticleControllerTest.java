package com.hctits.controller;

import com.hctits.common.api.PageResult;
import com.hctits.common.api.ResultCode;
import com.hctits.common.exception.BusinessException;
import com.hctits.dto.ArticleQueryDTO;
import com.hctits.service.ArticleService;
import com.hctits.service.HomeService;
import com.hctits.vo.ArticleDetailVO;
import com.hctits.vo.ArticleSummaryVO;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {ArticleController.class, HomeController.class})
class ArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ArticleService articleService;

    @MockBean
    private HomeService homeService;

    @Test
    void getArticleListReturnsUnifiedResultAndUsesDefaultQuery() throws Exception {
        when(articleService.getArticleList(any(ArticleQueryDTO.class)))
                .thenReturn(PageResult.of(Collections.<ArticleSummaryVO>emptyList(), 0, 1, 10));

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.list").isArray());

        ArgumentCaptor<ArticleQueryDTO> captor = ArgumentCaptor.forClass(ArticleQueryDTO.class);
        verify(articleService).getArticleList(captor.capture());
        assertThat(captor.getValue().getPage()).isEqualTo(1);
        assertThat(captor.getValue().getSize()).isEqualTo(10);
        assertThat(captor.getValue().getKeyword()).isNull();
    }

    @Test
    void getArticleListRejectsInvalidPage() throws Exception {
        mockMvc.perform(get("/api/articles").param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40000))
                .andExpect(jsonPath("$.message").value("页码必须大于等于1"));

        verifyNoInteractions(articleService);
    }

    @Test
    void getArticleListRejectsInvalidSize() throws Exception {
        mockMvc.perform(get("/api/articles").param("size", "51"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40000))
                .andExpect(jsonPath("$.message").value("每页数量不能超过50"));

        verifyNoInteractions(articleService);
    }

    @Test
    void getArticleListRejectsTooLongKeyword() throws Exception {
        String keyword = new String(new char[101]).replace('\0', 'a');

        mockMvc.perform(get("/api/articles").param("keyword", keyword))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40000))
                .andExpect(jsonPath("$.message").value("关键字长度不能超过100"));

        verifyNoInteractions(articleService);
    }

    @Test
    void getArticleDetailReturnsArticle() throws Exception {
        ArticleDetailVO detail = new ArticleDetailVO();
        detail.setId(1L);
        detail.setTitle("Spring Boot 入门");
        detail.setSummary("后端框架");
        detail.setContent("# Spring Boot 入门");
        detail.setCoverUrl("/cover-1.jpg");
        detail.setViewCount(11);
        detail.setPublishedAt(LocalDateTime.of(2026, 12, 10, 10, 0));
        when(articleService.getArticleDetail(1L)).thenReturn(detail);

        mockMvc.perform(get("/api/articles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("Spring Boot 入门"))
                .andExpect(jsonPath("$.data.content").value("# Spring Boot 入门"))
                .andExpect(jsonPath("$.data.viewCount").value(11));
    }

    @Test
    void getArticleDetailRejectsNonPositiveId() throws Exception {
        mockMvc.perform(get("/api/articles/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40000))
                .andExpect(jsonPath("$.message").value("文章ID必须为正整数"));

        verifyNoInteractions(articleService);
    }

    @Test
    void getArticleDetailRejectsMalformedId() throws Exception {
        mockMvc.perform(get("/api/articles/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40000))
                .andExpect(jsonPath("$.message").value("请求参数格式错误"));

        verifyNoInteractions(articleService);
    }

    @Test
    void getArticleDetailReturnsNotFoundForMissingArticle() throws Exception {
        when(articleService.getArticleDetail(999L))
                .thenThrow(new BusinessException(ResultCode.NOT_FOUND, "文章不存在"));

        mockMvc.perform(get("/api/articles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(40400))
                .andExpect(jsonPath("$.message").value("文章不存在"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }
}
