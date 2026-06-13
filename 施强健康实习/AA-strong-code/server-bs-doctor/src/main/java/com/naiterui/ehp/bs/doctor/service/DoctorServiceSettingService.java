package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.AuthorizeXufangRequest;
import com.naiterui.ehp.bs.doctor.domain.DoctorServiceSetting;

public interface DoctorServiceSettingService extends IService<DoctorServiceSetting> {
    Boolean queryAuthXufang(Long userId);

    void updateAuthXufang(Long userId, AuthorizeXufangRequest authorizeXufangRequest);

    Boolean isShowAuthXufang(Long ucDoctorId);

}
