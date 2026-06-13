package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.WorkOrderRuleConfigEntity;
import com.drstrong.health.assistant.model.response.WorkOrderRuleConfigVO;

import java.util.List;

/**
 * @author huangpeng
 * @description IWorkOrderRuleConfigService
 * @since 2024/11/21
 */

public interface IWorkOrderRuleConfigService extends IService<WorkOrderRuleConfigEntity> {
    List<WorkOrderRuleConfigVO> getRuleListByBusinessType(Integer businessType);
}
