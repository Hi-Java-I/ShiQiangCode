package com.drstrong.health.assistant.strategy.ai.workOrder.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.PrescriptionCustomServiceEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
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
import com.drstrong.health.assistant.strategy.ai.workOrder.IAiWorkOrderStrategy;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.workOrder.business.FollowupTrackCreateMqMsg;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Sets;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * @ClassName AiFollowupTaskWorkOrderImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/16 14:14
 */
@Slf4j
@Component("followupTrack_issuance_workOrder")
public class AiFollowupTaskWorkOrderImpl implements IAiWorkOrderStrategy {

    @Resource
    private PatientFeignPlus patientFeignPlus;
    @Resource
    private DoctorFeignPlus doctorFeignPlus;
    @Autowired
    private WorkOrderEventService workOrderEventService;
    @Resource
    private CureFeignPlus cureFeignPlus;

    @Override
    public Set<Long> createWorkOrders(AiWorkOrderCreateReq req) {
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
        List<CureReserveWorkOrderDTO> cureList = cureFeignPlus.getToConsultCureReservesByDoctorPatientAndDate(LocalDate.now().minusDays(1), req.getUcDoctorId(), req.getUcPatientId());
        if (CollectionUtils.isEmpty(cureList)) {
            return new HashSet<>();
        }
        CureReserveWorkOrderDTO dto = cureList.get(0);
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.FOLLOWUP_TRACK_CREATE_EVENT);
        FollowupTrackCreateMqMsg msg = new FollowupTrackCreateMqMsg();
        msg.setCureReserveId(dto.getCureReserveId());
        msg.setDoctorId(doctorVO.getId());
        msg.setUcDoctorId(req.getUcDoctorId());
        msg.setPatientId(patientVO.getId());
        msg.setUcPatientId(req.getUcPatientId());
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
}
