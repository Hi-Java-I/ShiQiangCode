package com.naiterui.ehp.bs.emr.mq.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.PrescriptionWaitBuyAiAgentMessage;
import com.drstrong.health.common.mq.AutoSupplementMedicalRecordMsg;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.emr.mq.service.EmrMqService;
import com.naiterui.ehp.bs.emr.remote.plus.*;
import com.naiterui.ehp.bs.emr.service.offlinecase.IPatientDiseaseService;
import com.naiterui.ehp.bs.emr.vo.offlinecase.SupplementMedicalRecordDTO;
import com.naiterui.ehp.bs.emr.vo.offlinecase.SupplementMedicalRecordVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EmrMqServiceImpl implements EmrMqService {

    @Resource
    private IPatientDiseaseService patientDiseaseService;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private AiAssistantFeignPlus aiAssistantFeignPlus;

    @Resource
    private DoctorAssistantFeignPlus doctorAssistantFeignPlus;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private ImServicePlus imServicePlus;

    @Value("${emr.auto.confirm.text:这边给您设置%s的回访提醒，到时候回访您情况。有什么问题随时可以沟通。}")
    private String autoConfirmText;

    private static final List<Integer> CURE_RESERVE_NOT_END_STATE_LIST = Lists.newArrayList(0,3,5);

    @Override
    public void autoSupplementMedicalRecord(AutoSupplementMedicalRecordMsg msg) {
        Long ucPatientId = msg.getUcPatientId();
        Long ucDoctorId = msg.getUcDoctorId();
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            log.warn("autoSupplementMedicalRecord 参数错误:{}", JSON.toJSONString(msg));
            return;
        }
        QueryWorkOrderReq queryWorkOrderReq = new QueryWorkOrderReq();
        queryWorkOrderReq.setUcPatientId(ucPatientId);
        queryWorkOrderReq.setUcDoctorId(ucDoctorId);
        queryWorkOrderReq.setBusinessType(AiSceneCodeWorkOrderTypeEnum.SUPPLEMENT_MEDICAL_RECORD_ISSUANCE.getValue());
        List<WorkOrderInfoRespDto> workOrderList = doctorAssistantFeignPlus.queryWorkOrderByDoctorAndPatient(queryWorkOrderReq);
        //查询今日是否生产过补充诊疗记录工单
        workOrderList = workOrderList.stream()
                .filter(w -> DateUtil.isSameDay(DateUtil.date(w.getCreatedOn()), new Date()))
                .collect(Collectors.toList());

        if (CollUtil.isNotEmpty(workOrderList)) {
            log.info("autoSupplementMedicalRecord 不兜底 今日已生成过工单:{}", JSON.toJSONString(workOrderList));
            return;
        }

        CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.selectCureRecently(ucPatientId, ucDoctorId);
        if (Objects.nonNull(cureReserveInfoResponse) && CURE_RESERVE_NOT_END_STATE_LIST.contains(cureReserveInfoResponse.getReserveState())) {
            log.info("存在未结束态预约单,不兜底");
            return;
        }

        PatientDiseaseDTO patientDiseaseDTO = patientDiseaseService.selectSupplementRecently(ucPatientId, ucDoctorId);
        //不存在 或者 创建时间不是今天
        if (Objects.isNull(patientDiseaseDTO) || Objects.nonNull(patientDiseaseDTO.getCreateAt()) && !DateUtil.isSameDay(patientDiseaseDTO.getCreateAt(), new Date())) {
            //以患者角色自动补充诊疗记录
            log.info("开始创建诊疗记录记录~{}", JSON.toJSONString(msg));
            PatientVO patientVO = patientFacadePlus.queryPatientByUcUserId(ucPatientId);
            if (Objects.isNull(patientVO)) {
                log.warn("autoSupplementMedicalRecord 患者不存在:{}", JSON.toJSONString(msg));
                return;
            }
            DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
            if (Objects.isNull(doctorVO)) {
                log.warn("autoSupplementMedicalRecord 医生不存在:{}", JSON.toJSONString(msg));
                return;
            }
            SupplementMedicalRecordDTO dto = buildSupplementMedicalRecordDTO(patientVO, doctorVO);
            SupplementMedicalRecordVO supplementMedicalRecordVO = patientDiseaseService.supplementMedicalRecord(dto);
            log.info("创建诊疗记录结果:{}", JSON.toJSONString(supplementMedicalRecordVO));
            //发送回访提醒
            Date reserveDate = dto.getReserveDate();
            String reserveDateStr = DateUtil.format(reserveDate, "yyyy年MM月dd日");
            PrescriptionWaitBuyAiAgentMessage message = buildPrescriptionMessage(String.format(autoConfirmText, reserveDateStr), ucPatientId, ucDoctorId, 1);
            MsgVO msgVO = imServicePlus.sendCustomMessageToGroupWithGroupIdByAIAssistant(
                    ImAdminEnum.AI_ASSISTANT.getValue(),
                    msg.getGroupId(),
                    MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType().toString(),
                    BeanUtil.beanToMap(message, false, false)
            );
            log.info("回访消息发送:{}", JSON.toJSONString(msgVO));

        } else {
            log.info("autoSupplementMedicalRecord 今日已补充过诊疗记录:{}", JSON.toJSONString(msg));
        }
    }

    private static PrescriptionWaitBuyAiAgentMessage buildPrescriptionMessage(String aiMessage, Long ucPatientId, Long ucDoctorId, Integer serviceType) {
        PrescriptionWaitBuyAiAgentMessage message = new PrescriptionWaitBuyAiAgentMessage();
        message.setUcPatientId(ucPatientId);
        message.setUcDoctorId(ucDoctorId);
        List<PrescriptionWaitBuyAiAgentMessage.ClickEvent> events = new ArrayList<>();
        // 用 description 直接匹配关键字，无需额外字段或 if else
        for (AIAgentMsgClickEventEnum eventEnum : AIAgentMsgClickEventEnum.values()) {
            // 例如 "转人工"
            String eventName = eventEnum.getEventName();
            if (StringUtils.isBlank(eventName)) {
                continue;
            }
            // 对应 AiSceneConstant 中的标记，如 "[转人工]"
            String keyword = "[" + eventName + "]";
            if (aiMessage.contains(keyword)) {
                events.add(buildClickEvent(eventEnum));
                // 这里使用 replace 而不是 replaceAll，确保精确替换方括号内的标记
                aiMessage = aiMessage.replace(keyword, StrUtil.EMPTY);
            }
        }
        message.setTextContent(StrUtil.trim(aiMessage));
        message.setToPatientEvents(events);
        message.setAgentServiceType(serviceType);
        return message;
    }

    private static PrescriptionWaitBuyAiAgentMessage.ClickEvent buildClickEvent(AIAgentMsgClickEventEnum eventEnum) {
        return PrescriptionWaitBuyAiAgentMessage.ClickEvent.builder()
                .eventName(eventEnum.getEventName())
                .type(eventEnum.getType())
                .value(eventEnum.getValue())
                .build();
    }

    private static SupplementMedicalRecordDTO buildSupplementMedicalRecordDTO(PatientVO patientVO, DoctorVO doctorVO) {
        SupplementMedicalRecordDTO dto = new SupplementMedicalRecordDTO();
        dto.setPatientId(patientVO.getId());
        dto.setDoctorId(doctorVO.getId());
        dto.setReserveEntry(3);
        //复诊日期自动设置为14天后上午8点
        LocalDateTime reserveDateTime = LocalDateTime.now()
                .plusDays(14)
                .withHour(8)
                .withMinute(0)
                .withSecond(0);
        dto.setReserveDate(Date.from(reserveDateTime.atZone(ZoneId.systemDefault()).toInstant()));
        dto.setReserveDateDetail(1);
        dto.setRevisitType(1);
        dto.setNotNeedReserve(Boolean.FALSE);
        dto.setModifyReserveDateFlag(0);
        dto.setDiagnosisList(Lists.newArrayList());
        dto.setNoMedication(1);
        dto.setPatientPermission(0);
        dto.setDoctorAssistantPermission(1);
        dto.setAssistPermission(1);
        dto.setUcUserId(patientVO.getUcUserId());
        dto.setUserRole(AccountTypeEnum.PATIENT.getValue());
        dto.setSourceFlagAi(1);
        return dto;
    }
}
