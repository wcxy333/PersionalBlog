package com.hctits.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 文档配置。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI personalBlogOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("PersionalBlog API")
                        .description("个人博客网站后端接口文档")
                        .version("1.0.0"));
    }
}
