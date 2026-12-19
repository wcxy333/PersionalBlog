package com.hctits.controller;

import com.hctits.common.api.Result;
import com.hctits.service.HomeService;
import com.hctits.vo.HomeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 个人主页接口。
 */
@RestController
@RequestMapping("/api")
@Tag(name = "个人主页接口", description = "个人主页展示相关接口")
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/home")
    @Operation(summary = "获取个人主页信息", description = "返回博主公开资料、已发布文章统计和最新文章列表")
    public Result<HomeVO> getHome() {
        return Result.success(homeService.getHome());
    }
}
