package com.hctits.service;

import com.hctits.vo.HomeVO;

/**
 * 个人主页业务接口。
 */
public interface HomeService {

    /**
     * 获取个人主页数据。
     *
     * @return 个人主页数据
     */
    HomeVO getHome();
}
