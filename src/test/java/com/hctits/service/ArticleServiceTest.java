package com.hctits.service;

import com.hctits.common.api.PageResult;
import com.hctits.common.exception.BusinessException;
import com.hctits.dto.ArticleQueryDTO;
import com.hctits.vo.ArticleDetailVO;
import com.hctits.vo.ArticleSummaryVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ArticleServiceTest {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM article");
        insertArticle(1L, "Spring Boot 入门", "后端框架", "# Spring Boot 入门", 1, 0, 10, LocalDateTime.of(2026, 12, 10, 10, 0));
        insertArticle(2L, "100% Java", "百分号测试", "content-2", 1, 0, 20, LocalDateTime.of(2026, 12, 11, 10, 0));
        insertArticle(3L, "Java 并发", "线程测试", "content-3", 1, 0, 30, LocalDateTime.of(2026, 12, 12, 10, 0));
        insertArticle(4L, "Draft 文章", "草稿摘要", "draft-content", 0, 0, 0, LocalDateTime.of(2026, 12, 13, 10, 0));
        insertArticle(5L, "Deleted 文章", "删除摘要", "deleted-content", 1, 1, 0, LocalDateTime.of(2026, 12, 14, 10, 0));
        insertArticle(6L, "Spring Cloud", "微服务", "content-6", 1, 0, 40, LocalDateTime.of(2026, 12, 15, 10, 0));
        insertArticle(7L, "MySQL 优化", "数据库", "content-7", 1, 0, 50, LocalDateTime.of(2026, 12, 16, 10, 0));
    }

    @Test
    void getArticleListReturnsDefaultPageAndOnlyPublishedArticles() {
        PageResult<ArticleSummaryVO> result = articleService.getArticleList(new ArticleQueryDTO());

        assertThat(result.getTotal()).isEqualTo(5L);
        assertThat(result.getPage()).isEqualTo(1L);
        assertThat(result.getSize()).isEqualTo(10L);
        assertThat(result.getPages()).isEqualTo(1L);
        assertThat(result.getList())
                .extracting("title")
                .containsExactly("MySQL 优化", "Spring Cloud", "Java 并发", "100% Java", "Spring Boot 入门");
        assertThat(result.getList()).extracting("title").doesNotContain("Draft 文章", "Deleted 文章");
        assertThat(result.getList().get(0).getSummary()).isEqualTo("数据库");
        assertThat(result.getList().get(0).getCoverUrl()).isEqualTo("/cover-7.jpg");
        assertThat(result.getList().get(0).getViewCount()).isEqualTo(50);
        assertThat(result.getList().get(0).getPublishedAt()).isEqualTo(LocalDateTime.of(2026, 12, 16, 10, 0));
    }

    @Test
    void getArticleListSupportsPagination() {
        ArticleQueryDTO query = new ArticleQueryDTO();
        query.setPage(2);
        query.setSize(2);

        PageResult<ArticleSummaryVO> result = articleService.getArticleList(query);

        assertThat(result.getTotal()).isEqualTo(5L);
        assertThat(result.getPage()).isEqualTo(2L);
        assertThat(result.getSize()).isEqualTo(2L);
        assertThat(result.getPages()).isEqualTo(3L);
        assertThat(result.getList()).hasSize(2);
        assertThat(result.getList()).extracting("title").containsExactly("Java 并发", "100% Java");
    }

    @Test
    void getArticleListFiltersByKeywordAndTrimsWhitespace() {
        ArticleQueryDTO query = new ArticleQueryDTO();
        query.setKeyword("  Spring  ");

        PageResult<ArticleSummaryVO> result = articleService.getArticleList(query);

        assertThat(result.getTotal()).isEqualTo(2L);
        assertThat(result.getList()).extracting("title").containsExactly("Spring Cloud", "Spring Boot 入门");
    }

    @Test
    void getArticleListMatchesSummaryWithKeyword() {
        ArticleQueryDTO query = new ArticleQueryDTO();
        query.setKeyword("线程");

        PageResult<ArticleSummaryVO> result = articleService.getArticleList(query);

        assertThat(result.getTotal()).isEqualTo(1L);
        assertThat(result.getList()).extracting("title").containsExactly("Java 并发");
    }

    @Test
    void getArticleListTreatsBlankKeywordAsNoFilter() {
        ArticleQueryDTO query = new ArticleQueryDTO();
        query.setKeyword("   ");

        PageResult<ArticleSummaryVO> result = articleService.getArticleList(query);

        assertThat(result.getTotal()).isEqualTo(5L);
    }

    @Test
    void getArticleListEscapesLikeWildcards() {
        ArticleQueryDTO percentQuery = new ArticleQueryDTO();
        percentQuery.setKeyword("%");
        PageResult<ArticleSummaryVO> percentResult = articleService.getArticleList(percentQuery);

        assertThat(percentResult.getTotal()).isEqualTo(1L);
        assertThat(percentResult.getList()).extracting("title").containsExactly("100% Java");

        ArticleQueryDTO underscoreQuery = new ArticleQueryDTO();
        underscoreQuery.setKeyword("_");
        PageResult<ArticleSummaryVO> underscoreResult = articleService.getArticleList(underscoreQuery);

        assertThat(underscoreResult.getTotal()).isZero();
        assertThat(underscoreResult.getList()).isEmpty();
    }

    @Test
    void getArticleDetailReturnsPublishedArticleAndIncrementsViewCount() {
        ArticleDetailVO detail = articleService.getArticleDetail(1L);

        assertThat(detail.getId()).isEqualTo(1L);
        assertThat(detail.getTitle()).isEqualTo("Spring Boot 入门");
        assertThat(detail.getSummary()).isEqualTo("后端框架");
        assertThat(detail.getContent()).isEqualTo("# Spring Boot 入门");
        assertThat(detail.getCoverUrl()).isEqualTo("/cover-1.jpg");
        assertThat(detail.getPublishedAt()).isEqualTo(LocalDateTime.of(2026, 12, 10, 10, 0));
        assertThat(detail.getCreatedAt()).isNotNull();
        assertThat(detail.getUpdatedAt()).isNotNull();
        assertThat(detail.getViewCount()).isEqualTo(11);
        assertThat(queryViewCount(1L)).isEqualTo(11);

        ArticleDetailVO secondDetail = articleService.getArticleDetail(1L);

        assertThat(secondDetail.getViewCount()).isEqualTo(12);
        assertThat(queryViewCount(1L)).isEqualTo(12);
    }

    @Test
    void getArticleDetailRejectsDraftDeletedAndMissingArticles() {
        BusinessException draftException = catchThrowableOfType(() -> articleService.getArticleDetail(4L), BusinessException.class);
        assertThat(draftException.getCode()).isEqualTo(40400);
        assertThat(draftException.getHttpStatus()).isEqualTo(404);
        assertThat(draftException.getMessage()).isEqualTo("文章不存在");
        assertThat(queryViewCount(4L)).isZero();

        BusinessException deletedException = catchThrowableOfType(() -> articleService.getArticleDetail(5L), BusinessException.class);
        assertThat(deletedException.getCode()).isEqualTo(40400);
        assertThat(queryViewCount(5L)).isZero();

        BusinessException missingException = catchThrowableOfType(() -> articleService.getArticleDetail(999L), BusinessException.class);
        assertThat(missingException.getCode()).isEqualTo(40400);
        assertThat(missingException.getHttpStatus()).isEqualTo(404);
    }

    private Integer queryViewCount(Long id) {
        return jdbcTemplate.queryForObject("SELECT view_count FROM article WHERE id = ?", Integer.class, id);
    }

    private void insertArticle(Long id, String title, String summary, String content, int status, int deleted,
                               int viewCount, LocalDateTime publishedAt) {
        jdbcTemplate.update("INSERT INTO article (id, title, summary, content, cover_url, status, view_count, published_at, deleted) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                id, title, summary, content, "/cover-" + id + ".jpg", status, viewCount,
                publishedAt == null ? null : Timestamp.valueOf(publishedAt), deleted);
    }
}
