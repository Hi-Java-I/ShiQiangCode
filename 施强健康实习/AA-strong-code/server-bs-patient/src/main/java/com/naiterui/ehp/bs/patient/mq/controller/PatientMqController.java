package com.naiterui.ehp.bs.patient.mq.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.common.mq.wechat.WechatTextMessage;
import com.naiterui.ehp.bs.patient.mq.service.PatientMqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * 事件中心回调Controller
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/patient")
public class PatientMqController {

    @Autowired
    PatientMqService patientMqService;

    /**
     * 微信公众号小程序消息回调发送
     */
    @PostMapping(value = "/weChatMessage")
    public void weChatMessage(@RequestBody WeChatMqMsg weChatMqMsg) {
        log.info("【{}】---【事件中心回调】---【微信公众号小程序消息回调发送】---请求体：{}", weChatMqMsg.getMessageId(), JSON.toJSONString(weChatMqMsg));
        patientMqService.weChatMessage(weChatMqMsg);
    }



    /**
     * 医患绑定 3h 建档校验
     * 【发送消息：您好，我是xx医⽣的助⼿，您在扫码上线时我给您发送过⼀条完善线下就诊信息的消息，可能您没看到， ⽅便的时候记得填写⼀下哦~】
     */
    @PostMapping(value = "/healthInfo3hCheck")
    public void healthInfo3hCheck(@RequestBody HealthInfoCheckMqMsg healthInfoCheckMqMsg) {
        log.info("【{}】---【事件中心回调】---【患者3h建档校验消息回调】---请求体：{}", healthInfoCheckMqMsg.getPatientId(), JSON.toJSONString(healthInfoCheckMqMsg));
        if (Objects.isNull(healthInfoCheckMqMsg) || Objects.isNull(healthInfoCheckMqMsg.getDoctorId()) || Objects.isNull(healthInfoCheckMqMsg.getPrivateGroupId())|| Objects.isNull(healthInfoCheckMqMsg.getDoctorName())){
            log.error("患者3h建档校验消息回调参数为空,sendHealthInfoMqMsg:{}", healthInfoCheckMqMsg);
            return;
        }
        patientMqService.healthInfo3hCheck(healthInfoCheckMqMsg);
    }


    /**
     * 医患绑定第二日 10 点钟建档校验
     * 【发送消息：您好， 我是xx医⽣的助⼿， ⾮常抱歉打扰到您！ 您昨天的线下就诊信息还未在线上完善，为了给您提供全病程的诊疗服务， 请点击上⽅卡⽚进⾏完善 。如果您需要帮助， 随时联系我哦！】
     */
    @PostMapping(value = "/healthInfoSecondDayCheck")
    public void healthInfoSecondDayCheck(@RequestBody HealthInfoCheckMqMsg healthInfoCheckMqMsg) {
        log.info("【{}】---【事件中心回调】---【患者第二天10点建档校验消息回调】---请求体：{}", healthInfoCheckMqMsg.getPatientId(), JSON.toJSONString(healthInfoCheckMqMsg));
        if (Objects.isNull(healthInfoCheckMqMsg) || Objects.isNull(healthInfoCheckMqMsg.getDoctorId()) || Objects.isNull(healthInfoCheckMqMsg.getPrivateGroupId())|| Objects.isNull(healthInfoCheckMqMsg.getDoctorName())){
            log.error("患者3h建档校验消息回调参数为空,sendHealthInfoMqMsg:{}", healthInfoCheckMqMsg);
            return;
        }
        patientMqService.healthInfoSecondDayCheck(healthInfoCheckMqMsg);
    }



    /**
     * 医患绑定第二日 18 点钟建档校验
     * 未建档则生成 BD 建档工单
     */
    @PostMapping(value = "/healthInfoBDWorkOrderCheck")
    public void healthInfoBDWorkOrderCheck(@RequestBody FillHealthInfoMqMsg fillHealthInfoMqMsg) {
        log.info("【{}】---【事件中心回调】---【患者第二天18点建档校验生成BD工单消息回调】---请求体：{}", fillHealthInfoMqMsg.getPatientId(), JSON.toJSONString(fillHealthInfoMqMsg));
        patientMqService.healthInfoBDWorkOrderCheck(fillHealthInfoMqMsg);
    }

    /**
     * 患者建档工单消息回调
     */
    @PostMapping(value = "/createFillHealthInfoWorkOrder")
    public void createFillHealthInfoWorkOrder(@RequestBody FillHealthInfoMqMsg fillHealthInfoMqMsg) {
        log.info("【{}】---【事件中心回调】---【患者建档工单消息回调】---请求体：{}", fillHealthInfoMqMsg.getPatientId(), JSON.toJSONString(fillHealthInfoMqMsg));
        patientMqService.createFillHealthInfoMessage(fillHealthInfoMqMsg);
    }

    /**
     * 发送健康信息消息回调
     */
    @PostMapping(value = "/sendHealthInfo")
    public void sendHealthInfo(@RequestBody SendHealthInfoMqMsg sendHealthInfoMqMsg) {
        log.info("【{}】---【事件中心回调】---【发送健康信息消息回调】---请求体：{}", sendHealthInfoMqMsg.getMessageId(), JSON.toJSONString(sendHealthInfoMqMsg));
        if (Objects.isNull(sendHealthInfoMqMsg)){
            log.error("发送健康信息消息参数为空,sendHealthInfoMqMsg:{}", sendHealthInfoMqMsg);
            return;
        }
        patientMqService.sendHealthInfo(sendHealthInfoMqMsg);
    }

    /**
     * 上传门诊病历消息回调
     */
    @PostMapping(value = "/sendUpLoadInfo")
    public void sendUpLoadInfo(@RequestBody WechatTextMessage wechatTextMessage) {
        log.info("【{}】---【事件中心回调】---【上传门诊病历消息回调】---请求体：{}", wechatTextMessage.getMessageId(), JSON.toJSONString(wechatTextMessage));
        if (Objects.isNull(wechatTextMessage)){
            log.error("上传门诊病历消息参数为空,sendHealthInfoMqMsg:{}", wechatTextMessage);
            return;
        }
        patientMqService.sendUpLoadInfo(wechatTextMessage);
    }

    @PostMapping("/deal-health-info-msg")
    public void dealHealthInfoMsg(@RequestBody WechatTextMessage wechatTextMessage) {
        patientMqService.dealHealthInfoMsg(wechatTextMessage);
    }

    @PostMapping("/deal-improve-information-msg")
    public void dealImproveInformationMsg(@RequestBody WechatTextMessage wechatTextMessage) {
        patientMqService.dealImproveInformationMsg(wechatTextMessage);
    }

    @PostMapping("/build-and-send-reserve-doctor-advice-remind-msg")
    public void buildAndSendReserveDoctorAdviceRemindMsg(@RequestBody ReserveDoctorAdviceRemindMqMsg reserveDoctorAdviceRemindMqMsg) {
        log.info("【{}】---【事件中心回调】---【预约单变为待就诊状态发送医嘱提醒，发送邀请患者上传预病历消息回调】---请求体：{}", reserveDoctorAdviceRemindMqMsg.getMessageId(), JSON.toJSONString(reserveDoctorAdviceRemindMqMsg));
        patientMqService.buildAndSendReserveDoctorAdviceRemindMsg(reserveDoctorAdviceRemindMqMsg);
    }

    /**
     * 初诊患者扫码后3h邀请患者填写预线下病历
     */
    @PostMapping(value = "/invite-pre-offline-msg")
    public void invitePreOffLineMsg(@RequestBody InvitePreOffLineMqMsg invitePreOffLineMqMsg) {
        log.info("【{}】---【事件中心回调】---【初诊患者扫码后3h邀请患者填写预线下病历消息回调】---请求体：{}", invitePreOffLineMqMsg.getMessageId(), JSON.toJSONString(invitePreOffLineMqMsg));
        patientMqService.invitePreOffLineMsg(invitePreOffLineMqMsg);
    }

    @PostMapping("/send-reminder-template-msg")
    public void sendReminderTemplateMsg(@RequestBody SendReminderTemplateMqMsg sendReminderTemplateMqMsg) {
        log.info("【{}】---【事件中心回调】---【复诊提醒发送模板消息回调】---请求体：{}", sendReminderTemplateMqMsg.getMessageId(), JSON.toJSONString(sendReminderTemplateMqMsg));
        patientMqService.sendReminderTemplateMsg(sendReminderTemplateMqMsg);
    }

    @PostMapping("/check-is-archive-msg")
    public void checkIsArchiveMsg(@RequestBody CheckIsArchiveMqMsg checkIsArchiveMqMsg) {
        log.info("【{}】---【事件中心回调】---【预约单状态变为待开方、已完成3h后校验是否建档，生成预约病历工单】---请求体：{}", checkIsArchiveMqMsg.getMessageId(), JSON.toJSONString(checkIsArchiveMqMsg));
        patientMqService.checkIsArchiveMsg(checkIsArchiveMqMsg);
    }

    @PostMapping("/handlePatientBacklog")
    public void handlePatientBacklog(@RequestBody PatientBacklogMqMsg patientBacklogMqMsg) {
        log.info("【{}】---【事件中心回调】---【处理患者待办】---请求体：{}", patientBacklogMqMsg.getMessageId(), JSON.toJSONString(patientBacklogMqMsg));
        patientMqService.handlePatientBacklog(patientBacklogMqMsg);
    }

    @PostMapping("/noticeRecord/save")
    public void handlePatientNoticeRecordSave(@RequestBody PatientNoticeRecordMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【处理生成患者通知】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        patientMqService.handlePatientNoticeRecordSave(msg);
    }

    /**
     * 更新患者基础信息
     *
     * @author liuqiuyi
     * @date 2025/8/17 21:48
     */
    @PostMapping("/update-base-info")
    public Result<Void> updateBaseInfo(@RequestBody UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg) {
        log.info("【{}】---【事件中心回调】---【更新患者基础信息】---请求体：{}", updatePatientBaseInfoMqMsg.getMessageId(), JSON.toJSONString(updatePatientBaseInfoMqMsg));
        patientMqService.updateBaseInfoAsLock(updatePatientBaseInfoMqMsg);
        return Result.success();
    }

    /**
     * 批量更新患者为本人的就诊人信息
     */
    @PostMapping("/profile/saveOrUpdate")
    public Result<Void> patientProfileSaveOrUpdate(@RequestBody PatientProfileSaveOrUpdateMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【保存或更新患者为本人的就诊人信息】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        patientMqService.patientProfileSaveOrUpdate(msg);
        return Result.success();
    }
}
