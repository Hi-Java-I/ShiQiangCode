package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.request.*;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.assistant.service.ISmsInfoService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.sms.SmsInfoVO;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 短信信息服务
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:53 2024/10/10
 * @Description： 短信信息controller
 * @Modified By：
 */
@RestController
@RequestMapping("/sms-info")
public class SmsInfoController {

    @Resource
    private ISmsInfoService smsInfoService;

    /**
     * 短信信息分页查询
     * @param request
     * @return
     */
    @PostMapping("/page")
    public Result<PageResult<SmsInfoResponse>> getSmsInfoPage(@RequestBody SmsInfoPageRequest request) {
        return Result.success(smsInfoService.getSmsInfoPage(request));
    }


    @PostMapping("/callback")
    public Result<Void> callBackSmsInfo(@RequestBody RouteCallbackRequest<SmsInfoCallBackRequest> request) {
        smsInfoService.callBackSmsInfo(request.getRequest());
        return Result.success();
    }

    @PostMapping("/callbackV2")
    public Result<Void> callBackSmsInfo(@RequestBody SmsInfoCallBackRequest request) {
        smsInfoService.callBackSmsInfo(request);
        return Result.success();
    }

    /**
     * 根据发送人 接收人 发送时间段查询
     * @return
     */
    @PostMapping("/get-info")
    Result<List<SmsInfoResponse>> getSmsInfo(@RequestBody SmsInfoRequest request){
        return Result.success(smsInfoService.getSmsInfo(request));
    }

    /**
     * 根据一对医患查询
     * @param sendPersonId
     * @param doctorId
     * @param patientId
     * @param startTime
     * @param endTime
     * @return
     */
    @GetMapping("/get-info-by-dp")
    Result<List<SmsInfoResponse>> getSmsInfoByDp(@RequestParam(value = "sendPersonId", required = false)Long sendPersonId,
                                                 @RequestParam("doctorId")Long doctorId,
                                                 @RequestParam("patientId")Long patientId,
                                                 @RequestParam("startTime")Date startTime,
                                                 @RequestParam("endTime")Date endTime,
                                                 @RequestParam(value = "templateId",required = false)String templateId){

        return Result.success(smsInfoService.getSmsInfoByDp(sendPersonId,doctorId,patientId,startTime,endTime,templateId));
    }

    /**
     * 根据短信id查询短信列表
     * @param request
     * @return
     */
    @PostMapping("/list-by-ids")
    public Result<List<SmsInfoResponse>> listByIds(@RequestBody SmsInfoSimpleRequest request){
        return Result.success(smsInfoService.listByIds(request));
    }

    /**
     * 根据工单ID和用户ucUserId查找短信记录
     */
    @ApiOperation("根据工单ID和用户ucUserId查找短信记录")
    @PostMapping("/getSmsByWorkOrderAndUcUserId")
    Result<List<SmsInfoVO>> getSmsByWorkOrderAndUcUserId(@RequestBody SmsInspectionRequest request) {
        return Result.success(smsInfoService.getSmsByWorkOrderAndUcUserId(request));
    }

}
