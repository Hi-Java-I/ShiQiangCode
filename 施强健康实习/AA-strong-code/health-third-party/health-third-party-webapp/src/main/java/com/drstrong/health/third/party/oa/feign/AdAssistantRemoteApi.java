package com.drstrong.health.third.party.oa.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Author: zsy
 * @Date: 2024/10/16 20:16
 */
@FeignClient(value = ServiceNameConstants.ASSISTANT)
public interface AdAssistantRemoteApi {

    /**
     *
     * @author liuqiuyi
     * @date 2025/10/20 15:23
     */
    @PostMapping("/inner/data-navigation/update-approval-status")
    @ApiOperation(value = "回调更新变更申请的状态", notes = "回调更新变更申请的状态，传入申请记录ID和处理结果")
    Result<Void> updateApprovalStatus(@RequestParam("workFlowId") String workFlowId, @RequestParam("approveStatus") Integer approveStatus);
}
