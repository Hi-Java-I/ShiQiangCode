package com.drstrong.health.cure.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.request.LastTimeSmsRequest;
import com.drstrong.health.cure.service.IConsultReservationInfoService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/11/27 17:36
 * @ClassName: SmsController
 * @Description : 短信Controller
 */
@RestController
@RequestMapping("/cure/sms")
public class SmsController {

    @Resource
    private IConsultReservationInfoService consultReservationInfoService;

    @PostMapping("/sendSmsToLastMinuteReservation")
    public Result<Void> sendSmsToLastMinuteReservation(@RequestBody LastTimeSmsRequest request) {
        consultReservationInfoService.sendSmsToLastMinuteReservation(request);
        return Result.success();
    }
}
