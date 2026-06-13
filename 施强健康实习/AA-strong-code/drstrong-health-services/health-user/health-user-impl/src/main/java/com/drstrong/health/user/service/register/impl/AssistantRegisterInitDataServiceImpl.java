package com.drstrong.health.user.service.register.impl;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.entity.BsUserInfoEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.service.bs.IBsUserInfoService;
import com.drstrong.health.user.service.register.IRegisterInitDataService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class AssistantRegisterInitDataServiceImpl implements IRegisterInitDataService {

    @Resource
    private IBsUserInfoService bsUserInfoService;
    /**
     * 目前医助初始化还是在医助端老逻辑做，后续迁移到用户中心实现
     * @param ucUser
     * @return
     */
    @Override
    public Result<Void> initData(UcUserEntity ucUser) {
        BsUserInfoEntity bsUserInfo = bsUserInfoService.selectByErpId(ucUser.getErpId());
        if (null == bsUserInfo) {
            bsUserInfo = new BsUserInfoEntity();
        }
        bsUserInfo.setErpId(ucUser.getErpId());
        bsUserInfo.setUserName(ucUser.getRealName());
        bsUserInfo.setUcUserId(ucUser.getId());
        bsUserInfo.setCompanyId(ucUser.getCompanyId());
        bsUserInfoService.saveOrUpdate(bsUserInfo);
        return Result.success();
    }
}
