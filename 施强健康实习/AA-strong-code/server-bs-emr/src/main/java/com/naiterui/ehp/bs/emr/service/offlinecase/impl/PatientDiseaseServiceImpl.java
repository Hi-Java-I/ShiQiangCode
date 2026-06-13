package com.naiterui.ehp.bs.emr.service.offlinecase.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.DataCompleteTypeConstant;
import com.drstrong.health.assistant.cycle.enums.DiseaseCourseCycleBusinessTypeEnum;
import com.drstrong.health.assistant.cycle.msg.MedicalRecordsInfoMsg;
import com.drstrong.health.assistant.cycle.msg.StartDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.enums.ReserveStateEnum;
import com.drstrong.health.common.constant.*;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.prescription.ChineseDiagnosisDTO;
import com.drstrong.health.common.dto.prescription.DrStandardDiagnosisDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ConsultCureWriteOffMqMsg;
import com.drstrong.health.common.mq.EffectiveScanAuditMqMsg;
import com.drstrong.health.common.mq.FollowupPatientPushMqMsg;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.mq.ScanCodeRewardMqMsg;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.request.ai.SceneInfoRequest;
import com.drstrong.health.common.request.bd.BdAccompanySaveReq;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.request.patient.PatientDiseaseCountRequest;
import com.drstrong.health.common.response.ai.AiSceneResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.drstrong.health.common.response.cure.ReserveSourceRelationResponse;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.PatientDiseaseCountInfoVo;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.dto.response.ObservationDoctorJoinResponse;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.doctor.DoctorHospitalVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientIdCardVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.patientpersiondoctor.PatientPersonDoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.config.MqTopicConfig;
import com.naiterui.ehp.bs.emr.controller.usercenter.util.PatientUtil;
import com.naiterui.ehp.bs.emr.dao.mongo.PatientDiseaseDao;
import com.naiterui.ehp.bs.emr.dto.request.HisMedicalRecordDetailRequest;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDiseasePre;
import com.naiterui.ehp.bs.emr.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.emr.handler.AIHandler;
import com.naiterui.ehp.bs.emr.handler.PatientBacklogHandler;
import com.naiterui.ehp.bs.emr.manage.DataCompleteManage;
import com.naiterui.ehp.bs.emr.manage.WorkOrderManage;
import com.naiterui.ehp.bs.emr.remote.FullCourseServicesRemotePlus;
import com.naiterui.ehp.bs.emr.remote.ICmsFeign;
import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import com.naiterui.ehp.bs.emr.remote.plus.*;
import com.naiterui.ehp.bs.emr.repository.mongo.PatientDiseasePreRepository;
import com.naiterui.ehp.bs.emr.service.ILogService;
import com.naiterui.ehp.bs.emr.service.eventTrace.aiTrack.AiTrackEvent;
import com.naiterui.ehp.bs.emr.service.eventTrace.aiTrack.AiTrackEventRecordFactory;
import com.naiterui.ehp.bs.emr.service.eventTrace.factory.SupplementMedicalEvent;
import com.naiterui.ehp.bs.emr.service.eventTrace.factory.SupplementMedicalRecordFactory;
import com.naiterui.ehp.bs.emr.strategy.HisMedicalRecordStrategyFactory;
import com.naiterui.ehp.bs.emr.utils.PatientProfileUtil;
import com.naiterui.ehp.bs.emr.vo.InnerBindBdInfoVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.BusinessIdDTO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.PresOfflineRecommendDTO;
import com.naiterui.ehp.bs.emr.vo.offlinecase.*;
import com.naiterui.ehp.bs.emr.vo.scale.CureReserveOrderVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zws
 * 线下病历
 */
@Service
@Slf4j
public class PatientDiseaseServiceImpl extends AbstractPatientDiseaseServiceImpl {
    @Resource
    private HisMedicalRecordStrategyFactory strategyFactory;
    @Resource
    private DataCompleteManage dataCompleteManage;

    @Autowired
    private PatientDiseasePreRepository patientDiseasePreRepository;

    @Autowired
    private ILogService logService;

    @Autowired
    private WorkOrderManage workOrderManage;

    @Autowired
    private PatientDiseaseDao patientDiseaseDao;

    @Autowired
    private CureFeignPlus cureFeignPlus;

    @Resource
    private AssistantRemotePlus assistantRemotePlus;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Value("${msg.bd-supply-offline.patient}")
    private String bdSupplyOfflineToPatient;
    @Value("${msg.bd-supply-offline.doctor}")
    private String bdSupplyOfflineToDoctor;
    @Value("${msg.bd-supply-offline.bd}")
    private String bdSupplyOfflineToBD;
    @Value("${msg.bd-supply-offline.da}")
    private String bdSupplyOfflineToDA;
    @Value("${msg.da-supply-offline.patient}")
    private String daSupplyOfflineToPatient;
    @Value("${msg.da-supply-offline.doctor}")
    private String daSupplyOfflineToDoctor;
    @Value("${msg.da-supply-offline.bd}")
    private String daSupplyOfflineToBD;
    @Value("${msg.da-supply-offline.da}")
    private String daSupplyOfflineToDA;

    @Value("${rocketmq.topic.effective.scan.code}")
    private String effectiveScanCodeTopic;

    @Value("${rocketmq.topic.audit.effective.scan}")
    private String auditEffectiveScanTopic;

    @Value("${health.emr.rocketmq.topic.new.five.data.scan.code.reward}")
    private String newFiveDataScanCodeRewardTopic;

    @Value("${rocketmq.topic.cure.write.off}")
    private String cureWriteOffTopic;

    @Value("${bs.emr.followup.push.patient.topic:topId_hospital_followup_push_patient}")
    private String followupPushPatientTopic;

    @Value("${bs.emr.followup.push.patient.tag:tag_hospital_followup_push_patient}")
    private String followupPushPatientTag;

    @Autowired
    private DhDoctorHelperFacade dhDoctorHelperFacade;

    @Resource
    private FullCourseServicesRemotePlus fullCourseServicesRemotePlus;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Resource
    private PatientFacade patientFacade;

    @Autowired
    private DoctorFacadePlus doctorFacadePlus;

    @Autowired
    private ActivityProjectManageFacade activityProjectManageFacade;

    @Resource
    MqTopicConfig mqTopicConfig;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private ICmsFeign cmsFeign;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Value("${coop.hospital.disease.befor.month:-12}")
    private Integer coopHospitalBeforeMonth;

    @Value("${coop.hospital.disease.show:false}")
    private Boolean coopHospitalShowFlag;

    @Resource
    private PatientFeignClientResultPlus patientFeignClientPlus;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Autowired
    private PatientProfileUtil patientProfileUtil;


    @Resource
    private AIHandler aiHandler;

    @Resource
    private AiAssistantFeignPlus aiAssistantFeignPlus;

    @Override
    public OfflineMedicalRecordVO getOfflineCaseInitInfo(HealthArchivesParam param) {
        //校验参数
        HealthArchivesParam.checkInitCaseParam(param);
        BusinessIdDTO businessId = PatientUtil.getBusinessId(param.getUcDoctorId(), param.getUcPatientId());
        Long doctorId = businessId.getDoctorId();
        Long patientId = businessId.getPatientId();

        //获取医生、患者基本信息
        RecomUserInfoBO userInfoForRecom = doctorFeignClient.getUserInfoForRecom(doctorId, patientId, null);

        //构建对象
        return OfflineMedicalRecordVO.buildByBusinessIdDtoAndRecomUserInfoBoAndHealthArchivesParam(businessId, userInfoForRecom, param);
    }

    private void checkWesternDiagnosis(List<DiagnosisDTO> diagnosisList) {
        if (CollectionUtil.isEmpty(diagnosisList)) {
            return;
        }
        // 1.获取最新的西医诊断信息
        Set<Long> diagnosisIds = diagnosisList.stream().filter(diagnosisDTO -> ObjectUtil.equal(diagnosisDTO.getDiagnosisType(), 1))
                .map(DiagnosisDTO::getDiagnosisId)
                .collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(diagnosisIds)) {
            return;
        }
        Map<String, Long> lastNameDiagnosisIdMap = recommendFeignClient.findWesternDiagnosisByIds(diagnosisIds);
        // 2.筛选出ICD-10中不存在的诊断,抛错 .. 如果ICD-10存在但是id不一致，自动更新
        Set<String> notIcd10DiagonsisNames = Sets.newHashSet();
        for (DiagnosisDTO diagnosisRecomBO : diagnosisList) {
            if (!Objects.equals(diagnosisRecomBO.getDiagnosisType(), PatientDisease.Diagnosis.DIAGNOSIS)) {
                continue;
            }
            if (!lastNameDiagnosisIdMap.containsKey(diagnosisRecomBO.getDiagnosisName())) {
                notIcd10DiagonsisNames.add(diagnosisRecomBO.getDiagnosisName());
            } else {
                Long newDiagnosisId = lastNameDiagnosisIdMap.get(diagnosisRecomBO.getDiagnosisName());
                Long oldDiagnosisId = diagnosisRecomBO.getDiagnosisId();
                if (ObjectUtil.notEqual(oldDiagnosisId, newDiagnosisId)) {
                    diagnosisRecomBO.setDiagnosisId(newDiagnosisId);
                    log.info("诊断：{} 的id由原 {} 自动更新为最新的ICD-10的id：{}", diagnosisRecomBO.getDiagnosisName(), oldDiagnosisId, newDiagnosisId);
                }
            }
        }
        if (CollectionUtil.isNotEmpty(notIcd10DiagonsisNames)) {
            String errorMsg = String.join("；", notIcd10DiagonsisNames) + " 与icd-10无法匹配成功，请重新选择";
            throw new BusinessException(13050202, errorMsg);
        }
    }

    @Override
    @Transactional
    public SupplementMedicalRecordVO supplementMedicalRecord(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        Date reserveDate = supplementMedicalRecordDTO.getReserveDate();

        Integer userRole = Objects.nonNull(supplementMedicalRecordDTO.getUserRole()) ? supplementMedicalRecordDTO.getUserRole() : UserUtil.getRole();
        Long ucUserId = Objects.nonNull(supplementMedicalRecordDTO.getUcUserId()) ? supplementMedicalRecordDTO.getUcUserId() : UserUtil.getUserId();

        // 1、参数校验
        supplementMedicalRecordDTO.checkSupplementParam(filePrefix);

        // 对就诊人参数进行检验
        setDefaultProfileInfo(supplementMedicalRecordDTO);

        //  校验加入临观的医生 开始时间校验
        checkObservationPermission(supplementMedicalRecordDTO);

        // 处理权限,只要医助或者 BD 设置了不可见,默认都是不可见
        if (Objects.equals(0, supplementMedicalRecordDTO.getDoctorAssistantPermission()) || Objects.equals(0, supplementMedicalRecordDTO.getAssistPermission())) {
            supplementMedicalRecordDTO.setDoctorAssistantPermission(0);
            supplementMedicalRecordDTO.setAssistPermission(0);
        }

        // 2、查询医患信息补充医患基本信息
        fillPatientAndDoctorInfo(supplementMedicalRecordDTO);

        // 3、升级了最新的西医 ICD-10 编码后,需要对编码进行校验,不满足的直接报错
        List<DiagnosisDTO> diagnosisList = supplementMedicalRecordDTO.getDiagnosisList();
        checkWesternDiagnosis(diagnosisList);

        // 4、防重复提交 同一个上传人，同一个患者 10秒内只能提交一次
        this.reSubmit(supplementMedicalRecordDTO.getUploaderId(), supplementMedicalRecordDTO.getUcPatientId());

        // 5、保存线下病历
        PatientDisease patientDiseaseEntity = new PatientDisease();
        BeanUtil.copyProperties(supplementMedicalRecordDTO, patientDiseaseEntity);
        patientDiseaseEntity.setNotNeedReserve(Boolean.TRUE.equals(supplementMedicalRecordDTO.getNotNeedReserve()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
        PatientDisease patientDisease = patientDiseaseRepository.save(patientDiseaseEntity);
        log.info("supplementMedicalRecord 保存线下病历:{}", patientDisease);
        SupplementMedicalRecordVO supplementMedicalRecordVO = new SupplementMedicalRecordVO().setPatientDiseaseId(patientDisease.getId());

        // 6、保存线下处方
        PresOfflineRecommendDTO newPresOfflineRecommendDTO = PresOfflineRecommendDTO.buildByOfflineMedicalRecordDetailVO(supplementMedicalRecordDTO);
        this.emrSaveOfflinePrescription(newPresOfflineRecommendDTO, patientDisease, supplementMedicalRecordVO);

        // 7、处理复诊预约单相关内容，包括先核销在取消等逻辑和新增
        Long newReserveId = handleReserveInfo(supplementMedicalRecordDTO, patientDisease, supplementMedicalRecordVO);

        // 8、记录历史诊断
        this.saveHistoryDiagnosisNotAuth(diagnosisList, supplementMedicalRecordDTO.getUploaderId(), userRole);

        // 9、调用日志服务，存储操作日志
        try {
            logService.pushOfflineCaseLogNotAuth(patientDisease, HealthLogConstant.ACTION_SUPPLEMENT + HealthLogConstant.CONTENT_MEDICAL_RECORD, HealthArchivesActionTypeEnum.UPLOAD.getActionType(), userRole, ucUserId, supplementMedicalRecordDTO.getSourceFlagAi());
        } catch (Exception e) {
            log.info("supplementMedicalRecord 线下病历日志失败：{}", patientDisease, e);
        }

        // 10、上传线下病历，发送完成建档工单消息，完成预约病历工单
        this.handelWorkOrder(supplementMedicalRecordDTO, WorkOrderConstant.WORK_ORDER_TYPE_REGISTER_BUILD);

        // 11 发送MQ完成预约病历工单
        workOrderManage.sendReserveMedicalRrecordEventCompletedEventMqMsg(supplementMedicalRecordDTO.getUcDoctorId(), supplementMedicalRecordDTO.getUcPatientId(), WorkOrderConstant.COMPLETE_TYPE_B);

        // 校验是否生成有效扫码工单 2024-05-23 会议讨论上传门诊病历不推送有效扫码工单
//        effectiveScanCodeWorkOrderCheck(supplementMedicalRecordDTO.getUcPatientId(), supplementMedicalRecordDTO.getUcDoctorId(), patientDisease.getId());
        // 有效扫码绑定
        sendEffectiveScanAuditMQ(patientDisease);

        // 补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方
        workOrderManage.sendSupplementMedicalRecordInvalidEventMqMsg(patientDisease);

        // 12、患者上传 发送 IM 消息
//        if (AccountTypeEnum.PATIENT.getValue().equals(UserUtil.getRole())) {
//            // 只发送到医患群
//            sendDiseaseMsgToDoctorPatientGroup(supplementMedicalRecordDTO, patientDisease);
//        }

        // 新五项数据-有效扫码判定
        sendNewDataEffectiveScanMQ(patientDisease);

        try {
            log.info("推送患者信息到随访系统， patientDisease:{}", JSONObject.toJSONString(patientDisease));
            this.pushFollowupPatient(patientDisease);
        } catch (Exception e) {
            log.error("推送患者信息到随访系统 处理失败", e);
        }
        eventTraceSDK.preSaveBusinessEventRecord(new SupplementMedicalEvent(), new SupplementMedicalRecordFactory(patientDisease));

        // 完成【补充诊疗记录】患者待办
        patientBacklogHandler.sendCompleteSupplementaryMedicalRecordPatientBacklogMq(PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getValue(),
                PatientBacklogOperationEnum.COMPLETE_SUPPLEMENTARY_MEDICAL_RECORD.getValue(), String.valueOf(patientDisease.getUcDoctorId()), ObjectUtil.isNull(newReserveId) ? null : String.valueOf(newReserveId));

        //ai轨迹埋点
        aiTrack(supplementMedicalRecordDTO, userRole, patientDisease);

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronizationAdapter() {
                    @Override
                    public void afterCommit() {
                        //开方关闭补充诊疗记录智能体
                        aiHandler.doHandleCloseIntelligentSupplementMedicalRecord(patientDisease.getUcDoctorId(), patientDisease.getUcPatientId());
                    }
                }
        );
        return supplementMedicalRecordVO;
    }

    private void setDefaultProfileInfo(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        if (supplementMedicalRecordDTO.getUcPatientId() == null) {
            Long patientId = supplementMedicalRecordDTO.getPatientId();
            if (patientId == null) {
                return;
            }
            Result<List<PatientVO>> listResult = patientFacade.selectPatientByPatientIds(Collections.singletonList(patientId));
            if (listResult == null || CollectionUtils.isEmpty(listResult.getData())) {
                throw new BusinessException(13050201, "未找到该患者信息");
            }
            supplementMedicalRecordDTO.setUcPatientId(String.valueOf("p" + listResult.getData().get(0).getUcUserId()));
        }
        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(supplementMedicalRecordDTO.getUcPatientId(), null);
        supplementMedicalRecordDTO.setPatientProfileId(patientProfileUtil.getPatientProfileCommonVO(
                supplementMedicalRecordDTO.getUcPatientId(), supplementMedicalRecordDTO.getPatientProfileId(), commonVOList).getPatientProfileId());
    }

    private void aiTrack(SupplementMedicalRecordDTO supplementMedicalRecordDTO, Integer userRole, PatientDisease patientDisease) {
        try {
            String eventDesc = null;
            if (Objects.nonNull(supplementMedicalRecordDTO.getSourceFlagAi()) && supplementMedicalRecordDTO.getSourceFlagAi() == 1) {
                eventDesc = AITrackEnum.AI_SUPPLEMENT_DIAGNOSIS.getDesc();
            } else if (AccountTypeEnum.isPatient(userRole)) {
                eventDesc = AITrackEnum.PATIENT_SUPPLEMENT_DIAGNOSIS.getDesc();
            } else if (AccountTypeEnum.isDoctor(userRole)) {
                eventDesc = AITrackEnum.DOCTOR_SUPPLEMENT_DIAGNOSIS.getDesc();
            } else if (AccountTypeEnum.isAssistant(userRole)) {
                eventDesc = AITrackEnum.BD_SUPPLEMENT_DIAGNOSIS.getDesc();
            } else if (AccountTypeEnum.isDoctorAssistant(userRole)) {
                eventDesc = AITrackEnum.DA_SUPPLEMENT_DIAGNOSIS.getDesc();
            }
            if (eventDesc != null) {
                //ai轨迹埋点
                eventTraceSDK.preSaveBusinessEventRecord(new AiTrackEvent(AiSceneCodeWorkOrderTypeEnum.SUPPLEMENT_MEDICAL_RECORD_ISSUANCE.getName()),
                        new AiTrackEventRecordFactory(
                                patientDisease.getUcDoctorId(),
                                patientDisease.getUcPatientId(),
                                AiSceneCodeWorkOrderTypeEnum.SUPPLEMENT_MEDICAL_RECORD_ISSUANCE.getName(),
                                aiAssistantFeignPlus,
                                eventDesc));
            }
        } catch (Exception e) {
            log.error("ai处理轨迹埋点异常", e);
        }
    }

    @Override
    @Transactional
    public SupplementMedicalRecordVO supplementMedicalRecordNotAuth(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        Date reserveDate = supplementMedicalRecordDTO.getReserveDate();

        // 1、参数校验
        supplementMedicalRecordDTO.checkSupplementParamNotAuth(filePrefix);

        // 对就诊人参数进行检验
        setDefaultProfileInfo(supplementMedicalRecordDTO);

        //  校验加入临观的医生 开始时间校验
        checkObservationPermission(supplementMedicalRecordDTO);

        // 处理权限,只要医助或者 BD 设置了不可见,默认都是不可见
        if (Objects.equals(0, supplementMedicalRecordDTO.getDoctorAssistantPermission()) || Objects.equals(0, supplementMedicalRecordDTO.getAssistPermission())) {
            supplementMedicalRecordDTO.setDoctorAssistantPermission(0);
            supplementMedicalRecordDTO.setAssistPermission(0);
        }

        // 2、查询医患信息补充医患基本信息
        fillPatientAndDoctorInfo(supplementMedicalRecordDTO);

        // 3、升级了最新的西医 ICD-10 编码后,需要对编码进行校验,不满足的直接报错
        List<DiagnosisDTO> diagnosisList = supplementMedicalRecordDTO.getDiagnosisList();
        checkWesternDiagnosis(diagnosisList);

        // 4、防重复提交 同一个上传人，同一个患者 10秒内只能提交一次
        this.reSubmit(supplementMedicalRecordDTO.getUploaderId(), supplementMedicalRecordDTO.getUcPatientId());

        // 5、保存线下病历
        PatientDisease patientDiseaseEntity = new PatientDisease();
        BeanUtil.copyProperties(supplementMedicalRecordDTO, patientDiseaseEntity);
        patientDiseaseEntity.setNotNeedReserve(Boolean.TRUE.equals(supplementMedicalRecordDTO.getNotNeedReserve()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
        PatientDisease patientDisease = patientDiseaseRepository.save(patientDiseaseEntity);
        log.info("supplementMedicalRecord 保存线下病历:{}", patientDisease);
        SupplementMedicalRecordVO supplementMedicalRecordVO = new SupplementMedicalRecordVO().setPatientDiseaseId(patientDisease.getId());

        // 6、保存线下处方
        PresOfflineRecommendDTO newPresOfflineRecommendDTO = PresOfflineRecommendDTO.buildByOfflineMedicalRecordDetailVO(supplementMedicalRecordDTO);
        this.emrSaveOfflinePrescription(newPresOfflineRecommendDTO, patientDisease, supplementMedicalRecordVO);

        // 7、处理复诊预约单相关内容，包括先核销在取消等逻辑和新增
        handleReserveInfoNotAuth(supplementMedicalRecordDTO, patientDisease, supplementMedicalRecordVO);

        // 8、记录历史诊断
        this.saveHistoryDiagnosisNotAuth(diagnosisList, supplementMedicalRecordDTO.getUploaderId(), supplementMedicalRecordDTO.getRole());

        // 9、调用日志服务，存储操作日志
        try {
            logService.pushOfflineCaseLogNotAuth(patientDisease, HealthLogConstant.ACTION_SUPPLEMENT + HealthLogConstant.CONTENT_MEDICAL_RECORD, HealthArchivesActionTypeEnum.UPLOAD.getActionType(), supplementMedicalRecordDTO.getRole(), supplementMedicalRecordDTO.getBdUserUcId(), supplementMedicalRecordDTO.getSourceFlagAi());
        } catch (Exception e) {
            log.info("supplementMedicalRecord 线下病历日志失败：{}", patientDisease, e);
        }

        // 10、上传线下病历，发送完成建档工单消息，完成预约病历工单
        this.handelWorkOrder(supplementMedicalRecordDTO, WorkOrderConstant.WORK_ORDER_TYPE_REGISTER_BUILD);

        // 11 发送MQ完成预约病历工单
        workOrderManage.sendReserveMedicalRrecordEventCompletedEventMqMsg(supplementMedicalRecordDTO.getUcDoctorId(), supplementMedicalRecordDTO.getUcPatientId(), WorkOrderConstant.COMPLETE_TYPE_B);

        // 校验是否生成有效扫码工单 2024-05-23 会议讨论上传门诊病历不推送有效扫码工单
//        effectiveScanCodeWorkOrderCheck(supplementMedicalRecordDTO.getUcPatientId(), supplementMedicalRecordDTO.getUcDoctorId(), patientDisease.getId());
        // 有效扫码绑定
        sendEffectiveScanAuditMQ(patientDisease);

        // 补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方
        workOrderManage.sendSupplementMedicalRecordInvalidEventMqMsg(patientDisease);

        // 12、患者上传 发送 IM 消息
//        if (AccountTypeEnum.PATIENT.getValue().equals(UserUtil.getRole())) {
//            // 只发送到医患群
//            sendDiseaseMsgToDoctorPatientGroup(supplementMedicalRecordDTO, patientDisease);
//        }

        // 新五项数据-有效扫码判定
        sendNewDataEffectiveScanMQ(patientDisease);
        eventTraceSDK.preSaveBusinessEventRecord(new SupplementMedicalEvent(), new SupplementMedicalRecordFactory(patientDisease));
        return supplementMedicalRecordVO;
    }

    private void checkObservationPermission(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        if (supplementMedicalRecordDTO.getPrescriptionInfo() == null) {
            log.info("supplementMedicalRecordDTO.getPrescriptionInfo() is null  不需要校验权限");
            return;
        }

        // 判断权限
        Long ucDoctorId = supplementMedicalRecordDTO.getUcDoctorId();
        if (ucDoctorId != null) {
            Result<ObservationDoctorJoinResponse> observationDoctorJoin = activityProjectManageFacade.getObservationDoctorJoin(ucDoctorId);
            if (observationDoctorJoin.isSuccess() && observationDoctorJoin.getData() != null) {
                Boolean joinFlag = observationDoctorJoin.getData().getJoinFlag();

                if (joinFlag != null && joinFlag) {
                    // 如果是加入临观组的医生  需要校验时间正负7天
                    OfflineMedicalRecordVO.PrescriptionInfo prescriptionInfo = supplementMedicalRecordDTO.getPrescriptionInfo();
                    AssertUtils.isTrue(isWithinAllowedDaysRange(prescriptionInfo.getBeginTime(), allowedDaysRange), "用药开始时间与当前时间相差不能超过" + allowedDaysRange + "天，请重新选择");
                }
            }
        }

    }

    /**
     * 校验传入的日期是否在当前日期的 ±allowedDaysRange 天范围内（配置项决定）
     *
     * @param date 需要校验的日期
     * @return true：在范围内，false：超出范围
     */
    public boolean isWithinAllowedDaysRange(Date date, Integer allowedDaysRange) {
        if (date == null) {
            throw new IllegalArgumentException("日期不能为空");
        }

        // 获取当前日期（忽略时分秒）
        LocalDate today = LocalDate.now();
        LocalDate minDate = today.minusDays(allowedDaysRange); // 最小日期
        LocalDate maxDate = today.plusDays(allowedDaysRange);  // 最大日期

        // 将 Date 转换为 LocalDate（忽略时分秒）
        LocalDate inputDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        // 校验是否在 [minDate, maxDate] 之间（闭区间）
        return !inputDate.isBefore(minDate) && !inputDate.isAfter(maxDate);
    }

    private void sendNewDataEffectiveScanMQ(PatientDisease patientDisease) {
        ScanCodeRewardMqMsg msg = new ScanCodeRewardMqMsg();
        msg.setBusinessId(patientDisease.getId());
        msg.setBusinessType(EffectiveScanConstant.TRIGGER_TYPE_PATIENT_DISEASE);
        log.info("上传诊疗记录保存扫码绑定:sendNewDataEffectiveScanMQ:{}", JSONUtil.toJsonStr(patientDisease));
        mqMessageHandler.sendDelyMsg(newFiveDataScanCodeRewardTopic, null, MqDelayLevelEnum._30_SECOND.getDelayLevel(), msg);
    }

    private void sendConsultCureWriteOffMQ(PatientDisease patientDisease) {
        ConsultCureWriteOffMqMsg msg = new ConsultCureWriteOffMqMsg();
        Long ucUserId = UserUtil.getUserId();
        msg.setUcPatientId(patientDisease.getUcPatientId());
        msg.setUcDoctorId(patientDisease.getUcDoctorId());
        msg.setUcUserId(ucUserId);
        msg.setRole(UserUtil.getRole());
        String date = com.naiterui.ehp.bp.utils.date.DateUtil.formatDate(new Date(), com.naiterui.ehp.bp.utils.date.DateUtil.DATE_FORMAT);
        msg.setCancelReserveDate(date);
        msg.setSourceBusinessType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_PATIENT_DISEASE);
        msg.setSourceBusinessId(patientDisease.getId());
        log.info("上传诊疗记录核销复诊日期：{}", msg);
        mqMessageHandler.sendMsg(cureWriteOffTopic, null, msg);
    }


    private void dealNotNeedReserve(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        if (supplementMedicalRecordDTO.getNotNeedReserve() == null) {
            supplementMedicalRecordDTO.setNotNeedReserve(Boolean.FALSE);
        }
    }

    private void sendEffectiveScanAuditMQ(PatientDisease patientDisease) {
        EffectiveScanAuditMqMsg msg = new EffectiveScanAuditMqMsg();
        BeanUtils.copyProperties(patientDisease, msg);
        msg.setAuditPersonType(EffectiveScanConstant.SYSTEM_AUDIT);
        msg.setTriggerType(EffectiveScanConstant.TRIGGER_TYPE_PATIENT_DISEASE);
        msg.setDiagnosis(patientDisease.getOfflineDiagnosis());
        msg.setPatientDiseaseId(patientDisease.getId());
        msg.setUploadType(patientDisease.getUploaderType());
        msg.setTriggerDate(new Date());
        msg.setNotNeedReserve(YesNoEnum.isYes(patientDisease.getNotNeedReserve()));
        msg.setBusinessCreateDate(patientDisease.getCreateAt());
        log.info("上传诊疗记录保存扫码绑定:patientDisease:{}", JSONUtil.toJsonStr(patientDisease));
        mqMessageHandler.sendDelyMsg(auditEffectiveScanTopic, null, MqDelayLevelEnum._10_SECOND.getDelayLevel(), msg);
    }

    private void pushFollowupPatient(PatientDisease patientDisease) {
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(patientDisease.getUcDoctorId());
        HospitalVO hospitalVO = cmsFeign.queryById(Long.valueOf(doctorVO.getHospitalId()));
        if (Objects.isNull(hospitalVO) || YesNoEnum.NO.getValue().equals(hospitalVO.getPushFollowup())) {
            return;
        }
        Long orgId = getOrgId(doctorVO.getHospitalId());
        if (Objects.isNull(orgId)) {
            log.info("推送患者信息到随访系统 医院配置未找到,不推送, hospitalId:{}", doctorVO.getHospitalId());
            return;
        }
        List<PatientDisease.Diagnosis> diagnosisList = patientDisease.getDiagnosisList();
        if (CollUtil.isEmpty(diagnosisList)) {
            log.info("推送患者信息到随访系统 诊断信息为空,不推送, patientDisease:{}", JSONUtil.toJsonStr(patientDisease));
            return;
        }
        // 构建mqMsg实体类
        FollowupPatientPushMqMsg msg = buileFollowupPatientPushMqMsg(orgId, patientDisease, doctorVO);
        // 获取诊断信息
        FollowupPatientPushMqMsg.TempMessageDTO tempMessageDTO = getFollowupTempMessageDTO(diagnosisList);
        if (Objects.isNull(tempMessageDTO)) {
            log.info("未查询到诊断信息:{}", JSONUtil.toJsonStr(patientDisease));
            return;
        }
        msg.setDiagnosis(Collections.singletonList(tempMessageDTO));
        mqMessageHandler.sendMsg(followupPushPatientTopic, followupPushPatientTag, msg);
    }

    private FollowupPatientPushMqMsg.TempMessageDTO getFollowupTempMessageDTO(List<PatientDisease.Diagnosis> diagnosisList) {
        PatientDisease.Diagnosis diagnosis = diagnosisList.get(0);
        FollowupPatientPushMqMsg.TempMessageDTO tempMessageDTO = new FollowupPatientPushMqMsg.TempMessageDTO();
        if (Objects.equals(diagnosis.getDiagnosisType(), PatientDisease.Diagnosis.DIAGNOSIS)) {
            // 西医诊断
            List<DrStandardDiagnosisDTO> standardDiagnosisDTOS = recommendFeignClient.selectDrStandardDiagnosisDTOByIds(Collections.singleton(diagnosis.getDiagnosisId()));
            if (CollUtil.isEmpty(standardDiagnosisDTOS)) {
                return null;
            }
            DrStandardDiagnosisDTO drStandardDiagnosisDTO = standardDiagnosisDTOS.get(0);
            tempMessageDTO.setCode(drStandardDiagnosisDTO.getMainCode());
            tempMessageDTO.setName(drStandardDiagnosisDTO.getName());
        } else if (Objects.equals(diagnosis.getDiagnosisType(), PatientDisease.Diagnosis.CHINESE_DIAGNOSIS)) {
            // 中医诊断
            List<ChineseDiagnosisDTO> chineseDiagnosisDTOS = recommendFeignClient.selectChineseDiagnosisDTOByIds(Collections.singleton(diagnosis.getDiagnosisId()));
            if (CollUtil.isEmpty(chineseDiagnosisDTOS)) {
                return null;
            }
            ChineseDiagnosisDTO chineseDiagnosisDTO = chineseDiagnosisDTOS.get(0);
            tempMessageDTO.setCode(chineseDiagnosisDTO.getGb21Code());
            tempMessageDTO.setName(chineseDiagnosisDTO.getGb21Name());
        } else {
            log.info("推送患者信息到随访系统 诊断类型不支持, diagnosis:{}", JSONObject.toJSONString(diagnosis));
            return null;
        }
        return tempMessageDTO;
    }

    private Long getOrgId(Integer hospitalId) {
        FollowupOrgConfigRequest request = new FollowupOrgConfigRequest();
        request.setConfigType("followupConfig");
        request.setConfigCode("orgMappedHospitalId");
        request.setConfigValue(String.valueOf(hospitalId));
        List<FollowupOrgConfigResponse> orgConfig = thirdPartyFeignPlus.getOrgConfig(request);
        if (CollectionUtils.isEmpty(orgConfig)) {
            return null;
        }
        // 获取id最大的一条记录
        return orgConfig.stream()
                .max(Comparator.comparing(FollowupOrgConfigResponse::getId))
                .map(FollowupOrgConfigResponse::getOrgId)
                .orElse(null);
    }

    private FollowupPatientPushMqMsg buileFollowupPatientPushMqMsg(Long orgId, PatientDisease patientDisease, DoctorVO doctorVO) {
        FollowupPatientPushMqMsg msg = new FollowupPatientPushMqMsg();
        PatientIdCardVO patientVO = patientFacade.selectByUcUserIdUnEncrypt(patientDisease.getUcPatientId()).getData();
        msg.setOrgId(orgId);
        msg.setOrgPatientId(String.valueOf(patientVO.getUcUserId()));
        msg.setPatientName(StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
        if (GenderEnum.MALE.getCode().equals(patientVO.getGender())) {
            msg.setPatientGender(HospitalFollowupConstant.FOLLOWUP_SEX_MALE);
        } else if (GenderEnum.UNKNOWN.getCode().equals(patientVO.getGender())) {
            msg.setPatientGender(HospitalFollowupConstant.FOLLOWUP_SEX_FEMALE);
        }
        msg.setPatientAge(patientVO.getAge());
        msg.setHeight(String.valueOf(patientVO.getHeight()));
        msg.setWeight(String.valueOf(patientVO.getWeight()));
        msg.setMaritalStatus(patientVO.getMaritalStatus());
        msg.setIdCard(patientVO.getIdCard());
        UserVO userVO = ucUserFacade.getUserPhoneById(patientVO.getUcUserId()).getData();
        msg.setPatientMobile(userVO.getPhone());
        // 默认门诊患者
        msg.setPatientType(HospitalFollowupConstant.FOLLOWUP_PATIENT_TYPE_OUTPATIENT);
        msg.setVisitDate(patientDisease.getCreateAt());
        msg.setDepartmentId(doctorVO.getDepartmentId());
        msg.setDepartmentName(doctorVO.getDepartmentName());
        msg.setNextReserveDate(patientDisease.getReserveDate());
        msg.setDoctorId(doctorVO.getUcUserId());
        msg.setDoctorName(doctorVO.getName());
        msg.setBusinessId(patientDisease.getId());
        msg.setBusinessType(HospitalFollowupConstant.FOLLOWUP_PATIENT_TYPE_PATIENT_CASE);
        return msg;
    }

    private void updatePatientDiseaseSendEffectiveScanAuditMQ(PatientDisease patientDisease, PatientDisease oldPatientDisease) {
        EffectiveScanAuditMqMsg msg = new EffectiveScanAuditMqMsg();
        BeanUtils.copyProperties(patientDisease, msg);
        msg.setAuditPersonType(EffectiveScanConstant.SYSTEM_AUDIT);
        msg.setTriggerType(EffectiveScanConstant.TRIGGER_TYPE_PATIENT_DISEASE);
        msg.setDiagnosis(patientDisease.getOfflineDiagnosis());
        msg.setPatientDiseaseId(patientDisease.getId());
        msg.setUploadType(oldPatientDisease.getUploaderType());
        msg.setTriggerDate(oldPatientDisease.getCreateAt());
        msg.setNotNeedReserve(YesNoEnum.isYes(patientDisease.getNotNeedReserve()));
        msg.setBusinessCreateDate(oldPatientDisease.getCreateAt());
        mqMessageHandler.sendDelyMsg(auditEffectiveScanTopic, null, MqDelayLevelEnum._5_SECOND.getDelayLevel(), msg);
    }

    /**
     * 判断是否生成有效扫码工单
     * 2024-05-23 会议讨论上传门诊病历不推送有效扫码工单
     */
//    public void effectiveScanCodeWorkOrderCheck(Long ucPatientId, Long ucDoctorId, String patientDiseaseId) {
//        EffectiveScanCodeCreateCheckMqMsg msg = new EffectiveScanCodeCreateCheckMqMsg();
//        msg.setBusinessSource(EffectiveScanConstant.BUSINESS_SOURCE_PATIENT_DISEASE);
//        msg.setBusinessSourceId(patientDiseaseId);
//        msg.setUcDoctorId(ucDoctorId);
//        msg.setUcPatientId(ucPatientId);
//        mqMessageHandler.sendMsg(effectiveScanCodeTopic, null, msg);
//    }
    @Override
    @Transactional
    public SupplementMedicalRecordVO supplementMedicalRecordUpdate(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        Date reserveDate = supplementMedicalRecordDTO.getReserveDate();
        // 1、参数校验
        supplementMedicalRecordDTO.checkSupplementParam(filePrefix);
        supplementMedicalRecordDTO.checkUpdate();

        // 2、查询医患信息补充医患基本信息
        fillPatientAndDoctorInfo(supplementMedicalRecordDTO);

        //判定是否存在预约单
        Boolean checkBoolean = cureFeignPlus.checkIfCombinedDate(supplementMedicalRecordDTO.getUcPatientId(), supplementMedicalRecordDTO.getUcDoctorId(), reserveDate);
        if (Boolean.TRUE.equals(checkBoolean)) {
            throw new BusinessException(-1, "该日期已有预约单，无法再选择该日期进行复诊预约");
        }

        // 3、升级了最新的西医 ICD-10 编码后,需要对编码进行校验,不满足的直接报错
        checkWesternDiagnosis(supplementMedicalRecordDTO.getDiagnosisList());

        // 4、防重复提交 同一个上传人，同一个患者 10秒内只能提交一次
        this.reSubmit(supplementMedicalRecordDTO.getUploaderId(), supplementMedicalRecordDTO.getUcPatientId());

        PatientDisease oldPatientDisease = patientDiseaseRepository.get(supplementMedicalRecordDTO.getId());

        // 对就诊人参数进行检验
        List<Long> ucPatientIds = Lists.newArrayList(supplementMedicalRecordDTO.getUcPatientId(), oldPatientDisease.getUcPatientId());
        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(null , ucPatientIds);
        PatientProfileCommonVO profileCommonVO = patientProfileUtil.getPatientProfileCommonVO(
                supplementMedicalRecordDTO.getUcPatientId(), supplementMedicalRecordDTO.getPatientProfileId(), commonVOList);
        if (profileCommonVO != null) {
            supplementMedicalRecordDTO.setPatientProfileId(profileCommonVO.getPatientProfileId());
         }
        PatientProfileCommonVO patientProfileCommonVO = patientProfileUtil.getPatientProfileCommonVO(
                oldPatientDisease.getUcPatientId(), oldPatientDisease.getPatientProfileId(), commonVOList);
        if (patientProfileCommonVO != null) {
            oldPatientDisease.setPatientProfileId(patientProfileCommonVO.getPatientProfileId());
        }

        // 5、更新线下病历  更新 MongoDB
        PatientDisease updatedPatientDisease = new PatientDisease();
        BeanUtil.copyProperties(supplementMedicalRecordDTO, updatedPatientDisease);
        dealNotNeedReserve(supplementMedicalRecordDTO);
        updatedPatientDisease.setNotNeedReserve(Boolean.TRUE.equals(supplementMedicalRecordDTO.getNotNeedReserve()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());

        updatePatientDisease(updatedPatientDisease, oldPatientDisease, supplementMedicalRecordDTO);

        SupplementMedicalRecordDTO oldSupplementMedicalRecordDTO = new SupplementMedicalRecordDTO();
        BeanUtil.copyProperties(oldPatientDisease, oldSupplementMedicalRecordDTO);
        log.info("原线下病历:{}", JsonUtils.toJSONString(oldSupplementMedicalRecordDTO));

        // 6.记录更新日志
        try {
            logService.pushOfflineCaseLog(updatedPatientDisease, HealthLogConstant.ACTION_AUDIT + HealthLogConstant.CONTENT_MEDICAL_RECORD, HealthArchivesActionTypeEnum.COMPILE.getActionType());
        } catch (Exception e) {
            log.info("更新门诊病历日志失败：{}", updatedPatientDisease, e);
        }

        // 7.历史诊断是否更新校验
        if (!CollectionUtils.isEqualCollection(oldSupplementMedicalRecordDTO.getDiagnosisList(), supplementMedicalRecordDTO.getDiagnosisList())) {
            //记录历史诊断
            saveHistoryDiagnosis(supplementMedicalRecordDTO.getDiagnosisList(), supplementMedicalRecordDTO.getUploaderId());
        }

        // 8.更新处方信息
        SupplementMedicalRecordVO supplementMedicalRecordVO = new SupplementMedicalRecordVO().setPatientDiseaseId(supplementMedicalRecordDTO.getId());
        this.updateOfflinePrescription(oldSupplementMedicalRecordDTO, supplementMedicalRecordDTO, updatedPatientDisease, supplementMedicalRecordVO);

        // 9、处理复诊预约单相关内容
        handleReserveInfoUpdate(oldSupplementMedicalRecordDTO, supplementMedicalRecordDTO, updatedPatientDisease, supplementMedicalRecordVO);

        if (AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(supplementMedicalRecordDTO.getUploaderType())) {
            // 有效扫码绑定
            log.info("健管编辑诊疗记录触发有效扫码审核");
            updatePatientDiseaseSendEffectiveScanAuditMQ(updatedPatientDisease, oldPatientDisease);
        }
        // 新五项数据-有效扫码判定
        sendNewDataEffectiveScanMQ(updatedPatientDisease);
        eventTraceSDK.preSaveBusinessEventRecord(new SupplementMedicalEvent(), new SupplementMedicalRecordFactory(updatedPatientDisease));
        return supplementMedicalRecordVO;
    }

    @Override
    public Result<SupplementMedicalRecordVO> supplementMedicalRecordV2Update(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        Date reserveDate = supplementMedicalRecordDTO.getReserveDate();
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        // 1、参数校验
        supplementMedicalRecordDTO.checkSupplementParam(filePrefix);
        if (supplementMedicalRecordDTO.getId() == null) {
            return Result.failed("病例ID不能为空");
        }
        PatientDisease oldPatientDisease = patientDiseaseRepository.get(supplementMedicalRecordDTO.getId());
        // 对就诊人参数进行检验
        List<Long> ucPatientIds = Lists.newArrayList(supplementMedicalRecordDTO.getUcPatientId(), oldPatientDisease.getUcPatientId());
        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(null , ucPatientIds);
        supplementMedicalRecordDTO.setPatientProfileId(patientProfileUtil.getPatientProfileCommonVO(
                oldPatientDisease.getUcPatientId(), oldPatientDisease.getPatientProfileId(), commonVOList).getPatientProfileId());

        CureReserveDTO cureReserve = cureFeignPlus.getCureReserveDTOByBusinessTypeAndId(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD, oldPatientDisease.getId());
        String msg = checkSupplementMedicalRecordV2Permission(oldPatientDisease.getCreateType(), oldPatientDisease.getCreateId(), role, userId,
                cureReserve == null ? null : cureReserve.getReserveState(), oldPatientDisease.getUpdateFlag());
        if (StrUtil.isNotEmpty(msg)) {
            return Result.failed(msg);
        }

        // 2、查询医患信息补充医患基本信息
        fillPatientAndDoctorInfo(supplementMedicalRecordDTO);

        //判定是否存在预约单  传入了预约单日期  且不和原复诊日期相同时  需要校验
        if (reserveDate != null && !compareDateIgnoreTime(oldPatientDisease.getReserveDate(), reserveDate)) {
            Boolean checkBoolean = cureFeignPlus.checkIfCombinedDate(supplementMedicalRecordDTO.getUcPatientId(), supplementMedicalRecordDTO.getUcDoctorId(), reserveDate);
            if (Boolean.TRUE.equals(checkBoolean)) {
                throw new BusinessException(-1, "该日期已有预约单，无法再选择该日期进行复诊预约");
            }
        }


        // 3、升级了最新的西医 ICD-10 编码后,需要对编码进行校验,不满足的直接报错
        checkWesternDiagnosis(supplementMedicalRecordDTO.getDiagnosisList());

        // 4、防重复提交 同一个上传人，同一个患者 10秒内只能提交一次
        this.reSubmit(supplementMedicalRecordDTO.getUploaderId(), supplementMedicalRecordDTO.getUcPatientId());

        // 5、更新线下病历  更新 MongoDB
        PatientDisease updatedPatientDisease = new PatientDisease();
        BeanUtil.copyProperties(supplementMedicalRecordDTO, updatedPatientDisease);
        dealNotNeedReserve(supplementMedicalRecordDTO);
        updatedPatientDisease.setNotNeedReserve(Boolean.TRUE.equals(supplementMedicalRecordDTO.getNotNeedReserve()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());

        updatePatientDisease(updatedPatientDisease, oldPatientDisease, supplementMedicalRecordDTO);

        SupplementMedicalRecordDTO oldSupplementMedicalRecordDTO = new SupplementMedicalRecordDTO();
        BeanUtil.copyProperties(oldPatientDisease, oldSupplementMedicalRecordDTO);
        log.info("原线下病历:{}", JsonUtils.toJSONString(oldSupplementMedicalRecordDTO));

        // 6.记录更新日志
        try {
            logService.pushOfflineCaseLog(updatedPatientDisease, HealthLogConstant.ACTION_AUDIT + HealthLogConstant.CONTENT_MEDICAL_RECORD, HealthArchivesActionTypeEnum.COMPILE.getActionType());
        } catch (Exception e) {
            log.info("更新门诊病历日志失败：{}", updatedPatientDisease, e);
        }

        // 7.历史诊断是否更新校验
        if (!CollectionUtils.isEqualCollection(oldSupplementMedicalRecordDTO.getDiagnosisList(), supplementMedicalRecordDTO.getDiagnosisList())) {
            //记录历史诊断
            saveHistoryDiagnosis(supplementMedicalRecordDTO.getDiagnosisList(), supplementMedicalRecordDTO.getUploaderId());
        }

        // 8.更新处方信息
        SupplementMedicalRecordVO supplementMedicalRecordVO = new SupplementMedicalRecordVO().setPatientDiseaseId(supplementMedicalRecordDTO.getId());
        this.updateOfflinePrescription(oldSupplementMedicalRecordDTO, supplementMedicalRecordDTO, updatedPatientDisease, supplementMedicalRecordVO);

        // 9、处理复诊预约单相关内容
        handleReserveInfoV2Update(oldSupplementMedicalRecordDTO, supplementMedicalRecordDTO, updatedPatientDisease, supplementMedicalRecordVO, userId, role);

        if (AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(supplementMedicalRecordDTO.getUploaderType())) {
            // 有效扫码绑定
            log.info("健管编辑诊疗记录触发有效扫码审核");
            updatePatientDiseaseSendEffectiveScanAuditMQ(updatedPatientDisease, oldPatientDisease);
        }
        // 新五项数据-有效扫码判定
//        sendNewDataEffectiveScanMQ(updatedPatientDisease);
        eventTraceSDK.preSaveBusinessEventRecord(new SupplementMedicalEvent(), new SupplementMedicalRecordFactory(updatedPatientDisease));
        return Result.success(supplementMedicalRecordVO);
    }

    @Override
    @Transactional
    public Result<Void> supplementMedicalRecordV2Remove(SupplementMedicalRecordCommonDTO request) {
        // 校验权限
        request.setCurrentRole(UserUtil.getRole()).setCurrentUcUserId(UserUtil.getUserId());
        PatientDisease oldPatientDisease = patientDiseaseRepository.get(request.getPatientDiseaseId());
        if (oldPatientDisease == null) {
            return Result.failed("未查询到该病例");
        }
        Integer createType = oldPatientDisease.getCreateType();
        Long createId = oldPatientDisease.getCreateId();
        CureReserveDTO cureReserve = cureFeignPlus.getCureReserveDTOByBusinessTypeAndId(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD, oldPatientDisease.getId());
        String msg = checkSupplementMedicalRecordV2Permission(createType, createId, request.getCurrentRole(), request.getCurrentUcUserId(),
                cureReserve == null ? null : cureReserve.getReserveState(), oldPatientDisease.getUpdateFlag());
        if (StrUtil.isNotEmpty(msg)) {
            return Result.failed(msg);
        }

        // 删除线下处方
        OfflineMedicalRecordDetailVO oldOfflineMedicalRecordDetailVO = new OfflineMedicalRecordDetailVO();
        BeanUtil.copyProperties(oldPatientDisease, oldOfflineMedicalRecordDetailVO);
        PresOfflineRecommendDTO oldPresOfflineSubmitDTO = PresOfflineRecommendDTO.buildByOfflineMedicalRecordDetailVO(oldOfflineMedicalRecordDetailVO);
        this.deleteOfflinePrescription(oldPresOfflineSubmitDTO, null);

        // 如果关联了预约单则删除预约单  并失效工单
        if (cureReserve != null) {
            // 取消预约单
            doHandleCancelReserve(cureReserve.getCureReserveId(), request.getCurrentRole(), request.getCurrentUcUserId(), request.getPatientDiseaseId());
        }

        // 删除线下病历  并记录更新日志
        try {
            logService.pushOfflineCaseLog(oldPatientDisease, HealthLogConstant.ACTION_REMOVE + HealthLogConstant.CONTENT_MEDICAL_RECORD, HealthArchivesActionTypeEnum.REMOVE.getActionType());
        } catch (Exception e) {
            log.info("更新门诊病历日志失败：{}", oldPatientDisease, e);
        }
        removePatientDisease(oldPatientDisease);
        return Result.success();
    }

    private void doHandleCancelReserve(Long cureReserveId, Integer currentRole, Long currentUcUserId, String patientDiseaseId) {
        InvalidAndCreatReserveRequest invalidReserveRequest = new InvalidAndCreatReserveRequest();
        invalidReserveRequest.setCancelReserveId(cureReserveId)
                .setFailReasonType(CureReserveConstant.RESERVE_FAIL_REASON_UPDATE)
                .setFailReasonContent(CureReserveConstant.RESERVE_FAIL_REASON_UPDATE_CONTENT)
                .setUpdateBy(currentUcUserId).setUpdateRole(currentRole)
                .setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD)
                .setBusinessSourceId(patientDiseaseId)
                .setNewCureReserveInfo(null);

        log.info("取消预约单 doHandleCancelReserve  invalidReserveRequest ={}", invalidReserveRequest);
        CureReserveInfoResponse response = cureFeignPlus.invalidAndCreatReserve(invalidReserveRequest);
        log.info("取消预约单 doHandleCancelReserve  invalidReserveRequest ={}, response={}", invalidReserveRequest, response);
    }

    private void removePatientDisease(PatientDisease oldPatientDisease) {
        oldPatientDisease.setPatientId(-oldPatientDisease.getPatientId());
        oldPatientDisease.setDoctorId(-oldPatientDisease.getDoctorId());
        oldPatientDisease.setUcPatientId(-oldPatientDisease.getUcPatientId());
        oldPatientDisease.setUcDoctorId(-oldPatientDisease.getUcDoctorId());
        oldPatientDisease.setUpdateFlag(YesNoEnum.YES.getValue());
//        oldPatientDisease.setId("-" + oldPatientDisease.getId());
        log.info("删除线下病例 oldPatientDisease={}", oldPatientDisease);
        patientDiseaseRepository.update(oldPatientDisease);
    }

    private String checkSupplementMedicalRecordV2Permission(Integer createType, Long createId, Integer role, Long ucUserId, Integer reserveState, Integer updateFlag) {
        String msg = getSupplementMedicalRecordV2PermissionMsg(createType, createId, role, ucUserId, reserveState, updateFlag);
        log.info("权限校验 createType={}, createId={}, role={}, ucUserId={}, reserveState={}, updateFlag={}, msg={}", createType, createId, role, ucUserId, reserveState, updateFlag, msg);
        return msg;
    }

    private String getSupplementMedicalRecordV2PermissionMsg(Integer createType, Long createId, Integer role, Long ucUserId, Integer reserveState, Integer updateFlag) {
        if (createType == null || createId == null) {
            return "病例不存在";
        }
        if (role == null || ucUserId == null) {
            return "登录信息异常";
        }
        if (updateFlag != null && updateFlag == 1) {
            return "不支持多次编辑病例";
        }

        if (!role.equals(createType)) {
            return "权限不足";
        }
        if (!ucUserId.equals(createId)) {
            AccountTypeEnum account = AccountTypeEnum.getByValue(role);
            if (account != AccountTypeEnum.DOCTOR_ASSISTANT) {
                return "暂无权限";
            }
        }
        if (reserveState != null && Arrays.asList(1, 2, 6, 7).contains(reserveState)) {
            return "该预约单为终态, 不支持编辑和删除, status=" + reserveState;
        }
        return null;
    }

    @Override
    public SupplementMedicalRecordOperationVO supplementMedicalRecordOperation(SupplementMedicalRecordCommonDTO request) {
        PatientDisease patientDisease = patientDiseaseRepository.get(request.getPatientDiseaseId());
        AssertUtils.notTrue(patientDisease == null, "未查询到该病例");
        CureReserveDTO cureReserve = cureFeignPlus.getCureReserveDTOByBusinessTypeAndId(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD, patientDisease.getId());
        return getSupplementMedicalRecordOperationVO(patientDisease.getCreateType(), patientDisease.getCreateId(), UserUtil.getRole(), UserUtil.getUserId(),
                cureReserve == null ? null : cureReserve.getReserveState(), patientDisease.getUpdateFlag());
    }

    private SupplementMedicalRecordOperationVO getSupplementMedicalRecordOperationVO(Integer createType, Long createId, Integer role, Long ucUserId, Integer reserveStat, Integer updateFlag) {
        SupplementMedicalRecordOperationVO vo = new SupplementMedicalRecordOperationVO().setRemovePermission(YesNoEnum.NO.getValue()).setUpdatePermission(YesNoEnum.NO.getValue());
        String msg = checkSupplementMedicalRecordV2Permission(createType, createId, role, ucUserId, reserveStat, updateFlag);
        if (StrUtil.isEmpty(msg)) {
            vo.setRemovePermission(YesNoEnum.YES.getValue()).setUpdatePermission(YesNoEnum.YES.getValue());
        }
        log.info("supplementMedicalRecordOperation 获取权限，vo：{}, createType={}, createId={}, role={}, ucUserId={}, reserveStat={}", vo, createType, createId, role, ucUserId, reserveStat);
        return vo;
    }

    private void updatePatientDisease(PatientDisease updatedPatientDisease, PatientDisease oldPatientDisease, SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        Long uploaderId = supplementMedicalRecordDTO.getUploaderId();
        updatedPatientDisease.setMsgId(oldPatientDisease.getMsgId());
        updatedPatientDisease.setReserveId(oldPatientDisease.getReserveId());
        updatedPatientDisease.setCreateAt(oldPatientDisease.getCreateAt());
        updatedPatientDisease.setCreateBy(oldPatientDisease.getCreateBy());
        updatedPatientDisease.setCreateId(oldPatientDisease.getCreateId());
        updatedPatientDisease.setCreateName(oldPatientDisease.getCreateName());
        updatedPatientDisease.setCreateType(oldPatientDisease.getCreateType());
        updatedPatientDisease.setChangeAt(new Date());
        if (uploaderId != null) {
            updatedPatientDisease.setChangeBy(uploaderId.toString());
        }
        updatedPatientDisease.setChangeName(supplementMedicalRecordDTO.getUploader());
        updatedPatientDisease.setUpdateFlag(YesNoEnum.YES.getValue());
        patientDiseaseRepository.update(updatedPatientDisease);
        log.info("更新病例 updatedPatientDisease.updateFlag={}, updatedPatientDisease={}", updatedPatientDisease.getUpdateFlag(), updatedPatientDisease);
    }

    /**
     * 判断是否有变更  注意判空
     * 1. 未变更 完全不处理
     * 2. 判断复诊日期未变更  则只更新复诊预约单数据
     * 3. 从无到有 新增预约单
     * 4. 从有到无 取消预约单
     * 5. 复诊日期或方式变更  编辑预约单
     */
    private void handleReserveInfoV2Update(SupplementMedicalRecordDTO oldDto, SupplementMedicalRecordDTO dto, PatientDisease updatedPatientDisease,
                                           SupplementMedicalRecordVO supplementMedicalRecordVO, Long userId, Integer role) {
        Date oldReserveDate = oldDto.getReserveDate();
        Date reserveDate = dto.getReserveDate();

        Integer oldReserveDateDetail = oldDto.getReserveDateDetail();
        Integer reserveDateDetail = dto.getReserveDateDetail();

        Integer oldRevisitType = oldDto.getRevisitType();
        Integer revisitType = dto.getRevisitType();
        Long oldReserveId = updatedPatientDisease.getReserveId();

        // case 1： 判断是否所有复诊预约相关字段均未变更
        if (compareDateIgnoreTime(oldReserveDate, reserveDate) && Objects.equals(oldReserveDateDetail, reserveDateDetail) && Objects.equals(oldRevisitType, revisitType)) {
            log.info("case 1 复诊预约信息未发生变化，无需处理");
            return;
        }

        // case 2： 判断复诊日期未变更  则只更新复诊预约单数据
        if (compareDateIgnoreTime(oldReserveDate, reserveDate)) {
            doHandleOnlyUpdateCureReserve(dto, oldReserveId);
            return;
        }

        // case 3： 从无到有 新增预约单  （先核销 取消预约单 再新增）
        if (oldReserveDate == null && reserveDate != null) {
            doHandleAddCureReserve(dto, updatedPatientDisease, supplementMedicalRecordVO);
            return;
        }

        // case 4： 从有到无 取消预约单
        if (oldReserveDate != null && reserveDate == null) {
            doHandleCancelReserve(oldReserveId, role, userId, updatedPatientDisease.getId());
            return;
        }

        // case 5： 复诊日期或方式变更  编辑预约单
        doHandleUpdateReserve(dto, oldReserveId, updatedPatientDisease.getId());
        // workOrderManage.sendToAddFollowupDateInvalidEventMqMsg(updatedPatientDisease);

    }

    private void doHandleUpdateReserve(SupplementMedicalRecordDTO dto, Long oldReserveId, String patientDiseaseId) {
        UpdateCureReserveInfoRequest request = getUpdateCureReserveInfoRequest(dto, oldReserveId);
        request.setBusinessSourceId(patientDiseaseId);
        log.info("case 5 复诊日期或方式变更  编辑预约单 doHandleUpdateReserve supplementMedicalRecordV2Update request={}", request);
        CureReserveInfoResponse response = cureFeignPlus.updateReserveAll(request);
        log.info("case 5 复诊日期或方式变更  编辑预约单 doHandleUpdateReserve supplementMedicalRecordV2Update request={}, response={}", request, response);
    }

    private UpdateCureReserveInfoRequest getUpdateCureReserveInfoRequest(SupplementMedicalRecordDTO dto, Long oldReserveId) {
        UpdateCureReserveInfoRequest updateCureReserveInfoRequest = new UpdateCureReserveInfoRequest();
        updateCureReserveInfoRequest.setUpdateReserveId(oldReserveId)
                .setRevisitType(dto.getRevisitType())
                .setReserveDateDetail(dto.getReserveDateDetail())
                .setReserveDate(dto.getReserveDate())
                .setUpdateBy(dto.getUploaderId())
                .setUpdateRole(dto.getUploaderType());
        // 患者、医生助手编辑时  状态为待就诊  医生、BD编辑时 状态为待患者确认
        if (AccountTypeEnum.isPatient(dto.getUploaderType()) || AccountTypeEnum.isDoctorAssistant(dto.getUploaderType())) {
            updateCureReserveInfoRequest.setReserveState(CureReserveConstant.RESERVE_STATE_TO_CONSULT);
        }
        if (AccountTypeEnum.isDoctor(dto.getUploaderType()) || AccountTypeEnum.isAssistant(dto.getUploaderType())) {
            updateCureReserveInfoRequest.setReserveState(CureReserveConstant.RESERVE_STATE_PATIENT);
        }

        return updateCureReserveInfoRequest;
    }

    private void doHandleOnlyUpdateCureReserve(SupplementMedicalRecordDTO dto, Long oldReserveId) {
        UpdateCureReserveInfoRequest request = getUpdateCureReserveInfoRequest(dto, oldReserveId);
        log.info("case 2 只更新复诊预约单数据 doHandleOnlyUpdateCureReserve supplementMedicalRecordV2Update updateCureReserveInfoRequest={}", request);
        CureReserveInfoResponse response = cureFeignPlus.updateReserve(request);
        log.info("case 2 只更新复诊预约单数据 doHandleOnlyUpdateCureReserve supplementMedicalRecordV2Update updateCureReserveInfoRequest={}, response={}", request, response);
    }

    private void doHandleAddCureReserve(SupplementMedicalRecordDTO dto, PatientDisease updatedPatientDisease, SupplementMedicalRecordVO supplementMedicalRecordVO) {
        //先核销再取消预约单逻辑
        writeOffAndCancelReserve(true, updatedPatientDisease, UserUtil.getUserId(), UserUtil.getRole());

        // 处理新增预约单
        CureReserveInfoRequest cureReserveInfoRequest = buildCureReserveInfoRequest(dto, updatedPatientDisease.getId());
        InvalidAndCreatReserveRequest invalidAndCreatReserveRequest = new InvalidAndCreatReserveRequest();
        invalidAndCreatReserveRequest.setNewCureReserveInfo(cureReserveInfoRequest);

        log.info("case 3 doHandleAddCureReserve supplementMedicalRecordV2Update 从无到有 新增预约单 invalidAndCreatReserveRequest={}", invalidAndCreatReserveRequest);
        CureReserveInfoResponse response = cureFeignPlus.invalidAndCreatReserve(invalidAndCreatReserveRequest);
        log.info("case 3 doHandleAddCureReserve supplementMedicalRecordV2Update 从无到有 新增预约单 invalidAndCreatReserveRequest={}, response={}", invalidAndCreatReserveRequest, response);

        // 更新复诊信息
        updatedPatientDisease.setReserveId(response != null ? response.getReserveId() : null);
        updatedPatientDisease.setReserveDate(response != null ? response.getReserveDate() : null);
        updatedPatientDisease.setReserveDateDetail(response != null ? response.getReserveDateDetail() : null);
        updatedPatientDisease.setRevisitType(response != null ? response.getRevisitType() : null);
        patientDiseaseRepository.update(updatedPatientDisease);
        supplementMedicalRecordVO.setReserveId(updatedPatientDisease.getReserveId());
        log.info("case 3 doHandleAddCureReserve supplementMedicalRecordV2Update 新增病历的复诊预约单 更新到线下病例 reserveId={}", updatedPatientDisease.getReserveId());
    }


    private void handleReserveInfoUpdate(SupplementMedicalRecordDTO oldDto, SupplementMedicalRecordDTO dto, PatientDisease updatedPatientDisease, SupplementMedicalRecordVO supplementMedicalRecordVO) {
        /**
         * 判断是否有变更  注意判空
         * 1. 如果reserveDate reserveDateDetail revisitType 完全没有变更则不需要处理 直接return
         * 2. 如果reserveDate没有变更 其他的有变更直接修改更新即可
         * 3. 如果reserveDate有修改则作废原复诊预约单  新增流程
         */
        Date oldReserveDate = oldDto.getReserveDate();
        Date reserveDate = dto.getReserveDate();

        Integer oldReserveDateDetail = oldDto.getReserveDateDetail();
        Integer reserveDateDetail = dto.getReserveDateDetail();

        Integer oldRevisitType = oldDto.getRevisitType();
        Integer revisitType = dto.getRevisitType();
        Long oldReserveId = updatedPatientDisease.getReserveId();

        // case 1： 判断是否所有复诊预约相关字段均未变更
        if (compareDateIgnoreTime(oldReserveDate, reserveDate) && Objects.equals(oldReserveDateDetail, reserveDateDetail) && Objects.equals(oldRevisitType, revisitType)) {
            log.info("复诊预约信息未发生变化，无需处理");
            return;
        }

        // case 2： 判断只有reserveDateDetail或revisitType有变更
        if (compareDateIgnoreTime(oldReserveDate, reserveDate)) {
            UpdateCureReserveInfoRequest updateCureReserveInfoRequest = new UpdateCureReserveInfoRequest();
            updateCureReserveInfoRequest.setUpdateReserveId(oldReserveId)
                    .setRevisitType(revisitType)
                    .setReserveDateDetail(reserveDateDetail)
                    .setReserveDate(reserveDate)
                    .setUpdateBy(dto.getUploaderId())
                    .setUpdateRole(dto.getUploaderType());
            log.info("supplementMedicalRecordUpdate 仅reserveDateDetail或revisitType有变更，补充门诊病历仅处理更新预约单基本信息，updateCureReserveInfoRequest={}", updateCureReserveInfoRequest);
            CureReserveInfoResponse response = cureFeignPlus.updateReserve(updateCureReserveInfoRequest);
            log.info("supplementMedicalRecordUpdate 仅reserveDateDetail或revisitType有变更，补充门诊病历仅处理更新预约单基本信息，updateCureReserveInfoRequest={}, response={}", updateCureReserveInfoRequest, response);
            return;
        }

        // case 3： 如果reserveDate有修改 作废原复诊预约单的逻辑并新增重新创建复诊预约单  更新新的复诊预约ID
        CureReserveInfoRequest cureReserveInfoRequest = buildCureReserveInfoRequest(dto, updatedPatientDisease.getId());
        InvalidAndCreatReserveRequest invalidAndCreatReserveRequest = new InvalidAndCreatReserveRequest();
        invalidAndCreatReserveRequest.setCancelReserveId(oldReserveId)
                .setFailReasonType(CureReserveConstant.RESERVE_FAIL_REASON_DA_UPDATE)
                .setFailReasonContent(CureReserveConstant.RESERVE_FAIL_REASON_DA_UPDATE_CONTENT)
                .setUpdateBy(dto.getUploaderId()).setUpdateRole(dto.getUploaderType())
                .setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD)
                .setBusinessSourceId(updatedPatientDisease.getId())
                .setNewCureReserveInfo(cureReserveInfoRequest);

        log.info("supplementMedicalRecordUpdate reserveDate有修改 作废原复诊预约单的逻辑并新增重新创建复诊预约单 invalidAndCreatReserveRequest={}", invalidAndCreatReserveRequest);
        CureReserveInfoResponse response = cureFeignPlus.invalidAndCreatReserve(invalidAndCreatReserveRequest);
        log.info("supplementMedicalRecordUpdate reserveDate有修改 作废原复诊预约单的逻辑并新增重新创建复诊预约单 invalidAndCreatReserveRequest={}, response={}", invalidAndCreatReserveRequest, response);

        // 更新复诊信息
        updatedPatientDisease.setReserveId(response != null ? response.getReserveId() : null);
        updatedPatientDisease.setReserveDate(response != null ? response.getReserveDate() : null);
        updatedPatientDisease.setReserveDateDetail(response != null ? response.getReserveDateDetail() : null);
        updatedPatientDisease.setRevisitType(response != null ? response.getRevisitType() : null);
        patientDiseaseRepository.update(updatedPatientDisease);
        supplementMedicalRecordVO.setReserveId(updatedPatientDisease.getReserveId());
        log.info("supplementMedicalRecordUpdate 更新病历的复诊预约单ID 原reserveId={}, 新reserveId={}", oldReserveId, updatedPatientDisease.getReserveId());

        // workOrderManage.sendToAddFollowupDateInvalidEventMqMsg(updatedPatientDisease);
        workOrderManage.sendToAddFollowupDateInvalidEventMqMsg(updatedPatientDisease);

        if (ObjectUtil.equals(CureReserveConstant.RESERVE_STATE_TO_CONSULT, response != null ? response.getReserveState() : null)) {
            // 待接诊复诊预约，生成【复诊提醒】患者待办
            patientBacklogHandler.sendCreateCureRemindBacklogMq(updatedPatientDisease.getUcPatientId(), updatedPatientDisease.getUcDoctorId(),
                    String.valueOf(response != null ? response.getReserveId() : null), response != null ? response.getSimpleDateReserveTime() : null);
        } else if (ObjectUtil.equals(CureReserveConstant.RESERVE_STATE_PATIENT, response != null ? response.getReserveState() : null)) {
            // 待患者确认，生成【复诊预约】患者待办
            patientBacklogHandler.sendCreateCureReserveBacklogMq(updatedPatientDisease.getUcPatientId(), updatedPatientDisease.getUcDoctorId(),
                    String.valueOf(response != null ? response.getReserveId() : null), response != null ? response.getSimpleDateReserveTime() : null);
        }
    }

    /**
     * 判断日期是否相同
     *
     * @param oldReserveDate
     * @param reserveDate
     * @return
     */
    private boolean compareDateIgnoreTime(Date oldReserveDate, Date reserveDate) {
        if (oldReserveDate == null || reserveDate == null) {
            return oldReserveDate == reserveDate;
        }

        // 使用Calendar类来比较日期部分
        Calendar oldCal = Calendar.getInstance();
        oldCal.setTime(oldReserveDate);
        Calendar newCal = Calendar.getInstance();
        newCal.setTime(reserveDate);

        // 清除时间部分
        oldCal.set(Calendar.HOUR_OF_DAY, 0);
        oldCal.set(Calendar.MINUTE, 0);
        oldCal.set(Calendar.SECOND, 0);
        oldCal.set(Calendar.MILLISECOND, 0);

        newCal.set(Calendar.HOUR_OF_DAY, 0);
        newCal.set(Calendar.MINUTE, 0);
        newCal.set(Calendar.SECOND, 0);
        newCal.set(Calendar.MILLISECOND, 0);

        // 比较日期部分是否相等
        return oldCal.get(Calendar.YEAR) == newCal.get(Calendar.YEAR) &&
                oldCal.get(Calendar.MONTH) == newCal.get(Calendar.MONTH) &&
                oldCal.get(Calendar.DAY_OF_MONTH) == newCal.get(Calendar.DAY_OF_MONTH);
    }

    /**
     * 处理复诊预约单相关内容
     *
     * @param supplementMedicalRecordDTO
     * @param patientDisease
     * @param supplementMedicalRecordVO
     */
    private Long handleReserveInfo(SupplementMedicalRecordDTO supplementMedicalRecordDTO, PatientDisease patientDisease, SupplementMedicalRecordVO supplementMedicalRecordVO) {
        Long ucUserId = Objects.nonNull(supplementMedicalRecordDTO.getUcUserId()) ? supplementMedicalRecordDTO.getUcUserId() : UserUtil.getUserId();
        Integer userRole = Objects.nonNull(supplementMedicalRecordDTO.getUserRole()) ? supplementMedicalRecordDTO.getUserRole() : UserUtil.getRole();

        //先核销再取消预约单逻辑
        writeOffAndCancelReserve(supplementMedicalRecordDTO.getCompleteOrInvalidWorkOrder(), patientDisease, ucUserId, userRole);

        dealNotNeedReserve(supplementMedicalRecordDTO);
        Integer reserveState = null;
        Long newReserveId = null;
        if (!supplementMedicalRecordDTO.getNotNeedReserve()) {
            // 远程调用保存复诊预约单 保存过程中会发送卡片
            if (supplementMedicalRecordDTO.getRevisitType() == null || supplementMedicalRecordDTO.getReserveDate() == null
                    || supplementMedicalRecordDTO.getReserveDateDetail() == null) {
                // 处理生成待添加复诊日期工单
                workOrderManage.sendToAddFollowupDateCreateEventMqMsg(patientDisease, userRole);
                log.info("supplementMedicalRecord 补充门诊病历时 复诊提醒参数不全，无法处理生成复诊预约单, supplementMedicalRecordDTO={}", supplementMedicalRecordDTO);
                return newReserveId;
            }

            CureReserveInfoRequest request = buildCureReserveInfoRequest(supplementMedicalRecordDTO, patientDisease.getId());
            log.info("supplementMedicalRecord 补充门诊病历 生成复诊预约单 入参：request={}", request);
            CureReserveInfoResponse response = cureFeignPlus.saveReserve(request);
            log.info("supplementMedicalRecord 补充门诊病历 生成复诊预约单 结果：response={}", response);
            supplementMedicalRecordVO.setReserveId(response.getReserveId());

            // 更新复诊预约信息
            patientDisease.setReserveId(response.getReserveId());
            patientDisease.setReserveDate(response.getReserveDate());
            patientDisease.setReserveDateDetail(response.getReserveDateDetail());
            patientDisease.setRevisitType(response.getRevisitType());
            patientDiseaseRepository.update(patientDisease);
            if (Objects.nonNull(request)) {
                reserveState = request.getReserveState();
            }

            if (ObjectUtil.equals(CureReserveConstant.RESERVE_STATE_TO_CONSULT, response.getReserveState())) {
                // 待接诊复诊预约，生成【复诊提醒】患者待办
                patientBacklogHandler.sendCreateCureRemindBacklogMq(patientDisease.getUcPatientId(), patientDisease.getUcDoctorId(),
                        String.valueOf(response.getReserveId()), response.getSimpleDateReserveTime());
            } else if (ObjectUtil.equals(CureReserveConstant.RESERVE_STATE_PATIENT, response.getReserveState())) {
                // 待患者确认，生成【复诊预约】患者待办
                patientBacklogHandler.sendCreateCureReserveBacklogMq(patientDisease.getUcPatientId(), patientDisease.getUcDoctorId(),
                        String.valueOf(response.getReserveId()), response.getSimpleDateReserveTime());
            }

            // 返回预约单ID，用于完成补充诊疗记录待办
            newReserveId = response.getReserveId();
            // 生成AI场景注册、主动服务
            createAiScene(response);
        }
        //预约线下加入陪诊列表
        addOfflineAccompany(supplementMedicalRecordDTO, patientDisease, patientDisease.getUcDoctorId(), reserveState);

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronizationAdapter() {
                    @Override
                    public void afterCommit() {
                        //无需复诊，直接关闭复诊日期未确认智能体
                        if (supplementMedicalRecordDTO.getNotNeedReserve()) {
                            aiHandler.doHandleCloseIntelligentUnconfirmedFollowup(patientDisease.getUcDoctorId(), patientDisease.getUcPatientId());
                        }

                    }
                }
        );
        return newReserveId;
    }

    /**
     * 不存在待患者确认的预约单则结束智能体
     *
     * @param ucDoctorId
     * @param ucPatientId
     */
    private void dealCloseAiFollowupDateUnConfirm(Long ucDoctorId, Long ucPatientId) {
        CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.selectCureRecently(ucPatientId, ucDoctorId);
        if (Objects.isNull(cureReserveInfoResponse)) {
            aiHandler.doHandleCloseIntelligentUnconfirmedFollowup(ucDoctorId, ucPatientId);
            return;
        }
        if (Objects.equals(cureReserveInfoResponse.getReserveState(), CureReserveConstant.RESERVE_STATE_PATIENT)) {
            log.info("存在待患者确认预约单,不关闭智能体");
            return;
        }
        aiHandler.doHandleCloseIntelligentUnconfirmedFollowup(ucDoctorId, ucPatientId);
    }

    private void createAiScene(CureReserveInfoResponse dto) {
        if (!Objects.equals(dto.getReserveState(), ReserveStateEnum.MODIFY.getValue())) {
            return;
        }
        try {
            PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg = new PreWaitBuyAiAgentServiceMqMsg();
            preWaitBuyAiAgentServiceMqMsg.setUcPatientId(dto.getUcPatientId());
            preWaitBuyAiAgentServiceMqMsg.setUcDoctorId(dto.getUcDoctorId());
            preWaitBuyAiAgentServiceMqMsg.setSceneCode(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getName());
            preWaitBuyAiAgentServiceMqMsg.setCureReserveId(dto.getReserveId());

            recomFeignPlus.saveAiAgentAndMsgSendCommonService(preWaitBuyAiAgentServiceMqMsg);
        } catch (Exception e) {
            log.error("Ai复诊日期-未确认-创建失败：{}", com.alibaba.fastjson.JSONObject.toJSONString(e));
        }
    }

    private void writeOffAndCancelReserve(Boolean completeOrInvalidWorkOrder, PatientDisease patientDisease, Long ucUserId, Integer role) {
        CureReserveWriteOffAndCancelRequest writeOffAndCancelRequest = new CureReserveWriteOffAndCancelRequest();
        writeOffAndCancelRequest.setUcPatientId(patientDisease.getUcPatientId());
        writeOffAndCancelRequest.setUcDoctorId(patientDisease.getUcDoctorId());
        writeOffAndCancelRequest.setUcUserId(ucUserId);
        writeOffAndCancelRequest.setRole(role);
        writeOffAndCancelRequest.setSourceBusinessType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_PATIENT_DISEASE);
        writeOffAndCancelRequest.setSourceBusinessId(patientDisease.getId());
        writeOffAndCancelRequest.setPatientDisease(BeanUtil.toBean(patientDisease, PatientDiseaseDTO.class));
        writeOffAndCancelRequest.setCompleteOrInvalidWorkOrder(completeOrInvalidWorkOrder);
        log.info("先核销再取消预约单逻辑入参：{}", writeOffAndCancelRequest);
        cureFeignPlus.writeOffAndCancelCureReserve(writeOffAndCancelRequest);
    }

    private void addOfflineAccompany(SupplementMedicalRecordDTO supplementMedicalRecordDTO, PatientDisease patientDisease, Long operator, Integer reserveState) {
        try {
            //只有患者已确认状态才加入陪诊列表
            if (Objects.nonNull(supplementMedicalRecordDTO)) {
                BdAccompanySaveReq bdAccompanySaveReq = new BdAccompanySaveReq();
                bdAccompanySaveReq.setDoctorId(supplementMedicalRecordDTO.getDoctorId());
                bdAccompanySaveReq.setVisitTime(supplementMedicalRecordDTO.getReserveDate());
                bdAccompanySaveReq.setPatientUcUserId(patientDisease.getUcPatientId());
                bdAccompanySaveReq.setOperator(operator);
                bdAccompanySaveReq.setRevisitType(patientDisease.getRevisitType());
                bdAccompanySaveReq.setReserveState(reserveState);
                bdAccompanySaveReq.setNotNeedReserve(supplementMedicalRecordDTO.getNotNeedReserve());
                assistantRemotePlus.confirmVisitDateAddBdAccompany(bdAccompanySaveReq);
            }
        } catch (Exception e) {
            log.error("预约线下加入陪诊列表失败", e);
        }
    }

    private void handleReserveInfoNotAuth(SupplementMedicalRecordDTO supplementMedicalRecordDTO, PatientDisease patientDisease, SupplementMedicalRecordVO supplementMedicalRecordVO) {
        //先核销再取消预约单逻辑
        CureReserveWriteOffAndCancelRequest writeOffAndCancelRequest = new CureReserveWriteOffAndCancelRequest();
        writeOffAndCancelRequest.setUcPatientId(patientDisease.getUcPatientId());
        writeOffAndCancelRequest.setUcDoctorId(patientDisease.getUcDoctorId());
        writeOffAndCancelRequest.setUcUserId(supplementMedicalRecordDTO.getBdUserUcId());
        writeOffAndCancelRequest.setRole(supplementMedicalRecordDTO.getRole());
        writeOffAndCancelRequest.setSourceBusinessType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_PATIENT_DISEASE);
        writeOffAndCancelRequest.setSourceBusinessId(patientDisease.getId());
        writeOffAndCancelRequest.setPatientDisease(BeanUtil.toBean(patientDisease, PatientDiseaseDTO.class));
        writeOffAndCancelRequest.setCompleteOrInvalidWorkOrder(supplementMedicalRecordDTO.getCompleteOrInvalidWorkOrder());
        log.info("先核销再取消预约单逻辑入参：{}", writeOffAndCancelRequest);
        cureFeignPlus.writeOffAndCancelCureReserve(writeOffAndCancelRequest);


        dealNotNeedReserve(supplementMedicalRecordDTO);
        Integer reserveState = null;
        if (!supplementMedicalRecordDTO.getNotNeedReserve()) {
            // 远程调用保存复诊预约单 不发送卡片
//            if (supplementMedicalRecordDTO.getRevisitType() == null || supplementMedicalRecordDTO.getReserveDate() == null
//                    || supplementMedicalRecordDTO.getReserveDateDetail() == null) {
//                // 处理生成待添加复诊日期工单
//                workOrderManage.sendToAddFollowupDateCreateEventMqMsg(patientDisease, UserUtil.getRole());
//                log.info("supplementMedicalRecord 补充门诊病历时 复诊提醒参数不全，无法处理生成复诊预约单, supplementMedicalRecordDTO={}", supplementMedicalRecordDTO);
//                return;
//            }

            CureReserveInfoRequest request = buildCureReserveInfoRequestNotAuth(supplementMedicalRecordDTO, patientDisease.getId());
            log.info("supplementMedicalRecord 补充门诊病历 生成复诊预约单 入参：request={}", request);
            CureReserveInfoResponse response = cureFeignPlus.saveReserve(request);
            log.info("supplementMedicalRecord 补充门诊病历 生成复诊预约单 结果：response={}", response);
            supplementMedicalRecordVO.setReserveId(response.getReserveId());

            // 更新复诊预约信息
            patientDisease.setReserveId(response.getReserveId());
            patientDisease.setReserveDate(response.getReserveDate());
            patientDisease.setReserveDateDetail(response.getReserveDateDetail());
            patientDisease.setRevisitType(response.getRevisitType());
            patientDiseaseRepository.update(patientDisease);
            if (Objects.nonNull(request)) {
                reserveState = request.getReserveState();
            }
        }
        //预约线下加入陪诊列表
        addOfflineAccompany(supplementMedicalRecordDTO, patientDisease, supplementMedicalRecordDTO.getBdUserUcId(), reserveState);

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronizationAdapter() {
                    @Override
                    public void afterCommit() {
                        //无需复诊，关闭复诊日期未确认智能体
                        if (supplementMedicalRecordDTO.getNotNeedReserve()) {
                            dealCloseAiFollowupDateUnConfirm(patientDisease.getUcDoctorId(), patientDisease.getUcPatientId());
                        }
                        //补充诊疗记录，关闭智能体
                        dealCloseAiSupplementMedicalRecord(patientDisease.getUcDoctorId(), patientDisease.getUcPatientId());
                    }
                }
        );
    }

    private void dealCloseAiSupplementMedicalRecord(Long ucDoctorId, Long ucPatientId) {
        //获取最近一次诊疗记录
        PatientDiseaseDTO patientDiseaseDTO = selectSupplementRecently(ucPatientId, ucDoctorId);
        if (Objects.isNull(patientDiseaseDTO)) {
            return;
        }
        Date createAt = patientDiseaseDTO.getCreateAt();
        if (Objects.nonNull(createAt)) {
            if (cn.hutool.core.date.DateUtil.isSameDay(createAt, new Date())){
                aiHandler.doHandleCloseIntelligentSupplementMedicalRecord(ucDoctorId, ucPatientId);
            }
        }
    }


    private CureReserveInfoRequest buildCureReserveInfoRequest(SupplementMedicalRecordDTO supplementMedicalRecordDTO, String patientDiseaseId) {
        if (Objects.isNull(supplementMedicalRecordDTO.getReserveDate())) {
            return null;
        }
        /**
         * 当 患者上传门诊病历时  状态为待就诊  CureReserveConstant.RESERVE_STATE_TO_CONSULT  医生已确认  患者已确认
         * 当 医生上传门诊病历时  状态为待患者确认  CureReserveConstant.RESERVE_STATE_PATIENT  医生已确认  患者未确认
         * 当 BD上传门诊病历时  状态为待患者确认   CureReserveConstant.RESERVE_STATE_PATIENT  医生已确认  患者未确认
         * 当 健管上传门诊病历时  状态为待就诊  CureReserveConstant.RESERVE_STATE_TO_CONSULT  健管协助医生患者确认
         */
        Integer role = supplementMedicalRecordDTO.getUploaderType();
        Integer doctorConfirmType = CureReserveConstant.CONFIRM_TYPE_AGREE;
        Integer patientConfirmType = AccountTypeEnum.isPatient(role) ? CureReserveConstant.CONFIRM_TYPE_AGREE : CureReserveConstant.CONFIRM_TYPE_TODO;
        Integer reserveState = AccountTypeEnum.isPatient(role) ? CureReserveConstant.RESERVE_STATE_TO_CONSULT : CureReserveConstant.RESERVE_STATE_PATIENT;
        if (AccountTypeEnum.isDoctorAssistant(role)) {
            doctorConfirmType = CureReserveConstant.CONFIRM_TYPE_HELP_AGREE;
            patientConfirmType = CureReserveConstant.CONFIRM_TYPE_HELP_AGREE;
            reserveState = CureReserveConstant.RESERVE_STATE_TO_CONSULT;
        }

        return new CureReserveInfoRequest()
                // 之前做了就诊人ID参数检验了
                .setPatientProfileId(supplementMedicalRecordDTO.getPatientProfileId())
                .setModifyReserveDateFlag(supplementMedicalRecordDTO.getModifyReserveDateFlag())
                .setReserveEntry(supplementMedicalRecordDTO.getReserveEntry())
                .setRevisitType(supplementMedicalRecordDTO.getRevisitType())
                .setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD)
                .setBusinessSourceId(patientDiseaseId)
                .setPatientId(supplementMedicalRecordDTO.getPatientId())
                .setUcPatientId(supplementMedicalRecordDTO.getUcPatientId())
                .setReserveType(CureReserveConstant.RESERVE_TYPE_APPOINTMENT)
                .setHelpType(CureReserveConstant.HELP_TYPE_NONE)
                .setBusinessId(null)
                .setReserveDate(DateUtil.mergeReverseDate(supplementMedicalRecordDTO.getReserveDate(), supplementMedicalRecordDTO.getReserveDateDetail()))
                .setDoctorId(supplementMedicalRecordDTO.getDoctorId())
                .setUcDoctorId(supplementMedicalRecordDTO.getUcDoctorId())
                .setFailReasonType(0)
                .setCreatedBy(supplementMedicalRecordDTO.getUploaderId())
                .setIsDeleted(YesNoEnum.NO.getValue())
                .setCreatedAccountType(supplementMedicalRecordDTO.getUploaderType())
                .setIsRemindFlag(YesNoEnum.NO.getValue())
                .setReserveDateDetail(supplementMedicalRecordDTO.getReserveDateDetail())
                .setDoctorConfirmType(doctorConfirmType)
                .setPatientConfirmType(patientConfirmType)
                .setReserveState(reserveState)
                .setSourceFlagAi(supplementMedicalRecordDTO.getSourceFlagAi());
    }

    private CureReserveInfoRequest buildCureReserveInfoRequestNotAuth(SupplementMedicalRecordDTO supplementMedicalRecordDTO, String patientDiseaseId) {
        if (Objects.isNull(supplementMedicalRecordDTO.getReserveDate())) {
            return null;
        }
        /**
         * 当 患者上传门诊病历时  状态为待就诊  CureReserveConstant.RESERVE_STATE_TO_CONSULT  医生已确认  患者已确认
         * 当 医生上传门诊病历时  状态为待患者确认  CureReserveConstant.RESERVE_STATE_PATIENT  医生已确认  患者未确认
         * 当 BD上传门诊病历时  状态为待就诊   CureReserveConstant.RESERVE_STATE_PATIENT  医生已确认  患者未确认
         * 当 健管上传门诊病历时  状态为待就诊  CureReserveConstant.RESERVE_STATE_TO_CONSULT  健管协助医生患者确认
         */
        Integer role = supplementMedicalRecordDTO.getUploaderType();
        Integer doctorConfirmType = CureReserveConstant.CONFIRM_TYPE_AGREE;
        Integer patientConfirmType = AccountTypeEnum.isPatient(role) ? CureReserveConstant.CONFIRM_TYPE_AGREE : CureReserveConstant.CONFIRM_TYPE_TODO;
        Integer reserveState = AccountTypeEnum.isPatient(role) ? CureReserveConstant.RESERVE_STATE_TO_CONSULT : CureReserveConstant.RESERVE_STATE_PATIENT;
        if (AccountTypeEnum.isDoctorAssistant(role)) {
            doctorConfirmType = CureReserveConstant.CONFIRM_TYPE_HELP_AGREE;
            patientConfirmType = CureReserveConstant.CONFIRM_TYPE_HELP_AGREE;
            reserveState = CureReserveConstant.RESERVE_STATE_TO_CONSULT;
        }
        if (AccountTypeEnum.isAssistant(role)) {
            doctorConfirmType = CureReserveConstant.CONFIRM_TYPE_HELP_AGREE;
            patientConfirmType = CureReserveConstant.CONFIRM_TYPE_AGREE;
            reserveState = CureReserveConstant.RESERVE_STATE_TO_CONSULT;
        }

        // 获取就诊人详情
        PatientProfileCommonVO info = patientProfileUtil.getBusinessPatientProfileInfoSortAll(supplementMedicalRecordDTO.getUcPatientId(), supplementMedicalRecordDTO.getUcDoctorId());

        return new CureReserveInfoRequest()
                .setModifyReserveDateFlag(supplementMedicalRecordDTO.getModifyReserveDateFlag())
                .setReserveEntry(supplementMedicalRecordDTO.getReserveEntry())
                .setPatientProfileId(info.getPatientProfileId())
                .setRevisitType(supplementMedicalRecordDTO.getRevisitType())
                .setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD)
                .setBusinessSourceId(patientDiseaseId)
                .setPatientId(supplementMedicalRecordDTO.getPatientId())
                .setUcPatientId(supplementMedicalRecordDTO.getUcPatientId())
                .setReserveType(CureReserveConstant.RESERVE_TYPE_APPOINTMENT)
                .setHelpType(CureReserveConstant.HELP_TYPE_NONE)
                .setBusinessId(null)
                .setReserveDate(DateUtil.mergeReverseDate(supplementMedicalRecordDTO.getReserveDate(), supplementMedicalRecordDTO.getReserveDateDetail()))
                .setDoctorId(supplementMedicalRecordDTO.getDoctorId())
                .setUcDoctorId(supplementMedicalRecordDTO.getUcDoctorId())
                .setFailReasonType(0)
                .setCreatedBy(supplementMedicalRecordDTO.getUploaderId())
                .setIsDeleted(YesNoEnum.NO.getValue())
                .setCreatedAccountType(supplementMedicalRecordDTO.getUploaderType())
                .setIsRemindFlag(YesNoEnum.NO.getValue())
                .setReserveDateDetail(supplementMedicalRecordDTO.getReserveDateDetail())
                .setDoctorConfirmType(doctorConfirmType)
                .setPatientConfirmType(patientConfirmType)
                .setReserveState(reserveState);
    }

    private void fillPatientAndDoctorInfo(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        // 查询患者、医生信息  并填充
        PatientVO patientVO = getPatientVO(supplementMedicalRecordDTO);
        DoctorVO doctorVO = getDoctorVO(supplementMedicalRecordDTO);
        log.info("fillPatientAndDoctorInfo 查询医生患者信息结果：patientId={}, doctorId={}, doctorVO={}, patientVO={}", patientVO.getId(), doctorVO.getUcUserId(), doctorVO, patientVO);
        supplementMedicalRecordDTO.setUcDoctorId(doctorVO.getUcUserId())
                .setDoctorId(doctorVO.getId())
                .setPatientGender(patientVO.getGender())
                .setPatientAge(patientVO.getAge())
                .setPatientAgeUnit("岁")
                .setPatientName(patientVO.getRealName())
                .setPatientId(patientVO.getId())
                .setUcPatientId(patientVO.getUcUserId().toString());

        // 获取上传人的信息
        Result<SimpleUcUserVO> ucUserInfo = ucUserFacade.getUcUserInfoById(supplementMedicalRecordDTO.getUploaderId());
        if (ucUserInfo != null && ucUserInfo.getData() != null) {
            supplementMedicalRecordDTO.setUploader(ucUserInfo.getData().getRealName());
            supplementMedicalRecordDTO.setCreateBy(ucUserInfo.getData().getRealName());
        }
    }

    private DoctorVO getDoctorVO(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        Long doctorId = supplementMedicalRecordDTO.getDoctorId();
        Long ucDoctorId = supplementMedicalRecordDTO.getUcDoctorId();
        DoctorVO doctorVO = null;
        if (doctorId != null) {
            doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
        } else {
            doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
            doctorId = doctorVO.getId();
        }
        AssertUtils.notTrue(doctorVO == null, "查询医生信息失败doctorId=" + doctorId);
        return doctorVO;
    }

    private PatientVO getPatientVO(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        Long patientId = supplementMedicalRecordDTO.getPatientId();
        Long ucPatientId = supplementMedicalRecordDTO.getUcPatientId();
        Result<PatientVO> patientVOResult = null;
        if (patientId != null) {
            patientVOResult = patientFacade.selectById(patientId);
        } else {
            patientVOResult = patientFacade.selectByUcUserId(ucPatientId);
        }
        AssertUtils.notTrue(!patientVOResult.isSuccess() || patientVOResult.getData() == null, "查询患者信息失败patientId=" + patientId);
        return patientVOResult.getData();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public OfflineMedicalRecordGroupVO addOfflineCase(OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO) {
        if (AccountTypeEnum.isDoctorHelper(UserUtil.getRole())) {
            Result<DoctorHelperInfoVO> doctorHelperInfoVOResult = dhDoctorHelperFacade.queryByUcUserId(UserUtil.getUserId());
            offlineMedicalRecordDetailVO.setUploader(Objects.nonNull(doctorHelperInfoVOResult) ? doctorHelperInfoVOResult.getData().getRealName() : offlineMedicalRecordDetailVO.getUploader());
        }
        // 升级了最新的西医 ICD-10 编码后,需要对编码进行校验,不满足的直接报错
        checkWesternDiagnosis(offlineMedicalRecordDetailVO.getDiagnosisList());

        //1、参数校验
        offlineMedicalRecordDetailVO.checkSaveOfflineCase(filePrefix);

        //2、防重复提交 同一个上传人，同一个患者 10秒内只能提交一次
        this.reSubmit(offlineMedicalRecordDetailVO.getUploaderId(), offlineMedicalRecordDetailVO.getUcPatientId());

        //3、保存线下病历
        PatientDisease patientDisease = new PatientDisease();
        BeanUtil.copyProperties(offlineMedicalRecordDetailVO, patientDisease);
        try {
            // 数据完善度统计
            dataCompleteManage.syncDataComplete(DataCompleteTypeConstant.OFFLINE_CASE_COMPLETE, patientDisease.getUcPatientId(), UserUtil.getUserId(), Collections.singletonList(patientDisease), null);
        } catch (Exception e) {
            log.info("数据完善度统计失败(线下病历) ucPatientId:{} ucDoctorAssistantId:{} beforeData:{}", patientDisease.getUcPatientId(), UserUtil.getUserId(), patientDisease);
        }

        // 校验医助/健管是否是第一次整理预线下病历
        Boolean sendFlag = buildIsSendOfflineCaseToDoctorAndPatientGroup(patientDisease.getPreOfflineCaseId(), patientDisease.getPatientPermission());
        // 预线下病历处理
        dealPreOfflineCase(patientDisease.getPreOfflineCaseId());

        PatientDisease save = patientDiseaseRepository.save(patientDisease);
        log.info("保存线下病历:{}", save);

        //4、保存线下处方
        PresOfflineRecommendDTO newPresOfflineRecommendDTO = PresOfflineRecommendDTO.buildByOfflineMedicalRecordDetailVO(offlineMedicalRecordDetailVO);
        OfflineMedicalRecordGroupVO offlineMedicalRecordGroupVO = this.emrSaveOfflinePrescription(newPresOfflineRecommendDTO, save, offlineMedicalRecordDetailVO);

        //5、记录历史诊断
        List<DiagnosisDTO> diagnosisList = offlineMedicalRecordDetailVO.getDiagnosisList();
        this.saveHistoryDiagnosis(diagnosisList, offlineMedicalRecordDetailVO.getUploaderId());

        //6、调用日志服务，存储操作日志
        try {
            logService.pushOfflineCaseLog(save, HealthLogConstant.ACTION_UPLOAD + HealthLogConstant.CONTENT_OFFLINE_CASE, HealthArchivesActionTypeEnum.UPLOAD.getActionType());
        } catch (Exception e) {
            log.info("线下病历日志失败：{}", save, e);
        }

        //7、上传线下病历，发送完成建档工单消息，完成预约病历工单
        this.handelWorkOrder(offlineMedicalRecordDetailVO, WorkOrderConstant.WORK_ORDER_TYPE_REGISTER_BUILD);

        // 发送MQ完成预约病历工单
        workOrderManage.sendReserveMedicalRrecordEventCompletedEventMqMsg(offlineMedicalRecordDetailVO.getUcDoctorId(), offlineMedicalRecordDetailVO.getUcPatientId(), WorkOrderConstant.COMPLETE_TYPE_B);

        //8、患者上传 发送 IM 消息
        if (AccountTypeEnum.PATIENT.getValue().equals(UserUtil.getRole())) {
            // 只发送到医患群
            sendDiseaseMsgToDoctorPatientGroup(offlineMedicalRecordDetailVO, patientDisease);
        } else if (AccountTypeEnum.ASSISTANT.getValue().equals(UserUtil.getRole()) && Boolean.TRUE.equals(sendFlag)) {
//            dealPermission(patientDisease);
            sendDiseaseMsgToDoctorPatientGroupByTypeAndUcUserId(offlineMedicalRecordDetailVO, patientDisease, UserTypeEnum.ASSISTANT, UserUtil.getUserId());
            checkIsBdSupplyAndSendSystemMsg(patientDisease);
//            recordFullCourseServicesFlag(offlineMedicalRecordDetailVO.getUcDoctorId(), offlineMedicalRecordDetailVO.getUcPatientId());
        } else if (AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(UserUtil.getRole()) && Boolean.TRUE.equals(sendFlag)) {
//            dealPermission(patientDisease);
            sendDiseaseMsgToDoctorPatientGroupByTypeAndUcUserId(offlineMedicalRecordDetailVO, patientDisease, UserTypeEnum.DOCTOR_ASSISTANT, UserUtil.getUserId());
            checkIsDaSupplyAndSendSystemMsg(patientDisease);
//            recordFullCourseServicesFlag(offlineMedicalRecordDetailVO.getUcDoctorId(), offlineMedicalRecordDetailVO.getUcPatientId());
        }

        //返回临观组
        offlineMedicalRecordGroupVO.setGroupId(this.getActivityGroupId(patientDisease));
        return offlineMedicalRecordGroupVO;
    }

    private void dealPreOfflineCase(String preOfflineCaseId) {
        if (StringUtils.isNotEmpty(preOfflineCaseId)) {
            PatientDiseasePre patientDiseasePre = patientDiseasePreRepository.findById(preOfflineCaseId).orElse(new PatientDiseasePre());
            PatientDiseasePre updatePre = new PatientDiseasePre();
            BeanUtils.copyProperties(patientDiseasePre, updatePre);
            updatePre.setDealFlag(YesNoEnum.YES.getValue());
            patientDiseasePreRepository.update(updatePre);
        }
    }

    private Boolean buildIsSendOfflineCaseToDoctorAndPatientGroup(String preOfflineCaseId, Integer patientPermission) {
        if (!YesNoEnum.isYes(patientPermission)) {
            return Boolean.FALSE;
        }
        if (StringUtils.isEmpty(preOfflineCaseId)) {
            return Boolean.FALSE;
        }
        List<PatientDisease> list = patientDiseaseRepository.findAllByPreOfflineCaseId(preOfflineCaseId);
        if (CollUtil.isEmpty(list)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 如果医助或者健管帮助患者整理预线下病历，权限全部置为1
     *
     * @param patientDisease
     */
    private void dealPermission(PatientDisease patientDisease) {
        if (StringUtils.isNotEmpty(patientDisease.getPreOfflineCaseId())) {
            patientDisease.setDoctorPermission(1);
            patientDisease.setPatientPermission(1);
            patientDisease.setAssistPermission(1);
            patientDisease.setDoctorAssistantPermission(1);
        }
    }

    private void sendDiseaseMsgToDoctorPatientGroupByTypeAndUcUserId(OfflineMedicalRecordDetailVO paramVO, PatientDisease patientDisease, UserTypeEnum userTypeEnum, Long ucUserId) {
        CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setFrom(ucUserId.toString());
        customMessageDTO.setFromType(userTypeEnum);
        customMessageDTO.setDoctorId(patientDisease.getUcDoctorId());
        customMessageDTO.setPatientId(patientDisease.getUcPatientId());
        customMessageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
        customMessageDTO.setData(this.getDiseaseMsgContentMap(paramVO, patientDisease));
        log.info("上传线下病历，使用医患id发送im消息，消息内容={}", customMessageDTO);
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessageDTO);
        log.info("上传线下病历，使用医患id发送im消息，结果={}", commonResponse);

        MsgVO data = commonResponse.getData();
        String msgId = data.getMsgId();
        patientDisease.setMsgId(msgId);
        patientDiseaseRepository.update(patientDisease);
    }

    private void checkIsBdSupplyAndSendSystemMsg(PatientDisease patientDisease) {
        try {
            String groupId;
            CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(patientDisease.getUcPatientId(), patientDisease.getUcDoctorId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            if (response.isSuccess() && response.getData() != null) {
                groupId = response.getData().getGroupId();
            } else {
                log.info("未查询到私聊群信息：{}", patientDisease);
                return;
            }
            // 发送系统消息
            Map<String, Object> map = new HashMap<>();
            map.put("toPatient", bdSupplyOfflineToPatient);
            map.put("toDoctor", bdSupplyOfflineToDoctor);
            map.put("toBd", bdSupplyOfflineToBD);
            map.put("toDa", bdSupplyOfflineToDA);
            log.info("BD完善线下病历，发送系统消息，消息内容={}", map);
            CommonResponse<MsgVO> systemMsgResponse = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.DA_SUPPLEMENT_PATIENT_DISEASE.getBusinessType()), map);
            log.info("BD完善线下病历，发送系统消息，结果={}", systemMsgResponse);
        } catch (Exception e) {
            log.error("发送系统消息异常", e);
        }
    }


    private void recordFullCourseServicesFlag(Long ucDoctorId, Long ucPatientId) {
        fullCourseServicesRemotePlus.pushFullCourseServicesFlag(ucDoctorId, ucPatientId);
    }

    private void checkIsDaSupplyAndSendSystemMsg(PatientDisease patientDisease) {
        try {
            String groupId;
            CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(patientDisease.getUcPatientId(), patientDisease.getUcDoctorId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            if (response.isSuccess() && response.getData() != null) {
                groupId = response.getData().getGroupId();
            } else {
                log.info("未查询到私聊群信息：{}", patientDisease);
                return;
            }
            // 发送系统消息
            Map<String, Object> map = new HashMap<>();
            map.put("toPatient", daSupplyOfflineToPatient);
            map.put("toDoctor", daSupplyOfflineToDoctor);
            map.put("toBd", daSupplyOfflineToBD);
            map.put("toDa", daSupplyOfflineToDA);
            log.info("健管完善线下病历，发送系统消息，消息内容={}", map);
            CommonResponse<MsgVO> systemMsgResponse = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.BD_SUPPLEMENT_PATIENT_DISEASE.getBusinessType()), map);
            log.info("健管完善线下病历，发送系统消息，结果={}", systemMsgResponse);
        } catch (Exception e) {
            log.error("发送系统消息异常", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OfflineMedicalRecordGroupVO updateOfflineCase(OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO) {
        if (AccountTypeEnum.isDoctorHelper(UserUtil.getRole())) {
            Result<DoctorHelperInfoVO> doctorHelperInfoVOResult = dhDoctorHelperFacade.queryByUcUserId(UserUtil.getUserId());
            offlineMedicalRecordDetailVO.setUploader(Objects.nonNull(doctorHelperInfoVOResult) ? doctorHelperInfoVOResult.getData().getRealName() : offlineMedicalRecordDetailVO.getUploader());
        }
        // 升级了最新的西医 ICD-10 编码后,需要对编码进行校验,不满足的直接报错
        checkWesternDiagnosis(offlineMedicalRecordDetailVO.getDiagnosisList());

        //1.参数校验
        String caseId = offlineMedicalRecordDetailVO.getId();
        PatientDisease patientDisease = patientDiseaseRepository.get(caseId);
        offlineMedicalRecordDetailVO.checkUpdateOfflineCase(filePrefix);
        offlineMedicalRecordDetailVO.updateByPatientDisease(patientDisease);

        //2、防重复提交 同一个上传人，同一个患者 10秒内只能提交一次
        this.reSubmit(offlineMedicalRecordDetailVO.getUploaderId(), offlineMedicalRecordDetailVO.getUcPatientId());

        //3.编辑权限校验
        OfflineMedicalRecordVO.checkAudit(offlineMedicalRecordDetailVO, patientDisease);
        log.info("更新线下病历，获取权限信息，id：{}， audit：{}", offlineMedicalRecordDetailVO.getId(), offlineMedicalRecordDetailVO.getAudit());
        Assert.isTrue(HealthArchivesConstants.YES == offlineMedicalRecordDetailVO.getAudit(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_UPDATE_FAIL.getValue());

        OfflineMedicalRecordDetailVO oldOfflineMedicalRecordDetailVO = new OfflineMedicalRecordDetailVO();
        BeanUtil.copyProperties(patientDisease, oldOfflineMedicalRecordDetailVO);
        log.info("旧线下病历:{}", JsonUtils.toJSONString(oldOfflineMedicalRecordDetailVO));

        //4.更新 MongoDB
        PatientDisease updatedPatientDisease = new PatientDisease();
        BeanUtil.copyProperties(offlineMedicalRecordDetailVO, updatedPatientDisease);
        updatedPatientDisease.setMsgId(patientDisease.getMsgId());
        patientDiseaseRepository.update(updatedPatientDisease);

        //5.记录更新日志
        try {
            logService.pushOfflineCaseLog(updatedPatientDisease, HealthLogConstant.ACTION_AUDIT + HealthLogConstant.CONTENT_OFFLINE_CASE, HealthArchivesActionTypeEnum.COMPILE.getActionType());
        } catch (Exception e) {
            log.info("更新线下病历日志失败：{}", updatedPatientDisease, e);
        }

        //6.患者更新，同时更新IM卡片消息
        if (offlineMedicalRecordDetailVO.getUploaderId() == HealthArchivesConstants.ACCOUNT_TYPE_PATIENT) {
            updateIm(updatedPatientDisease, offlineMedicalRecordDetailVO);
        }

        //7.历史诊断是否更新校验
        if (!CollectionUtils.isEqualCollection(oldOfflineMedicalRecordDetailVO.getDiagnosisList(), offlineMedicalRecordDetailVO.getDiagnosisList())) {
            //记录历史诊断
            List<DiagnosisDTO> diagnosisList = offlineMedicalRecordDetailVO.getDiagnosisList();
            saveHistoryDiagnosis(diagnosisList, offlineMedicalRecordDetailVO.getUploaderId());
        }

        //8.更新处方信息
        OfflineMedicalRecordGroupVO offlineMedicalRecordGroupVO = this.updateOfflinePrescription(oldOfflineMedicalRecordDetailVO, offlineMedicalRecordDetailVO, updatedPatientDisease);
        offlineMedicalRecordGroupVO.setGroupId(this.getActivityGroupId(patientDisease));

        return offlineMedicalRecordGroupVO;
    }

    @Override
    public Boolean checkUpdateOfflineCase(String caseId) {
        Assert.isTrue(Objects.nonNull(caseId), ResultStatus.PARAM_ERROR.getMessage());
        //1.查询病历
        PatientDisease patientDisease = patientDiseaseRepository.get(caseId);
        Assert.isTrue(Objects.nonNull(patientDisease), ResultStatus.PARAM_ERROR.getMessage());

        //2.编辑权限校验
        OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO = BeanMapper.map(patientDisease, OfflineMedicalRecordDetailVO.class);
        OfflineMedicalRecordVO.checkAudit(offlineMedicalRecordDetailVO, patientDisease);

        return YesNoEnum.isYes(offlineMedicalRecordDetailVO.getAudit());
    }

    @Override
    public PageResult<OfflineMedicalRecordVO> getOfflineCaseList(HealthArchivesParam param) {
        HealthArchivesParam.checkCaseListParam(param);
        PageRequest pageRequest = PageRequest.of(param.getPageNo() == 0 ? 0 : param.getPageNo() - 1, param.getPageSize(), Sort.by(Sort.Order.desc("createAt")));
        Page<PatientDisease> patientDiseasePage = null;
        //医助、患者 根据患者查询, 医生、销售根据医生+患者查询
        switch (param.getRole()) {
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR:
                List<PatientDisease> doctorDiseaseList = patientDiseaseRepository.findAllByUcDoctorIdAndUcPatientId(param.getUcDoctorId(), param.getUcPatientId());
                patientDiseasePage = getPatientDiseasePage(param, pageRequest, doctorDiseaseList);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_PATIENT:
                List<PatientDisease> patientDiseaseList = patientDiseaseRepository.findAllByUcPatientIdAndPatientPermissionIn(param.getUcPatientId(), Arrays.asList(HealthArchivesConstants.YES, HealthArchivesConstants.NO, null));
                patientDiseasePage = getPatientDiseasePage(param, pageRequest, patientDiseaseList);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT:
                List<PatientDisease> doctorAssistantDiseaseList = patientDiseaseRepository.findAllByUcPatientIdAndDoctorAssistantPermissionIn(param.getUcPatientId(), Arrays.asList(HealthArchivesConstants.YES, HealthArchivesConstants.NO, null));
                patientDiseasePage = getPatientDiseasePage(param, pageRequest, doctorAssistantDiseaseList);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT:
                patientDiseasePage = patientDiseaseRepository.findAllByUcDoctorIdAndUcPatientIdAndAssistPermissionIn(param.getUcDoctorId(), param.getUcPatientId(), Arrays.asList(HealthArchivesConstants.YES, HealthArchivesConstants.NO, null), pageRequest);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_HELPER:
                patientDiseasePage = patientDiseaseRepository.findAllByUcDoctorIdAndUcPatientIdAndDoctorHelperPermissionIn(param.getUcDoctorId(), param.getUcPatientId(), Arrays.asList(HealthArchivesConstants.YES, null), pageRequest);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_CMS:
                patientDiseasePage = patientDiseaseRepository.findAllByUcPatientId(param.getUcPatientId(), pageRequest);
                break;
            default:
        }
        assert patientDiseasePage != null;
        List<OfflineMedicalRecordVO> offlineMedicalRecordVoList = OfflineMedicalRecordVO.buildOfflineMedicalRecordVoList(patientDiseasePage.getContent());

        // 获取复诊日期,判断处方药品是否对当前角色可见
        List<String> businessIds = offlineMedicalRecordVoList.stream().filter(vo -> Objects.equals(Boolean.FALSE, vo.getNotNeedReserveFlag())).map(OfflineMedicalRecordVO::getId).collect(Collectors.toList());
        Map<Long, LocalDateTime> reserveIdDateMap = queryReserveIdDateMap(businessIds);
        offlineMedicalRecordVoList.forEach(offlineCaseVO -> {
            if (HospitalHisDiseaseTypeEnum.JH_HIS_OFFICE_MEDICAL.getType().equals(offlineCaseVO.getOperateType())) {
                return;
            }
            // 判断是否可见
            if (!offlineCaseVO.checkCurrentRolePermission(param.getRole())) {
                offlineCaseVO.setMedicationNames(null);
                offlineCaseVO.setInquiryTime(null);
                if (Objects.nonNull(offlineCaseVO.getPrescriptionInfo())) {
                    OfflineMedicalRecordVO.PrescriptionInfo prescriptionInfo = offlineCaseVO.getPrescriptionInfo();
                    prescriptionInfo.setBeginTime(null);
                    prescriptionInfo.setEndTime(null);
                    prescriptionInfo.setMedicationNames(null);
                    prescriptionInfo.setMedicineCycle(null);
                }
            }
            // 历史的数据处理为无需复诊
            if (Objects.isNull(offlineCaseVO.getNotNeedReserveFlag())) {
                offlineCaseVO.setNotNeedReserveFlag(Boolean.TRUE);
            }
            // 设置复诊日期
            if (Objects.equals(Boolean.TRUE, offlineCaseVO.getNotNeedReserveFlag())) {
                return;
            }
            LocalDateTime reserveDate = reserveIdDateMap.get(offlineCaseVO.getReserveId());
            offlineCaseVO.setNotNeedReserveFlag(Objects.isNull(reserveDate));
            offlineCaseVO.setReserveDate(Objects.nonNull(reserveDate) ? DateUtils.localDateTimeToDate(reserveDate) : null);
        });

        //处理姓名
        this.dealOfflineMedicalRecordVoName(offlineMedicalRecordVoList);

        // 处理操作按钮权限
        offlineMedicalRecordVoList.forEach(i -> {
            CureReserveDTO cureReserve = cureFeignPlus.getCureReserveDTOByBusinessTypeAndId(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD, i.getId());
            i.setSupplementMedicalRecordOperationVO(getSupplementMedicalRecordOperationVO(i.getCreateType(), i.getCreateId(), param.getRole(), param.getUserId(),
                    cureReserve == null ? null : cureReserve.getReserveState(), i.getUpdateFlag()));
        });

        List<Long> collect = offlineMedicalRecordVoList.stream().map(OfflineMedicalRecordVO::getUcPatientId).collect(Collectors.toList());
        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(null, collect);
        offlineMedicalRecordVoList.forEach(i ->
                i.setPatientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(i.getUcPatientId(), i.getPatientProfileId(), commonVOList)));

        return new PageResult<>(offlineMedicalRecordVoList, (int) patientDiseasePage.getTotalElements(), patientDiseasePage.getSize(), patientDiseasePage.getNumber() + 1);
    }


    @Override
    public MedicalRecordDetailVO getDetail(HisMedicalRecordDetailRequest request) {
        return strategyFactory.getStrategy(request.getOperateType()).getDetail(request);

    }

    @Override
    public Page<PatientDisease> getPatientDiseasePage(HealthArchivesParam param, PageRequest pageRequest, List<PatientDisease> patientDiseaseList) {
        List<PatientDisease> coopHospitalMedicalRecordList = new ArrayList<>();
        // 拼接门诊病历
        coopHospitalMedicalRecordList.addAll(getCoopHospitalDiseaseList(param));
        coopHospitalMedicalRecordList.addAll(patientDiseaseList);
        // 创建时间倒序
        coopHospitalMedicalRecordList.sort((o1, o2) -> o2.getCreateAt().compareTo(o1.getCreateAt()));
        // 分页
        List<PatientDisease> diseaseist = CollectionUtil.page(pageRequest.getPageNumber(), pageRequest.getPageSize(), coopHospitalMedicalRecordList);
        return new PageImpl<>(diseaseist, pageRequest, coopHospitalMedicalRecordList.size());
    }

    private List<PatientDisease> getCoopHospitalDiseaseList(HealthArchivesParam param) {
        // type为空不查his, type为1时，医生端过滤his病历, type为2时，查his病历
        if (Objects.isNull(param.getType()) || param.getType() == 1) {
            return Lists.newArrayList();
        }
        if ((HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR == param.getRole()
                || HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT == param.getRole()
                || HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT == param.getRole())
                && Objects.isNull(param.getUcDoctorId())) {
            return Lists.newArrayList();
        }
        // 查询患者信息
        PatientVO patient = patientFacadePlus.queryPatientByUcUserId(param.getUcPatientId());
        if (Objects.isNull(patient.getStatus())
                || !PatientStatusEnum.YES.getValue().equals(patient.getStatus())
                || StringUtils.isEmpty(patient.getCard())) {
            return Lists.newArrayList();
        }
        // 查患者绑定的医生
        Long ucDoctorId = HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR == param.getRole() || HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT == param.getRole() || HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT == param.getRole() ? param.getUcDoctorId() : null;
        List<PatientPersonDoctorVO> patientPersonDoctorList = userFeignPlus.queryPatientPersonAuthList(param.getUcPatientId(), ucDoctorId);
        // 查对接了医院门诊病历的医生信息
        List<Long> ucDoctorIds = patientPersonDoctorList.stream().map(PatientPersonDoctorVO::getUcDoctorId).collect(Collectors.toList());
        List<DoctorHospitalVO> doctorHospitalVOList = doctorFacadePlus.queryDoctorMedicalRecordHospital(ucDoctorIds, "\"" + HospitalHisIntegrationEnum.HIS_OFFICE_MEDICAL.getName() + "\"");
        // 合作医院his病历
        return getCoopHospitalDisease(param, doctorHospitalVOList, patient);
    }

    private List<PatientDisease> getCoopHospitalDisease(HealthArchivesParam param, List<DoctorHospitalVO> doctorHospitalVOList, PatientVO patient) {
        if (CollectionUtil.isEmpty(doctorHospitalVOList)) {
            return Lists.newArrayList();
        }
        // 获取合作医院his病历
        Map<Long, List<HospitalMedicalRecordResponse>> hospitalMedicalRecordMap = getCoopHospitalDeseaseMap(doctorHospitalVOList, patient);
        // 组装
        return buildPatientDiseaseList(param, doctorHospitalVOList, patient, hospitalMedicalRecordMap);
    }

    private List<PatientDisease> buildPatientDiseaseList(HealthArchivesParam param, List<DoctorHospitalVO> doctorHospitalVOList, PatientVO patient, Map<Long, List<HospitalMedicalRecordResponse>> hospitalMedicalRecordMap) {
        List<PatientDisease> coopHospitalMedicalRecordList = new ArrayList<>();
        // 单个医院只处理一次
        Set<Long> hospitalIds = doctorHospitalVOList.stream().map(DoctorHospitalVO::getHospitalId).collect(Collectors.toSet());
        Map<Long, List<DoctorHospitalVO>> hospitalIdDoctorNameMap = doctorHospitalVOList.stream().collect(Collectors.groupingBy(DoctorHospitalVO::getHospitalId));
        for (Long hospitalId : hospitalIds) {
            List<HospitalMedicalRecordResponse> hospitalOfficeMedicalRecords = hospitalMedicalRecordMap.get(hospitalId);
            if (Objects.isNull(param.getRole())) {
                continue;
            }
            // 患者、BD、健管 医患权限维度，医生 患者权限维度  根据医生名称和his医生匹配
            if (HealthArchivesConstants.ACCOUNT_TYPE_PATIENT == param.getRole()
                    || HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT == param.getRole()
                    || HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT == param.getRole()) {
                List<DoctorHospitalVO> doctorHospitalList = hospitalIdDoctorNameMap.getOrDefault(hospitalId, new ArrayList<>());
                List<String> doctorNameList = doctorHospitalList.stream().map(DoctorHospitalVO::getDoctorName).collect(Collectors.toList());
                hospitalOfficeMedicalRecords.removeIf(hospitalOfficeMedicalRecord ->
                        !doctorNameList.contains(hospitalOfficeMedicalRecord.getWritingDoctor())
                                && coopHospitalShowFlag);
            }
            // 组装参数
            coopHospitalMedicalRecordList.addAll(buildHisHospitalDisease(param, hospitalOfficeMedicalRecords, patient, hospitalId));
        }
        return coopHospitalMedicalRecordList;
    }

    private Map<Long, List<HospitalMedicalRecordResponse>> getCoopHospitalDeseaseMap(List<DoctorHospitalVO> doctorHospitalVOList, PatientVO patient) {
        Map<Long, List<HospitalMedicalRecordResponse>> hospitalMedicalRecordMap = new HashMap<>();
        Set<Long> hospitalIdSet = doctorHospitalVOList.stream().map(DoctorHospitalVO::getHospitalId).collect(Collectors.toSet());
        for (Long hospitalId : hospitalIdSet) {
            // 合作医院病历
            HospitalPatientMedicalRequest hospitalPatientMedicalRequest = new HospitalPatientMedicalRequest();
            hospitalPatientMedicalRequest.setHospitalId(hospitalId);
            hospitalPatientMedicalRequest.setCardNumber(patient.getCard());
            hospitalPatientMedicalRequest.setCardType(String.valueOf(HospitalCardTypeEnum.IDENTIFICATION_NUMBER.getCode()));
            LocalDateTime now = LocalDateTime.now();
            String endDate = cn.hutool.core.date.DateUtil.format(now, DatePattern.NORM_DATE_PATTERN);
            LocalDateTime startLocalDate = now.plusMonths(coopHospitalBeforeMonth);
            String startDate = cn.hutool.core.date.DateUtil.format(startLocalDate, DatePattern.NORM_DATE_PATTERN);
            hospitalPatientMedicalRequest.setConsultStartDate(startDate);
            hospitalPatientMedicalRequest.setConsultEndDate(endDate);
            List<HospitalMedicalRecordResponse> hospitalOfficeMedicalRecords = cureFeignPlus.getHospitalOfficeMedicalRecord(hospitalPatientMedicalRequest);
            hospitalMedicalRecordMap.put(hospitalId, hospitalOfficeMedicalRecords);
        }
        return hospitalMedicalRecordMap;
    }

    /**
     * 根据业务 id 查询复诊提醒日期
     *
     * @author liuqiuyi
     * @date 2024/8/12 11:47
     */
    @Override
    public Map<Long, LocalDateTime> queryReserveIdDateMap(List<String> businessIds) {
        List<ReserveSourceRelationResponse> reserveSourceRelationResponses = cureFeignPlus.listReserveSourceRelation(businessIds);
        if (CollectionUtil.isEmpty(reserveSourceRelationResponses)) {
            return Maps.newHashMap();
        }
        Set<Long> reserveIds = reserveSourceRelationResponses.stream().map(ReserveSourceRelationResponse::getReserveId).collect(Collectors.toSet());
        CureReserveOrderCommonRequest cureReserveOrderCommonRequest = CureReserveOrderCommonRequest.builder().reserveIdList(reserveIds).build();
        return cureFeignPlus.listByReserveIdListOrSnList(cureReserveOrderCommonRequest).stream()
                .filter(s -> ObjectUtil.notEqual(CureReserveConstant.RESERVE_STATE_CANCEL, s.getReserveState()))
                .collect(Collectors.toMap(CureReserveDTO::getCureReserveId, CureReserveDTO::getReserveDate, (v1, v2) -> v1));
    }

    private List<PatientDisease> buildHisHospitalDisease(HealthArchivesParam param, List<HospitalMedicalRecordResponse> coopHospitalMedicalRecords, PatientVO patientVO, Long hospitalId) {
        return coopHospitalMedicalRecords.stream().map(coopHospitalMedicalRecord -> {
            PatientDisease patientDisease = new PatientDisease();
            // 业务id
            patientDisease.setId(coopHospitalMedicalRecord.getMedicalRecordId());
            patientDisease.setUcPatientId(param.getUcPatientId());
            patientDisease.setPatientId(patientVO.getId());
            patientDisease.setPatientAge(patientVO.getAge());
            patientDisease.setPatientName(StringUtils.isNotEmpty(patientVO.getName()) ? patientVO.getName() : StringUtils.isNotEmpty(patientVO.getNickName()) ? patientVO.getNickName() : Optional.ofNullable(patientVO.getUcUserId()).map(String::valueOf).orElse(null));
            // 医生名称
            patientDisease.setOfflineDoctor(coopHospitalMedicalRecord.getWritingDoctor());
            // 科室名称
            patientDisease.setOfflineDepartment(coopHospitalMedicalRecord.getMedicalDepartment());
            patientDisease.setInquiryTime(coopHospitalMedicalRecord.getMedicalDate() + " 00:00");
            // 上传时间
            patientDisease.setCreateAt(cn.hutool.core.date.DateUtil.parse(coopHospitalMedicalRecord.getMedicalDate() + " 00:00", "yyyy-MM-dd HH:mm"));
            patientDisease.setCreateBy("系统");
            patientDisease.setOfflineDiagnosis(StringUtils.isNotBlank(coopHospitalMedicalRecord.getDiagnosisName()) ? StringUtils.replace(coopHospitalMedicalRecord.getDiagnosisName(), ",", "；") : null);
            // 类型
            patientDisease.setOperateType(HospitalHisDiseaseTypeEnum.JH_HIS_OFFICE_MEDICAL.getType());
            // 合作医院患者pid
            patientDisease.setPid(coopHospitalMedicalRecord.getPid());
            // 医院id
            patientDisease.setHospitalId(hospitalId);
            return patientDisease;
        }).collect(Collectors.toList());
    }

    @Override
    public OfflineMedicalRecordDetailVO getOfflineCaseDetail(String id, Integer verificationIdentity) {
        PatientDisease patientDisease = patientDiseaseRepository.findById(id).orElse(null);
        Assert.notNull(patientDisease, BusinessExceptionEnum.CASE_PARAM_CASE_DETAIL_EMPTY.getValue());

        OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO = BeanUtil.copyProperties(patientDisease, OfflineMedicalRecordDetailVO.class);
        //兼容以前的患者上传的线下病历权限，默认都可见
        offlineMedicalRecordDetailVO.dealPermission();
        Integer role = UserUtil.getRole();
        Long currentUcUserId = UserUtil.getUserId();
        //权限字段非空，且为 0 时 无权查看
        //各个端特殊处理上传人
        switch (role) {
            case HealthArchivesConstants.ACCOUNT_TYPE_PATIENT:
                //患者端查看，若患者自己上传则展示去掉角色
                if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_PATIENT, offlineMedicalRecordDetailVO.getUploaderType())) {
                    offlineMedicalRecordDetailVO.setCreateBy(CharSequenceUtil.isNotBlank(offlineMedicalRecordDetailVO.getCreateBy()) ? offlineMedicalRecordDetailVO.getCreateBy() : offlineMedicalRecordDetailVO.getUploader());
                } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT, offlineMedicalRecordDetailVO.getUploaderType()) ||
                        Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT, offlineMedicalRecordDetailVO.getUploaderType())) {
                    //医助、销售上传 展示-医生助手
                    offlineMedicalRecordDetailVO.setCreateBy(AccountTypeEnum.DOCTOR_ASSISTANT.getDescription());
                } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_HELPER, offlineMedicalRecordDetailVO.getUploaderType())) {
                    //医生辅助账号上传展示-医生学生
                    offlineMedicalRecordDetailVO.setCreateBy(AccountTypeEnum.DOCTOR_HELPER.getDescription());
                }
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR:
            case HealthArchivesConstants.ACCOUNT_TYPE_CMS:
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT:
                //分享病历 销售可查看
                if (!YesNoEnum.isYes(verificationIdentity)) {
                    patientDisease.setAssistPermission(HealthArchivesConstants.YES);
                }
//                AssertUtils.notTrue(Objects.nonNull(patientDisease.getAssistPermission()) && HealthArchivesConstants.NO == patientDisease.getAssistPermission()
//                        , BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT:
//                AssertUtils.notTrue(Objects.nonNull(patientDisease.getDoctorAssistantPermission()) && HealthArchivesConstants.NO == patientDisease.getDoctorAssistantPermission()
//                        , BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_HELPER:
//                AssertUtils.notTrue(Objects.nonNull(patientDisease.getDoctorHelperPermission()) && HealthArchivesConstants.NO == patientDisease.getDoctorHelperPermission()
//                        , BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
                break;
            default:
        }
        //校验是否可编辑
        OfflineMedicalRecordVO.checkAudit(offlineMedicalRecordDetailVO, patientDisease);
        //处理结果
        offlineMedicalRecordDetailVO.dealResult(filePrefix, patientDisease);
        //处理历史数据
        offlineMedicalRecordDetailVO.updateByPatientDisease(patientDisease);
        offlineMedicalRecordDetailVO.dealUpdateField();
        //处理姓名
        this.dealOfflineMedicalRecordVoName(Collections.singletonList(offlineMedicalRecordDetailVO));
        //查询复诊日期、复诊方式、药品名称等
        CureReserveOrderVO cureReserveOrderVO = buildCureReserveInformation(id, offlineMedicalRecordDetailVO);

        // 设置可见内容
        buildVisibleContent(role, offlineMedicalRecordDetailVO);

        // 处理操作按钮
        Integer reserveState = null;
        if (cureReserveOrderVO != null && cureReserveOrderVO.getReserveState() != null) {
            reserveState = cureReserveOrderVO.getReserveState();
        }
        offlineMedicalRecordDetailVO.setSupplementMedicalRecordOperationVO(getSupplementMedicalRecordOperationVO(patientDisease.getCreateType(), patientDisease.getCreateId(), role, currentUcUserId, reserveState, offlineMedicalRecordDetailVO.getUpdateFlag()));
        // 获取私聊群id
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(offlineMedicalRecordDetailVO.getUcDoctorId());
        String privateGroupId = getPrivateGroupId(offlineMedicalRecordDetailVO.getUcPatientId(), offlineMedicalRecordDetailVO.getUcDoctorId());
        offlineMedicalRecordDetailVO.setDoctorName(doctorVO != null ? doctorVO.getName() : null).setPrivateGroupId(privateGroupId);
        // 查询就诊人详情
        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(offlineMedicalRecordDetailVO.getUcPatientId(), null);
        PatientProfileCommonVO patientProfileCommonVO = patientProfileUtil.getPatientProfileCommonVO(offlineMedicalRecordDetailVO.getUcPatientId(),
                offlineMedicalRecordDetailVO.getPatientProfileId(), commonVOList);
        // 将就诊人详情传递过去
        offlineMedicalRecordDetailVO.setPatientProfileCommonVO(patientProfileCommonVO);
        log.info("/offline/case/detail 处理结果：{}, patientDisease={}", JsonUtils.toJSONString(offlineMedicalRecordDetailVO), JsonUtils.toJSONString(patientDisease));
        return offlineMedicalRecordDetailVO;
    }


    private String getPrivateGroupId(Long ucPatientId, Long ucDoctorId) {
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (response.isSuccess() && response.getData() != null) {
            return response.getData().getPrivateGroupId();
        }
        return null;
    }

    private void buildVisibleContent(Integer role, OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO) {
        if (!offlineMedicalRecordDetailVO.checkPermission(role)) {
            offlineMedicalRecordDetailVO.setDescription(null);
            offlineMedicalRecordDetailVO.setImgUrlList(null);
            offlineMedicalRecordDetailVO.setChecklistFileList(null);
            offlineMedicalRecordDetailVO.setSurveySendAnswerList(null);
            offlineMedicalRecordDetailVO.setMedicationNames(null);
            offlineMedicalRecordDetailVO.setInquiryTime(null);
            offlineMedicalRecordDetailVO.setInquiryTime(null);
            offlineMedicalRecordDetailVO.setMedicationNames(null);
            offlineMedicalRecordDetailVO.setPrescriptionInfo(null);
        }
    }

    @Override
    public OfflineMedicalRecordDetailVO getOfflineCaseDetail(String id) {
        PatientDisease patientDisease = patientDiseaseRepository.findById(id).orElse(null);
        Assert.notNull(patientDisease, BusinessExceptionEnum.CASE_PARAM_CASE_DETAIL_EMPTY.getValue());
        OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO = BeanUtil.copyProperties(patientDisease, OfflineMedicalRecordDetailVO.class);

        //兼容以前的患者上传的线下病历权限，默认都可见
        offlineMedicalRecordDetailVO.dealPermission();

        //不可编辑
        offlineMedicalRecordDetailVO.setAudit(YesNoEnum.NO.getValue());
        //处理结果
        offlineMedicalRecordDetailVO.dealResult(filePrefix, patientDisease);
        //处理历史数据
        offlineMedicalRecordDetailVO.updateByPatientDisease(patientDisease);
        offlineMedicalRecordDetailVO.dealUpdateField();
        //处理姓名
        this.dealOfflineMedicalRecordVoName(offlineMedicalRecordDetailVO);
        return offlineMedicalRecordDetailVO;
    }

    @Override
    public List<PatientDiseaseDTO> selectByPatientDiseaseRequest(PatientDiseaseRequest patientDiseaseRequest) {
        List<PatientDisease> patientDiseaseList = patientDiseaseDao.selectByPatientDiseaseRequest(patientDiseaseRequest);
        List<PatientDiseaseDTO> patientDiseaseDTOList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(patientDiseaseList)) {
            for (PatientDisease patientDisease : patientDiseaseList) {
                PatientDiseaseDTO patientDiseaseDTO = BeanUtil.copyProperties(patientDisease, PatientDiseaseDTO.class);
                patientDiseaseDTO.setPrescriptionInfo(patientDiseaseDTO.getPrescriptionInfo() != null ? BeanUtil.copyProperties(patientDiseaseDTO.getPrescriptionInfo(), PatientDiseaseDTO.PrescriptionInfo.class) : new PatientDiseaseDTO.PrescriptionInfo());
                patientDiseaseDTOList.add(patientDiseaseDTO);
            }
        }
        List<PatientDiseaseDTO> patientDiseaseDTOS = BeanUtil.copyToList(patientDiseaseList, PatientDiseaseDTO.class);
        return patientDiseaseDTOS;
    }

    @Override
    public Integer getCureReserveStateByPatientDiseaseId(String patientDiseaseId) {
        CureReserveDTO dto = cureFeignPlus.getCureReserveDTOByBusinessTypeAndId(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD, patientDiseaseId);
        return null == dto || null == dto.getReserveState() ? -1 : dto.getReserveState();
    }

    @Override
    public PatientDiseaseDTO getPatientDiseaseById(String patientDiseaseId) {
        PatientDiseaseDTO dto = new PatientDiseaseDTO();
        List<PatientDisease> list = patientDiseaseRepository.findAllByIdIn(Collections.singletonList(patientDiseaseId));
        if (CollUtil.isEmpty(list)) {
            return dto;
        }
        PatientDisease patientDisease = list.get(0);
        BeanUtils.copyProperties(patientDisease, dto);
        CureReserveDTO cureReserve = cureFeignPlus.getCureReserveDTOByBusinessTypeAndId(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD, patientDiseaseId);
        if (cureReserve != null && cureReserve.getCureReserveId() != null) {
            dto.setReserveId(cureReserve.getCureReserveId());
            dto.setReserveDate(Date.from(cureReserve.getReserveDate().atZone(ZoneId.systemDefault()).toInstant()));
        }
        return dto;
    }

    @Override
    public List<DiagnosisVO> recentDiagnosisInfo(Long doctorId, Long patientId) {
        Integer role = UserUtil.getRole();
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
        PatientVO patientVO = patientFacade.selectById(patientId).getData();
        //本接口各端通用,患者端无法获取doctorId,特殊处理下
        Long ucDoctorId = AccountTypeEnum.isPatient(role) ? doctorId : Optional.ofNullable(doctorVO).map(DoctorVO::getUcUserId).orElse(null);
        Long ucPatientId = Optional.ofNullable(patientVO).map(PatientVO::getUcUserId).orElse(null);
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            return null;
        }
        PatientDisease patientDisease = patientDiseaseRepository.findFirstByUploaderTypeAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(AccountTypeEnum.DOCTOR.getValue(), ucDoctorId, ucPatientId).orElse(null);
        PatientDisease disease = patientDiseaseRepository.findFirstByUploaderTypeAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(AccountTypeEnum.PATIENT.getValue(), ucDoctorId, ucPatientId).orElse(null);
        if ((Objects.isNull(patientDisease) && Objects.nonNull(disease)) || (Objects.nonNull(patientDisease) && Objects.nonNull(disease) && disease.getCreateAt().after(patientDisease.getCreateAt()))) {
            patientDisease = disease;
        }
        Map<Date, List<DiagnosisVO>> recentDiagnosisInfo = recommendFeignClient.recentDiagnosisInfo(ucDoctorId, ucPatientId);
        Date recomeDate = CollectionUtils.isNotEmpty(recentDiagnosisInfo.keySet()) ? recentDiagnosisInfo.keySet().iterator().next() : null;
        if (Objects.isNull(recomeDate)) {
            if (Objects.isNull(patientDisease)) {
                patientDisease = patientDiseaseRepository.findFirstByUploaderTypeAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), ucDoctorId, ucPatientId).orElse(null);
            }
            if (Objects.isNull(patientDisease)) {
                patientDisease = patientDiseaseRepository.findFirstByUploaderTypeAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(AccountTypeEnum.ASSISTANT.getValue(), ucDoctorId, ucPatientId).orElse(null);
            }
        }
        if ((Objects.isNull(patientDisease) && Objects.nonNull(recomeDate)) || ((Objects.nonNull(patientDisease) && Objects.nonNull(recomeDate) && patientDisease.getCreateAt().before(recomeDate)))) {
            return recentDiagnosisInfo.get(recomeDate);
        } else if ((Objects.nonNull(patientDisease) && Objects.isNull(recomeDate)) || ((Objects.nonNull(patientDisease) && Objects.nonNull(recomeDate) && patientDisease.getCreateAt().after(recomeDate)))) {
            return Optional.ofNullable(patientDisease.getDiagnosisList()).orElse(Lists.newArrayList()).stream().map(s -> {
                DiagnosisVO diagnosisVO = new DiagnosisVO();
                diagnosisVO.setId(s.getDiagnosisId());
                diagnosisVO.setName(s.getDiagnosisName());
                diagnosisVO.setDiagnosisType(s.getDiagnosisType());
                return diagnosisVO;
            }).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    @Override
    public List<DiagnosisVO> recentDiagnosisInfoUc(Long ucDoctorId, Long ucPatientId) {
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            return null;
        }
        PatientDisease patientDisease = patientDiseaseRepository.findFirstByUploaderTypeAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(AccountTypeEnum.DOCTOR.getValue(), ucDoctorId, ucPatientId).orElse(null);
        PatientDisease disease = patientDiseaseRepository.findFirstByUploaderTypeAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(AccountTypeEnum.PATIENT.getValue(), ucDoctorId, ucPatientId).orElse(null);
        if ((Objects.isNull(patientDisease) && Objects.nonNull(disease)) || (Objects.nonNull(patientDisease) && Objects.nonNull(disease) && disease.getCreateAt().after(patientDisease.getCreateAt()))) {
            patientDisease = disease;
        }
        Map<Date, List<DiagnosisVO>> recentDiagnosisInfo = recommendFeignClient.recentDiagnosisInfo(ucDoctorId, ucPatientId);
        Date recomeDate = CollectionUtils.isNotEmpty(recentDiagnosisInfo.keySet()) ? recentDiagnosisInfo.keySet().iterator().next() : null;
        if (Objects.isNull(recomeDate)) {
            if (Objects.isNull(patientDisease)) {
                patientDisease = patientDiseaseRepository.findFirstByUploaderTypeAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), ucDoctorId, ucPatientId).orElse(null);
            }
            if (Objects.isNull(patientDisease)) {
                patientDisease = patientDiseaseRepository.findFirstByUploaderTypeAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(AccountTypeEnum.ASSISTANT.getValue(), ucDoctorId, ucPatientId).orElse(null);
            }
        }
        if ((Objects.isNull(patientDisease) && Objects.nonNull(recomeDate)) || ((Objects.nonNull(patientDisease) && Objects.nonNull(recomeDate) && patientDisease.getCreateAt().before(recomeDate)))) {
            return recentDiagnosisInfo.get(recomeDate);
        } else if ((Objects.nonNull(patientDisease) && Objects.isNull(recomeDate)) || ((Objects.nonNull(patientDisease) && Objects.nonNull(recomeDate) && patientDisease.getCreateAt().after(recomeDate)))) {
            return Optional.ofNullable(patientDisease.getDiagnosisList()).orElse(Lists.newArrayList()).stream().map(s -> {
                DiagnosisVO diagnosisVO = new DiagnosisVO();
                diagnosisVO.setId(s.getDiagnosisId());
                diagnosisVO.setName(s.getDiagnosisName());
                diagnosisVO.setDiagnosisType(s.getDiagnosisType());
                return diagnosisVO;
            }).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    @Override
    public List<PatientDiseaseDTO> selectSupplementSetCancelCure(LocalDateTime createTime) {
        if (Objects.isNull(createTime)) {
            return new ArrayList<>();
        }
        Date startDate = com.naiterui.ehp.bs.emr.utils.DateUtil.getLocalDateDayStartConvertToDate(createTime.toLocalDate());
        Date endDate = com.naiterui.ehp.bs.emr.utils.DateUtil.getLocalDateDayEndConvertToDate(createTime.toLocalDate());

        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setCreateAtFrom(startDate);
        patientDiseaseRequest.setCreateAtTo(endDate);
        List<PatientDisease> patientDiseaseVoList = patientDiseaseDao.selectByPatientDiseaseRequest(patientDiseaseRequest);
        if (CollectionUtils.isEmpty(patientDiseaseVoList)) {
            return new ArrayList<>();
        }
        List<PatientDisease> patientDiseaseList = new ArrayList<>(patientDiseaseVoList.stream()
                .collect(Collectors.toMap(
                        pd -> pd.getUcPatientId() + "_" + pd.getUcDoctorId(),
                        Function.identity(),
                        (existing, replacement) -> existing.getCreateAt().after(replacement.getCreateAt()) ? existing : replacement))
                .values());

        //根据医生患者+开始结束时间，查询当天是否有预约单
        List<CureReserveOrderRequireRequest> request = new ArrayList<>();
        for (PatientDisease disease : patientDiseaseList) {
            CureReserveOrderRequireRequest requireRequest = new CureReserveOrderRequireRequest();
            requireRequest.setCreateTime(createTime);
            requireRequest.setUcDoctorId(disease.getUcDoctorId());
            requireRequest.setUcPatientId(disease.getUcPatientId());
            request.add(requireRequest);
        }
        List<CureReserveInfoResponse> cureReserveInfoList = cureFeignPlus.getCureReserveListByCreateAndDoctorPatient(request);
        if (CollectionUtils.isEmpty(cureReserveInfoList)) {
            // 返回所有的patientDiseaseList
            return patientDiseaseList.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }

        //根据患者、医生，过滤掉存在的cureReserveInfoList的patientDiseaseList
        Set<String> reservedPatientDoctorKeys = cureReserveInfoList.stream()
                .map(info -> info.getUcPatientId() + "_" + info.getUcDoctorId())
                .collect(Collectors.toSet());

        return patientDiseaseList.stream()
                .filter(disease -> !reservedPatientDoctorKeys.contains(disease.getUcPatientId() + "_" + disease.getUcDoctorId()))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PatientDiseaseDTO selectSupplementRecently(Long ucPatientId, Long ucDoctorId) {
        PatientDisease patientSendLateCase = patientDiseaseDao.getPatientSendLateCaseByUcId(ucPatientId, ucDoctorId);
        if (Objects.isNull(patientSendLateCase) || Objects.isNull(patientSendLateCase.getId())) {
            return null;
        }
        return convertToDTO(patientSendLateCase);
    }

    @Override
    public SupplementMedicalRecordPermissionVO recentSupplementMedicalRecordPermission(Long ucDoctorId, Long ucPatientId) {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        Optional<PatientDisease> optionalPatientDisease = patientDiseaseRepository.findFirstByUploaderTypeAndUploaderIdAndUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(role, userId, ucDoctorId, ucPatientId);
        if (optionalPatientDisease.isPresent()) {
            SupplementMedicalRecordPermissionVO vo = new SupplementMedicalRecordPermissionVO();
            PatientDisease patientDisease = optionalPatientDisease.get();
            BeanUtils.copyProperties(patientDisease, vo);
            return vo;
        }
        return null;
    }

    /**
     * 查询复诊表，封装必要参数
     * patient_disease.id = cure_reserve_information.business_source_id
     */
    private CureReserveOrderVO buildCureReserveInformation(String id, OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO) {
        log.info("PatientDiseaseServiceImpl[]buildCureReserveInformation[]id:{} offlineMedicalRecordDetailVO:{}", id, offlineMedicalRecordDetailVO);

        CommonResponse<CureReserveOrderVO> cureReserveOrderVo = cureConsultFeignClient.getCureReserveByBusinessSourceId(id);
        log.info("PatientDiseaseServiceImpl[]buildCureReserveInformation[]cureReserveOrderVo:{}", cureReserveOrderVo);
        if (!cureReserveOrderVo.isSuccess() || Objects.isNull(cureReserveOrderVo.getData())) {
            return null;
        }
        // 复诊预约状态和时间的处理，如果复诊预约单已经取消，不展示
        CureReserveOrderVO reserveOrderVoData = cureReserveOrderVo.getData();
        if (ObjectUtil.notEqual(CureReserveConstant.RESERVE_STATE_CANCEL, reserveOrderVoData.getReserveState())) {
            offlineMedicalRecordDetailVO.setCureReserveOrderVO(reserveOrderVoData);
        }

        //药品赋值修改
        if (Objects.nonNull(offlineMedicalRecordDetailVO.getPrescriptionInfo())
                && CollectionUtils.isNotEmpty(offlineMedicalRecordDetailVO.getPrescriptionInfo().getMedicationNames())
                && CollectionUtils.isEmpty(offlineMedicalRecordDetailVO.getMedicationNames())) {
            offlineMedicalRecordDetailVO.setMedicationNames(offlineMedicalRecordDetailVO.getPrescriptionInfo().getMedicationNames());
        } else if (Objects.nonNull(offlineMedicalRecordDetailVO.getPrescriptionInfo())
                && CollectionUtils.isNotEmpty(offlineMedicalRecordDetailVO.getMedicationNames())
                && CollectionUtils.isEmpty(offlineMedicalRecordDetailVO.getPrescriptionInfo().getMedicationNames())) {
            offlineMedicalRecordDetailVO.getPrescriptionInfo().setMedicationNames(offlineMedicalRecordDetailVO.getMedicationNames());
        }
        return reserveOrderVoData;
    }

    /**
     * 补充诊疗记录后置操作
     *
     * @param supplementMedicalRecordVO 补充诊疗记录返回值
     * @author liuqiuyi
     * @date 2024/11/15 09:38
     */
    @Override
    public void supplementMedicalRecordPostProcessor(SupplementMedicalRecordVO supplementMedicalRecordVO) {
        log.info("补充诊疗记录后置操作的参数为:{}", JSONUtil.toJsonStr(supplementMedicalRecordVO));
        // 开启医患的全病程周期
        execStartDiseaseCourseCycle(supplementMedicalRecordVO.getPatientDiseaseId());
    }

    /**
     * 开启医患的全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/15 10:59
     */
    private void execStartDiseaseCourseCycle(String patientDiseaseId) {
        if (StrUtil.isBlank(patientDiseaseId)) {
            return;
        }
        PatientDisease patientDisease = patientDiseaseRepository.findById(patientDiseaseId).orElse(null);
        if (Objects.isNull(patientDisease)) {
            log.error("根据线下病历id未查询到数据,参数为:{}", patientDiseaseId);
            return;
        }
        // 1.组装参数
        MedicalRecordsInfoMsg medicalRecordsInfoMsg = MedicalRecordsInfoMsg.builder().medicalRecordsId(patientDiseaseId).build();
        InnerBindBdInfoVO bindBdByDoctorId = doctorFeignClient.getDoctorBindBdByDoctorId(patientDisease.getDoctorId());
        // 2.发送开启全病程周期的异步事件
        StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg = StartDiseaseCourseCycleMqMsg.builder()
                .ucPatientId(patientDisease.getUcPatientId())
                .patientId(patientDisease.getPatientId())
                .ucDoctorId(patientDisease.getUcDoctorId())
                .doctorId(patientDisease.getDoctorId())
                .bdId((Objects.isNull(bindBdByDoctorId) || Objects.isNull(bindBdByDoctorId.getBdId())) ? 0L : bindBdByDoctorId.getBdId())
                .businessTime(patientDisease.getCreateAt())
                .businessType(DiseaseCourseCycleBusinessTypeEnum.ADD_MEDICAL_RECORDS.getCode())
                .medicalRecordsInfoMsg(medicalRecordsInfoMsg)
                .build();
        mqMessageHandler.sendMsg(mqTopicConfig.getStartDiseaseCourseCycleTopic(), null, startDiseaseCourseCycleMqMsg);
        log.info("开启医患的全病程周期,请求的参数为:{}", JSONUtil.toJsonStr(startDiseaseCourseCycleMqMsg));
    }

    private PatientDiseaseDTO convertToDTO(PatientDisease disease) {
        PatientDiseaseDTO dto = new PatientDiseaseDTO();
        dto.setId(disease.getId());
        dto.setUcPatientId(disease.getUcPatientId());
        dto.setUcDoctorId(disease.getUcDoctorId());
        dto.setCreateAt(disease.getCreateAt());
        dto.setNotNeedReserve(disease.getNotNeedReserve());
        return dto;
    }

    /**
     * 获取患者的诊断次数信息
     *
     * @param patientDiseaseCountRequest
     * @return
     */
    @Override
    public PatientDiseaseCountInfoVo patientDiseaseCount(PatientDiseaseCountRequest patientDiseaseCountRequest) {
        log.info("获取患者的诊断次数信息,请求参数为：{}", JSONUtil.toJsonStr(patientDiseaseCountRequest));
        Assert.notNull(patientDiseaseCountRequest, "参数不能为空");
        Assert.notNull(patientDiseaseCountRequest.getUcDoctorId(), "医生id不能为空");
        Assert.notNull(patientDiseaseCountRequest.getUcPatientId(), "患者id不能为空");
        PatientDiseaseCountInfoVo patientDiseaseCountInfoVo = new PatientDiseaseCountInfoVo();
        // 1.获取患者的所有诊断信息
        List<PatientDisease> patientDiseaseList = patientDiseaseDao.queryDiagnosisByIdAndCreateTime(patientDiseaseCountRequest.getUcDoctorId(), patientDiseaseCountRequest.getUcPatientId());
        if (CollUtil.isEmpty(patientDiseaseList)) {
            return patientDiseaseCountInfoVo;
        }
        List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> patientDiseaseBaseInfoVoList = countDiagnosisOccurrences(patientDiseaseList);
        if (CollUtil.isNotEmpty(patientDiseaseBaseInfoVoList)) {
            patientDiseaseBaseInfoVoList.sort(Comparator.comparingInt(PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo::getCount).reversed());
            patientDiseaseCountInfoVo.setAllDiagnosisList(patientDiseaseBaseInfoVoList);
        }
        // 2.获取指定时间内的诊断信息
        if (patientDiseaseCountRequest.getCreateTimeStart() != null) {
            List<PatientDisease> recentPatientDiseaseList = patientDiseaseList.stream()
                    .filter(patientDisease -> patientDisease.getCreateAt().after(patientDiseaseCountRequest.getCreateTimeStart()))
                    .collect(Collectors.toList());
            List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> recentPatientDiseaseBaseInfoList = countDiagnosisOccurrences(recentPatientDiseaseList);
            if (CollUtil.isNotEmpty(recentPatientDiseaseBaseInfoList)) {
                recentPatientDiseaseBaseInfoList.sort(Comparator.comparingInt(PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo::getCount).reversed());
                patientDiseaseCountInfoVo.setRecentDiagnosisList(recentPatientDiseaseBaseInfoList);
            }
        }
        // 3.获取最后一次的诊断信息
        PatientDisease patientDisease = patientDiseaseList.get(0);
        List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> lastPatientDiseaseBaseInfoVoList = countDiagnosisOccurrences(Lists.newArrayList(patientDisease));
        lastPatientDiseaseBaseInfoVoList.sort(Comparator.comparingInt(PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo::getCount).reversed());
        patientDiseaseCountInfoVo.setLastDiagnosisList(lastPatientDiseaseBaseInfoVoList);
        return patientDiseaseCountInfoVo;
    }

    public List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> countDiagnosisOccurrences(List<PatientDisease> patientDiseaseList) {
        if (CollUtil.isEmpty(patientDiseaseList)) {
            return Lists.newArrayList();
        }
        Map<String, Long> onlyKeyCountMap = patientDiseaseList.stream()
                .flatMap(doc -> Optional.ofNullable(doc.getDiagnosisList()).orElse(Lists.newArrayList()).stream())
                .filter(diagnosis -> ObjectUtil.notEqual(diagnosis.getDiagnosisType(), 3))
                .collect(Collectors.groupingBy(
                        diagnosis -> diagnosis.getDiagnosisId() + StrPool.AT + diagnosis.getDiagnosisName() + StrPool.AT + diagnosis.getDiagnosisType(),
                        Collectors.counting()));
        return onlyKeyCountMap.entrySet().stream()
                .map(entry -> {
                    String[] split = entry.getKey().split(StrPool.AT);
                    return PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo.builder()
                            .diagnosisId(Long.valueOf(split[0]))
                            .diagnosisName(split[1])
                            .diagnosisType(Integer.valueOf(split[2]))
                            .count(entry.getValue().intValue())
                            .build();
                }).collect(Collectors.toList());
    }
}
