package com.hctits.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hctits.vo.HomeVO;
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

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class HomeServiceTest {

    @Autowired
    private HomeService homeService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM article");
        jdbcTemplate.update("DELETE FROM site_profile");
        jdbcTemplate.update("INSERT INTO site_profile (id, nickname, avatar_url, bio, email, github_url) VALUES (?, ?, ?, ?, ?, ?)",
                1L, "测试博主", "/avatar.jpg", "个人简介", "secret@example.com", "https://github.com/test");
        insertArticle(1L, "最新文章", "最新摘要", 1, 0, LocalDateTime.of(2026, 12, 19, 10, 0));
        insertArticle(2L, "中间文章", "中间摘要", 1, 0, LocalDateTime.of(2026, 12, 18, 10, 0));
        insertArticle(3L, "较早文章", "较早摘要", 1, 0, LocalDateTime.of(2026, 12, 17, 10, 0));
        insertArticle(4L, "草稿文章", "草稿摘要", 0, 0, LocalDateTime.of(2026, 12, 20, 10, 0));
        insertArticle(5L, "已删除文章", "删除摘要", 1, 1, LocalDateTime.of(2026, 12, 21, 10, 0));
    }

    @Test
    void getHomeReturnsSiteInfoStatisticsAndLatestPublishedArticles() {
        HomeVO home = homeService.getHome();

        assertThat(home.getSite()).isNotNull();
        assertThat(home.getSite().getNickname()).isEqualTo("测试博主");
        assertThat(home.getSite().getAvatarUrl()).isEqualTo("/avatar.jpg");
        assertThat(home.getSite().getBio()).isEqualTo("个人简介");
        assertThat(home.getSite().getGithubUrl()).isEqualTo("https://github.com/test");
        assertThat(home.getStatistics().getArticleCount()).isEqualTo(3L);
        assertThat(home.getLatestArticles()).hasSize(3);
        assertThat(home.getLatestArticles())
                .extracting("title")
                .containsExactly("最新文章", "中间文章", "较早文章");
        assertThat(home.getLatestArticles().get(0).getSummary()).isEqualTo("最新摘要");
        assertThat(home.getLatestArticles().get(0).getViewCount()).isEqualTo(5);
    }

    @Test
    void getHomeLimitsLatestArticlesToFive() {
        insertArticle(6L, "额外文章1", "摘要", 1, 0, LocalDateTime.of(2026, 12, 20, 10, 0));
        insertArticle(7L, "额外文章2", "摘要", 1, 0, LocalDateTime.of(2026, 12, 21, 10, 0));
        insertArticle(8L, "额外文章3", "摘要", 1, 0, LocalDateTime.of(2026, 12, 22, 10, 0));
        insertArticle(9L, "额外文章4", "摘要", 1, 0, LocalDateTime.of(2026, 12, 23, 10, 0));

        HomeVO home = homeService.getHome();

        assertThat(home.getStatistics().getArticleCount()).isEqualTo(7L);
        assertThat(home.getLatestArticles()).hasSize(5);
        assertThat(home.getLatestArticles().get(0).getTitle()).isEqualTo("额外文章4");
        assertThat(home.getLatestArticles().get(4).getTitle()).isEqualTo("最新文章");
    }

    @Test
    void getHomeReturnsEmptySiteWhenProfileMissingAndNoArticles() {
        jdbcTemplate.update("DELETE FROM article");
        jdbcTemplate.update("DELETE FROM site_profile");

        HomeVO home = homeService.getHome();

        assertThat(home.getSite()).isNotNull();
        assertThat(home.getSite().getNickname()).isNull();
        assertThat(home.getStatistics().getArticleCount()).isZero();
        assertThat(home.getLatestArticles()).isEmpty();
    }

    @Test
    void getHomeDoesNotExposeEmail() throws Exception {
        HomeVO home = homeService.getHome();

        String json = objectMapper.writeValueAsString(home);

        assertThat(json).doesNotContain("secret@example.com");
        assertThat(json).doesNotContain("\"email\"");
    }

    private void insertArticle(Long id, String title, String summary, int status, int deleted, LocalDateTime publishedAt) {
        jdbcTemplate.update("INSERT INTO article (id, title, summary, content, cover_url, status, view_count, published_at, deleted) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                id, title, summary, "content-" + title, "/cover-" + id + ".jpg", status, 5,
                publishedAt == null ? null : Timestamp.valueOf(publishedAt), deleted);
    }
}
