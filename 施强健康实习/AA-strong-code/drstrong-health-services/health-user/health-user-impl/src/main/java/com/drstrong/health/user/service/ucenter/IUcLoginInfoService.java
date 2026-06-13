package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.UcLoginInfoEntity;

/**
 * @author Mars
 * @description
 * @date 2021-08-31 21:12:32
 */
public interface IUcLoginInfoService extends IService<UcLoginInfoEntity> {

    /**
     * 清空用户登录表数据
     */
    void realDelAll();

}

