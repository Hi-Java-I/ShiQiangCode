package com.drstrong.health.assistant.remote.api.sms;

import cn.strong.common.base.Result;
import com.drstrong.health.assistant.model.request.SmsInfoCallBackRequest;
import com.drstrong.health.assistant.model.request.SmsInfoRequest;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;

/**
 * 短信信息远程接口
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:00 2024/10/14
 * @Description：短信信息远程接口
 * @Modified By：
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/sms-info")
public interface SmsInfoRemoteApi {

    @PostMapping("/callback")
    public Result<Void> callBackSmsInfo(@RequestBody RouteCallbackRequest<SmsInfoCallBackRequest> request);

    /**
     * 根据发送人接收人查询短信列表
     * @return
     */
    @PostMapping("/get-info")
    Result<List<SmsInfoResponse>>getSmsInfo(@RequestBody SmsInfoRequest request);


    /**
     * 根据一对医患查询短信列表
     * @param sendPersonId 发送人ucid
     * @param doctorId 医生ucid
     * @param patientId 患者ucid
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return
     */
    @GetMapping("/get-info-by-dp")
    Result<List<SmsInfoResponse>> getSmsInfoByDp(@RequestParam("sendPersonId")Long sendPersonId,
                                                 @RequestParam("doctorId")Long doctorId,
                                                 @RequestParam("patientId")Long patientId,
                                                 @RequestParam("startTime")Date startTime,
                                                 @RequestParam("endTime")Date endTime,
                                                 @RequestParam(value = "templateId", required = false)String templateId);
}
