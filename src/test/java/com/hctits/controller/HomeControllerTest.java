package com.hctits.controller;

import com.hctits.service.HomeService;
import com.hctits.vo.ArticleSummaryVO;
import com.hctits.vo.HomeVO;
import com.hctits.vo.SiteProfileVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = HomeController.class)
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HomeService homeService;

    @Test
    void getHomeReturnsUnifiedResult() throws Exception {
        SiteProfileVO site = new SiteProfileVO();
        site.setNickname("测试博主");
        site.setAvatarUrl("/avatar.jpg");
        site.setBio("个人简介");
        site.setGithubUrl("https://github.com/test");

        ArticleSummaryVO article = new ArticleSummaryVO();
        article.setId(1L);
        article.setTitle("最新文章");
        article.setSummary("最新摘要");
        article.setCoverUrl("/cover.jpg");
        article.setViewCount(5);
        article.setPublishedAt(LocalDateTime.of(2026, 12, 19, 10, 0));

        HomeVO home = new HomeVO();
        home.setSite(site);
        home.setStatistics(new HomeVO.StatisticsVO(3L));
        home.setLatestArticles(Collections.singletonList(article));
        when(homeService.getHome()).thenReturn(home);

        mockMvc.perform(get("/api/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.site.nickname").value("测试博主"))
                .andExpect(jsonPath("$.data.site.avatarUrl").value("/avatar.jpg"))
                .andExpect(jsonPath("$.data.statistics.articleCount").value(3))
                .andExpect(jsonPath("$.data.latestArticles[0].title").value("最新文章"))
                .andExpect(jsonPath("$.data.site.email").doesNotExist());
    }
}
