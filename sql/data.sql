-- 个人博客简化版初始化示例数据
-- 仅在已创建 article、site_profile 表且表中无对应数据时执行。

INSERT INTO site_profile (id, nickname, avatar_url, bio, email, github_url)
VALUES (1, '王同学', '/images/avatar.jpg', '热爱 Java 后端开发的个人博客作者', 'private@example.com', 'https://github.com/example');

INSERT INTO article (id, title, summary, content, cover_url, status, view_count, published_at, deleted)
VALUES
(1, 'Spring Boot 入门', '介绍 Spring Boot 项目的基本结构与启动方式',
'# Spring Boot 入门

## 项目结构

一个标准的 Spring Boot 项目通常包含：

- 启动类
- `application.yml` 配置文件
- Controller、Service、Mapper 分层代码

## 启动方式

执行 `mvn spring-boot:run` 即可启动项目。',
'/images/cover-1.jpg', 1, 20, '2026-12-15 10:00:00', 0),

(2, 'MyBatis-Plus 分页查询实践', '记录 MyBatis-Plus 分页插件的配置和使用方式',
'# MyBatis-Plus 分页查询实践

## 配置分页插件

通过 `MybatisPlusInterceptor` 注册 `PaginationInnerInterceptor`。

## 使用分页

使用 `Page` 对象配合 `selectPage` 方法即可完成分页查询。',
'/images/cover-2.jpg', 1, 12, '2026-12-18 10:00:00', 0),

(3, '个人博客搭建计划（草稿）', '后续博客功能规划草稿，尚未发布',
'# 个人博客搭建计划

这是草稿文章，不会在前台文章列表中展示。

后续计划：

- 增加后台文章管理
- 增加分类和标签
- 增加 Markdown 编辑器',
'/images/cover-3.jpg', 0, 0, NULL, 0);
