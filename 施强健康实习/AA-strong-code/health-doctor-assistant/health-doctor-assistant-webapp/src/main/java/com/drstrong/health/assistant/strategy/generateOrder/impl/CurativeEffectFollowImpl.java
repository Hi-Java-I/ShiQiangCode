package com.drstrong.health.assistant.strategy.generateOrder.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderConstant;
import com.drstrong.health.assistant.dao.DaWorkOrderDao;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2022/2/11
 */
@Slf4j
@Component("CurativeEffectFollowGenerateOrder")
public class CurativeEffectFollowImpl extends GenerateOrderParent implements IGenerateOrderStrategy {

    @Autowired
    private MqMessageHandler mqMessageHandler;

    // @Value("${rocketmq.doctor_assistant.topic.topId_doctor_assistant_work_order}")
    @Value("${rocketmq.doctor.assistant.topic}")
    private String topIdDoctorAssistantWorkOrder;

    @Value("${rocketmq.doctor_assistant.tag.tagId_work_order_expire}")
    private String tagIdWorkOrderExpire;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private DaWorkOrderDao daWorkOrderDao;

    private static final List<Integer> CAN_BE_EXPIRE_STATUS_LIST = Arrays.asList(WorkOrderConstant.ORDER_STATUS_WAIT_ALLOCATE, WorkOrderConstant.ORDER_STATUS_WAIT_HANDLE);
    @Override
    @Transactional
    public Result<Void> generateOrder(GenerateOrderRequest request) {

        // 非线下处方  且  不在白名单内  return 不处理
//        if (!request.getBusinessId().startsWith(DoctorAssistantConstant.OFFLINE_PRES_PREF) && checkDoctorWhiteListByEvent(request.getDoctorId(), request.getEventId())) {
//            if(!checkDoctorBinding(request.getDoctorId())){
//                String message = "非线下处方,且不在白名单内&未绑定销售或可用销售医助: not in white list and not offline prescription, return.用药结束, doctorId="
//                        + request.getDoctorId() + ",businessId=" + request.getBusinessId();
//                log.warn(message);
//                return Result.failed(message);
//            }
//        }

        if(!checkActivityFlagAndSend(request.getBusinessId())){
            return Result.failed("临观相关才能生成该工单");
        }

        if (checkEventUsable(request)) {
            log.warn("根据事件规则id:[{}]查询不到对应启用的事件规则", request.getEventId());
            return Result.failed("未查询到对应启用的事件规则");
        }

        //获取否存在工单
        DaWorkOrderEntity order = getWorkOrder(request);
        if (order != null) {
            log.warn("同类工单已存在:[{}]", order);
            return Result.failed("同类工单已存在");
        }

        //根据工单规则查询是否存在对应需要失效的工单
        Wrapper<DaWorkOrderEntity> quaryWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                .eq(DaWorkOrderEntity::getBusinessId, request.getBusinessId())
                .eq(DaWorkOrderEntity::getDoctorId, request.getDoctorId())
                .eq(DaWorkOrderEntity::getPatientId, request.getPatientId())
                .in(DaWorkOrderEntity::getOrderStatus, CAN_BE_EXPIRE_STATUS_LIST);
        List<DaWorkOrderEntity> orderList = daWorkOrderDao.selectList(quaryWrapper);
        //作废之前的工单
        if (!orderList.isEmpty()) {
            List<Long> orderNoList = orderList.stream().map(DaWorkOrderEntity::getId).collect(Collectors.toList());
            log.info("id为{}的工单置为失效状态", orderNoList);
            Wrapper<DaWorkOrderEntity> orderUpdateWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                    .eq(DaWorkOrderEntity::getBusinessId, request.getBusinessId())
                    .eq(DaWorkOrderEntity::getDoctorId, request.getDoctorId())
                    .eq(DaWorkOrderEntity::getPatientId, request.getPatientId())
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

        //用药结束需要发送用药结束工单
        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.REFUND_TO_CONFIRMED)
                .businessId(request.getBusinessId()).build();
        workOrderMqMsg.setDoctorId(request.getDoctorId());
        workOrderMqMsg.setPatientId(request.getPatientId());
        mqMessageHandler.sendMsg(topIdDoctorAssistantWorkOrder, tagIdWorkOrderExpire, workOrderMqMsg);
        log.info("生成售后取消作废工单：{}", workOrderMqMsg);
        Long orderId = createOrder(request).getId();
        //会调 随访计划状态及流程状态
        followupServiceApi.updateStatus(orderId.toString() ,Long.valueOf(request.getAlternateField()));
        return Result.success();
    }
}
