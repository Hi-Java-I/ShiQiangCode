package com.drstrong.health.uaa.service;

import com.drstrong.health.uaa.domain.DaDoctorAssistant;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 医生助手信息表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-24
 */
public interface IDaDoctorAssistantService extends IService<DaDoctorAssistant> {
    DaDoctorAssistant selectByErpId(String erpId);
}
