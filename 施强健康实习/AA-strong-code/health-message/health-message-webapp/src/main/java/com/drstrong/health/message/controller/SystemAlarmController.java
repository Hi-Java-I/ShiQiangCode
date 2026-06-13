package com.drstrong.health.message.controller;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import com.drstrong.health.message.model.request.SystemAlarmRequest;
import com.drstrong.health.message.mq.enums.SystemAlarmTypeEnum;
import com.drstrong.health.message.service.ISendService;
import com.drstrong.health.message.tccc.service.ICallDetailRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Optional;

/**
 * 企微报警服务contorller
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:46 2025/11/26
 * @description ：企微报警服务contorller
 */
@RestController
@RequestMapping("/systemAlarm")
public class SystemAlarmController {

    @Resource(name = "systemAlarmEnterpriseWechatSendServiceImpl")
    private ISendService systemAlarmEnterpriseWechatSendServiceImpl;

    @Resource(name = "constructionAlarmEnterpriseWechatSendServiceImpl")
    private ISendService constructionAlarmEnterpriseWechatSendServiceImpl;

    @Autowired
    private ICallDetailRecordService callDetailRecordService;

    /**
     * 发送企微报警
     * @param systemAlarmRequest
     * @return
     */
    @PostMapping("/send")
    public Result<Boolean> sendSystemAlarm(@RequestBody SystemAlarmRequest systemAlarmRequest) {
        systemAlarmEnterpriseWechatSendServiceImpl.send(SystemAlarmTypeEnum.CRON_JOB.getValue(), buildMessage(systemAlarmRequest));
        return Result.success(Boolean.TRUE);
    }


    /**
     * 建管推送预警
     *
     * @param constructionAlarmRequest
     */
    @PostMapping("/construction/alarm/push")
    public Result<Boolean> sendPushSystemAlarm(@RequestBody ConstructionAlarmRequest constructionAlarmRequest) {
        constructionAlarmEnterpriseWechatSendServiceImpl.send(SystemAlarmTypeEnum.CONSTRUCTION_ALERT.getValue(), constructionAlarmRequest.getMessageBody());
        return Result.success(Boolean.TRUE);
    }

    @PostMapping("/phoneCallsHandling/push")
    public Result<Boolean> sendPushPhoneCallsHandling(){
        callDetailRecordService.sendPushPhoneCallsHandling();
        return Result.success(Boolean.TRUE);
    }


    private String buildMessage(SystemAlarmRequest systemAlarmRequest) {
        return String.format("%s*%s*%s*%s*%s", systemAlarmRequest.getServiceName(),
                systemAlarmRequest.getTaskName(),
                Optional.ofNullable(systemAlarmRequest.getTaskTime()).orElse(new Date()),
                systemAlarmRequest.getErrorMsg(),
                systemAlarmRequest.getRetryTimes());
    }
}
