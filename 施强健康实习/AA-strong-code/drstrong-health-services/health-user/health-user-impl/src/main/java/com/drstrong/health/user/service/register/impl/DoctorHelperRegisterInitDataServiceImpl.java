package com.drstrong.health.user.service.register.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.entity.DhDoctorHelperEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.service.doctorhelper.IDhDoctorHelperService;
import com.drstrong.health.user.service.register.IRegisterInitDataService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class DoctorHelperRegisterInitDataServiceImpl implements IRegisterInitDataService {

    @Resource
    private IDhDoctorHelperService doctorHelperService;
    /**
     *
     * @param ucUser
     * @return
     */
    @Override
    public Result<Void> initData(UcUserEntity ucUser) {
        LambdaQueryWrapper<DhDoctorHelperEntity> queryWrapper = new LambdaQueryWrapper<DhDoctorHelperEntity>()
                .eq(DhDoctorHelperEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(DhDoctorHelperEntity::getUcUserId, ucUser.getId());
        DhDoctorHelperEntity dhDoctorHelperEntity = doctorHelperService.getOne(queryWrapper);
        if (null == dhDoctorHelperEntity) {
            dhDoctorHelperEntity = new DhDoctorHelperEntity();
        }
        dhDoctorHelperEntity.setUcUserId(ucUser.getId());
        dhDoctorHelperEntity.setPhone(ucUser.getMobile());
        doctorHelperService.saveOrUpdate(dhDoctorHelperEntity);
        return Result.success();
    }
}
