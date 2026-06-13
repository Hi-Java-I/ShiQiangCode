package com.naiterui.ehp.bs.doctor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.request.AuthorizeXufangRequest;
import com.naiterui.ehp.bs.doctor.domain.DoctorServiceSetting;
import com.naiterui.ehp.bs.doctor.mapper.DoctorServiceSettingMapper;
import com.naiterui.ehp.bs.doctor.service.DoctorServiceSettingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

@Service
@Slf4j
public class DoctorServiceSettingServiceImpl extends ServiceImpl<DoctorServiceSettingMapper, DoctorServiceSetting> implements DoctorServiceSettingService {

    @Value("${xufang.global.visible.switch:true}")
    private Boolean showAuthXufang;

    @Override
    public Boolean queryAuthXufang(Long userId) {
        log.info("queryAuthXufang params.userId={}", userId);
        LambdaQueryWrapper<DoctorServiceSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DoctorServiceSetting::getUserId, userId)
                .eq(DoctorServiceSetting::getDeleteFlag, 0);
        DoctorServiceSetting doctorServiceSetting = this.getOne(wrapper);
        //默认关闭
        if (Objects.isNull(doctorServiceSetting)) {
            return Boolean.FALSE;
        }
        return doctorServiceSetting.getAutomaticXufang() == 1;
    }

    @Override
    public void updateAuthXufang(Long userId, AuthorizeXufangRequest authorizeXufangRequest) {
        log.info("updateAuthXufang params.userId={}, params.authorizeXufangRequest={}", userId, authorizeXufangRequest);
        Ensure.that(authorizeXufangRequest.getAutomaticXufangFlag()).isNotNull().orThrowBusinessException("参数异常");
        LambdaQueryWrapper<DoctorServiceSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DoctorServiceSetting::getUserId, userId)
                .eq(DoctorServiceSetting::getDeleteFlag, 0);
        DoctorServiceSetting doctorServiceSetting = this.getOne(wrapper);
        if (Objects.isNull(doctorServiceSetting)) {
            doctorServiceSetting = new DoctorServiceSetting();
            doctorServiceSetting.setUserId(userId);
            doctorServiceSetting.setAutomaticXufang(authorizeXufangRequest.getAutomaticXufangFlag());
            doctorServiceSetting.setCreatedBy(userId);
            this.save(doctorServiceSetting);
        }
        doctorServiceSetting.setAutomaticXufang(authorizeXufangRequest.getAutomaticXufangFlag());
        doctorServiceSetting.setChangedBy(userId);
        doctorServiceSetting.setChangedAt(new Date());
        this.updateById(doctorServiceSetting);
    }

    @Override
    public Boolean isShowAuthXufang(Long ucDoctorId) {
        if (showAuthXufang) {
            LambdaQueryWrapper<DoctorServiceSetting> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DoctorServiceSetting::getUserId, ucDoctorId)
                    .eq(DoctorServiceSetting::getDeleteFlag, 0);
            DoctorServiceSetting doctorServiceSetting = this.getOne(wrapper);
            if (Objects.isNull(doctorServiceSetting)) {
                return Boolean.TRUE;
            } else if (doctorServiceSetting.getButtonShow() == 1) {
                return Boolean.TRUE;
            }
            return Boolean.FALSE;
        }
        return Boolean.FALSE;
    }
}
