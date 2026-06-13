package com.naiterui.ehp.bs.doctor.mq.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CommonMqMsg;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.mq.ExpiredExitGroupMqMsg;
import com.naiterui.ehp.bs.doctor.mq.service.DoctorMqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 事件中心回调Controller
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/doctor")
public class DoctorMqController {

    @Autowired
    private DoctorMqService doctorMqService;

    /**
     * 用药周期结束后24h发送疗效跟踪表
     */
    @PostMapping(value = "/curativeEffect")
    public void curativeEffect(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【事件中心回调】---【用药周期结束后24h发送疗效跟踪表】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        doctorMqService.curativeEffect(doctorAssistantMqMsg);
    }

    /**
     * 用药周期结束，发送工单消息取消人工回访
     */
    @PostMapping(value = "/expireVisit")
    public void expireVisit(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【事件中心回调】---【用药周期结束，发送工单消息取消人工回访】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        doctorMqService.expireVisit(doctorAssistantMqMsg);
    }

    /**
     * 用药周期中期，提醒健管进行人工回访
     */
    @PostMapping(value = "/returnVisit")
    public void returnVisit(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【事件中心回调】---【用药周期中期，提醒健管进行人工回访】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        doctorMqService.returnVisit(doctorAssistantMqMsg);
    }

    /**
     * 用量表发送，患者未填写确认
     */
    @PostMapping(value = "/scaleConfirm")
    public void scaleConfirm(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【事件中心回调】---【量表发送，患者未填写确认】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        doctorMqService.scaleConfirm(doctorAssistantMqMsg);
    }

    /**
     * 活动到期退出临观组
     */
    @PostMapping(value = "/expiredExitGroup")
    public void expiredExitGroup(@RequestBody ExpiredExitGroupMqMsg expiredExitGroupMqMsg) {
        log.info("【{}】---【事件中心回调】---【活动到期退出临观组】---请求体：{}", expiredExitGroupMqMsg.getMessageId(), JSON.toJSONString(expiredExitGroupMqMsg));
        doctorMqService.expiredExitGroup(expiredExitGroupMqMsg);
    }

    /**
     * 医生团队分享病例已读
     */
    @PostMapping(value = "/doctorTeamRead")
    public void doctorTeamRead(@RequestBody CommonMqMsg mqMsg) {
        log.info("【{}】---【事件中心回调】---【医生团队分享病例已读】---请求体：{}", mqMsg.getMessageId(), JSON.toJSONString(mqMsg));
        doctorMqService.doctorTeamRead(mqMsg);
    }

}
