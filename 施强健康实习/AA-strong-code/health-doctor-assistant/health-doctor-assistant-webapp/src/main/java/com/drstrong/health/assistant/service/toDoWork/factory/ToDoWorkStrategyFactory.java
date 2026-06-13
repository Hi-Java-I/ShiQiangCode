package com.drstrong.health.assistant.service.toDoWork.factory;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.mq.service.Impl.privateChat.PrivateRecallEventDealImpl;
import com.drstrong.health.assistant.mq.service.Impl.privateChat.PrivateReplyEventDealImpl;
import com.drstrong.health.assistant.service.toDoWork.ToDoWorkStrategyService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.*;

/**
 * @author huangpeng
 * @description ToDoWorkStrategyContext
 * @since 2024/4/15
 */

@Service
@Slf4j
public class ToDoWorkStrategyFactory {

    private static Map<WorkOrderBusinessType, ToDoWorkStrategyService> factory = Maps.newConcurrentMap();

    public static ToDoWorkStrategyService getHandler(WorkOrderBusinessType workOrderBusinessType) {
        if (Objects.isNull(workOrderBusinessType)) {
            return null;
        }
        ToDoWorkStrategyService toDoWorkStrategyService = factory.get(workOrderBusinessType);
        if (Objects.isNull(toDoWorkStrategyService)) {
            log.warn("暂不支持该待办类型");
        }
        return toDoWorkStrategyService;
    }

    public static void registService(WorkOrderBusinessType workOrderBusinessType, ToDoWorkStrategyService toDoWorkStrategyService) {
        factory.put(workOrderBusinessType, toDoWorkStrategyService);
    }

    /**
     * 工单相应的触发事件转为工单类型
     *
     * @param eventName 工单事件
     * @return
     */
    public static WorkOrderBusinessType getBusinessTypeByCreateEventName(String eventName, Integer workOrderBusinessType) {
        log.info("invoke ToDoWorkStrategyFactory.getBusinessTypeByCreateEventName,eventName:{},workOrderBusinessType:{}", eventName, workOrderBusinessType);
        if (WorkOrderEventConstant.SIGN_FOR_FOLLOWUP_CREATE_EVENT.equals(eventName) || (WorkOrderBusinessType.SIGN_FOR.getCode().equals(workOrderBusinessType) && WorkOrderEventConstant.BIZ_COMPLETE_EVENT.equals(eventName)) || SIGN_FOR_INVALID_EVENT.equals(eventName)) {
            //签收 -- 创建、完成、失效
            return WorkOrderBusinessType.SIGN_FOR;
        } else if (WorkOrderEventConstant.REQUIRE_MEDICATION_CREATE_EVENT.equals(eventName) || (WorkOrderBusinessType.RENEWAL_APPLICATION.getCode().equals(workOrderBusinessType) && WorkOrderEventConstant.BIZ_COMPLETE_EVENT.equals(eventName))) {
            //续方 -- 创建、完成
            return WorkOrderBusinessType.RENEWAL_APPLICATION;
        } else if (WorkOrderEventConstant.PRESCRIPTION_NOT_PAY_EVENT.equals(eventName) || PRESCRIPTION_PAY_EVENT.equals(eventName) || ORDER_STATUS_CHANGE_EVENT.equals(eventName)) {
            //待购 -- 创建、完成、失效
            return WorkOrderBusinessType.TO_BE_PAY;
        } else if (WorkOrderEventConstant.OPEN_RESERVATION_CREATE_EVENT.equals(eventName) || (WorkOrderBusinessType.OPEN_RESERVATION.getCode().equals(workOrderBusinessType) && WorkOrderEventConstant.BIZ_COMPLETE_EVENT.equals(eventName))) {
            //开通预约 -- 创建、完成
            return WorkOrderBusinessType.OPEN_RESERVATION;
        } else if (WorkOrderEventConstant.TOBE_RECEIVED_CREATE_BD_EVENT.equals(eventName) || (WorkOrderBusinessType.WAIT_RECEIVE.getCode().equals(workOrderBusinessType) && WorkOrderEventConstant.BIZ_COMPLETE_EVENT.equals(eventName))) {
            //待接诊 -- 创建、完成
            return WorkOrderBusinessType.WAIT_RECEIVE;
        } else if (WorkOrderEventConstant.PRIVATE_NO_REPLY_CREAT_EVENT.equals(eventName) || PrivateReplyEventDealImpl.DEAL_NAME.equals(eventName) || PrivateRecallEventDealImpl.DEAL_NAME.equals(eventName)) {
            //私聊 -- 创建、完成、失效
            return WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT;
        } else if (WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT.equals(eventName) || SUPPLEMENT_MEDICAL_RECORD_INVALID_EVENT.equals(eventName) || (WorkOrderEventConstant.BIZ_COMPLETE_EVENT.equals(eventName))) {
            //补充诊疗记录 -- 创建、完成、失效
            return WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD;
        } else if (WorkOrderEventConstant.PRESCRIPTION_RECOM_DENIED_CREATE_EVENT.equals(eventName) || (WorkOrderEventConstant.PRESCRIPTION_RECOM_DENIED_COMPLETE_EVENT.equals(eventName))) {
            //推荐处方审核未通过 -- 创建、完成
            return WorkOrderBusinessType.PRESCRIPTION_RECOM_DENIED;
        } else if (WorkOrderEventConstant.DOCTOR_REGISTER_BD_EVENT.equals(eventName) || WorkOrderEventConstant.DOCTOR_REGISTER_COMPLETE.equals(eventName)) {
            //医生注册
            return WorkOrderBusinessType.DOCTOR_REGISTER;
        } else if (WorkOrderEventConstant.AGREEMENT_APPROVAL_CREATE_EVENT.equals(eventName) || WorkOrderEventConstant.AGREEMENT_APPROVAL_INVALID_EVENT.equals(eventName)|| WorkOrderEventConstant.AGREEMENT_APPROVAL_COMPLETE_EVENT.equals(eventName)) {
            //协定方待审核 -- 创建、失效、完成
            return WorkOrderBusinessType.AGREEMENT_APPROVAL;
        } else if (WorkOrderEventConstant.AGREEMENT_DOCTOR_FAIL_CREATE_EVENT.equals(eventName)) {
            //协定方医生审核不通过 -- 创建
            return WorkOrderBusinessType.AGREEMENT_DOCTOR_FAIL;
        } else if (WorkOrderEventConstant.PRESCRIPTION_WAIT_PURCHASE_NUM_CREATE_EVENT.equals(eventName) || WorkOrderEventConstant.PRESCRIPTION_WAIT_PURCHASE_NUM_INVALID_EVENT.equals(eventName)) {
            //处方待购数量 -- 创建、失效
            return WorkOrderBusinessType.PRESCRIPTION_WAIT_PURCHASE_NUM;
        } else if (WorkOrderEventConstant.PHONE_CONSULT_CREATE_BD_EVENT.equals(eventName) || WorkOrderEventConstant.PHONE_CONSULT_COMPLETE_EVENT.equals(eventName)) {
            //电话咨询 -- 创建、完成
            return WorkOrderBusinessType.PHONE_CONSULT;
        }
        log.warn("暂不支持该工单事件类型,eventName:{},workOrderBusinessType:{}", eventName, workOrderBusinessType);
        return null;
    }
}
