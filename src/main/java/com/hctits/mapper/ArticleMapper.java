package com.hctits.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hctits.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 文章数据访问接口。
 */
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    /**
     * 原子增加已发布文章的浏览量。
     *
     * @param id 文章 ID
     * @return 受影响行数
     */
    @Update("UPDATE article SET view_count = view_count + 1 WHERE id = #{id} AND status = 1 AND deleted = 0")
    int incrementViewCount(@Param("id") Long id);
}
