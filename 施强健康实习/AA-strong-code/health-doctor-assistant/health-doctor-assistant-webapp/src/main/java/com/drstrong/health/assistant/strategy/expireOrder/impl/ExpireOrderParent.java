package com.drstrong.health.assistant.strategy.expireOrder.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.constants.WorkOrderConstant;
import com.drstrong.health.assistant.dao.DaWorkOrderDao;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.model.request.ExpireOrderRequest;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.imapi.api.ImServiceApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2022/2/11
 */
@Slf4j
public class ExpireOrderParent {

    @Autowired
    private DaWorkOrderDao daWorkOrderDao;

    @Autowired
    private ImServiceApi imServiceApi;
    private static final List<Integer> CAN_BE_EXPIRE_STATUS_LIST = Arrays.asList(WorkOrderConstant.ORDER_STATUS_WAIT_ALLOCATE, WorkOrderConstant.ORDER_STATUS_WAIT_HANDLE);

    private static final List<String> CAN_BE_EXPIRE_EVENT_LIST = Arrays.asList(EventIdConstant.PAYMENT_CONSULT_DOCTOR_REFUSE, EventIdConstant.FREE_CONSULT_DOCTOR_REFUSE);

    public Result<Void> expireOneOrder(ExpireOrderRequest request) {
        //根据工单规则查询是否存在对应需要失效的工单
        Wrapper<DaWorkOrderEntity> quaryWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                .eq(DaWorkOrderEntity::getBusinessId, request.getBusinessId())
                .eq(DaWorkOrderEntity::getDoctorId, request.getDoctorId())
                .eq(DaWorkOrderEntity::getPatientId, request.getPatientId())
                .eq(DaWorkOrderEntity::getEventId, request.getEventId())
                .in(DaWorkOrderEntity::getOrderStatus, CAN_BE_EXPIRE_STATUS_LIST);
        List<DaWorkOrderEntity> orderList = daWorkOrderDao.selectList(quaryWrapper);

        if (orderList.isEmpty()) {
            log.info("根据businessId:{},doctorId:{},patientId:{},eventId:{}未查询到符合条件的工单", request.getBusinessId(), request.getDoctorId(), request.getPatientId(), request.getEventId());
            return Result.failed("未查询到此类工单");
        } else {
            List<Long> orderNoList = orderList.stream().map(DaWorkOrderEntity::getId).collect(Collectors.toList());
            log.info("id为{}的工单置为失效状态", orderNoList);
            Wrapper<DaWorkOrderEntity> orderUpdateWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                        .eq(DaWorkOrderEntity::getBusinessId, request.getBusinessId())
                        .eq(DaWorkOrderEntity::getDoctorId, request.getDoctorId())
                        .eq(DaWorkOrderEntity::getPatientId, request.getPatientId())
                        .eq(DaWorkOrderEntity::getEventId, request.getEventId())
                        .in(DaWorkOrderEntity::getOrderStatus, CAN_BE_EXPIRE_STATUS_LIST)
                        .set(DaWorkOrderEntity::getOrderStatus, WorkOrderConstant.ORDER_STATUS_INVALID)
                        .set(DaWorkOrderEntity::getManageExpireTime, new Date());
            daWorkOrderDao.update(null, orderUpdateWrapper);
            orderList.stream().forEach(e->{
                Map<String,Object> content = new HashMap<>();
                content.put("ucAssistantId",e.getUcAssistantId());
                imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), e.getUcAssistantId(), MsgTypeEnum.ASSISTANT_WORK_ALLOCATION.getBusinessType()+"",content);

            });
        }
        return Result.success();
    }

    public Result<Void> expirOneTypeOrder(ExpireOrderRequest request) {
        //根据工单规则查询是否存在对应需要失效的工单
        Wrapper<DaWorkOrderEntity> quaryWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                    .eq(DaWorkOrderEntity::getDoctorId, request.getDoctorId())
                    .eq(DaWorkOrderEntity::getPatientId, request.getPatientId())
                    .in(DaWorkOrderEntity::getEventId, CAN_BE_EXPIRE_EVENT_LIST)
                    .in(DaWorkOrderEntity::getOrderStatus, CAN_BE_EXPIRE_STATUS_LIST);
        List<DaWorkOrderEntity> orderList = daWorkOrderDao.selectList(quaryWrapper);
        if (orderList.isEmpty()) {
            log.info("根据doctorId:{},patientId:{},eventId:{}未查询到符合条件的工单", request.getDoctorId(), request.getPatientId(), request.getEventId());
            return Result.failed("未查询到此类工单");
        } else {
            List orderNoList = orderList.stream().map(DaWorkOrderEntity::getId).collect(Collectors.toList());
            log.info("id为{}的工单置为失效状态", orderNoList);
            Wrapper<DaWorkOrderEntity> orderUpdateWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                        .eq(DaWorkOrderEntity::getDoctorId, request.getDoctorId())
                        .eq(DaWorkOrderEntity::getPatientId, request.getPatientId())
                        .in(DaWorkOrderEntity::getEventId, CAN_BE_EXPIRE_EVENT_LIST)
                        .in(DaWorkOrderEntity::getOrderStatus, CAN_BE_EXPIRE_STATUS_LIST)
                        .set(DaWorkOrderEntity::getOrderStatus, WorkOrderConstant.ORDER_STATUS_INVALID)
                        .set(DaWorkOrderEntity::getManageExpireTime, new Date());
            daWorkOrderDao.update(null, orderUpdateWrapper);
            orderList.stream().forEach(e->{
                Map<String,Object> content = new HashMap<>();
                content.put("ucAssistantId",e.getUcAssistantId());
                imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), e.getUcAssistantId(), MsgTypeEnum.ASSISTANT_WORK_ALLOCATION.getBusinessType()+"",content);

            });
        }
        return Result.success();
    }

}
