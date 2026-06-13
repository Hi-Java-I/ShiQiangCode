package com.drstrong.health.assistant.controller.requireFollow;

import com.drstrong.health.assistant.entity.RequireFollowRecord;
import com.drstrong.health.assistant.model.request.requireFollow.RequireFollowSubmitRecordRequest;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowEnumListVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowListVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowNavigationVO;
import com.drstrong.health.assistant.service.IRequireFollowWorkService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName RequireFollowWorkController
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/14 15:31
 */
@RestController
@RequestMapping("/requireFollow/work")
@Api(tags = "需求跟踪")
@Slf4j
public class RequireFollowWorkController {
    @Resource
    private IRequireFollowWorkService requireFollowWorkService;

    @GetMapping("/requireFollowList")
    @ApiOperation(value = "进度跟踪列表")
    public Result<List<RequireFollowListVO>> pendingWorkOrderList(@RequestParam(value = "ucPatientId") Long ucPatientId,
                                                                  @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                                  @RequestParam(value = "workOrderId") Long workOrderId) {
        return Result.success(requireFollowWorkService.pendingWorkOrderList(ucPatientId, ucDoctorId, workOrderId));
    }

    @GetMapping("/followResultEnumList")
    @ApiOperation(value = "跟踪结果枚举列表")
    public Result<List<RequireFollowEnumListVO>> followResultEnumList(@RequestParam(value = "businessType") Long businessType) {
        return Result.success(requireFollowWorkService.followResultEnumList(businessType));
    }

    @PostMapping("/submitFollowRecord")
    @ApiOperation(value = "提交需求跟踪结果")
    public Result<Void> submitFollowRecord(@RequestBody RequireFollowSubmitRecordRequest request) {
        log.info("健管提交需求跟踪结果入参:{}", request);
        return requireFollowWorkService.submitFollowRecord(request);
    }

    @GetMapping("/getPatientDiseaseForRequire")
    @ApiOperation(value = "查询是否可以填写补充诊疗记录")
    public Result<Boolean> getPatientDiseaseForRequire(@RequestParam(value = "ucPatientId") Long ucPatientId,
                                                                  @RequestParam(value = "ucDoctorId") Long ucDoctorId,
                                                                  @RequestParam(value = "workOrderId") Long workOrderId) {
        return Result.success(requireFollowWorkService.getPatientDiseaseForRequire(ucPatientId, ucDoctorId, workOrderId));
    }
}
