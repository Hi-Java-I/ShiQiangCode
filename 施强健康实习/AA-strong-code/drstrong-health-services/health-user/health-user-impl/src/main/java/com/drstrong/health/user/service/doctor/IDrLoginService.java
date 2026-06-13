package com.drstrong.health.user.service.doctor;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.DrLoginEntity;

/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:11:14
 */
public interface IDrLoginService extends IService<DrLoginEntity> {

    void resetUcUserData();

}

