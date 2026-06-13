package com.drstrong.health.assistant.mq.service.Impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.complete.PrivateReplyEventReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.model.response.WorkOrderResp;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.privateChat.PrivateRecallEventDealImpl;
import com.drstrong.health.assistant.mq.service.Impl.privateChat.PrivateReplyEventDealImpl;
import com.drstrong.health.assistant.mq.service.ParseEventContext;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.service.toDoWork.ToDoWorkStrategyService;
import com.drstrong.health.assistant.service.toDoWork.factory.ToDoWorkStrategyFactory;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.CommonImEventMqMsg;
import com.drstrong.health.common.mq.CommonInvalidEventMqMsg;
import com.drstrong.health.common.mq.ReminderInvalidEventMqMsg;
import com.drstrong.health.common.mq.SignForInvalidEventMqMsg;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.*;
import static com.drstrong.health.common.mq.workOrder.base.CommonCompleteWorkOrderMqMsg.*;

@Slf4j
@Service
public class WorkOrderEventServiceImpl implements WorkOrderEventService {
    @Autowired
    private ParseEventContext parseEventContext;
    @Autowired
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;
    @Autowired
    private WorkOrderEventParent workOrderEventParent;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    public static final String WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX = "Deal";

    @Resource
    private ImFeignPro imFeignPro;

    @Value("${doctor.assistant.ban.event}")
    private List<String> banEventList;

    @Value("${doctor.assistant.signFor.invalid.switch:0}")
    private Integer signForInvalidSwitch;

    @Value("${doctor.assistant.signFor.autoComplete.switch:0}")
    private Integer signForAutoCompleteSwitch;

    @Override
    public String sendEventHandle(WorkOrderEventRequest request) {
        log.info("sendEventHandle接口入参为: {}", JSONObject.toJSONString(request));
        if (banEventList.contains(request.getEventName())) {
            log.info("该事件被禁用: {}", request);
            return StrUtil.EMPTY;
        }
        IDealEventStrategy strategy = parseEventContext.getStrategy(request.getEventName() + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX);
        if (!strategy.preventRepeatCheck(request)) {
            log.warn("幂等校验未通过,request:{}", JSON.toJSONString(request));
            return StrUtil.EMPTY;
        }
        JSONObject jsonObject = strategy.dealEventRequest(request);
        Boolean sendEventFlag = Boolean.FALSE;
        if (Objects.equals(request.isSendEvent(), Boolean.TRUE)) {
            sendEventFlag = buildSendEventFlag(jsonObject);
        }
        if (Boolean.TRUE.equals(sendEventFlag)) {
            log.info("调用中台接口入参为 : {}", jsonObject.toJSONString());
            JSONObject response = workOrderCenterFeignClient.sendEventHandle(jsonObject);
            log.info("中台接口 response : {}", response.toJSONString());
            //待办处理
            dealToDoWork(request, jsonObject, response);
            //幂等处理
            strategy.preventRepeat(request,response);
            if (response.containsKey("data")) {
                String workOrderId = response.get("data").toString();
                log.info("中台接口返回工单ID : {}", workOrderId);
                return workOrderId;
            }
        }
        return StrUtil.EMPTY;
    }

    private Boolean buildSendEventFlag(JSONObject jsonObject) {
        Boolean sendEventFlag = workOrderEventParent.checkDoctorBlackList(jsonObject);
        if (Boolean.FALSE.equals(sendEventFlag)) {
            return sendEventFlag;
        }

        sendEventFlag = workOrderEventParent.patientIsCancel(jsonObject);
        if (Boolean.FALSE.equals(sendEventFlag)) {
            return sendEventFlag;
        }

        sendEventFlag = workOrderEventParent.isBinding(jsonObject);
        return sendEventFlag;
    }

    /**
     * 待办处理
     *
     * @param request
     * @param jsonObject
     * @param response
     */
    private void dealToDoWork(WorkOrderEventRequest request, JSONObject jsonObject, JSONObject response) {
        log.info("处理待办,request:{},jsonObject:{},response:{}", JSONObject.toJSONString(request), jsonObject, response);
        Integer businessType = null;
        try {
            BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = JSON.parseObject(JSON.parseObject(request.getRequest().toString()).toString(), BizCompleteWorkOrderMqMsg.class);
            businessType = bizCompleteWorkOrderMqMsg.getWorkOrderBusinessType();
        } catch (Exception e) {
            log.warn("工单请求对象转换失败,request:{}", JSONObject.toJSONString(request));
        }
        WorkOrderBusinessType workOrderBusinessType = ToDoWorkStrategyFactory.getBusinessTypeByCreateEventName(request.getEventName(), businessType);
        if (Objects.isNull(workOrderBusinessType)) {
            log.warn("暂不支持该工单类型转待办的处理,request:{},response:{}", JSONObject.toJSONString(request), response);
            return;
        }
        ToDoWorkStrategyService toDoWorkStrategyService = ToDoWorkStrategyFactory.getHandler(workOrderBusinessType);
        String eventName = request.getEventName();
        if (Objects.nonNull(toDoWorkStrategyService)) {
            try {
                if (Objects.isNull(JSON.parseObject(JSON.toJSONString(response)).get("data"))) {
                    log.warn("中台接口未返回工单ID信息,待办处理终止,request:{},response:{}", JSONObject.toJSONString(request), response);
                    return;
                }
                Set<Long> workOrderlds = Sets.newHashSet();
                try {
                    WorkOrderResp workOrderResp = JSON.parseObject(JSON.parseObject(JSON.toJSONString(response)).get("data").toString(), WorkOrderResp.class);
                    workOrderlds = workOrderResp.getWorkOrderIds();
                } catch (Exception e) {
                    log.warn("解析失败，可能为患者私聊工单, response:{}", response);
                    try {
                        JSONObject resp = JSON.parseObject(JSON.toJSONString(response));
                        if (null != resp) {
                            String data = resp.getString("data");
                            if (CharSequenceUtil.isNotEmpty(data)) {
                                List<Long> collect = CharSequenceUtil.split(data, ",").stream().map(Long::parseLong).collect(Collectors.toList());
                                workOrderlds.addAll(collect);
                            }
                        }
                    } catch (Exception exception) {
                        log.error("JSON解析失败 response:{}", response, exception);
                    }

                }


                if (CollectionUtil.isEmpty(workOrderlds)) {
                    log.warn("中台接口的返回工单ID信息为空,待办处理终止,request:{},response:{}", JSONObject.toJSONString(request), response);
                    return;
                }
                for (Long workOrderld : workOrderlds) {
                    if (BIZ_COMPLETE_EVENT.equals(eventName) || WorkOrderEventConstant.PRESCRIPTION_PAY_EVENT.equals(eventName) || WorkOrderEventConstant.PHONE_CONSULT_COMPLETE_EVENT.equals(eventName)
                            || WorkOrderEventConstant.DOCTOR_REGISTER_COMPLETE.equals(eventName) || WorkOrderEventConstant.PRESCRIPTION_RECOM_DENIED_COMPLETE_EVENT.equals(eventName) || WorkOrderEventConstant.AGREEMENT_APPROVAL_COMPLETE_EVENT.equals(eventName)) {
                        log.info("医生注册关闭BD代办workOrderId={}",workOrderld.toString());
                        //完成待办:待购、签收、续方、开通预约、待接诊、私聊
                        toDoWorkStrategyService.complete(workOrderld.toString());
                    } else if (AGREEMENT_APPROVAL_INVALID_EVENT.equals(eventName) || ORDER_STATUS_CHANGE_EVENT.equals(eventName) || SIGN_FOR_INVALID_EVENT.equals(eventName) || PrivateRecallEventDealImpl.DEAL_NAME.equals(eventName) || PRESCRIPTION_WAIT_PURCHASE_NUM_INVALID_EVENT.equals(eventName)) {
                        //待办失效:待购、签收、私聊、协定方待审核、处方待购数
                        toDoWorkStrategyService.invalid(workOrderld.toString());
                    } else if (PrivateReplyEventDealImpl.DEAL_NAME.equals(eventName)) {
                        PrivateReplyEventReq privateReplyEventReq = JSON.parseObject(jsonObject.toString(), PrivateReplyEventReq.class);
                        if (privateReplyEventReq.getType() == WorkOrderConstant.REPLY_TYPE_BD) {
                            //BD回复 - >私聊待办完成
                            toDoWorkStrategyService.complete(workOrderld.toString());
                        } else if (privateReplyEventReq.getType() == WorkOrderConstant.REPLY_TYPE_DA) {
                            //监管回复 - >私聊待办失效
                            toDoWorkStrategyService.invalid(workOrderld.toString());
                        }
                    } else {
                        //创建待办:待购、签收、续方、开通预约、待接诊、私聊、处方审核未通过、医生注册、电话咨询待确认
                        toDoWorkStrategyService.create(request, jsonObject, workOrderld.toString());
                    }
                }
            } catch (Exception exception) {
                log.error("创建待办失败,request:{},response:{}", JSONObject.toJSONString(request), JSONObject.toJSONString(response), exception);
            }
        }
    }

    @Override
    public void commonCommonInvalidEvent(CommonInvalidEventMqMsg message) {

        // 发送 签收工单失效事件
        try {
            if (signForInvalidSwitch > 0) {
                log.info("处理签收工单失效事件 message:{}", message);
                commonSignInvalidEvent(message, StrUtil.isNotEmpty(message.getReason())
                        ? message.getReason() : WorkOrderConstant.AutoCompleteReason.SIGN_FOR_PATIENT_READ);
            } else {
                log.info("不处理签收工单失效事件 message:{}", message);
            }
        } catch (Exception e) {
            log.error("发送 签收工单失效事件 失败 e:{}", e.getMessage());
        }
        try {
            log.info("发送 复诊工单完成事件 message:{}", message);
            commonBizCompleteEventReqImTccc(message, WorkOrderType.BD_REPLY.getCode(), WorkOrderBusinessType.REMINDER.getCode()
                    , StrUtil.isNotEmpty(message.getReason()) ? message.getReason() : WorkOrderConstant.AutoCompleteReason.FOLLOWUP_REMINDER_ALL_CHILDREN_FINISH);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("发送 复诊工单完成事件 失败 e:{}", e.getMessage());
        }

        try {
            if (signForAutoCompleteSwitch > 0) {
                log.info("发送签收工单完成事件message:{}", message);
                commonBizCompleteEventReqImTccc(message, WorkOrderType.BD_REPLY.getCode(), WorkOrderBusinessType.SIGN_FOR.getCode()
                        , StrUtil.isNotEmpty(message.getReason()) ? message.getReason() :  WorkOrderConstant.AutoCompleteReason.SIGN_FOR_PATIENT_READ);
            } else {
                log.info("不处理签收工单自动完成事件 message:{}", message);
            }
        } catch (Exception e) {
            log.error("发送签收工单完成事件失败 e:{}", e.getMessage());
        }

        try {
            log.info("发送待接诊工单完成事件message:{}", message);
            commonBizCompleteEventReqImTccc(message, WorkOrderType.BD_REPLY.getCode(), WorkOrderBusinessType.WAIT_RECEIVE.getCode()
                    , StrUtil.isNotEmpty(message.getReason()) ? message.getReason() :  WorkOrderConstant.AutoCompleteReason.RECEIVED_BD_CONTACT_DOCTOR);
        } catch (Exception e) {
            log.error("发送待接诊工单完成事件失败 e:{}", e.getMessage());
        }
    }


    @Override
    public void commonImEventMqMsg(CommonImEventMqMsg message) {
        if (Objects.equals(message.getBusinessType(), WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode())) {
            try {
                // 判断当前是个还有没被撤回的消息
                if (haveMsgNoRecall(message)) {
                    log.info("当前存在未撤回的消息");
                    return;
                }
                log.info("发送 私聊群DA工单完成事件 message:{}", message);
                sendCompleteHuihuiChatBizByCommonImEventMqMsg(message);
                log.info("发送 私聊群BD工单失效事件 message:{}", message);
                sendInvalidHuihuiChatBizByCommonImEventMqMsg(message);
                // 删除缓存
                String key = RedisKeyGenerator.genIMRevocationCommonWorkOrderPool(message.getGroupId());
                redisTemplate.delete(key);
                log.info("删除缓存 key:{}", key);
            } catch (Exception e) {
                e.printStackTrace();
                log.error("发送 私聊群BD/BD工单失效事件 失败 e:{}", e.getMessage());
            }
        }
    }

    /**
     * 是否存在未撤回的消息
     */
    public boolean haveMsgNoRecall(CommonImEventMqMsg message) {
        List<String> groupIds = Collections.singletonList(message.getGroupId());
        Long ucUserId = message.getUcPatientId();
        Integer userType = AccountTypeEnum.PATIENT.getValue();
        Long startTime = message.getWorkOrderCreatTime().getTime();
        Long endTime = new Date().getTime();
        List<ChatRecordDTO> chatRecordDTOS = imFeignPro.whetherUsersChatInGroupsInfos(groupIds, ucUserId, userType, startTime, endTime, null, null);
        return CollectionUtil.isNotEmpty(Optional.ofNullable(chatRecordDTOS).orElse(new ArrayList<>())
                .stream().filter(i -> Objects.equals(i.getMsgStatus(), 0)).collect(Collectors.toList()));
    }

    public void commonSignInvalidEvent(CommonInvalidEventMqMsg message, String reason) {
        // 发送 签收工单失效事件
        SignForInvalidEventMqMsg msg = new SignForInvalidEventMqMsg();
        if (CommonInvalidEventMqMsg.INVALID_TYPE_IM.equals(message.getInvalidType())) {
            msg.setUcPatientId(message.getUcPatientId());
            msg.setUcDoctorId(message.getUcDoctorId());
        }
        if (CommonInvalidEventMqMsg.INVALID_TYPE_TCCC.equals(message.getInvalidType())) {
            msg.setUcPatientId(message.getUcPatientId());
        }
        msg.setReason(reason);
        WorkOrderEventRequest<SignForInvalidEventMqMsg> request = new WorkOrderEventRequest<SignForInvalidEventMqMsg>();
        request.setEventName(WorkOrderEventConstant.SIGN_FOR_INVALID_EVENT);
        request.setRequest(msg);
        String workOrderId = this.sendEventHandle(request);
        //待办失效
        ToDoWorkStrategyFactory.getHandler(WorkOrderBusinessType.SIGN_FOR).invalid(workOrderId);
    }


    @Deprecated
    public void commonReminderInvalidEvent(CommonInvalidEventMqMsg message) {
        // 发送 复诊提醒工单失效事件
        ReminderInvalidEventMqMsg msg = new ReminderInvalidEventMqMsg();
        if (CommonInvalidEventMqMsg.INVALID_TYPE_IM.equals(message.getInvalidType())) {
            msg.setUcPatientId(message.getUcPatientId());
            msg.setUcDoctorId(message.getUcDoctorId());
            msg.setInvalidType(4);
        }
        if (CommonInvalidEventMqMsg.INVALID_TYPE_TCCC.equals(message.getInvalidType())) {
            msg.setUcPatientId(message.getUcPatientId());
            msg.setInvalidType(5);
        }
        WorkOrderEventRequest<ReminderInvalidEventMqMsg> request = new WorkOrderEventRequest<ReminderInvalidEventMqMsg>();
        request.setEventName(WorkOrderEventConstant.REMINDER_INVALID_EVENT);
        request.setRequest(msg);
        this.sendEventHandle(request);
    }

    public void commonBizCompleteEventReqImTccc(CommonInvalidEventMqMsg message, Integer type, Integer businessType, String reason) {
        // 发送 业务完成事件
        BizCompleteWorkOrderMqMsg msg = new BizCompleteWorkOrderMqMsg();
        if (CommonInvalidEventMqMsg.INVALID_TYPE_IM.equals(message.getInvalidType())) {
            msg.setUcPatientId(message.getUcPatientId());
            msg.setUcDoctorId(message.getUcDoctorId());
            msg.setCompleteType(COMPLETE_$_TYPE_IM);
        }
        if (CommonInvalidEventMqMsg.INVALID_TYPE_TCCC.equals(message.getInvalidType())) {
            msg.setUcPatientId(message.getUcPatientId());
            msg.setCompleteType(COMPLETE_TYPE_$_TCCC);
        }
        msg.setWorkOrderType(type);
        msg.setWorkOrderBusinessType(businessType);
        msg.setEventName(WorkOrderEventConstant.BIZ_COMPLETE_EVENT);
        msg.setProcessTitle("BD沟通医生，工单完成");
        msg.setReason(reason);
        WorkOrderEventRequest<BizCompleteWorkOrderMqMsg> request = new WorkOrderEventRequest<BizCompleteWorkOrderMqMsg>();
        request.setEventName(WorkOrderEventConstant.BIZ_COMPLETE_EVENT);
        request.setRequest(msg);
        this.sendEventHandle(request);
    }


    /**
     * Biz 私聊健管工单完成逻辑
     *
     * @param message
     */
    public void sendCompleteHuihuiChatBizByCommonImEventMqMsg(CommonImEventMqMsg message) {
        // 发送 业务完成事件
        BizCompleteWorkOrderMqMsg msg = new BizCompleteWorkOrderMqMsg();
        msg.setUcPatientId(message.getUcPatientId());
        msg.setUcDoctorId(message.getUcDoctorId());
        msg.setCompleteType(HUIHUI_PRIVATE_CHAT_DA_COMPLETE_TYPE_$_IM_REVOCATION);
        msg.setWorkOrderType(WorkOrderType.DA_FOLLOW.getCode());
        msg.setWorkOrderBusinessType(message.getBusinessType());
        msg.setEventName(WorkOrderEventConstant.BIZ_COMPLETE_EVENT);
        msg.setReason(WorkOrderConstant.AutoCompleteReason.PRIVATE_CHAT_REVOKE_ALL_MESSAGE);
        WorkOrderEventRequest<BizCompleteWorkOrderMqMsg> request = new WorkOrderEventRequest<BizCompleteWorkOrderMqMsg>();
        request.setEventName(WorkOrderEventConstant.BIZ_COMPLETE_EVENT);
        request.setRequest(msg);
        this.sendEventHandle(request);
    }

    /**
     * 私聊BD工单失效逻辑
     *
     * @param message
     */
    public void sendInvalidHuihuiChatBizByCommonImEventMqMsg(CommonImEventMqMsg message) {
        // 发送 业务完成事件
        WorkOrderEventRequest<CommonImEventMqMsg> request = new WorkOrderEventRequest<CommonImEventMqMsg>();
        request.setEventName(PrivateRecallEventDealImpl.DEAL_NAME);
        request.setRequest(message);
        this.sendEventHandle(request);
    }
}
