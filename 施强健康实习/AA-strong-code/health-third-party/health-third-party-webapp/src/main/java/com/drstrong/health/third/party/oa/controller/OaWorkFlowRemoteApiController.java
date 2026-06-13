package com.drstrong.health.third.party.oa.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.request.SubmitChangeApprovalRequest;
import com.drstrong.health.third.party.oa.service.OaWorkFlowService;
import com.drstrong.health.third.party.remote.api.letao.LeTaoOaRemoteApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author liuqiuyi
 * @date 2025/10/20 13:51
 */
@Validated
@Api(tags = {"OA 审批流内部接口"})
@RestController
@RequestMapping("/inner/letao/oa")
@Slf4j
public class OaWorkFlowRemoteApiController implements LeTaoOaRemoteApi {

    @Resource
    OaWorkFlowService oaWorkFlowService;

    @Override
    @ApiOperation(value = "提交合作周期变更申请")
    public Result<String> submitChangeApproval(@Valid SubmitChangeApprovalRequest submitChangeApprovalRequest) {
        return Result.success(oaWorkFlowService.submitChangeApproval(submitChangeApprovalRequest));
    }
}
