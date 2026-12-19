package com.hctits.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 个人主页公开资料。
 */
@Schema(description = "个人主页公开资料")
public class SiteProfileVO {

    @Schema(description = "博主昵称", example = "博主昵称")
    private String nickname;

    @Schema(description = "头像地址", example = "/images/avatar.jpg")
    private String avatarUrl;

    @Schema(description = "个人简介", example = "个人简介")
    private String bio;

    @Schema(description = "GitHub 地址", example = "https://github.com/xxx")
    private String githubUrl;

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }
}
