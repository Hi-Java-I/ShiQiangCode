package com.drstrong.health.user.service.doctorassistant;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.DaDoctorAssistantEntity;
import com.drstrong.health.user.entity.DaDoctorAssistantTypeEntity;

import java.util.Set;

/**
 * <p>
 * 医生助手信息表 服务类
 * </p>
 *
 * @author lilinqian@cnstrong.cn
 * @since 2021-12-28
 */
public interface IDaDoctorAssistantTypeService extends IService<DaDoctorAssistantTypeEntity> {
 boolean  saveAssistantType(Long UcUserId,Integer workOrderType);

 void saveAssistantType(DaDoctorAssistantEntity user);

 Set<Long> selectDaDoctorAssistantUcId(Integer type);
}
