package com.drstrong.health.third.party.oa.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.oa.UpdateApprovalStatusRequest;
import com.drstrong.health.third.party.oa.service.OaWorkFlowService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author liuqiuyi
 * @date 2025/10/20 13:51
 */
@RestController
@RequestMapping("/oa/callback")
@Slf4j
@Validated
@Api(tags = {"OA 审批流回调接口"})
public class OaWorkFlowCallbackController {

    @Resource
    OaWorkFlowService oaWorkFlowService;

    @PostMapping("/update-approval-status")
    @ApiOperation(value = "回调更新变更申请的状态", notes = "回调更新变更申请的状态，传入申请记录ID和处理结果")
    public Result<Void> updateApprovalStatus(@Valid @RequestBody UpdateApprovalStatusRequest updateApprovalStatusRequest) {
        oaWorkFlowService.updateApprovalStatus(updateApprovalStatusRequest);
        return Result.success();
    }
}
