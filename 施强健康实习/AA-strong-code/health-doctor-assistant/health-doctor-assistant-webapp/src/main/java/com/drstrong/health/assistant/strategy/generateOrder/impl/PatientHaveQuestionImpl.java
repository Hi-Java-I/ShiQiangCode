package com.drstrong.health.assistant.strategy.generateOrder.impl;

import com.drstrong.health.assistant.constants.WorkOrderConstant;
import com.drstrong.health.assistant.dao.*;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.redis.utils.RedissLockUtil;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * @author liping
 * @since 2022/1/21
 */
@Slf4j
@Component("PatientHaveQuestionGenerateOrder")
public class PatientHaveQuestionImpl extends GenerateOrderParent implements IGenerateOrderStrategy {

    @Autowired
    private DaWorkOrderDao daWorkOrderDao;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    /**
     * 患者在单聊群中主动有提问
     * 没有医生id，所以不校验白名单
     * @param request
     * @return
     */
    @Override
    public Result<Void> generateOrder(GenerateOrderRequest request) {
        //患者在单聊群中主动有提问生成工单没有医生id不校验白名单
        if (super.checkEventUsable(request)) {
            log.warn("根据事件规则id:[{}]查询不到对应启用的事件规则", request.getEventId());
            return Result.failed("未查询到对应启用的事件规则");
        }

        //获取否存在工单
        DaWorkOrderEntity order = super.getWorkOrder(request);
        if (order != null) {
            log.warn("同类工单已存在:[{}]", order);
            return Result.failed("同类工单已存在");
        }

        //创建工单
        DaWorkOrderEntity daWorkOrder = new DaWorkOrderEntity();
        daWorkOrder.setOrderStatus(WorkOrderConstant.ORDER_STATUS_WAIT_ALLOCATE);
        daWorkOrder.setBusinessId(request.getBusinessId());
        daWorkOrder.setPatientId(request.getPatientId());
        daWorkOrder.setEventId(request.getEventId());
        daWorkOrder.setDoctorId(request.getDoctorId());
        daWorkOrder.setUcDoctorId(request.getUcDoctorId());
        daWorkOrder.setPriority(request.getPriority());
        //查询对应ucid
        if (request.getPatientId() != null) {
            Result<PatientVO> result = patientFacade.selectById(request.getPatientId());
            if (result != null && result.getData() != null) {
                daWorkOrder.setUcPatientId(result.getData().getUcUserId());
                daWorkOrder.setPatientName(result.getData().getName());
                daWorkOrder.setPatientNickName(result.getData().getNickName());
            }
        }else if (request.getUcPatientId() != null) {
            Result<PatientVO> result = patientFacade.selectByUcUserId(request.getUcPatientId());
            if (result != null && result.getData() != null) {
                daWorkOrder.setPatientId(result.getData().getId());
                daWorkOrder.setPatientName(result.getData().getName());
                daWorkOrder.setPatientNickName(result.getData().getNickName());
            }
        }
        if (request.getDoctorId() != null) {
            Result<DoctorVO> result = doctorFacade.selectById(request.getDoctorId());
            if (result != null && result.getData() != null) {
                daWorkOrder.setUcDoctorId(result.getData().getUcUserId());
                daWorkOrder.setDoctorName(result.getData().getName());
            }
        }
        if (request.getBusinessExtend() != null) {
            daWorkOrder.setBusinessExtend(request.getBusinessExtend());
        }
        if (request.getDoctorPatientGroupId() != null) {
            daWorkOrder.setAssistantPatientGroupId(request.getDoctorPatientGroupId());
        }
        if (request.getAssistantPatientGroupId() != null) {
            daWorkOrder.setAssistantPatientGroupId(request.getAssistantPatientGroupId());
        }

        String lockKey = "generate:order:" + request.getEventId() + "_" + request.getBusinessId() + "_" + request.getDoctorId()  + "_" + request.getPatientId();
        if (RedissLockUtil.tryLock(lockKey, 0, 3)) {
            daWorkOrderDao.insert(daWorkOrder);
        }

        return Result.success();
    }

}
