package com.hctits.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hctits.entity.SiteProfile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 个人主页资料数据访问接口。
 */
@Mapper
public interface SiteProfileMapper extends BaseMapper<SiteProfile> {
}
