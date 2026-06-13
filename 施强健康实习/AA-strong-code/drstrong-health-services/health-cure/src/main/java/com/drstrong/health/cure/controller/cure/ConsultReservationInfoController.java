package com.drstrong.health.cure.controller.cure;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.ConsultReservationBacklogListReq;
import com.drstrong.health.common.request.cure.ConfirmConsultReservationRequest;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.common.response.cure.ConsultRoomInfoResponse;
import com.drstrong.health.common.response.cure.DateConfirmConsultReservationResponse;
import com.drstrong.health.common.response.doctorassistant.ConsultReservationBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.ConsultReservationStatusVO;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.service.IConsultReservationInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Date;
import java.util.List;

/**
 * @author zhangzhenwu
 * @date 2025/11/12 13:58
 */
@Validated
@RestController
@RequestMapping("/cure/consult-reservation")
@Api(tags = "咨询预约管理")
public class ConsultReservationInfoController {

    @Resource
    private IConsultReservationInfoService consultReservationInfoService;

    @GetMapping("/getByConsultId")
    @ApiOperation(value = "查询预约信息", httpMethod = "GET")
    public Result<ConsultReservationInfoResponse> getByConsultId(@RequestParam(value = "consultId") Long consultId) {
        return Result.success(consultReservationInfoService.getReservationInfoByConsultId(consultId));
    }

    @PostMapping("/queryConsultReservationBacklogPage")
    @ApiOperation(value = "医生电话咨询/视频咨询待办列表")
    public Result<PageResult<ConsultReservationBacklogInfoVO>> queryConsultReservationBacklogPage(@RequestBody ConsultReservationBacklogListReq request) {
        return Result.success(consultReservationInfoService.queryConsultReservationBacklogPage(request));
    }

    @GetMapping("/queryConsultReservationStatus")
    @ApiOperation(value = "查询电话咨询/视频咨询预约状态+待办数量")
    public Result<List<ConsultReservationStatusVO>> queryConsultReservationStatus(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                                                                  @RequestParam(value = "backlogBusinessType") Integer backlogBusinessType,
                                                                                  @RequestParam(value = "startTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
                                                                                  @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) {
        return Result.success(consultReservationInfoService.queryConsultReservationStatus(doctorId, backlogBusinessType, startTime, endTime));
    }

    @PostMapping("/confirm/time")
    @ApiOperation("医生/BD确认咨询预约时间")
    public Result<Void> confirmReservationTime(@RequestBody @Valid ConfirmConsultReservationRequest request) {
        request.setRole(UserUtil.getRole());
        request.setOperatorId(UserUtil.getUserId());
        consultReservationInfoService.confirmReservationTime(request);
        return Result.success();
    }

    @GetMapping("/getConfirmAppointmentByConsultId")
    @ApiOperation(value = "通过问诊ID查询已确认预约信息", httpMethod = "GET")
    public Result<ConsultReservationInfoResponse> getConfirmAppointmentByConsultId(@RequestParam(value = "consultId") Long consultId) {
        return Result.success(consultReservationInfoService.getConfirmAppointmentByConsultId(consultId));
    }

    @GetMapping("/getConsultRoomByConsultId")
    @ApiOperation(value = "获取预约单room信息", httpMethod = "GET")
    public Result<ConsultRoomInfoResponse> getConsultRoomByConsultId(@RequestParam(value = "consultId") Long consultId) {
        return Result.success(consultReservationInfoService.getConsultRoomByConsultId(consultId));
    }
}
