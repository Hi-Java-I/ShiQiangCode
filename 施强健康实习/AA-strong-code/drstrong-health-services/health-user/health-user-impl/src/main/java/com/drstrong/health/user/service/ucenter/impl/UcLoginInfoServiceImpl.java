package com.drstrong.health.user.service.ucenter.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.UcLoginInfoDao;
import com.drstrong.health.user.entity.UcLoginInfoEntity;
import com.drstrong.health.user.service.ucenter.IUcLoginInfoService;
import com.drstrong.health.user.service.ucenter.IUcUserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service("ucLoginInfoService")
public class UcLoginInfoServiceImpl extends ServiceImpl<UcLoginInfoDao, UcLoginInfoEntity> implements IUcLoginInfoService {

    @Override
    public void realDelAll() {
        baseMapper.deleteUcLoginInfo();
    }

}