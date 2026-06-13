package com.drstrong.health.user.service.doctor.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.DrLoginDao;
import com.drstrong.health.user.entity.DrLoginEntity;
import com.drstrong.health.user.service.doctor.IDrLoginService;
import org.springframework.stereotype.Service;


@Service("drLoginService")
public class DrLoginServiceImpl extends ServiceImpl<DrLoginDao, DrLoginEntity> implements IDrLoginService {


    @Override
    public void resetUcUserData() {
        baseMapper.resetUcUserData();
    }
}