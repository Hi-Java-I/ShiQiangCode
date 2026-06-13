package com.drstrong.health.assistant.mq.service.Impl.requireMedication;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.RefundCreateEventReq;
import cn.strong.letao.work.order.model.request.create.RenewalApplicationCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.RequireMedicationWorkOrderMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.REQUIRE_MEDICATION_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

@Slf4j
@Component(REQUIRE_MEDICATION_CREATE_EVENT+WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class RequireMedicationCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Resource
    private RecomFeignPlus recomFeignPlus;
    @Value("${requireMedication.newRecommend.complete.workOrder.expirationTime:48}")
    private Integer expirationTime;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        RequireMedicationWorkOrderMsg msg =  new ObjectMapper().convertValue(request.getRequest(), RequireMedicationWorkOrderMsg.class);
        BsUserInfoVO bdVo = workOrderEventParent.getBdUserInfoByOldDoctorId(msg.getDoctorId());
        RenewalApplicationCreateEventReq req = new RenewalApplicationCreateEventReq();
        if (bdVo == null) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setTitle(WorkOrderBusinessType.RENEWAL_APPLICATION.getName());
        HealthExtraInfo healthExtraInfo = buildExtraInfo(msg, bdVo);
        req.setExtraInfo(healthExtraInfo);
        req.setBelongUserErpSn(bdVo.getErpId());
        req.setSource(WorkOrderConstant.SOURCE_PERSON);
        req.setPriority(WorkOrderPriority.HIGH.getCode());
        putCacheForWorkOrderComplete(healthExtraInfo.getUcPatientId(),healthExtraInfo.getUcDoctorId());
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo buildExtraInfo(RequireMedicationWorkOrderMsg message, BsUserInfoVO bdVo) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        // 患者信息
        PatientVO patientVo = workOrderEventParent.getPatientInfoById(message.getPatientId());
        healthExtraInfo.setPatientId(message.getPatientId());
        healthExtraInfo.setUcPatientId(patientVo.getUcUserId());
        healthExtraInfo.setIcon(patientVo.getHeadUrl());
        String patientName = patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName();
        healthExtraInfo.setUcPatientName(patientName);
        // BD信息
        healthExtraInfo.setUcBDId(bdVo.getUcUserId());
        healthExtraInfo.setUcBDName(bdVo.getUserName());
        // 医生信息
        DoctorVO doctorVo = workOrderEventParent.getDoctorInfoById(message.getDoctorId());
        healthExtraInfo.setDoctorId(message.getDoctorId());
        healthExtraInfo.setUcDoctorId(doctorVo.getUcUserId());
        healthExtraInfo.setUcDoctorName(doctorVo.getName());
        //群组信息
        PatientGroupChatIdDTO dto = workOrderEventParent.getGroupInfo(patientVo.getUcUserId(), doctorVo.getUcUserId());
        healthExtraInfo.setDoctorPatientGroupId(dto.getGroupId());
        healthExtraInfo.setAssistantPatientGroupId(dto.getPrivateGroupId());
        // 转交标识
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        // 插入续方ID
        healthExtraInfo.setMedicationRequireId(message.getMedicationRequireId());
        healthExtraInfo.setSerialNumber(message.getSerialNumber());
        healthExtraInfo.setParentInstanceSn(message.getParentInstanceSn());
        if (Objects.nonNull(message.getBacklogType()) && message.getBacklogType() == 1) {
            //续方库存不足文案
            healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.STOCK_NOT_ENOUGH_TASK, patientName, formatDrugNames(message.getSkuNames()), doctorVo.getName()));
        } else {
            // 工单任务文案
            healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.RENEWAL_APPLICATION_TASK, patientName));
        }
        // 提醒人
        healthExtraInfo.setReminderType(AccountTypeEnum.ASSISTANT.getValue());
        healthExtraInfo.setReminder(bdVo.getUserName());
        return healthExtraInfo;
    }

    private String formatDrugNames(List<String> drugs) {
        if (drugs == null || drugs.isEmpty()) {
            return "";
        }
        return drugs.stream()
                .map(drug -> "（" + drug + "）")
                .collect(Collectors.joining("、"));
    }


    private void putCacheForWorkOrderComplete(Long ucPatientId, Long ucDoctorId){
        String redisKey = RedisKeyGenerator.genNewRecommendRequireRecommendWorkOrder(ucPatientId,ucDoctorId);
        log.info("putCacheForWorkOrderComplete redisKey:{}",redisKey);
        ValueOperations<String, String> valueOps = redisTemplate.opsForValue();
        if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
            redisTemplate.expire(redisKey, expirationTime, TimeUnit.HOURS);
        } else {
            valueOps.set(redisKey, LocalDateTime.now().toString(), expirationTime, TimeUnit.HOURS);
        }
    }

}
