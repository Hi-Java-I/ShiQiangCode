package com.drstrong.health.assistant.mq.controller;

import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.LeTaoWorkOrderMqMsg;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.cycle.msg.StartDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.cycle.msg.StopDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.facade.DiseaseCourseCycleFacade;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.assistant.service.toDoWork.factory.ToDoWorkStrategyFactory;
import com.drstrong.health.assistant.strategy.BacklogGetuiPushHandler;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.base.*;
import com.drstrong.health.common.mq.workOrder.business.*;
import com.drstrong.health.common.mq.workOrder.business.invalid.BizInvalidCommonMqMsg;
import com.drstrong.health.common.mq.workOrder.warningTip.WarningTipByPullingMqMsg;
import com.drstrong.health.common.uaa.DoctorAssistant24hLogOutUserMessage;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.user.vo.BsUserInfoVO;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 事件中心回调Controller
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/29
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/doctorAssistant")
public class DoctorAssistantMqController {

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Autowired
    private WorkOrderEventService workOrderEventService;

    @Autowired
    private IAdScheduleThemeService adScheduleThemeService;

    @Autowired
    private IDataAnalyseService dataAnalyseService;

    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Resource
    private BacklogGetuiPushHandler backlogGetuiPushHandler;

    @Resource
    private IDaSatisfactionEvaluationService daSatisfactionEvaluationService;

    @Value("${doctor.assistant.performance.source:1}")
    private Integer performanceSource;

    @Autowired
    private IWorkOrderService workOrderService;

    @Autowired
    private IHelpPatientService helpPatientService;

    @Resource
    DiseaseCourseCycleFacade diseaseCourseCycleFacade;

    /**
     * 处理线下预约挂号的待办相关
     */
    @PostMapping(value = "/backlogCureReserve")
    public Result<Void> backlogCureReserve(@RequestBody BacklogMqMsg message) {
        log.info("【{}】---【事件中心回调】---【处理线下预约挂号的待办相关】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.backlogCureReserve(message);
        return Result.success();
    }

    /**
     * 取消作废工单
     */
    @PostMapping(value = "/expireOrder")
    public void expireOrder(@RequestBody DoctorAssistantMqMsg message) {
        log.info("【{}】---【事件中心回调】---【取消作废工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.expireOrder(message);
    }

    /**
     * 生成医助工单
     */
    @PostMapping(value = "/generateOrder")
    public void generateOrder(@RequestBody DoctorAssistantMqMsg message) {
        log.info("【{}】---【事件中心回调】---【生成医助工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.generateOrder(message);
    }

    /**
     * 发送用户登录通知，切换坐班状态
     */
    @PostMapping(value = "loginNotification")
    public void loginNotification(@RequestBody UserMessage message) {
        log.info("【{}】---【事件中心回调】---【发送用户登录通知，切换坐班状态】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.loginNotification(message);
    }

    /**
     * 发送用户登出通知，切换坐班状态，重新分配工单
     */
    @PostMapping(value = "logoutNotification")
    public void logoutNotification(@RequestBody UserMessage message) {
        log.info("【{}】---【事件中心回调】---【发送用户登出通知，切换坐班状态，重新分配工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.logoutNotification(message);
    }

    /**
     * 医生助手登录有效时间24小时，超时后自动登出
     */
    @PostMapping(value = "doctorAssistant24hLogoutNotification")
    public void doctorAssistant24hLogoutNotification(@RequestBody DoctorAssistant24hLogOutUserMessage message) {
        log.info("【{}】---【事件中心回调】---【医生助手登录有效时间24小时，超时后自动登出，切换坐班状态，重新分配工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.doctorAssistant24hLogoutNotification(message);
    }

    /**
     * 医助帮助患者发起付费问诊，患者付费后，需要发送就医记录至群聊中
     */
    @PostMapping(value = "sendRecord")
    public void sendRecord(@RequestBody SendPatientDiseaseMqMsg message) {
        log.info("【{}】---【事件中心回调】---【发送就医记录至群聊中】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.sendRecord(message);
    }

    /**
     * 私聊工单生成事件
     */
    @PostMapping(value = "chatRecord")
    public void chatRecord(@RequestBody ChatRecordMqMsg message) {
        log.info("【{}】---【事件中心回调】---【私聊工单生成事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.chatRecord(message);
    }

    /**
     * 对接乐桃生成工单
     */
    @PostMapping(value = "dockingEvent")
    public void dockingEvent(@RequestBody ChatRecordMqMsg message) {
        log.info("【{}】---【事件中心回调】---【对接乐桃生成工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.dockingEvent(message);
    }

    /**
     * 生成日程
     */
    @PostMapping(value = "generateSchedule")
    public void generateSchedule(@RequestBody ScheduleGenerateMqMsg message) {
        log.info("【{}】---【事件中心回调】---【生成日程】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.generateSchedule(message);
    }

    /**
     * 修改日程
     */
    @PostMapping(value = "modifySchedule")
    public void modifySchedule(@RequestBody ScheduleModifyMqMsg message) {
        log.info("【{}】---【事件中心回调】---【修改日程】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.modifySchedule(message);
    }

    /**
     * 创建随访待确认
     */
    @PostMapping(value = "createWorkOrder/followupPlanToBeConfirmed")
    public void createFollowupPlanToBeConfirmed(@RequestBody FollowupPlanToBeConfirmedMqMsg message) {
        log.info("【{}】---【事件中心回调】---【创建随访待确认】---请求体：{}",message.getMessageId(), JSON.toJSONString(message));
        // doctorAssistantMqService.createFollowupPlanToBeConfirmed(message);
        log.info("【{}】---【事件中心回调】---【创建随访待确认】--消费成功--请求体：{}",message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 创建疗效跟踪分布式锁
     */
    @PostMapping(value = "createWorkOrder/efficacyTracking")
    public void createEfficacyTracking(@RequestBody FollowupPlanToBeConfirmedMqMsg message) {
        log.info("【{}】---【随访服务回调】---【生成疗效跟踪监听】---请求体：{}",message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.createEfficacyTracking(message);
    }


    /**
     * 创建疗效跟踪待确认工单
     */
    @PostMapping(value = "createWorkOrder/efficacyTrackingWorkOrder")
    public void createEfficacyTrackingWorkOrder(@RequestBody FollowupPlanToBeConfirmedMqMsg message) {
        log.info("【{}】---【im回调】---【疗效跟踪生成工单】---请求体：{}",message, JSON.toJSONString(message));
        doctorAssistantMqService.createEfficacyTrackingWorkOrder(message);
    }

    /**
     * 健管私聊工单5min
     */
    @PostMapping(value = "privateChatWorkOrder")
    public void privateChatWorkOrder(@RequestBody PrivateChatWorkOrderMqMsg message) {
        log.info("【{}】---【事件中心回调生成健管工单】---【私聊工单5min(测试环境30秒)】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.privateChatWorkOrder(message);
    }

    /**
     * BD私聊工单15min延时消息
     */
    @PostMapping(value = "privateChatWorkOrderDelay")
    public void privateChatWorkOrderDelay(@RequestBody PrivateChatWorkOrderMqMsg message) {
        log.info("【{}】---【事件中心回调生成销售工单】---【私聊工单15min(测试环境90秒)】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.privateChatWorkOrderDelay(message);
    }

    /**
     * 直接创建患者私聊工单
     */
    @PostMapping(value = "privateChatWorkOrderCreateRightNow")
    public void privateChatWorkOrderCreateRightNow(@RequestBody PrivateChatWorkOrderMqMsg message) {
        log.info("【{}】---【事件中心回调生成销售工单】---【直接创建患者私聊工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.privateChatWorkOrderCreateRightNow(message);
    }

    /**
     * 医生私聊-医生私聊工单完成标记
     */
    @PostMapping(value = "privateChatDoctorWorkOrder")
    public void privateChatDoctorWorkOrder(@RequestBody PrivateChatWorkOrderMqMsg message) {
        log.info("【{}】---【事件中心回调生成健管工单】---【医生私聊工单完成标记】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.privateChatDoctorWorkOrder(message);
    }

    /**
     * 医生私聊-BD私聊工单15min延时消息
     */
    @PostMapping(value = "privateChatDoctorWorkOrderDelay")
    public void privateChatDoctorWorkOrderDelay(@RequestBody PrivateChatWorkOrderMqMsg message) {
        log.info("【{}】---【事件中心回调生成销售工单】---【医生私聊工单15min(测试环境90秒)】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.privateChatDoctorWorkOrderDelay(message);
    }

    /**
     * 内部处理工单
     */
    @PostMapping(value = "handleWorkOrder")
    public void handleWorkOrder(@RequestBody HandleWorkOrderMqMsg message){
        log.info("【{}】---【事件中心回调】---【内部处理工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.innerHandleWorkOrder(message);
    }


    /**
     * 创建疗效跟踪待确认工单
     */
    @PostMapping(value = "test")
    public void test(@RequestBody FollowupPlanToBeConfirmedMqMsg message) {
        log.info(" 测试 ：{}",message, JSON.toJSONString(message));
        doctorAssistantMqService.test(message);
    }

    @PostMapping(value = "sendEventHandle")
    public CommonResponse<String> sendEventHandle(@RequestBody WorkOrderEventRequest request) {
        return CommonResponse.success(workOrderEventService.sendEventHandle(request));
    }

    @PostMapping(value = "signForCreateMqMsg")
    public void signForCreateMqMsg(@RequestBody SignForCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【签收工单创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<SignForCreateMqMsg> request = new WorkOrderEventRequest<SignForCreateMqMsg>();
        request.setEventName(WorkOrderEventConstant.SIGN_FOR_CREATE_EVENT);
        request.setRequest(message);
        if (Boolean.TRUE.equals(workOrderEventParent.checkBdChat(message))){
            log.info("BD 已处理 message:{}",JSONObject.toJSONString(message));
            return;
        }
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【签收工单创建事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "followUpRemindCreateMqMsg")
    public void followUpRemindCreateMqMsg(@RequestBody FollowUpRemindCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【复诊提醒工单创建】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<FollowUpRemindCreateMqMsg> request = new WorkOrderEventRequest<FollowUpRemindCreateMqMsg>();
        request.setEventName(message.getEventName());
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【复诊提醒工单创建事件】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "signForInvalidEventMqMsg")
    public void signForInvalidEventMqMsg(@RequestBody SignForInvalidEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【签收工单失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<SignForInvalidEventMqMsg> request = new WorkOrderEventRequest<SignForInvalidEventMqMsg>();
        if (StrUtil.isEmpty(message.getReason())) {
            // 目前只有这一个原因 处方服务已修改  这里兜底
            message.setReason(WorkOrderConstant.AutoCompleteReason.SIGN_FOR_PATIENT_READ);
        }
        request.setEventName(WorkOrderEventConstant.SIGN_FOR_INVALID_EVENT);
        request.setRequest(message);
        String workOrderId = workOrderEventService.sendEventHandle(request);
        //待办失效
        ToDoWorkStrategyFactory.getHandler(WorkOrderBusinessType.SIGN_FOR).invalid(workOrderId);
        log.info("【{}】---【签收工单失效事件】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "effectivenessCreateMqMsg")
    public void effectivenessCreateMqMsg(@RequestBody EffectivenessCreateMqMsg message){
        log.info("【{}】---【doctor-assistant服务】---【疗效判断工单创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<EffectivenessCreateMqMsg> request = new WorkOrderEventRequest<EffectivenessCreateMqMsg>();
        request.setEventName(WorkOrderEventConst.EFFECTIVENESS_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【疗效判断工单创建事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "effectivenessCompleteMqMsg")
    public void effectivenessCompleteMqMsg(@RequestBody EffectivenessCompleteMqMsg message){
        log.info("【{}】---【doctor-assistant服务】---【新疗效判定工单自动完成事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<EffectivenessCompleteMqMsg> request = new WorkOrderEventRequest<EffectivenessCompleteMqMsg>();
        request.setEventName(WorkOrderEventConst.EFFECTIVENESS_COMPLETE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【新疗效判定工单自动完成事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "effectivenessInvalidMqMsg")
    public void effectivenessInvalidMqMsg(@RequestBody EffectivenessInvalidMqMsg message){
        log.info("【{}】---【doctor-assistant服务】---【疗效判断工单失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<EffectivenessInvalidMqMsg> request = new WorkOrderEventRequest<EffectivenessInvalidMqMsg>();
        request.setEventName(WorkOrderEventConst.EFFECTIVENESS_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【疗效判断工单失效事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "commonInvalidEventMqMsg")
    public void commonInvalidEventMqMsg(@RequestBody CommonInvalidEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【公共IM/虚拟电话事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        workOrderEventService.commonCommonInvalidEvent(message);
        log.info("【{}】---【公共IM/虚拟电话事件】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "commonImEventMqMsg")
    public void commonImEventMqMsg(@RequestBody CommonImEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【IM消息事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        workOrderEventService.commonImEventMqMsg(message);
        log.info("【{}】---【IM消息事件】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "bizCompleteEventDealImpl")
    public void bizCompleteEventDealImpl(@RequestBody BizCompleteWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【业务完成事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<BizCompleteWorkOrderMqMsg> request = new WorkOrderEventRequest<BizCompleteWorkOrderMqMsg>();
        request.setEventName(WorkOrderEventConstant.BIZ_COMPLETE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【业务完成事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "followingPushCompletedEventReqMqMsg")
    public void followingPushCompletedEventReqMqMsg(@RequestBody FollowingPushCompletedEventReqMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【随访计划(待推送) 失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<FollowingPushCompletedEventReqMqMsg> request = new WorkOrderEventRequest<FollowingPushCompletedEventReqMqMsg>();
        request.setEventName(WorkOrderEventConstant.FOLLOWING_PUSH_COMPLETED_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【随访计划(待推送) 失效事件】】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "requireMedicationWorkOrderMsg")
    public void requireMedicationWorkOrderMsg(@RequestBody RequireMedicationWorkOrderMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【续方待申请创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<RequireMedicationWorkOrderMsg> request = new WorkOrderEventRequest<RequireMedicationWorkOrderMsg>();
        request.setEventName(WorkOrderEventConstant.REQUIRE_MEDICATION_CREATE_EVENT);
        request.setRequest(message);
        String workOrderId = workOrderEventService.sendEventHandle(request);
        workOrderService.sendRenewalApplicationCreateEventMsg(workOrderId, message.getBacklogType(), message.getSkuNames());
        log.info("【{}】---【续方待申请创建事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "renewalApplicationCreateEvent")
    public void renewalApplicationCreateEvent(@RequestBody RenewalApplicationCreateEventMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【健管续方工单创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        workOrderService.renewalApplicationCreateEvent(message);
        log.info("【{}】---【健管续方工单创建事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "bdScheduleHandle")
    public void bdScheduleHandle(@RequestBody ScheduleHandleMqMsg message) {
        log.info("【{}】---【bd日程处理】---消费开始,message:{}", JSONObject.toJSONString(message));
        adScheduleThemeService.bdScheduleHandle(message);
        log.info("【{}】---【bd日程处理】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "workOrderPoint")
    public void workOrderPoint(@RequestBody WorkCompleteMsg request) {
        log.info("WorkCompleteMsg:{}",JSONObject.toJSONString(request));
        log.info("【{}】---【工单完成绩效计算-】---消费开始,message:{}",request.getMessageId(), JSONObject.toJSONString(request));
        // 过滤消息来源
        if (Objects.nonNull(request.getMqSource())&&!Objects.equals(request.getMqSource(),performanceSource)){
            log.warn("当前mq消息来源错误");
            return;
        }
        // 过滤非手动完成的工单
        // 通过策略获取对应
        BaseAbsWorkOrderPerformance manage = WorkOrderPerformanceContext.getStrategy(request.getBusinessType());
        // 如果没有查询对应的实现则说明无需计算
        if (manage != null){
            manage.doEffectiveAndPoint(request);
        }
        log.info("【{}】---【工单完成绩效计算】---消费成功", request.getMessageId());
    }

//    @PostMapping(value = "evaluation")
//    public void evaluation(@RequestBody WorkCompleteMsg request) {
//        log.info("WorkCompleteMsg:{}",JSONObject.toJSONString(request));
//        log.info("【{}】---【满意度评价卡片逻辑】---消费开始,message:{}",request.getMessageId(), JSONObject.toJSONString(request));
//        HealthExtraInfo info = JSON.parseObject(request.getExtraInfo(), HealthExtraInfo.class);
//        //该医助不存在当前患者处理中的工单，退出群聊，异步处理 考虑到顺序问题与满意度评价卡片本身无关
//        exitGroupService.finishWorkOrderExitGroup(info.getUcDoctorId(), info.getUcPatientId(), request.getUcCompleteDoctorAssistantId());
//        log.info("【{}】---【满意度评价卡片逻辑】---消费成功", request.getMessageId());
//    }


    @PostMapping(value = "pushEvaluation")
    public void pushEvaluation(@RequestBody EvaluationPushMqMsg request) {
        log.info("EvaluationPushMqMsg:{}",JSONObject.toJSONString(request));
        log.info("【{}】---【满意度评价卡片逻辑】---消费开始,message:{}",request.getMessageId(), JSONObject.toJSONString(request));
        daSatisfactionEvaluationService.pushEvaluationCard(request);
        log.info("【{}】---【满意度评价卡片逻辑】---消费成功", request.getMessageId());
    }

    @Deprecated
    @PostMapping(value = "createWorkOrder/followingCreate")
    public void followingCreateEvent(@RequestBody FollowupPlanToBeConfirmedMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成疗效跟踪(待跟进)工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.followingCreateEvent(message);
        log.info("【{}】---【生成疗效跟踪(待跟进)工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "createWorkOrder/newFollowingCreate")
    public void newFollowingCreateEvent(@RequestBody FollowupPlanToBeConfirmedMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成新疗效跟踪工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.newFollowingCreateEvent(message);
        log.info("【{}】---【生成新疗效跟踪工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "createWorkOrder/followingFeedbackCreate")
    public void followingFeedbackCreate(@RequestBody FollowingFeedbackCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成疗效反馈工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.followingFeedbackCreate(message);
        log.info("【{}】---【生成疗效反馈工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/addNewDa")
    public void addNewDa(@RequestBody UserMessage message) {
        log.info("【{}】---【doctor-assistant服务】---【新增医生助手事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (!Objects.equals(message.getRoleId(), AccountTypeEnum.DOCTOR_ASSISTANT.getValue())) return;
        dataAnalyseService.initNewAddDoctorAssistantDataAnalyse(message);
        log.info("【{}】---【新增医生助手事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/reserveMedicalRecordCreateEventMsg")
    public void reserveMedicalRecordCreateEventMsg(@RequestBody ReserveMedicalRecordCreateEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成预约病历工单事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<ReserveMedicalRecordCreateEventMqMsg> request = new WorkOrderEventRequest<ReserveMedicalRecordCreateEventMqMsg>();
        request.setEventName(WorkOrderEventConstant.RESERVE_MEDICAL_RECORD_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【生成预约病历工单事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/signForFollowupCreateMqMsg")
    public void signForFollowupCreateMqMsg(@RequestBody SignForFollowupCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【签收工单（复诊预约二期）创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<SignForFollowupCreateMqMsg> request = new WorkOrderEventRequest<SignForFollowupCreateMqMsg>();
        request.setEventName(WorkOrderEventConstant.SIGN_FOR_FOLLOWUP_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【签收工单（复诊预约二期）创建事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/signForAssistantCreateMqMsg")
    public void signForAssistantCreateMqMsg(@RequestBody SignForAssistantCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【健管签收工单创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<SignForAssistantCreateMqMsg> request = new WorkOrderEventRequest<SignForAssistantCreateMqMsg>();
        request.setEventName(WorkOrderEventConstant.SIGN_FOR_ASSISTANT_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【健管签收工单创建事件】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "/signForCompleteMqMsg")
    public void signForCompleteMqMsg(@RequestBody SignForCompleteMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【健管签收工单完成事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<SignForCompleteMqMsg> request = new WorkOrderEventRequest<SignForCompleteMqMsg>();
        request.setEventName(WorkOrderEventConstant.SIGN_FOR_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【健管签收工单完成事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/allocateOneWorkOrder")
    public void allocateOneWorkOrder(@RequestBody AllocateOneWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【分配一条工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.allocateOneWorkOrder(message);
        log.info("【{}】---【分配一条工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/dealWaitingForWorkOrder")
    public void dealWaitingForWorkOrder(@RequestBody DaWorkOrderPoolDealMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理健管等待分配列表】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.dealWaitingForWorkOrder(message);
        log.info("【{}】---【处理健管等待分配列表】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/updatePatientReplyWorkOrderRelation")
    public void updatePatientReplyWorkOrderRelation(@RequestBody PatientReplyWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理患者回复工单信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.updatePatientReplyWorkOrderRelation(message);
        log.info("【{}】---【处理患者回复工单信息】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/restRollbackWorkOrder")
    public void restRollbackWorkOrder(@RequestBody RestRollbackWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【坐班状态切换为休息中工单回滚】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.restRollbackWorkOrder(message);
        log.info("【{}】---【坐班状态切换为休息中工单回滚】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/rollbackDoingWorkOrder")
    public void rollbackDoingWorkOrder(@RequestBody RollbackDoingWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【回滚处理中工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.rollbackDoingWorkOrder(message);
        log.info("【{}】---【回滚处理中工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/rollbackOneWorkOrder")
    public void rollbackOneWorkOrder(@RequestBody RollbackOneWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理中工单超出上限，回滚一条工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.rollbackOneWorkOrder(message);
        log.info("【{}】---【处理中工单超出上限，回滚一条工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/rollbackPendingWorkOrder")
    public void rollbackPendingWorkOrder(@RequestBody RollbackPendingWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【回滚待处理工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.rollbackPendingWorkOrder(message);
        log.info("【{}】---【回滚待处理工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/pullingWarningTip")
    public void pullingWarningTip(@RequestBody WarningTipByPullingMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【登录获取预警提示弹框】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.pullingWarningTip(message);
        log.info("【{}】---【登录获取预警提示弹框】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/dealPrivateChatWorkOrderFlag")
    public void dealPrivateChatWorkOrderFlag(@RequestBody DealPrivateChatWorkOrderFlagMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理私聊工单标记】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.dealPrivateChatWorkOrderFlag(message);
        log.info("【{}】---【处理私聊工单标记】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/satisfactionEvaluationCheck")
    public void satisfactionEvaluationCheck(@RequestBody SatisfactionEvaluationInvalidCheckMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【检查满意度评价】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.satisfactionEvaluationCheck(message);
        log.info("【{}】---【检查满意度评价】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "createWorkOrder/toBeReceivedCreateEvent")
        public void toBeReceivedCreateEvent(@RequestBody ToBeReceivedCreateEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【问诊待接诊创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<ToBeReceivedCreateEventMqMsg> request = new WorkOrderEventRequest<ToBeReceivedCreateEventMqMsg>();
        request.setEventName(WorkOrderEventConstant.TOBE_RECEIVED_CREATE_BD_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【问诊待接诊创建事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createFollowupDateDisagree")
    public void createFollowupDateDisagree(@RequestBody FollowupDateDisagreeOrUnConfirmCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成复诊日期不同意工单事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (!workOrderService.checkIsCreateWorkOrderByDate(message.getUcDoctorId(), message.getUcPatientId(), WorkOrderBusinessTypeEnum.FOLLOWUP_DATE_DISAGREE.getCode(), message.getCureReserveId())) {
            log.info("【已存在当日的复诊日期不同意工单】");
            return;
        }
        WorkOrderEventRequest<FollowupDateDisagreeOrUnConfirmCreateMqMsg> request = new WorkOrderEventRequest<FollowupDateDisagreeOrUnConfirmCreateMqMsg>();
        request.setEventName(WorkOrderEventConstant.FOLLOWUP_DATE_DISAGREE_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【生成复诊日期不同意工单事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/invalidFollowupDateDisagree")
    public void invalidFollowupDateDisagree(@RequestBody FollowupDateDisagreeOrUnConfirmInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【失效复诊日期不同意工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<FollowupDateDisagreeOrUnConfirmInvalidMqMsg> request = new WorkOrderEventRequest<FollowupDateDisagreeOrUnConfirmInvalidMqMsg>();
        request.setEventName(WorkOrderEventConstant.FOLLOWUP_DATE_DISAGREE_INVALID_EVENT);

        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【失效复诊日期不同意工单】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "/invalidFollowupDateUnConfirm")
    public void invalidFollowupDateUnConfirm(@RequestBody FollowupDateDisagreeOrUnConfirmInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【失效复诊日期未确认工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<FollowupDateDisagreeOrUnConfirmInvalidMqMsg> request = new WorkOrderEventRequest<FollowupDateDisagreeOrUnConfirmInvalidMqMsg>();
        request.setEventName(WorkOrderEventConstant.FOLLOWUP_DATE_UNCONFIRM_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【失效复诊日期未确认工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/invalidFollowupTrack")
    public void invalidFollowupTrack(@RequestBody FollowupTrackInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【失效复诊跟踪工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<FollowupTrackInvalidMqMsg> request = new WorkOrderEventRequest<FollowupTrackInvalidMqMsg>();
        if (StrUtil.isEmpty(message.getReason())) {
            message.setReason(WorkOrderConstant.AutoCompleteReason.RESERVE_TRACE_NEW_RESERVE_DATE);
        }
        request.setEventName(WorkOrderEventConstant.FOLLOWUP_TRACK_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【失效复诊跟踪工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createToAddFollowupDate")
    public void createToAddFollowupDate(@RequestBody ToAddFollowupDateCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成待添加复诊日期工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<ToAddFollowupDateCreateMqMsg> request = new WorkOrderEventRequest<ToAddFollowupDateCreateMqMsg>();
        request.setEventName(WorkOrderEventConstant.TO_ADD_FOLLOWUP_DATE_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【生成待添加复诊日期工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/invalidToAddFollowupDate")
    public void invalidToAddFollowupDate(@RequestBody ToAddFollowupDateInvalidEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【失效待添加复诊日期工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<ToAddFollowupDateInvalidEventMqMsg> request = new WorkOrderEventRequest<ToAddFollowupDateInvalidEventMqMsg>();
        request.setEventName(WorkOrderEventConstant.TO_ADD_FOLLOWUP_DATE_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【失效待添加复诊日期工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/invalidSupplementMedicalRecord")
    public void invalidSupplementMedicalRecord(@RequestBody SupplementMedicalRecordInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【失效补充诊疗记录工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<SupplementMedicalRecordInvalidMqMsg> request = new WorkOrderEventRequest<SupplementMedicalRecordInvalidMqMsg>();
        request.setEventName(WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);

        request.setEventName(WorkOrderEventConstant.BIZ_COMPLETE_EVENT);
        message.setWorkOrderType(1001);
        message.setWorkOrderBusinessType(WorkOrderBusinessTypeEnum.SUPPLEMENT_MEDICAL_RECORD.getCode());
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【失效补充诊疗记录工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createSupplementMedicalRecord")
    public void createSupplementMedicalRecord(@RequestBody SupplementMedicalRecordCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成补充诊疗记录工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        //bd工单，查询bd是否存在
        if (Objects.isNull(message.getUcDoctorId())) {
            log.info("生成补充诊疗记录bd工单，参数缺失：{}", message);
            return;
        }
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByDoctorUcIdV2(message.getUcDoctorId());
        if (Objects.isNull(bsUserInfoVO)) {
            log.info("生成补充诊疗记录bd工单，bd不存在：{}", message);
            return;
        }
        WorkOrderEventRequest<SupplementMedicalRecordCreateMqMsg> request = new WorkOrderEventRequest<SupplementMedicalRecordCreateMqMsg>();
        request.setEventName(WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【生成补充诊疗记录工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createEffectiveScanCode")
    public void createEffectiveScanCode(@RequestBody EffectiveScanCodeCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成有效扫码工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        // 2024-06-20 全病程优化1.1去除有效扫码判定，放开模式二限制
//        if (Boolean.FALSE.equals(workOrderService.checkIsCreateEffectiveScanCodeWorkOrder(message.getUcDoctorId()))) {
//            return;
//        }

        if (!workOrderService.checkIsCreateWorkOrderByDate(message.getUcDoctorId(), message.getUcPatientId(), WorkOrderBusinessTypeEnum.EFFECTIVE_SCAN_CODE.getCode(), message.getCureReserveId())) {
            log.info("【已存在当日的有效扫码工单】");
            return;
        }
        WorkOrderEventRequest<EffectiveScanCodeCreateMqMsg> request = new WorkOrderEventRequest<EffectiveScanCodeCreateMqMsg>();
        request.setEventName(WorkOrderEventConstant.EFFECTIVE_SCAN_CODE_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【生成有效扫码工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/invalidEffectiveScanCode")
    public void invalidEffectiveScanCode(@RequestBody EffectiveScanCodeInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【失效有效扫码工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
//        if (Boolean.FALSE.equals(workOrderService.checkIsCreateEffectiveScanCodeWorkOrder(message.getUcDoctorId()))) {
//            return;
//        }
        WorkOrderEventRequest<EffectiveScanCodeInvalidMqMsg> request = new WorkOrderEventRequest<EffectiveScanCodeInvalidMqMsg>();
        if (StrUtil.isEmpty(message.getReason())) {
            message.setReason(WorkOrderConstant.AutoCompleteReason.EFFECT_SCAN_OTHER_FINISH);
        }
        request.setEventName(WorkOrderEventConstant.EFFECTIVE_SCAN_CODE_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【失效有效扫码工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createEffectivenessEval")
    public void createEffectivenessEval(@RequestBody EffectivenessEvalCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成疗效判定工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<EffectivenessEvalCreateMqMsg> request = new WorkOrderEventRequest<EffectivenessEvalCreateMqMsg>();
        request.setEventName(WorkOrderEventConst.EFFECTIVENESS_EVAL_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【生成疗效判定工单】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/sendNewFollowingCard")
    public void sendNewFollowingCard(@RequestBody SendNewFollowEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【发送新疗效跟踪卡片】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        //取消mq，改为定时任务，历史mq接受不处理
//        helpPatientService.sendNewFollowingCard(message);
        log.info("【{}】---【发送新疗效跟踪卡片】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/asynWorkOrderPageList")
    public Result<Void> doGetAsynWorkOrderPageList(@RequestBody LeTaoWorkOrderMqMsg leTaoWorkOrderMqMsg) {
        log.info("【{}】---【doctor-assistant服务】---【异步查询工单列表】---请求体：{}", leTaoWorkOrderMqMsg.getMessageId(), JSON.toJSONString(leTaoWorkOrderMqMsg));
        workOrderService.doGetAsynWorkOrderPageList(leTaoWorkOrderMqMsg);
        log.info("【{}】---【异步查询工单列表】---消费成功", leTaoWorkOrderMqMsg.getMessageId());
        return Result.success();
    }

    @PostMapping(value = "/effectivenessEvalInvalidEvent")
    public void effectivenessEvalInvalidEvent(@RequestBody PostSaleFinishInvalidMedicationMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【疗效判定工单失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<PostSaleFinishInvalidMedicationMqMsg> request = new WorkOrderEventRequest<PostSaleFinishInvalidMedicationMqMsg>();
        request.setEventName(WorkOrderEventConstant.EFFECTIVENESS_EVAL_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【疗效判定工单失效事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/workOrderAutoComplete")
    public void workOrderAutoComplete(@RequestBody WorkOrderAutoCompleteMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【自动完成工单(BD或DA)】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.workOrderAutoComplete(message);
        log.info("【{}】---【自动完成工单(BD或DA)】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/followupRemindSubTask")
    public void followupRemindSubTask(@RequestBody FollowUpReminderSubTaskMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【创建复诊提醒工单日志】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.followupRemindSubTask(message);
        log.info("【{}】---【创建复诊提醒工单日志】---消费成功", message.getMessageId());
    }

    /**
     * 工单失效事件V2 不是自动完成事件  需要处理埋点
     * @since 健管数据赋能一期  2024-8-14
     * @param message
     */
    @PostMapping(value = "/commonInvalidWorkOrderV2")
    public void commonInvalidWorkOrderV2(@RequestBody BizInvalidCommonMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理工单失效事件V2】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.commonInvalidWorkOrderV2(message);
        log.info("【{}】---【处理工单失效事件V2】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/doctorAssistantRest")
    public void doctorAssistantRest(@RequestBody DoctorAssistantRestMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【医生休息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.doctorAssistantRest(message);
        log.info("【{}】---【医生休息】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "/cureReserveChangeEvent")
    public void cureReserveChangeEvent(@RequestBody CureReserveChangeMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【预约单状态变更事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.cureReserveChangeEvent(message);
        log.info("【{}】---【预约单状态变更事件】---消费成功", message.getMessageId());
    }
    @PostMapping(value = "/completePrescriptionRecomDenied")
    public void completePrescriptionRecomDenied(@RequestBody PrescriptionRecomDeniedCompleteMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【完成处方审核未通过工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest<PrescriptionRecomDeniedCompleteMqMsg> request = new WorkOrderEventRequest<>();
        request.setEventName(WorkOrderEventConstant.PRESCRIPTION_RECOM_DENIED_COMPLETE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【完成处方审核未通过工单】---消费成功", message.getMessageId());
    }


    /**
     * 售后取消失效事件
     *
     * @param message
     */
    @PostMapping(value = "/postSaleOrderInvalidEvent")
    public void postSaleInvalidEvent(@RequestBody PostsaleOrderInvalidEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【售后取消失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.postSaleOrderInvalidEvent(message);
        log.info("【{}】---【售后取消失效事件】---消费成功", message.getMessageId());
    }

    /**
     * 发放疗效跟踪卡片事件
     *
     * @param message
     */
    @PostMapping(value = "/sendNewFollowUpPlanCardEvent")
    public void sendNewFollowUpPlanCardEvent(@RequestBody SendNewFollowUpPlanCardEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【发放疗效跟踪卡片】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        helpPatientService.sendNewFollowUpPlanCardEvent(message);
        log.info("【{}】---【发放疗效跟踪卡片】---消费成功", message.getMessageId());
    }
    @PostMapping(value = "/createPrescriptionAudit")
    public void createPrescriptionAudit(@RequestBody PrescriptionAuditPassMqMsg message) {
        log.info("【{}】---【事件中心回调】---【协定方通过待审核事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.AGREEMENT_APPROVAL_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【协定方通过待审核事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createPrescriptionAuditNotPass")
    public void createPrescriptionAuditNotPass(@RequestBody PrescriptionAuditNotPassMqMsg message) {
        log.info("【{}】---【事件中心回调】---【协定方医生审核未通过事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.AGREEMENT_DOCTOR_FAIL_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【协定方医生审核未通过事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/invalidPrescriptionAudit")
    public void invalidPrescriptionAudit(@RequestBody InvalidPrescriptionAuditMqMsg message) {
        log.info("【{}】---【事件中心回调】---【协定方待审核工单失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.AGREEMENT_APPROVAL_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【协定方待审核工单失效事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/completePrescriptionAudit")
    public void completePrescriptionAudit(@RequestBody CompletePrescriptionAuditMqMsg message) {
        log.info("【{}】---【事件中心回调】---【协定方待审核工单完成事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.AGREEMENT_APPROVAL_COMPLETE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("【{}】---【协定方待审核工单完成事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/backlogPrescriptionAudit")
    public Result<Void> backlogPrescriptionAudit(@RequestBody BacklogMqMsg message) {
        log.info("【{}】---【事件中心回调】---【医生协定方审核待办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.backlogPrescriptionAudit(message);
        return Result.success();
    }


    /**
     * 复诊提醒智能体创建
     *
     * @param message
     */
    @PostMapping(value = "/sendNewFollowUpReminderTomorrowWorkOrder")
    public void sendNewFollowUpReminderTomorrowWorkOrder(@RequestBody FollowUpReminderBdWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【复诊提醒智能体创建】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.sendNewFollowUpReminderTomorrowWorkOrder(message);
        log.info("【{}】---【复诊提醒智能体创建】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createRequireFollowWorkOrder")
    public void createRequireFollowWorkOrder(@RequestBody RequireFollowWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【需求跟踪工单创建】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.createRequireFollowWorkOrder(message);
        log.info("【{}】---【需求跟踪工单创建】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/sendRequireFollowMessage")
    public void sendRequireFollowMessage(@RequestBody RequireFollowSendPartitionMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【创建需求跟踪消息事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.sendRequireFollowMessage(message);
        log.info("【{}】---【创建需求跟踪消息事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/patientGuideDelayCheckIM")
    public void patientGuideDelayCheckIM(@RequestBody PatientGuideDelayCheckIMMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【判断患者导诊群五分钟内有无说话】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.patientGuideDelayCheckIM(message);
        log.info("【{}】---【判断患者导诊群五分钟内有无说话】---消费成功", message.getMessageId());
    }


    /**
     * 虚拟电话回调通知
     *
     * @param message
     */
    @PostMapping("callRecordCallBack")
    public void callRecordCallBack(@RequestBody CallRecordMqMsg message){
        log.info("【{}】---【doctor-assistant服务】---【虚拟电话回调通知】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.callRecordCallBack(message);
        log.info("【{}】---【虚拟电话回调通知】---消费成功", message.getMessageId());
    }


    /**
     * 发放疗效反馈卡片事件
     *
     * @param message
     */
    @PostMapping(value = "/sendFollowFeedbackCardEvent")
    public void sendFollowFeedbackCardEvent(@RequestBody SendFollowFeedbackCardEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【发放疗效反馈卡片】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        helpPatientService.sendFollowFeedbackCardEvent(message);
        log.info("【{}】---【发放疗效反馈卡片】---消费成功", message.getMessageId());
    }

    /**
     * 发起售后-疗效跟踪/反馈卡片工单失效
     *
     * @param message
     */
    @PostMapping(value = "/postSaleOrderCurativeEffectInvalidEvent")
    public void postSaleOrderCurativeEffectInvalidEvent(@RequestBody PostsaleOrderCurativeeffectInvalidEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【发起售后-疗效跟踪/反馈卡片工单失效】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.postSaleOrderCurativeEffectInvalidEvent(message);
        log.info("【{}】---【发起售后-疗效跟踪/反馈卡片工单失效】---消费成功", message.getMessageId());
    }

    /**
     * 开启全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/13 15:32
     */
    @PostMapping(value = "/startDiseaseCourseCycle")
    public Result<Void> startDiseaseCourseCycle(@Validated @RequestBody StartDiseaseCourseCycleMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【开启全病程周期】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        diseaseCourseCycleFacade.startDiseaseCourseCycle(message);
        log.info("【{}】---【开启全病程周期】---消费成功", message.getMessageId());
        return Result.success();
    }

    /**
     * 关闭全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/13 15:32
     */
    @PostMapping(value = "/stopDiseaseCourseCycle")
    public Result<Void> stopDiseaseCourseCycle(@Validated @RequestBody StopDiseaseCourseCycleMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【关闭全病程周期】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        diseaseCourseCycleFacade.stopDiseaseCourseCycle(message);
        log.info("【{}】---【关闭全病程周期】---消费成功", message.getMessageId());
        return Result.success();
    }

    /**
     * 患者绑定医生
     *
     * @param message
     */
    @PostMapping(value = "/patientBindDoctor")
    public void patientBindDoctor(@RequestBody PatientBindDoctorMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【患者绑定医生】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.patientBindDoctor(message);
        log.info("【{}】---【患者绑定医生】---消费成功", message.getMessageId());
    }

    /**
     * 处理三方回调的相关待办（健康之路、慧医道）
     */
    @PostMapping(value = "/backlogThirdPartyByHealthTask")
    public Result<Void> backlogThirdPartyByHealthTask(@RequestBody BacklogMqMsg message) {
        log.info("【{}】---【事件中心回调】---【处理三方回调的相关待办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.backlogThirdPartyByHealthTask(message);
        log.info("【{}】---【事件中心回调】---【处理三方回调的相关待办】---消费成功", message.getMessageId());
        return Result.success();
    }

    /**
     * 处理医生团队医生接诊代办
     */
    @PostMapping(value = "/backlogDoctorTeamConsult")
    public Result<Void> backlogDoctorTeamConsult(@RequestBody BacklogMqMsg message) {
        log.info("【{}】---【事件中心回调】---【医生团队医生接诊代办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.backlogDoctorTeamConsult(message);
        log.info("【{}】---【事件中心回调】---【医生团队医生接诊代办】---消费成功", message.getMessageId());
        return Result.success();
    }

    /**
     * 刷新医生待办透穿消息
     */
    @PostMapping(value = "/refreshDoctorTasks")
    public Result<Void> refreshDoctorTasks(@RequestBody BacklogMqMsg message) {
        log.info("【{}】---【事件中心回调】---【刷新医生待办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.refreshDoctorTasks(message);
        log.info("【{}】---【事件中心回调】---【刷新医生待办】---消费成功", message.getMessageId());
        return Result.success();
    }

    @PostMapping(value = "/handleUnderConsultationWaitForReplyBacklog")
    public void handleUnderConsultationWaitForReplyBacklog(@RequestBody CreateUnderConsultationWaitForReplyBacklogMqMsg message) {
        log.info("【{}】---【事件中心回调】---【创建问诊待回复待办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.handleUnderConsultationWaitForReplyBacklog(message);
        log.info("【{}】---【事件中心回调】---【创建问诊待回复待办】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/completeUnderConsultationWaitForReplyBacklog")
    public void completeUnderConsultationWaitForReplyBacklog(@RequestBody MsgReadNotifyDelayMqMsg message) {
        log.info("【{}】---【事件中心回调】---【完成或失效问诊待回复待办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.completeUnderConsultationWaitForReplyBacklog(message);
        log.info("【{}】---【事件中心回调】---【完成或失效问诊待回复待办】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/dealPushBacklogNoticeMq")
    public void dealPushBacklogNoticeMq(@RequestBody PushBacklogNoticeMqMsg message) {
        log.info("【{}】---【事件中心回调】---【处理待办个推通知】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        backlogGetuiPushHandler.dealPushBacklogNoticeMq(message);
        log.info("【{}】---【事件中心回调】---【处理待办个推通知】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/buildHospitalFollowWorkOrder")
    public void buildHospitalFollowWorkOrder(@RequestBody HospitalFollowSendPartitionMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【合作医院获取每日随访任务工单事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.buildHospitalFollowWorkOrder(message);
        log.info("【{}】---【合作医院获取每日随访任务工单事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/invalidHospitalFollowupWorkOrder")
    public void invalidHospitalFollowupWorkOrder(@RequestBody HospitalFollowInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【合作医院随访任务工单失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.invalidHospitalFollowupWorkOrder(message);
        log.info("【{}】---【合作医院随访任务工单失效事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createAiFollowupTaskScene")
    public void createAiFollowupTaskScene(@RequestBody AiFollowupTaskSendPartitionMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【创建复诊跟踪智能体】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.createAiFollowupTaskScene(message);
        log.info("【{}】---【创建复诊跟踪智能体】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createFollowupTrackWorkOrder")
    public void createFollowupTrackWorkOrder(@RequestBody FollowupCreateWorkOrderMqMsg message) {
        log.info("【{}】---【事件中心回调】---【复诊跟踪工单创建】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.createFollowupTrackWorkOrder(message);
        log.info("【{}】---【事件中心回调】---【复诊跟踪工单创建】---消费成功", message.getMessageId());
    }


    @PostMapping(value = "/createPrescriptionWaitPurchaseNum")
    public void createPrescriptionWaitPurchaseNum(@RequestBody PrescriptionPurchaseNumReminderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【创建处方待购数量】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.createPrescriptionWaitPurchaseNum(message);
        log.info("【{}】---【创建处方待购数量】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/invalidPrescriptionWaitPurchaseNum")
    public void invalidPrescriptionWaitPurchaseNum(@RequestBody PrescriptionPurchaseNumInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处方待购数量失效】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.invalidPrescriptionWaitPurchaseNum(message);
        log.info("【{}】---【处方待购数量失效】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/createWorkOrder/consultReservationToBeConfirmedCreateEvent")
    public void consultReservationToBeConfirmedCreateEvent(@RequestBody ConsultConfirmedCreateEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【电话咨询待确认创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.creatPhoneConsultToBeConfirmed(message);
        log.info("【{}】---【电话咨询待确认创建事件】---消费成功", message.getMessageId());
    }

    @PostMapping(value = "/completePhoneConsultToBeConfirmed")
    public void completePhoneConsultToBeConfirmed(@RequestBody ConsultConfirmedCompleteEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【电话咨询完成事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.completePhoneConsultToBeConfirmed(message);
        log.info("【{}】---【电话咨询完成事件】---消费成功", message.getMessageId());
    }
}
