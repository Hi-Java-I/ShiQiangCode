package com.drstrong.health.third.party.digitalmarketing.healthtask.controller;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.annotation.ThirdPartyAuth;
import com.drstrong.health.third.party.digitalmarketing.healthtask.service.IHealthTaskService;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.AddBacklogRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.AddBacklogResponse;
import com.drstrong.health.third.party.model.digitalmarketing.healthway.response.HealthWayResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * @Author Zan
 * @Create 2025/3/25 10:09
 * @ClassName: HealthTaskController
 * @Description : 施强健康提供给各个三方平台的接口
 */
@RestController
@RequestMapping("/healthtask")
@Slf4j
@Api(tags = {"施强健康提供给各个三方平台调用的controller"})
public class HealthTaskController {

    @Resource
    private IHealthTaskService healthTaskService;

    /**
     * 添加医生待办事项
     *
     * @param backlogRequest 请求对象体
     * @return
     */
    @PostMapping("/backlog/add")
    @ApiOperation(value = "添加医生待办事项")
    @ThirdPartyAuth
    public Result<AddBacklogResponse> addDoctorBacklog(@RequestBody @Valid AddBacklogRequest backlogRequest) throws Exception {
        return Result.success(healthTaskService.addDoctorBacklog(backlogRequest), ResultStatus.SUCCEED.getCode(), ResultStatus.SUCCEED.getMessage());
    }

    /**
     * 审核用户状态
     */
    @PostMapping("/user/status")
    @ApiOperation(value = "审核用户状态")
    @ThirdPartyAuth
    public Result<Void> reviewUserStatus(@RequestBody @Valid List<ReviewUserStatusRequest> userStatusRequestList) {
        healthTaskService.reviewUserStatus(userStatusRequestList);
        return Result.success(ResultStatus.SUCCEED);
    }

    /**
     * 二次握手（健康之路），确保该手机号在施强健康平台上有对应的医生数据
     */
    @GetMapping("/healthWayHandshake")
    @ApiOperation(value = "二次握手（健康之路）")
    public HealthWayResult healthWayHandshake(@RequestParam("thirdPartyUserId") String thirdPartyUserId,
                                              @RequestParam("ts") String ts,
                                              @RequestParam("sign") String sign,
                                              @RequestParam(value = "state", required = false) String state) {
        return healthTaskService.healthWayHandshake(thirdPartyUserId, ts, sign, state);
    }
}
