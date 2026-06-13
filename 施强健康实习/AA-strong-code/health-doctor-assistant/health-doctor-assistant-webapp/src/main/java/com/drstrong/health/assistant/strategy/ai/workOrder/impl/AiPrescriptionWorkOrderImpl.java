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
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.model.request.ai.workOrder.AiWorkOrderCreateReq;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.strategy.ai.workOrder.IAiWorkOrderStrategy;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * @ClassName AiPrescriptionWorkOrderImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/16 14:14
 */
@Slf4j
@Component("prescription_issuance_workOrder")
public class AiPrescriptionWorkOrderImpl implements IAiWorkOrderStrategy {

    @Resource
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;
    @Resource
    private RecomFeignPlus recomFeignPlus;
    @Resource
    private PatientFeignPlus patientFeignPlus;
    @Resource
    private DoctorFeignPlus doctorFeignPlus;
    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Override
    public Set<Long> createWorkOrders(AiWorkOrderCreateReq req) {
        if (Objects.isNull(req)){
            return new HashSet<>();
        }
        List<String> parentSns = recomFeignPlus.getWaitBuyParentSnByUcDoctorIdAndUcPatientId(req.getUcPatientId(), req.getUcDoctorId());
        if (CollUtil.isEmpty(parentSns)) {
            return new HashSet<>();
        }
        PrescriptionCustomServiceEventReq eventReq = new PrescriptionCustomServiceEventReq();
        HealthExtraInfo healthExtraInfo = buildExtraInfo(req.getUcPatientId(), req.getUcDoctorId(), parentSns, req.getChatSummaryId(), req.getIsComplaint());
        eventReq.setExtraInfo(healthExtraInfo);
        eventReq.setPriority(WorkOrderPriority.HIGH.getCode());
        String format = String.format(WorkOrderEventConstant.PRESCRIPTION_CUSTOM_SERVICE_PROCESS_TITLE, healthExtraInfo.getUcDoctorName(), healthExtraInfo.getUcPatientName());
        eventReq.setTitle(format);
        eventReq.setSource(WorkOrderConstant.SOURCE_SYSTEM);
        eventReq.setEventName(WorkOrderEventConstant.PRESCRIPTION_CUSTOM_SERVICE_EVENT);
        eventReq.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        eventReq.setRequestId(IdWorker.getId());
        String eventReqJsonStr = JSONUtil.toJsonStr(eventReq);
        log.info("创建健管待购工单参数,param:{}", eventReqJsonStr);
        JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle(JSONObject.parseObject(eventReqJsonStr));
        log.info("调用中台生成健管处方待购工单,result:{}", JSONUtil.toJsonStr(jsonObject));
        List<Long> workOrderIdsList = Optional.ofNullable(jsonObject.getJSONObject("data"))
                .map(obj -> obj.getJSONArray("workOrderIds"))
                .map(array -> array.toJavaList(Long.class))
                .orElse(Collections.emptyList());
        log.info("创建健管待购工单成功,workOrderIds:{}", workOrderIdsList);
        return new HashSet<>(workOrderIdsList);
    }

    private HealthExtraInfo buildExtraInfo(Long ucPatientId, Long ucDoctorId, List<String> parentSns, String chatSummaryId, Integer isComplaint) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        String parentSn = parentSns.stream().findFirst().get();
        List<PrescriptionInstanceRelationResponse> relationResponses = recomFeignPlus.listByParentSn(Sets.newHashSet(parentSn));

        PrescriptionInstanceRelationResponse relationResponse = relationResponses.stream().findFirst().get();
        PatientVO patientVo = patientFeignPlus.selectByUcUserId(ucPatientId);
        healthExtraInfo.setPatientId(patientVo.getId());
        healthExtraInfo.setUcPatientId(patientVo.getUcUserId());
        healthExtraInfo.setUcPatientName(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());
        healthExtraInfo.setIcon(patientVo.getHeadUrl());

        DoctorVO doctorVo = doctorFeignPlus.selectByUcUserId(ucDoctorId);
        healthExtraInfo.setDoctorId(doctorVo.getId());
        healthExtraInfo.setUcDoctorId(doctorVo.getUcUserId());
        healthExtraInfo.setUcDoctorName(doctorVo.getName());

        PatientGroupChatIdDTO dto = workOrderEventParent.getGroupInfo(patientVo.getUcUserId(), doctorVo.getUcUserId());
        healthExtraInfo.setDoctorPatientGroupId(dto.getGroupId());
        healthExtraInfo.setAssistantPatientGroupId(dto.getPrivateGroupId());
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        healthExtraInfo.setSerialNumber(relationResponse.getInstanceSn());
        healthExtraInfo.setParentInstanceSn(parentSn);
        healthExtraInfo.setPrescriptionId(relationResponse.getInstanceId());

        String workOrderTask = String.format(WorkOrderEventConstant.PRESCRIPTION_CUSTOM_SERVICE_PROCESS_TITLE, doctorVo.getName(), patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());
        healthExtraInfo.setWorkOrderTask(workOrderTask);
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setReminder(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());
        healthExtraInfo.setChatSummaryId(chatSummaryId);
        healthExtraInfo.setIsComplaint(isComplaint);
        return healthExtraInfo;
    }
}
