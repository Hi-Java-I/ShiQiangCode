package com.naiterui.ehp.bs.recommend.handler;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.enums.BacklogTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.recommend.bean.AdvanceMedicalRecord;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRequire;
import com.naiterui.ehp.bs.recommend.dto.ScaleCenterAdvanceMedicalRecordDTO;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

@Slf4j
@Service
public class BacklogHandler {

    @Value("${health.cure.rocketmq.topic.backlog}")
    private String backlogTopic;

    @Autowired
    private PatientFacade patientFacade;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Value("${pre.prescriptionWaitAudit.invalid.delay.hours:72}")
    private Long prePrescriptionWaitAuditInvalidDelayHours;

    /**
     * 续方待办失效小时数
     */
    @Value("${xufang.backlog.invalid.delay.hours:168}")
    //public final static int XUFANG_BACKLOG_EXPIRE_HOURS = 168;
    private Long xufangBacklogInvalidDelayHours;


    /**
     * 生成医生的【患者申请续方】待办
     * 触发条件：患者申请续方时
     *
     * @param medicationRequireId 续方申请id
     * @param medicationRecom     原处方信息
     */
    public boolean generatePatientApplyXuFangBacklog(Long medicationRequireId, MedicationRecom medicationRecom, Boolean isAutoRequire) {
        boolean result = false;
        try {
            BacklogMqMsg backlogMqMsg = medicationRecom2BacklogMqMsg(medicationRequireId, medicationRecom, isAutoRequire);
            // 生成和关闭代办使用的同一个topic，用消息体中的字段区分这两个场景
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.PATIENT_APPLY_XUFANG_GENERATE.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);
            result = true;
        } catch (Exception e) {
            log.error("生成医生续方待办异常，medicationRequireId={}，medicationRecom={}", medicationRequireId, medicationRecom, e);
        }
        return result;
    }

    public boolean generateHealthPatientApplyXuFangBacklog(MedicationRequire againRequire, Boolean isAutoRequire) {
        boolean result = false;
        try {
            BacklogMqMsg backlogMqMsg = againRequire2BacklogMqMsg(againRequire, isAutoRequire);
            // 生成和关闭代办使用的同一个topic，用消息体中的字段区分这两个场景
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.PATIENT_APPLY_XUFANG_GENERATE.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);
            result = true;
        } catch (Exception e) {
            log.error("生成医生续方待办异常(单健康辅助方)，againRequire={}", againRequire, e);
        }
        return result;
    }

    /**
     * 关闭医生的【患者申请续方】待办
     * 触发条件：医生处理完后，暂停用药/同意续方
     *
     * @param businessId
     */
    public void closePatientApplyXuFangBacklog(Long businessId) {
        try {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg();
            backlogMqMsg.setBusinessId(businessId);
            // 生成和关闭代办使用的同一个topic，用消息体中的字段区分这两个场景
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.PATIENT_APPLY_XUFANG_CLOSE.getValue());
            // 用来选择策略类
            backlogMqMsg.setBacklogType(BacklogTypeEnum.PATIENT_APPLY_XUFANG.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);
        } catch (Exception e) {
            log.error("关闭医生续方待办异常，businessId={}", businessId, e);
        }
    }

    /**
     * 自动失效【患者申请续方】待办
     * 触发条件：医生超时未处理续方待办
     *
     * @param businessId
     */
    public void expirePatientApplyXuFangBacklog(Long businessId) {
        try {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg();
            backlogMqMsg.setBusinessId(businessId);
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.PATIENT_APPLY_XUFANG_EXPIRE.getValue());
            // 用来选择策略类
            backlogMqMsg.setBacklogType(BacklogTypeEnum.PATIENT_APPLY_XUFANG.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);
        } catch (Exception e) {
            log.error("自动失效医生续方待办异常，businessId={}", businessId, e);
        }
    }

    private BacklogMqMsg medicationRecom2BacklogMqMsg(Long medicationRequireId, MedicationRecom medicationRecom, Boolean isAutoRequire) {
        Long medicationRecomId = medicationRecom.getId();
        Long ucDoctorId = medicationRecom.getUcDoctorId();
        Long doctorId = medicationRecom.getDoctorId();
        Long ucPatientId = medicationRecom.getUcPatientId();
        Long patientId = medicationRecom.getPatientId();

        return new BacklogMqMsg()
                .setOwnerId(doctorId)
                .setUcOwnerId(ucDoctorId)
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBacklogType(BacklogTypeEnum.PATIENT_APPLY_XUFANG.getValue())
                .setBusinessType(BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue())
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getDesc())
                .setBacklogContent(getDoctorAcceptConsultBacklogContent(patientId, ucPatientId))
                // 使用续方申请的id作为待办表的业务id
                .setBusinessId(medicationRequireId)
                .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                .setBacklogToUserId(ucPatientId)
                // 备注字段存储原处方的id
                .setRemark(Objects.nonNull(medicationRecomId) ? medicationRecomId.toString() : StrUtil.EMPTY)
                .setExpiredTime(DateUtils.addHours(new Date(), xufangBacklogInvalidDelayHours.intValue()))
                .setRemindTime(DateUtils.addHours(new Date(), xufangBacklogInvalidDelayHours.intValue()))
                .setCreatedByIdentity(UserTypeEnum.PATIENT.getValue())
                .setCreatedBy(ucPatientId)
                .setChangedBy(ucPatientId)
                //自动续方
                .setIsAutoRequire(isAutoRequire);
    }

    private BacklogMqMsg againRequire2BacklogMqMsg(MedicationRequire againRequire, Boolean isAutoRequire) {
        Long ucDoctorId = againRequire.getUcDoctorId();
        Long doctorId = againRequire.getDoctorId();
        Long ucPatientId = againRequire.getUcPatientId();
        Long patientId = againRequire.getPatientId();

        return new BacklogMqMsg()
                .setOwnerId(doctorId)
                .setUcOwnerId(ucDoctorId)
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBacklogType(BacklogTypeEnum.PATIENT_APPLY_XUFANG.getValue())
                .setBusinessType(BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue())
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getDesc())
                .setBacklogContent(getDoctorAcceptConsultBacklogContent(patientId, ucPatientId))
                // 使用续方申请的id作为待办表的业务id
                .setBusinessId(againRequire.getId())
                .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                .setBacklogToUserId(ucPatientId)
                .setExpiredTime(DateUtils.addHours(new Date(), xufangBacklogInvalidDelayHours.intValue()))
                .setRemindTime(DateUtils.addHours(new Date(), xufangBacklogInvalidDelayHours.intValue()))
                .setCreatedByIdentity(UserTypeEnum.PATIENT.getValue())
                .setCreatedBy(ucPatientId)
                .setChangedBy(ucPatientId)
                //自动续方
                .setIsAutoRequire(isAutoRequire);
    }

    private String getDoctorAcceptConsultBacklogContent(Long patientId, Long ucPatientId) {
        Result<PatientVO> patientVOResult = patientFacade.selectById(patientId);
        if (Objects.isNull(patientVOResult) || !patientVOResult.isSuccess()) {
            return ucPatientId + "";
        }
        PatientVO patientVO = patientVOResult.getData();
        if (Objects.isNull(patientVO)) {
            return ucPatientId + "";
        }
        String patientName = StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName();
        return String.format(BacklogConstant.BACKLOG_CONTENT_XUFANG, patientName);
    }

    /**
     * 生成医生的预病历待办
     */
    public void generateAdvanceMedicalRecordBacklog(Long advanceMedicalRecordId, BdAccompanyQueryRes bdAccompanyQueryRes) {
        try {
            DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(bdAccompanyQueryRes.getDoctorId());
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                    .setOwnerId(bdAccompanyQueryRes.getDoctorId())
                    .setUcOwnerId(doctorVO.getUcUserId())
                    .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                    .setBacklogType(BacklogTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setBusinessType(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                    .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                    .setBacklogTitle(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getDesc())
                    .setBacklogContent(String.format(BacklogConstant.ADVANCE_MEDICAL_RECORD_CONTENT, bdAccompanyQueryRes.getPatientName()))
                    // 使用续方申请的id作为待办表的业务id
                    .setBusinessId(advanceMedicalRecordId)
                    .setRemark(bdAccompanyQueryRes.getId().toString())
                    .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                    .setBacklogToUserId(bdAccompanyQueryRes.getPatientUcUserId())
                    .setExpiredTime(DateUtils.addHours(new Date(), prePrescriptionWaitAuditInvalidDelayHours.intValue()))
                    .setRemindTime(DateUtils.addHours(new Date(), prePrescriptionWaitAuditInvalidDelayHours.intValue()))
                    .setCreatedBy(bdAccompanyQueryRes.getBdUcUserId())
                    .setCreatedByIdentity(UserTypeEnum.ASSISTANT.getValue())
                    .setChangedBy(bdAccompanyQueryRes.getBdUcUserId());
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.PRE_PRESCRIPTION_WAIT_AUDIT_GENERATE.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);

            //待办失效延迟MQ
            BacklogMqMsg backlogInvalidMqMsg = new BacklogMqMsg()
                    .setBusinessType(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setBusinessId(advanceMedicalRecordId)
                    .setBacklogType(BacklogTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setBacklogOperation(BacklogOperationEnum.PRE_PRESCRIPTION_WAIT_AUDIT_INVALID.getValue());
            mqMessageHandler.sendSelfDefineDelayMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, prePrescriptionWaitAuditInvalidDelayHours * 60 * 60, backlogInvalidMqMsg);
        } catch (Exception e) {
            log.error("生成预病历待办异常，advanceMedicalRecordId={}", advanceMedicalRecordId, e);
        }
    }

    /**
     * 生成医生的预病历待办，状态为已处理
     */
    public void generateAdvanceMedicalRecordBacklogAsDone(AdvanceMedicalRecord advanceMedicalRecord, BdAccompanyQueryRes bdAccompanyQueryRes) {
        try {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                    .setOwnerId(bdAccompanyQueryRes.getDoctorId())
                    .setUcOwnerId(advanceMedicalRecord.getUcDoctorId())
                    .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                    .setBacklogType(BacklogTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setBusinessType(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                    .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                    .setBacklogTitle(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getDesc())
                    .setBacklogContent(String.format(BacklogConstant.ADVANCE_MEDICAL_RECORD_CONTENT, bdAccompanyQueryRes.getPatientName()))
                    .setBusinessId(advanceMedicalRecord.getId())
                    .setRemark(bdAccompanyQueryRes.getId().toString())
                    .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                    .setBacklogToUserId(bdAccompanyQueryRes.getPatientUcUserId())
                    .setExpiredTime(DateUtils.addHours(new Date(), prePrescriptionWaitAuditInvalidDelayHours.intValue()))
                    .setRemindTime(DateUtils.addHours(new Date(), prePrescriptionWaitAuditInvalidDelayHours.intValue()))
                    .setCreatedBy(bdAccompanyQueryRes.getBdUcUserId())
                    .setCreatedByIdentity(UserTypeEnum.ASSISTANT.getValue())
                    .setChangedBy(bdAccompanyQueryRes.getBdUcUserId());
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.PRE_PRESCRIPTION_WAIT_AUDIT_GENERATE_AS_DONE.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);
        } catch (Exception e) {
            log.error("生成已完成的预病历待办异常，advanceMedicalRecordId={}", advanceMedicalRecord.getId(), e);
        }
    }

    /**
     * 取消医生的预病历待办
     */
    public void completeAdvanceMedicalRecordBacklog(Long advanceMedicalRecordId) {
        try {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                    .setBusinessType(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setBusinessId(advanceMedicalRecordId)
                    .setBacklogType(BacklogTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setBacklogOperation(BacklogOperationEnum.PRE_PRESCRIPTION_WAIT_AUDIT_CLOSE.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);
        } catch (Exception e) {
            log.error("取消预病历待办异常，advanceMedicalRecordId={}", advanceMedicalRecordId, e);
        }
    }

    /**
     * 生成医生的量表测评预病历待办
     *
     * @param advanceMedicalRecordId
     * @param doctorVO
     * @param dto
     */
    public void generateScaleCenterAdvanceMedicalRecordBacklog(Long advanceMedicalRecordId, DoctorVO doctorVO, ScaleCenterAdvanceMedicalRecordDTO dto) {
        try {
            PatientVO patientVO = patientFacadePlus.selectById(dto.getPatientId());
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                    .setOwnerId(doctorVO.getId())
                    .setUcOwnerId(doctorVO.getUcUserId())
                    .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                    .setBacklogType(BacklogTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setBusinessType(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                    .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                    .setBacklogTitle(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getDesc())
                    .setBacklogContent(String.format(BacklogConstant.ADVANCE_MEDICAL_RECORD_CONTENT, dto.getPatientName()))
                    // 使用预病历id作为待办表的业务id
                    .setBusinessId(advanceMedicalRecordId)
                    // 存储对应的量表测评结果ID
                    .setRemark(dto.getScaleResultId().toString())
                    .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                    .setBacklogToUserId(patientVO.getUcUserId())
                    .setExpiredTime(DateUtils.addHours(new Date(), prePrescriptionWaitAuditInvalidDelayHours.intValue()))
                    .setRemindTime(DateUtils.addHours(new Date(), prePrescriptionWaitAuditInvalidDelayHours.intValue()))
                    .setCreatedBy(patientVO.getUcUserId())
                    .setCreatedByIdentity(UserTypeEnum.PATIENT.getValue())
                    .setChangedBy(patientVO.getUcUserId());
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.PRE_PRESCRIPTION_WAIT_AUDIT_GENERATE.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);

            //待办失效延迟MQ
            BacklogMqMsg backlogInvalidMqMsg = new BacklogMqMsg()
                    .setBusinessType(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setBusinessId(advanceMedicalRecordId)
                    .setBacklogType(BacklogTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .setBacklogOperation(BacklogOperationEnum.PRE_PRESCRIPTION_WAIT_AUDIT_INVALID.getValue());
            mqMessageHandler.sendSelfDefineDelayMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, prePrescriptionWaitAuditInvalidDelayHours * 60 * 60, backlogInvalidMqMsg);
        } catch (Exception e) {
            log.error("生成量表测评预病历待办异常，advanceMedicalRecordId={}", advanceMedicalRecordId, e);
        }
    }
}
