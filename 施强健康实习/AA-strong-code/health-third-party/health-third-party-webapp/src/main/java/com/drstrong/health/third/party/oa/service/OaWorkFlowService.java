package com.drstrong.health.third.party.oa.service;

import com.drstrong.health.third.party.model.letao.request.SubmitChangeApprovalRequest;
import com.drstrong.health.third.party.model.oa.UpdateApprovalStatusRequest;

public interface OaWorkFlowService {
    /**
     * 更新审批状态
     *
     * @author liuqiuyi
     * @date 2025/10/20 15:01
     */
    void updateApprovalStatus(UpdateApprovalStatusRequest updateApprovalStatusRequest);

    /**
     * 提交合作周期变更申请
     *
     * @author liuqiuyi
     * @date 2025/10/22 15:19
     */
    String submitChangeApproval(SubmitChangeApprovalRequest submitChangeApprovalRequest);
}
