package com.drstrong.health.cure.mq.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordCreateMqMsg;
import com.drstrong.health.common.vo.cure.SyncCureOrderRequest;
import com.drstrong.health.cure.mq.service.CureMqService;
import com.drstrong.health.cure.service.ICureConsultService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 事件中心回调Controller
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/29
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/cure")
public class CureMqController {

    @Autowired
    private CureMqService cureMqService;

    @Autowired
    ICureConsultService iCureConsultService;

    /**
     * 问诊后付费方式需要同步问诊记录
     */
    @GetMapping("/syncConsultRecord")
    @ApiOperation(value = "生成问诊记录", httpMethod = "GET")
    public Result<Void> syncConsultRecord(@RequestBody SyncCureOrderRequest syncCureOrderRequest) {
        log.info("【{}】---【事件中心回调】---【生成问诊记录】---请求体：{}", syncCureOrderRequest.getMessageId(), JSON.toJSONString(syncCureOrderRequest));
        iCureConsultService.generateConsultRecord(syncCureOrderRequest);
        return Result.success();
    }

    /**
     * 医生拒诊，设置提醒事件
     */
    @PostMapping(value = "/remindEvent")
    public void remindEvent(@RequestBody ConsultRemindEventMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【设置问诊提醒事件】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.remindEvent(msg);
    }

    /**
     * 医生拒诊，设置提醒事件【新】
     */
    @PostMapping(value = "/remindEventNew")
    public void remindEventNew(@RequestBody ConsultRemindEventMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【设置问诊提醒事件new】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.remindEventNew(msg);
    }

    /**
     * 超过2h预约单未联系
     */
    @PostMapping(value = "/appointment2hNotContacted")
    public void appointment2hNotContacted(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【事件中心回调】---【超过2h预约单未联系】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        cureMqService.appointment2hNotContacted(doctorAssistantMqMsg);
    }

    /**
     * 医生不主动关闭，24小时后自动关闭
     */
    @PostMapping(value = "/consult24hAutoClose")
    public void consult24hAutoClose(@RequestBody ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【事件中心回调】---【医生不主动关闭，24小时后自动关闭】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureMqService.consult24hAutoClose(consultCureMqMsg);
    }

    @PostMapping(value = "/syncConsultTimes")
    public void syncConsultTimes(@RequestBody ReduceConsultTimesMqMsg reduceConsultTimesMqMsg) {
        log.info("【{}】---【事件中心回调】---【同步付费问诊服务IM次数】---请求体：{}", reduceConsultTimesMqMsg.getMessageId(), JSON.toJSONString(reduceConsultTimesMqMsg));
        cureMqService.syncConsultTimes(reduceConsultTimesMqMsg);
    }

    /**
     * 医生60分钟未回复,生成工单
     */
    @PostMapping(value = "/doctor60mNoReply")
    public void doctor60mNoReply(@RequestBody ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【事件中心回调】---【医生60分钟未回复,生成工单】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureMqService.doctor60mNoReply(consultCureMqMsg);
    }

    /**
     * 医生1小时未接诊，触发工单
     */
    @PostMapping(value = "/doctor60mNotReplyConsult")
    public void doctor60mNotReplyConsult(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【事件中心回调】---【医生1小时未接诊，触发工单】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        cureMqService.doctor60mNotReplyConsult(doctorAssistantMqMsg);
    }
    /**
     * 医生1小时未接诊，触发工单
     */
    @PostMapping(value = "/doctor60mNotReplyConsultToDa")
    public void doctor60mNotReplyConsultToDa(@RequestBody CureNoReceptionMqMsg cureNoReceptionMqMsg) {
        log.info("【{}】---【事件中心回调】---【医生1小时未接诊，触发工单(健管)】---请求体：{}", cureNoReceptionMqMsg.getMessageId(), JSON.toJSONString(cureNoReceptionMqMsg));
        cureMqService.doctor60mNotReplyConsultToDa(cureNoReceptionMqMsg);
    }

    /**
     * 医生接诊超时（48小时未接诊）关闭问诊
     */
    @PostMapping(value = "/doctorAcceptTimeout")
    public void doctorAcceptTimeout(@RequestBody ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【事件中心回调】---【医生接诊超时（48小时未接诊）关闭问诊】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureMqService.doctorAcceptTimeout(consultCureMqMsg);
    }

    /**
     * 医生接诊超时（48小时未接诊）关闭问诊
     * 适配蓝绿发布，医生接诊超时mq使用新的topic
     */
    @PostMapping(value = "/doctorAcceptTimeoutNew")
    public void doctorAcceptTimeoutNew(@RequestBody ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【事件中心回调】---【医生接诊超时（48小时未接诊）关闭问诊new】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureMqService.doctorAcceptTimeoutNew(consultCureMqMsg);
    }

    /**
     * 医生47小时内未接诊
     */
    @PostMapping(value = "/doctorNotAcceptAfter47h")
    public void doctorNotAcceptAfter47h(@RequestBody ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【事件中心回调】---【医生47小时内未接诊】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureMqService.doctorNotAcceptAfter47h(consultCureMqMsg);
    }

    /**
     * 处理患者1小时未支付
     */
    @PostMapping(value = "/patient1hNoPaid")
    public void patient1hNoPaid(@RequestBody ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【事件中心回调】---【处理患者1小时未支付】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureMqService.patient1hNoPaid(consultCureMqMsg);
    }

    /**
     * 处理患者24小时未支付，自动取消问诊
     */
    @PostMapping(value = "/patient24hNoPaid")
    public void patient24hNoPaid(@RequestBody ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【事件中心回调】---【处理患者24小时未支付，自动取消问诊】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureMqService.patient24hNoPaid(consultCureMqMsg);
    }

    /**
     * 患者24小时未评价问诊
     */
    @PostMapping(value = "/patient24HourNotEvaluateConsult")
    public void patient24HourNotEvaluateConsult(@RequestBody CommonMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【患者24小时未评价问诊】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.patient24HourNotEvaluateConsult(msg);
    }

    /**
     * 提醒延时消息
     */
    @PostMapping(value = "/remindDelayMsg")
    public void remindDelayMsg(@RequestBody ConsultRemindMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【提醒延时消息】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.remindDelayMsg(msg);
    }

    /**
     * 处理24小时未支付服务包的订单
     */
    @PostMapping(value = "/servicePack24hNoPaid")
    public void servicePack24hNoPaid(@RequestBody ServicePackMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【处理24小时未支付服务包的订单】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.servicePack24hNoPaid(msg);
    }

    /**
     * 服务30天增加服务剩余次数
     */
    @PostMapping(value = "/servicePack30daysReset")
    public void servicePack30daysReset(@RequestBody ServicePackMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【服务30天增加服务剩余次数】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.servicePack30daysReset(msg);
    }

    /**
     * 检测服务包过期情况
     */
    @PostMapping(value = "/servicePackExpired")
    public void servicePackExpired(@RequestBody ServicePackMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【检测服务包过期情况】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.servicePackExpired(msg);
    }


    /**
     * 支付回调绑定
     */
    @PostMapping(value = "/payCallbackBind")
    public void payCallbackBind(@RequestBody ConsultNotifyPayMsg msg) {
        log.info("【{}】---【事件中心回调】---【支付回调绑定】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.payCallbackBind(msg);
    }


    /**
     * 患者登录导诊处理
     */
    @PostMapping(value = "/loginMedicalGuide")
    public void patientLoginMedicalGuide(@RequestBody LoginMedicalGuideMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【患者登录导诊处理】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.patientLoginMedicalGuide(msg);
    }

    @PostMapping(value = "/noReceptionCheck")
    public void noReceptionCheck(@RequestBody CureNoReceptionMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【医生15min未接诊发送系统消息校验】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.noReceptionCheck(msg);
    }

    /**
     * 复诊预约单核销
     **/
    @PostMapping("/cancelReserve")
    @ApiOperation(value = "复诊预约单核销",httpMethod = "POST")
    public void cancelReserve(@RequestBody ConsultCureWriteOffMqMsg msg){
        log.info("【{}】---【事件中心回调】---【处理核销复诊预约单】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.cancelReserve(msg);
    }

    /**
     * 发送bd乐桃日程
     **/
    @PostMapping("/sendLeTaoTaskRemote")
    @ApiOperation(value = "发送bd乐桃日程",httpMethod = "POST")
    public void sendLeTaoTaskRemote(@RequestBody LeTaoTaskRemoteMqMsg msg){
        log.info("【{}】---【事件中心回调】---【发送bd乐桃日程】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.sendLeTaoTaskRemote(msg);
    }

    /**
     * 判断是否存在处方/病历生成的复诊预约单
     **/
    @PostMapping("/supplementMedicalRecord")
    @ApiOperation(value = "判断是否存在处方/病历生成的复诊预约单",httpMethod = "POST")
    public void supplementMedicalRecord(@RequestBody SupplementMedicalRecordCreateMqMsg msg){
        log.info("【{}】---【事件中心回调】---【判断是否存在处方/病历生成的复诊预约单】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.supplementMedicalRecord(msg);
    }

    @PostMapping("/effectiveScanCode")
    @ApiOperation(value = "有效扫码工单生成判断",httpMethod = "POST")
    public void effectiveScanCode(@RequestBody EffectiveScanCodeCreateCheckMqMsg msg){
        log.info("【{}】---【事件中心回调】---【有效扫码工单生成判断处理】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.effectiveScanCode(msg);
    }

    @PostMapping("/checkPatientDiseaseAndCreateEffectiveScanCode")
    @ApiOperation(value = "判断是否存在诊疗记录创建有效扫码工单", httpMethod = "POST")
    public void checkPatientDiseaseAndCreateEffectiveScanCode(@RequestBody ScanCheckPatientDiseaseMqMsg msg){
        log.info("【{}】---【事件中心回调】---【判断是否存在诊疗记录创建有效扫码工单】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.checkPatientDiseaseAndCreateEffectiveScanCode(msg);
    }

    @PostMapping("/sendSendOfficialAccountMessage")
    @ApiOperation(value = "门诊预约公众号提醒", httpMethod = "POST")
    public void sendSendOfficialAccountMessage(@RequestBody SendOfficialAccountListMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【门诊预约公众号提醒】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.sendSendOfficialAccountMessage(msg);
    }

    @PostMapping("/sendUnconfirmedAppointmentSms")
    @ApiOperation(value = "预约单待确认提醒短信", httpMethod = "POST")
    public void sendUnconfirmedAppointmentSms(@RequestBody SendCureSmsMqSms msg) {
        log.info("【{}】---【事件中心回调】---【预约单待确认提醒短信】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.sendUnconfirmedAppointmentSms(msg);
    }

    @PostMapping("/autoConfirmFollowupDate")
    @ApiOperation(value = "自动确认复诊预约单", httpMethod = "POST")
    public void autoConfirmFollowupDate(@RequestBody AutoConfirmFollowupDateMsg msg) {
        log.info("【{}】---【事件中心回调】---【自动确认复诊预约单】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.autoConfirmFollowupDate(msg);
        log.info("【{}】---【事件中心回调】---【自动确认复诊预约单】---结束", msg.getMessageId());
    }

    @PostMapping("/triggerDoctorPhoneConsultTimer")
    @ApiOperation(value = "医生电话问诊计时触发", httpMethod = "POST")
    public void triggerDoctorPhoneConsultTimer(@RequestBody DoctorPhoneConsultTimerMsg msg) {
        log.info("【{}】---【事件中心回调】---【医生电话问诊计时触发】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.triggerDoctorPhoneConsultTimer(msg);
    }

    @PostMapping("/consultReservationRemind")
    @ApiOperation(value = "咨询预约提醒", httpMethod = "POST")
    public void consultReservationRemind(@RequestBody ConsultReservationInfoMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【咨询预约提醒】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureMqService.consultReservationRemind(msg);
    }

}
