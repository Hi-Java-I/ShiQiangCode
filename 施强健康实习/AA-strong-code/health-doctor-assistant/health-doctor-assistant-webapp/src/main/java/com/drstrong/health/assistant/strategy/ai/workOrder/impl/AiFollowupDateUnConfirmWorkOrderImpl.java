package com.drstrong.health.assistant.strategy.ai.workOrder.impl;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.enums.ReserveStateEnum;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.model.request.ai.workOrder.AiWorkOrderCreateReq;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.assistant.strategy.ai.workOrder.IAiWorkOrderStrategy;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import com.drstrong.health.common.mq.workOrder.business.FollowupDateDisagreeOrUnConfirmCreateMqMsg;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;

/**
 * @author liuyi
 */
@Slf4j
@Component("followupDateUnConfirm_issuance_workOrder")
public class AiFollowupDateUnConfirmWorkOrderImpl implements IAiWorkOrderStrategy {

    @Resource
    private PatientFeignPlus patientFeignPlus;
    @Resource
    private DoctorFeignPlus doctorFeignPlus;
    @Autowired
    private WorkOrderEventService workOrderEventService;
    @Resource
    private CureFeignPlus cureFeignPlus;
    @Autowired
    private IWorkOrderService workOrderService;

    @Override
    public Set<Long> createWorkOrders(AiWorkOrderCreateReq req) {
        log.info("AiFollowupDateUnConfirmWorkOrderImpl【开始创建复诊日期未确认工单】:{}", JSONObject.toJSONString(req));
        if (Objects.isNull(req)) {
            return new HashSet<>();
        }
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(req.getUcPatientId());
        if (Objects.isNull(patientVO)) {
            return new HashSet<>();
        }
        DoctorVO doctorVO = doctorFeignPlus.selectByUcUserId(req.getUcDoctorId());
        if (Objects.isNull(doctorVO)) {
            return new HashSet<>();
        }
        CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.selectCureRecently(req.getUcPatientId(), req.getUcDoctorId());
        if (Objects.isNull(cureReserveInfoResponse)) {
            log.info("AiFollowupDateUnConfirmWorkOrderImpl【未查询到预约单】");
            return new HashSet<>();
        }
        //是否未确认
        if (!Objects.equals(cureReserveInfoResponse.getReserveState(), CureReserveConstant.RESERVE_STATE_PATIENT)) {
            log.info("AiFollowupDateUnConfirmWorkOrderImpl【预约单状态非待患者确认】");
            return new HashSet<>();
        }
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.FOLLOWUP_DATE_UNCONFIRM_CREATE_EVENT);
        FollowupDateDisagreeOrUnConfirmCreateMqMsg msg = new FollowupDateDisagreeOrUnConfirmCreateMqMsg();
        msg.setCureReserveId(cureReserveInfoResponse.getReserveId());
        msg.setDoctorId(cureReserveInfoResponse.getDoctorId());
        msg.setUcDoctorId(cureReserveInfoResponse.getUcDoctorId());
        msg.setPatientId(cureReserveInfoResponse.getPatientId());
        msg.setUcPatientId(cureReserveInfoResponse.getUcPatientId());
        msg.setAccountType(judgeNeedConfirmRole(cureReserveInfoResponse));
        msg.setChatSummaryId(req.getChatSummaryId());
        msg.setIsComplaint(req.getIsComplaint());
        request.setRequest(msg);
        String workOrderId = workOrderEventService.sendEventHandle(request);
        if (StringUtil.isBlank(workOrderId)) {
            return new HashSet<>();
        }
        Set<Long> workOrderIdSet = new HashSet<>();
        workOrderIdSet.add(Long.valueOf(workOrderId));
        return workOrderIdSet;
    }

    /**
     * 根据预约单判断需要确认的角色
     *
     * @return
     */
    public Integer judgeNeedConfirmRole(CureReserveInfoResponse cureReserveInfoResponse) {
        if (Objects.equals(cureReserveInfoResponse.getReserveState(), ReserveStateEnum.TO_BE_CONTACTED.getValue())) {
            return AccountTypeEnum.DOCTOR.getValue();
        } else if (Objects.equals(cureReserveInfoResponse.getReserveState(), ReserveStateEnum.MODIFY.getValue())) {
            return AccountTypeEnum.PATIENT.getValue();
        } else {
            return -1;
        }
    }
}
