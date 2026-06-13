package com.drstrong.health.third.party.oa.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.third.party.enums.oa.OaWorkFlowBusinessTypeEnum;
import com.drstrong.health.third.party.model.letao.request.SubmitChangeApprovalRequest;
import com.drstrong.health.third.party.model.letao.response.SubmitChangeApprovalResponse;
import com.drstrong.health.third.party.model.oa.UpdateApprovalStatusRequest;
import com.drstrong.health.third.party.oa.feign.plus.AdAssistantRemoteApiPlus;
import com.drstrong.health.third.party.oa.service.OaWorkFlowService;
import com.drstrong.health.third.party.workorder.plus.WorkOrderCenterRemoteApiPlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author liuqiuyi
 * @date 2025/10/20 15:01
 */
@Slf4j
@Service
public class OaWorkFlowServiceImpl implements OaWorkFlowService {

    @Resource
    AdAssistantRemoteApiPlus adAssistantRemoteApiPlus;

    @Resource
    WorkOrderCenterRemoteApiPlus workOrderCenterRemoteApiPlus;

    /**
     * 更新审批状态
     *
     * @param updateApprovalStatusRequest
     * @author liuqiuyi
     * @date 2025/10/20 15:01
     */
    @Override
    public void updateApprovalStatus(UpdateApprovalStatusRequest updateApprovalStatusRequest) {
        log.info("更新审批状态:{}", JSONUtil.toJsonStr(updateApprovalStatusRequest));
        // 1.根据业务类型走不同的业务,本次就一种场景,先通过 if 判断
        if (ObjectUtil.equals(OaWorkFlowBusinessTypeEnum.CHANGE_APPROVAL.getCode(), updateApprovalStatusRequest.getBusinessType())) {
            adAssistantRemoteApiPlus.updateApprovalStatus(updateApprovalStatusRequest.getWorkflowId(), updateApprovalStatusRequest.getApproveResultStatus());
        }
    }

    /**
     * 提交合作周期变更申请
     *
     * @param submitChangeApprovalRequest
     * @author liuqiuyi
     * @date 2025/10/22 15:19
     */
    @Override
    public String submitChangeApproval(SubmitChangeApprovalRequest submitChangeApprovalRequest) {
        log.info("提交合作周期变更申请,参数为:{}", JSONUtil.toJsonStr(submitChangeApprovalRequest));
        // 调用远程接口
        Object resultObject = workOrderCenterRemoteApiPlus.sendEventHandle((JSONObject) JSONObject.toJSON(submitChangeApprovalRequest));
        // 获取返回结果
        SubmitChangeApprovalResponse submitChangeApprovalResponse = JSON.parseObject(resultObject.toString(), SubmitChangeApprovalResponse.class);
        if (ObjectUtil.isNull(submitChangeApprovalResponse) || StrUtil.isBlank(submitChangeApprovalResponse.getWorkflowId())) {
            throw new RuntimeException("提交合作周期变更申请失败");
        }
        return submitChangeApprovalResponse.getWorkflowId();
    }
}
