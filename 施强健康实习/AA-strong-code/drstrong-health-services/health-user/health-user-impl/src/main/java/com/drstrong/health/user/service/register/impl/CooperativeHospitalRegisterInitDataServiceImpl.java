package com.drstrong.health.user.service.register.impl;

import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.entity.ChCooperativeHospitalEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.service.register.IRegisterInitDataService;
import com.drstrong.health.user.service.ucenter.IChCooperativeHospitalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;


@Service
@Slf4j
public class CooperativeHospitalRegisterInitDataServiceImpl implements IRegisterInitDataService {
    @Resource
    private IChCooperativeHospitalService cooperativeHospitalService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> initData(UcUserEntity ucUser) {
        ChCooperativeHospitalEntity chCooperativeHospitalEntity = ChCooperativeHospitalEntity.builder().accountStatus(AccountStatusEnum.ENABLE.getValue())
                .pwd(ucUser.getPassword())
                .realName(ucUser.getRealName())
                .username(ucUser.getUsername())
                .ucUserId(ucUser.getId())
                .changedAt(new Date())
                .createdAt(new Date())
                .createdBy(GlobalConstant.ADMIN)
                .changedBy(GlobalConstant.ADMIN)
                .delFlag(DelFlagEnum.NO.getValue()).build();

        cooperativeHospitalService.saveOrUpdate(chCooperativeHospitalEntity);
        return Result.success();
    }
}
