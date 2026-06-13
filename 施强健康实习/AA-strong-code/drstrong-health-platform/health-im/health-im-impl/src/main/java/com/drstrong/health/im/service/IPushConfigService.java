package com.drstrong.health.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.im.domain.dto.PushConfigDTO;
import com.drstrong.health.im.domain.vo.PushConfigVO;
import com.drstrong.health.im.entity.PushConfig;

public interface IPushConfigService extends IService<PushConfig> {

    PushConfigVO pushConfigDetail();

    Boolean setPushSwitch(PushConfigDTO pushConfigDTO);

    Boolean setNoDisturbing(PushConfigDTO pushConfigDTO);

    PushConfigVO getDetailByUserIdAccountType(Long userId, Integer role);

    PushConfig getByUserIdAccountType(Long userId, Integer role);

    String pushConfigDetailEm();

    Boolean getPushSwitch(Long doctorUcId, Integer role);
}
