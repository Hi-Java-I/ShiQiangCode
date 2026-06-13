package com.drstrong.health.third.party.oa.feign.plus;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.oa.feign.AdAssistantRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author liuqiuyi
 * @date 2025/10/20 15:23
 */
@Slf4j
@Component
public class AdAssistantRemoteApiPlus {
    @Resource
    AdAssistantRemoteApi adAssistantRemoteApi;

    public void updateApprovalStatus(String workFlowId, Integer approveStatus) {
        log.info("更新审批状态:workFlowId:{},approveStatus:{}", workFlowId, approveStatus);
        try {
            Result<Void> result = adAssistantRemoteApi.updateApprovalStatus(workFlowId, approveStatus);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("更新审批状态失败");
            }
        } catch (Exception e) {
            log.error("更新审批状态报错，e:", e);
            throw new BusinessException("更新审批状态失败");
        }
    }
}
