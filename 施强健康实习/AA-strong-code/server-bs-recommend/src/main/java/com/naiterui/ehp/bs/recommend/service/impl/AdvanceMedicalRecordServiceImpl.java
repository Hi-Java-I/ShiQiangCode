package com.naiterui.ehp.bs.recommend.service.impl;

import java.math.BigDecimal;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.*;
import cn.hutool.json.JSONConfig;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.dto.patient.PatientProfileCommonDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.AutoAdvanceMedicalRecordMqMsg;
import com.drstrong.health.common.mq.MedicationRecommendationSmsMqMsg;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.request.bd.BdAccompanyUpdateReq;
import com.drstrong.health.common.request.prescription.TreatmentPlanPriceRequest;
import com.drstrong.health.common.response.prescription.TreatmentPlanPriceResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.common.vo.*;
import com.drstrong.health.common.vo.mall.MedicationDefaultUsageVO;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.MedicineDetailInfoDTO;
import com.drstrong.health.common.vo.recom.UsageDetailDTO;
import com.drstrong.health.common.vo.scale.ScaleCenterAdvanceConsultationSummaryVO;
import com.drstrong.health.eventtrace.model.event.content.PrescriptionActionEventContent;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.UpdateScaleResultProfileDTO;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.scale.ScaleCenterDrugSettingVO;
import com.drstrong.health.user.vo.scale.ScaleCenterPushDrugVO;
import com.drstrong.health.user.vo.scale.ScaleCenterResultVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.medication.MedicationDefaultUsageBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.ChinesePrescriptionInfoEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.RevisitRemindInfoBO;
import com.naiterui.ehp.bs.recommend.config.AutoAdvanceMedicalRecordConfig;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.config.RecommendCommonConfig;
import com.naiterui.ehp.bs.recommend.constant.AdvanceMedicalRecordConstant;
import com.naiterui.ehp.bs.recommend.constant.PrescriptionEventRecordConstant;
import com.naiterui.ehp.bs.recommend.dto.*;
import com.naiterui.ehp.bs.recommend.dto.prescription.UnionPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.BacklogHandler;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.AdvanceMedicalRecordMapper;
import com.naiterui.ehp.bs.recommend.mapper.HealthPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.ChinesePrescriptionInfoMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.eventTrace.EventTraceService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.properties.AdvanceMedicalRecordProperties;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.RecomVO;
import com.naiterui.ehp.bs.recommend.vo.ShareMedicationRecommendationVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.health.SkuInfo;
import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecommendCureParamVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.*;

/**
 * <p>
 * 预病历表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-04-29
 */
@Service
@Slf4j
public class AdvanceMedicalRecordServiceImpl extends ServiceImpl<AdvanceMedicalRecordMapper, AdvanceMedicalRecord> implements IAdvanceMedicalRecordService {

    private static final String UNITED_RECOMMEND_START = "L";

    private static final String HEALTH_RECOMMEND_START = "H";

    private static final String RECOMMEND_PRESCRIPTION_START = "T";

    @Resource
    private BacklogHandler backlogHandler;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    private DoctorAssistantRemotePlus doctorAssistantRemotePlus;

    @Resource
    private IAdvanceConsultationSummaryService advanceConsultationSummaryService;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private IPrescriptionInstanceServicePolicyService instanceServicePolicyService;

    @Resource
    private ProductRemotePlus productRemotePlus;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private IAdvanceConsultationSummaryService consultationSummaryService;

    @Resource
    private AdvanceMedicalRecordProperties advanceMedicalRecordProperties;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private HealthPrescriptionMapper healthPrescriptionMapper;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private ChinesePrescriptionInfoMapper chinesePrescriptionInfoMapper;

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private RecommendCommonConfig recommendCommonConfig;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private CustomFormRemoteApiPlus customFormRemoteApiPlus;
    
    @Resource
    private IPatientFeignClientPlus patientFeignClientPlus;

    @Resource
    AutoAdvanceMedicalRecordConfig autoAdvanceMedicalRecordConfig;

    @Resource
    IRecomCreaterService recomCreaterService;

    @Resource
    private EventTraceService eventTraceService;

    @Value("${aggreement.dispensing.granules.icon}")
    private String aggreementDispensingGranulesIcon;

    @Value("${aggreement.pills.icon}")
    private String aggreementPillsIcon;

    @Value("${aggreement.pulvis.icon}")
    private String aggreementPulvisIcon;

    @Value("${usage.default.medicationCycle:30}")
    private Integer usageDefaultMedicationCycle;

    @Value("${web.img-url:https://filetest4.drstrong.cn/doctor/images}")
    private String imgUrl;

    @Value("${patient.medication.advice.detail.code:https://filetest4.drstrong.cn/prescription?prescriptionSn=%s&source=%s&redirect=2&doctorId=%s}")
    private String patientMedicationAdviceDetailCode;

    @Value("${patient.medication.advice.weixin.share:/pages/account/login/login?prescriptionSn=%s&source=%s&redirect=2&doctorId=%s}")
    private String patientMedicationAdviceWeiXinShare;

    @Value("${patient.medication.advice.weixin.default-min-version-link}")
    private String patientMedicationAdviceWeiXinDefaultMinVersionLink;

    @Value("${patient.medication.advice.weixin.thumb-cover-image}")
    private String patientMedicationAdviceWeiXinThumbCoverImage;

    @Value("${patient.medication.advice.weixin.title:%s医生已为您指定了用药建议}")
    private String patientMedicationAdviceWeiXinTitle;

    @Value("${patient.medication.advice.weixin.description}")
    private String patientMedicationAdviceWeiXinDescription;

    @Value("${patient.medication.advice.weixin.original-id:gh_eaf5b519d661}")
    private String patientMedicationAdviceWeiXinOriginalId;

    @Value("${patient.medication.advice.weixin.official-version-flag:true}")
    private Boolean patientMedicationAdviceWeiXinOfficialVersionFlag;

    private String[] weekDays = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SaveAdvanceMedicalRecordDTO saveAdvanceMedicalRecord(AdvanceMedicalRecordDTO medicalRecordDTO) {
        Long bdUcId = UserUtil.getUserId();
        log.info("新建预病历参数,param:{}", JSONUtil.toJsonStr(medicalRecordDTO));

        checkPatientInfo(medicalRecordDTO);

        //陪诊记录信息
        BdAccompanyQueryRes bdAccompanyQueryRes = assistantFeignPlus.queryBdAccompanyById(medicalRecordDTO.getAccompanyPatientsRecordId());
        AssertUtils.notNull(bdAccompanyQueryRes, "陪诊记录不存在");

        //医生信息
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(bdAccompanyQueryRes.getDoctorId());
        AssertUtils.notNull(doctorVO, "医生不存在");

        AdvanceMedicalRecord advanceMedicalRecord = new AdvanceMedicalRecord();
        advanceMedicalRecord.setAccompanyPatientsRecordId(medicalRecordDTO.getAccompanyPatientsRecordId());
        Integer medicalRecordType = medicalRecordDTO.getMedicalRecordType();
        advanceMedicalRecord.setMedicalRecordType(medicalRecordType);
        advanceMedicalRecord.setUcDoctorId(doctorVO.getUcUserId());
        String patientName = StrUtil.EMPTY;
        Integer age = null;
        Integer gender = null;
        Boolean autoAdvanceMedicalRecord = Boolean.FALSE;
        if (ObjectUtil.equals(medicalRecordType, AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue())) {
            RecomParamVO recomParamVO = medicalRecordDTO.getRecomParamVO();
            recomParamVO.setDoctorId(doctorVO.getId());
            recomParamVO.setUcDoctorId(doctorVO.getUcUserId());
            List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = PrescriptionCalUtil.constructMedicationInfos(recomParamVO);
            processTreatmentPlanPrice(medicationInfos, recomParamVO, doctorVO);
            // 获取所有的skuCode,校验是否开启自动审核预病历
            autoAdvanceMedicalRecord = checkAutoAdvanceMedicalRecord(recomParamVO.getUcDoctorId(), recomParamVO);
            advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(recomParamVO));
            patientName = recomParamVO.getPatientName();
            age = recomParamVO.getPatientAge();
            gender = recomParamVO.getPatientGender();
        } else if (ObjectUtil.equals(medicalRecordType, AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue())) {
            ChineseMedicinePrescriptionAddVO cmpVO = medicalRecordDTO.getChineseMedicinePrescriptionAddVO();
            cmpVO.setDoctorId(doctorVO.getId());
            cmpVO.setUcDoctorId(doctorVO.getUcUserId());
            List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = buildChineseMedicineInfos(cmpVO);
            processTreatmentPlanPrice(medicationInfos, cmpVO, doctorVO);
            advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(cmpVO));
            patientName = cmpVO.getPatientName();
            age = cmpVO.getPatientAge();
            gender = cmpVO.getPatientGender();
        }
        advanceMedicalRecord.setCreatedBy(bdUcId);
        JSONConfig dateFormatConfig = JSONConfig.create().setDateFormat(DateUtil.DATE_TIME_FORMAT);
        advanceMedicalRecord.setActionEventContent(JSONUtil.toJsonStr(medicalRecordDTO.getPrescriptionActionEventContent(), dateFormatConfig));
        this.save(advanceMedicalRecord);

        //保存预病历小结
        AdvanceConsultationSummaryDTO consultationSummaryDTO = medicalRecordDTO.getConsultationSummaryDTO();
        consultationSummaryDTO.setAdvanceMedicalRecordId(advanceMedicalRecord.getId());
        consultationSummaryDTO.setUcBdId(bdUcId);
        consultationSummaryService.saveAdvanceConsultationSummary(consultationSummaryDTO);

        if (Boolean.FALSE.equals(autoAdvanceMedicalRecord)) {
            //预病历待办生成
            backlogHandler.generateAdvanceMedicalRecordBacklog(advanceMedicalRecord.getId(), bdAccompanyQueryRes);
        }
        //更新陪诊记录状态
        BdAccompanyUpdateReq req = new BdAccompanyUpdateReq();
        req.setId(bdAccompanyQueryRes.getId());
        req.setPatientStatus(BdAccompanyPatientStatusEnum.CONFIRMED_REVISIT.getCode());
        req.setOperator(bdUcId);
        assistantFeignPlus.updateBdAccompany(req);

        return SaveAdvanceMedicalRecordDTO.builder()
                .advanceMedicalRecordId(advanceMedicalRecord.getId())
                .autoAdvanceMedicalRecord(autoAdvanceMedicalRecord)
                .accompanyPatientsRecordId(bdAccompanyQueryRes.getId())
                .build();
    }

    private Boolean checkAutoAdvanceMedicalRecord(Long ucDoctorId, RecomParamVO recomParamVO) {
        // 获取所有的skuCode
        Set<String> skuCodeList = Sets.newHashSet();
        if (CollectionUtil.isNotEmpty(recomParamVO.getWesternMedicines())) {
            skuCodeList.addAll(recomParamVO.getWesternMedicines().stream().map(RecomItemParamVO::getSkuCode).collect(Collectors.toSet()));
        }
        if (CollectionUtil.isNotEmpty(recomParamVO.getAgreementPres())) {
            skuCodeList.addAll(recomParamVO.getAgreementPres().stream().map(UnionPrescriptionInfoDTO::getPrescriptionSn).collect(Collectors.toSet()));
        }
        if (CollectionUtil.isNotEmpty(recomParamVO.getHealthProducts())) {
            skuCodeList.addAll(recomParamVO.getHealthProducts().stream().map(SkuInfo::getSkuCode).collect(Collectors.toSet()));
        }
        return autoAdvanceMedicalRecordConfig.checkAutoAdvanceMedicalRecord(ucDoctorId, skuCodeList);
    }

    @Override
    public PendingProcessingAmrVO updateAdvanceMedicalRecordStateById(Long id, Integer recordState) {
        log.info("修改预病历状态,id:{}, recordState:{}", id, recordState);
        AdvanceMedicalRecord advanceMedicalRecord = this.getById(id);
        AssertUtils.notNull(advanceMedicalRecord, "预病历不存在");
        this.update(Wrappers.<AdvanceMedicalRecord>lambdaUpdate()
                .eq(AdvanceMedicalRecord::getId, id)
                .eq(AdvanceMedicalRecord::getRecordState, AdvanceMedicalRecordStateEnum.TO_BE_CONFIRMED.getValue())
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue())
                .set(AdvanceMedicalRecord::getRecordState, recordState)
                .set(AdvanceMedicalRecord::getChangedBy, advanceMedicalRecord.getUcDoctorId())
                .set(AdvanceMedicalRecord::getChangedAt, LocalDateTime.now())
                .set(AdvanceMedicalRecord::getAuditTime, LocalDateTime.now()));
        //关闭预病历待办
        backlogHandler.completeAdvanceMedicalRecordBacklog(id);
        //查询下一个预病历待办
        BacklogVO nextBackLogInfo = doctorAssistantRemotePlus.getNextBackLogInfo(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue(), id);
        if (Objects.isNull(nextBackLogInfo)) {
            return PendingProcessingAmrVO.builder()
                    .advanceMedicalRecordId(id)
                    .nextAdvanceMedicalRecordId(null)
                    .build();
        }
        AdvanceMedicalRecord nextAdvanceMedicalRecord = this.getById(nextBackLogInfo.getBusinessId());
        return PendingProcessingAmrVO.builder()
                .advanceMedicalRecordId(id)
                .nextAdvanceMedicalRecordId(nextAdvanceMedicalRecord.getId())
                .medicalRecordType(nextAdvanceMedicalRecord.getMedicalRecordType())
                .build();
    }

    @Override
    public AdvanceMedicalRecordDetailVO getAdvanceMedicalRecordInfoById(Long id) {
        AdvanceMedicalRecord advanceMedicalRecord = this.getById(id);
        AssertUtils.notNull(advanceMedicalRecord, "预病历不存在");

        Long medicalRecordId = advanceMedicalRecord.getId();
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByAdvanceMedicalRecordId(medicalRecordId, AdvanceMedicalRecordConstant.ARM_ALREADY_SEND_STATE);

        // 基本参数赋值
        AdvanceMedicalRecordDetailVO vo = buildBaseVO(advanceMedicalRecord, Optional.ofNullable(amrRelationPrescription).map(AmrRelationPrescription::getPrescriptionSn).orElse(StrUtil.EMPTY));

        Long patientUcUserId = 0L;
        Long scaleResultId = 0L;
        String scaleName = "";
        if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())
                || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 查询陪诊记录
            BdAccompanyQueryRes bdAccompanyQueryRes = assistantFeignPlus.queryBdAccompanyById(advanceMedicalRecord.getAccompanyPatientsRecordId());

            AssertUtils.notNull(bdAccompanyQueryRes, "陪诊记录不存在");

            // 获取对应医患信息
            Long doctorId = bdAccompanyQueryRes.getDoctorId();
            patientUcUserId = bdAccompanyQueryRes.getPatientUcUserId();
            DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
            AssertUtils.notNull(doctorVO, "医生不存在");

            vo.setDoctorId(doctorVO.getId());
            vo.setUcDoctorId(doctorVO.getUcUserId());

        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 查询量表结果记录
            scaleResultId = advanceMedicalRecord.getScaleResultId();
            List<ScaleCenterResultVO> scaleCenterResultVOList = ucUserFacadePlus.queryScaleCenterResultByResultIds(Collections.singletonList(scaleResultId));
            if (CollectionUtil.isEmpty(scaleCenterResultVOList)) {
                // 为了客户端显式报错
                throw new com.naiterui.ehp.bp.support.exception.BusinessException(-1, "量表测评记录不存在");
            }

            DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(advanceMedicalRecord.getUcDoctorId());
            AssertUtils.notNull(doctorVO, "医生不存在");

            vo.setDoctorId(doctorVO.getId());
            vo.setUcDoctorId(doctorVO.getUcUserId());

            ScaleCenterResultVO scaleCenterResultVO = scaleCenterResultVOList.get(0);
            patientUcUserId = scaleCenterResultVO.getWritingUserId();
            scaleName = scaleCenterResultVO.getScaleName();
        }

        // 获取对应药品信息
        String prescriptionParam = advanceMedicalRecord.getPrescriptionParam();
        List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> medicineDetailVOList = Lists.newArrayList();
        if (ObjectUtil.equals(advanceMedicalRecord.getMedicalRecordType(), AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue())
                || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            medicineDetailVOList = handleWesternMedicine(vo, prescriptionParam);
        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            medicineDetailVOList = handleChineseMedicine(vo, prescriptionParam);
        }
        vo.setMedicineDetailVOList(medicineDetailVOList);

        // 获取医患绑定关系和对应群组ID
        if (PatientUtils.checkPatientIdExist(patientUcUserId)) {
            PatientPersonalDoctorDTO patientPersonalDoctorDTO = ucUserFacadePlus.selectDoctorPatientBinding(patientUcUserId, vo.getUcDoctorId());
            Boolean binding = ObjectUtil.isNotNull(patientPersonalDoctorDTO) && ObjectUtil.equals(patientPersonalDoctorDTO.getRelationFlag(), 0);
            vo.setPdBinding(binding);
            if (binding) {
                GroupBaseInfoVO groupBaseInfoByBusinessInfo = imRemotePlus.getGroupBaseInfoByBusinessInfo(vo.getUcDoctorId(), StrUtil.toString(patientUcUserId), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                vo.setGroupId(Optional.ofNullable(groupBaseInfoByBusinessInfo).map(GroupBaseInfoVO::getGroupId).orElse(StrUtil.EMPTY));
            }
        }
        setRecordStateAndCodeUrl(vo, advanceMedicalRecord.getRecordState(), Optional.ofNullable(amrRelationPrescription).map(AmrRelationPrescription::getPrescriptionSn).orElse(StrUtil.EMPTY));

        // 获取预问诊小结
        if (ObjectUtil.equals(advanceMedicalRecord.getMedicalRecordType(), AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue())
                || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 预病历预问诊小结
            setConsultationSummary(vo, medicalRecordId);
        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 量表测评预病历预问诊小结（测评结果 + 详情路径）
            setScaleCenterConsultationSummary(vo, scaleResultId, scaleName);
        }
        return vo;
    }

    @Override
    public List<SimpleAdvanceMedicalRecordInfoVO> getByAccompanyPatientsRecordIds(List<Long> accompanyPatientsRecordIds) {
        if (CollUtil.isEmpty(accompanyPatientsRecordIds)) {
            return CollUtil.newArrayList();
        }
        List<AdvanceMedicalRecord> records = this.list(new LambdaQueryWrapper<AdvanceMedicalRecord>()
                .in(AdvanceMedicalRecord::getAccompanyPatientsRecordId, accompanyPatientsRecordIds)
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(AdvanceMedicalRecord::getCreatedAt));
        if (CollUtil.isEmpty(records)) {
            return CollUtil.newArrayList();
        }

        List<Long> advanceMedicalRecordIds = records.stream().map(AdvanceMedicalRecord::getId).collect(Collectors.toList());
        List<AmrRelationPrescription> amrRelationPrescriptions = amrRelationPrescriptionService.getByAdvanceMedicalRecordIds(advanceMedicalRecordIds);

        Map<Long, String> prescriptionSnMap = new HashMap<>();
        Map<String, Boolean> preStatusMap = new HashMap<>();
        Map<String, PrescriptionInstanceRelation> instanceRelationOneMap = new HashMap<>();
        Map<String, DrHealthPrescription> drHealthPrescriptionMap = new HashMap<>();
        Map<String, MedicationRecom> medicationRecomMap = new HashMap<>();
        Map<String, PrescriptionInstanceRelation> parentInstanceRelationMap = new HashMap<>();
        if (CollUtil.isNotEmpty(amrRelationPrescriptions)) {
            // 直接构建 prescriptionSnMap：id -> sn
            prescriptionSnMap = amrRelationPrescriptions.stream()
                    .collect(Collectors.toMap(
                            AmrRelationPrescription::getAdvanceMedicalRecordId,
                            AmrRelationPrescription::getPrescriptionSn,
                            (v1, v2) -> v2
                    ));
            //获取父处方实例
            List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.queryByInstanceSns(new ArrayList<>(prescriptionSnMap.values()));
            parentInstanceRelationMap = instanceRelations.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, v -> v, (v1, v2) -> v1));

            // 获取所有 prescriptionSn，查出所有实例关系
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations =
                    prescriptionInstanceRelationService.listByParentSn(new HashSet<>(prescriptionSnMap.values()));
            // 按 parentSn 分组
            Map<String, List<PrescriptionInstanceRelation>> preMap =
                    prescriptionInstanceRelations.stream()
                            .collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));
            //取第一个实例
            instanceRelationOneMap = prescriptionInstanceRelations.stream()
                    .collect(Collectors.toMap(PrescriptionInstanceRelation::getParentSn, v -> v, (v1, v2) -> v2));

            //获取健康服务方sn
            Set<String> healthSns = prescriptionInstanceRelations.stream()
                    .filter(v -> v.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                    .map(PrescriptionInstanceRelation::getInstanceSn)
                    .collect(toSet());
            //获取其他sn
            Set<String> otherSns = prescriptionInstanceRelations.stream()
                    .filter(v -> !v.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                    .map(PrescriptionInstanceRelation::getInstanceSn)
                    .collect(toSet());

            List<DrHealthPrescription> drHealthPrescriptions = CollUtil.isEmpty(healthSns) ? Lists.newArrayList() : healthPrescriptionMapper.listBySerialNumber(healthSns);
            drHealthPrescriptionMap = drHealthPrescriptions.stream().collect(toMap(DrHealthPrescription::getSerialNumber, v -> v, (v1, v2) -> v2));
            List<MedicationRecom> medicationRecoms = CollUtil.isEmpty(otherSns) ? Lists.newArrayList() : drMedicationRecomService.getBySerialNumbers(otherSns);
            medicationRecomMap = medicationRecoms.stream().collect(toMap(MedicationRecom::getSerialNumber, v -> v, (v1, v2) -> v2));


            Date now = DateUtil.getCurrentDate();
            preMap.forEach((prescriptionSn, relationList) -> {
                PrescriptionInstanceRelation relation = relationList.get(0); // 默认只取第一个
                String instanceSn = relation.getInstanceSn();
                Date expireAt = null;
                if (PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(relation.getInstanceType())) {
                    DrHealthPrescription healthPrescription = healthPrescriptionMapper.getByPrescriptionNote(instanceSn);
                    if (healthPrescription != null) {
                        expireAt = healthPrescription.getExpireAt();
                    }
                } else {
                    MedicationRecom medicationRecom = drMedicationRecomService.getBySerialNumber(instanceSn);
                    if (medicationRecom != null) {
                        expireAt = medicationRecom.getExpireAt();
                    }
                }
                boolean effective = expireAt != null && DateUtil.compareDate(now, expireAt) > 0;
                preStatusMap.put(prescriptionSn, effective);
            });
        }

        Map<Long, String> finalPrescriptionSnMap = prescriptionSnMap;
        Map<String, PrescriptionInstanceRelation> finalInstanceRelationOneMap = instanceRelationOneMap;
        Map<String, DrHealthPrescription> finalDrHealthPrescriptionMap = drHealthPrescriptionMap;
        Map<String, MedicationRecom> finalMedicationRecomMap = medicationRecomMap;
        Map<String, PrescriptionInstanceRelation> finalParentInstanceRelationMap = parentInstanceRelationMap;
        return records.stream().map(record -> {
            SimpleAdvanceMedicalRecordInfoVO recordInfoVO = new SimpleAdvanceMedicalRecordInfoVO();
            recordInfoVO.setAdvanceMedicalRecordId(record.getId());
            recordInfoVO.setRecordState(record.getRecordState());
            recordInfoVO.setAccompanyPatientsRecordId(record.getAccompanyPatientsRecordId());

            Integer medicalRecordType = record.getMedicalRecordType();
            String prescriptionParam = record.getPrescriptionParam();
            List<SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO> medicineDetailList = new ArrayList<>();
            recordInfoVO.setMedicalRecordType(medicalRecordType);
            if (ObjectUtil.equals(medicalRecordType, AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue())
                    || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), medicalRecordType)) {
                RecomParamVO recomParam = JSONUtil.toBean(prescriptionParam, RecomParamVO.class);
                recordInfoVO.setWesternDiagnoses(BeanUtil.copyToList(recomParam.getWesternDiagnosis(), DiagnosisVO.class));
                recordInfoVO.setChineseDiagnoses(BeanUtil.copyToList(recomParam.getChineseDiagnosis(), DiagnosisVO.class));

                // 添加西药项
                if (CollUtil.isNotEmpty(recomParam.getItems())) {
                    for (RecomItemParamVO item : recomParam.getItems()) {
                        medicineDetailList.add(buildMedicineDetailVO(item));
                    }
                }

                // 添加健康品
                if (CollUtil.isNotEmpty(recomParam.getHealthProducts())) {
                    for (SkuInfo product : recomParam.getHealthProducts()) {
                        medicineDetailList.add(buildMedicineDetailVO(product));
                    }
                }

                // 添加协定方
                if (CollUtil.isNotEmpty(recomParam.getAgreementPres())) {
                    Map<String, PrescriptionEntity> prescriptionMap = Optional.ofNullable(
                                    prescriptionService.selectBySnList(
                                            recomParam.getAgreementPres().stream()
                                                    .map(UnionPrescriptionInfoDTO::getPrescriptionSn)
                                                    .collect(Collectors.toList())
                                    )
                            ).orElse(Collections.emptyList())
                            .stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, Function.identity()));

                    for (UnionPrescriptionInfoDTO dto : recomParam.getAgreementPres()) {
                        PrescriptionEntity entity = prescriptionMap.get(dto.getPrescriptionSn());
                        SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO vo = new SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO();
                        vo.setSkuCode(dto.getPrescriptionSn());
                        vo.setSkuName(Optional.ofNullable(entity).map(PrescriptionEntity::getPrescriptionName).orElse(StrUtil.EMPTY));
                        vo.setQuantity(dto.getNum());
                        medicineDetailList.add(vo);
                    }
                }

            } else if (ObjectUtil.equals(medicalRecordType, AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue())) {
                ChineseMedicinePrescriptionAddVO cmpVO = JSONUtil.toBean(prescriptionParam, ChineseMedicinePrescriptionAddVO.class);
                recordInfoVO.setWesternDiagnoses(BeanUtil.copyToList(cmpVO.getWesternDiagnoses(), DiagnosisVO.class));
                recordInfoVO.setChineseDiagnoses(BeanUtil.copyToList(cmpVO.getDiagnoses(), DiagnosisVO.class));

                if (CollUtil.isNotEmpty(cmpVO.getMedicineDetails())) {
                    for (MedicineDetail detail : cmpVO.getMedicineDetails()) {
                        SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO vo = new SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO();
                        vo.setSkuId(detail.getId());
                        vo.setSkuCode(detail.getCode());
                        vo.setSkuName(detail.getName());
                        vo.setQuantity(detail.getDecoctionMilliGram().intValue());
                        medicineDetailList.add(vo);
                    }
                }
            }
            Optional.ofNullable(finalPrescriptionSnMap.get(record.getId()))
                    .filter(StrUtil::isNotEmpty)
                    .ifPresent(sn -> {
                        recordInfoVO.setPrescriptionSn(sn);
                        Optional.ofNullable(finalInstanceRelationOneMap.get(sn))
                                .ifPresent(p -> {
                                    PrescriptionInstanceRelation parentInstance = finalParentInstanceRelationMap.get(sn);
                                    if (PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(p.getInstanceType())) {
                                        DrHealthPrescription drHealthPrescription = finalDrHealthPrescriptionMap.get(p.getInstanceSn());
                                        recordInfoVO.setBuyState(getBuyState(drHealthPrescription, DrHealthPrescription::getInvalid, DrHealthPrescription::getStatus, DrHealthPrescription::getExpireAt, parentInstance));
                                    } else {
                                        MedicationRecom medicationRecom = finalMedicationRecomMap.get(p.getInstanceSn());
                                        recordInfoVO.setBuyState(getBuyState(medicationRecom, MedicationRecom::getInvalid, MedicationRecom::getStatus, MedicationRecom::getExpireAt, parentInstance));
                                    }
                                });
                    });
            recordInfoVO.setMedicineDetailVOList(medicineDetailList);
            return recordInfoVO;
        }).collect(Collectors.toList());
    }

    @Override
    public List<SimpleAdvanceMedicalRecordInfoVO> getAdvanceByScaleResultIds(List<Long> advanceScaleResultIds) {
        if (CollUtil.isEmpty(advanceScaleResultIds)) {
            return CollUtil.newArrayList();
        }
        List<AdvanceMedicalRecord> records = this.list(new LambdaQueryWrapper<AdvanceMedicalRecord>()
                .in(AdvanceMedicalRecord::getScaleResultId, advanceScaleResultIds)
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(AdvanceMedicalRecord::getCreatedAt));
        if (CollUtil.isEmpty(records)) {
            return CollUtil.newArrayList();
        }

        List<Long> advanceMedicalRecordIds = records.stream().map(AdvanceMedicalRecord::getId).collect(Collectors.toList());
        List<AmrRelationPrescription> amrRelationPrescriptions = amrRelationPrescriptionService.getByAdvanceMedicalRecordIds(advanceMedicalRecordIds);

        Map<Long, String> prescriptionSnMap = new HashMap<>();
        Map<String, Boolean> preStatusMap = new HashMap<>();
        Map<String, PrescriptionInstanceRelation> instanceRelationOneMap = new HashMap<>();
        Map<String, DrHealthPrescription> drHealthPrescriptionMap = new HashMap<>();
        Map<String, MedicationRecom> medicationRecomMap = new HashMap<>();
        Map<String, PrescriptionInstanceRelation> parentInstanceRelationMap = new HashMap<>();
        if (CollUtil.isNotEmpty(amrRelationPrescriptions)) {
            // 直接构建 prescriptionSnMap：id -> sn
            prescriptionSnMap = amrRelationPrescriptions.stream()
                    .collect(Collectors.toMap(
                            AmrRelationPrescription::getAdvanceMedicalRecordId,
                            AmrRelationPrescription::getPrescriptionSn,
                            (v1, v2) -> v2
                    ));
            //获取父处方实例
            List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.queryByInstanceSns(new ArrayList<>(prescriptionSnMap.values()));
            parentInstanceRelationMap = instanceRelations.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, v -> v, (v1, v2) -> v1));

            // 获取所有 prescriptionSn，查出所有实例关系
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations =
                    prescriptionInstanceRelationService.listByParentSn(new HashSet<>(prescriptionSnMap.values()));
            // 按 parentSn 分组
            Map<String, List<PrescriptionInstanceRelation>> preMap =
                    prescriptionInstanceRelations.stream()
                            .collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));
            //取第一个实例
            instanceRelationOneMap = prescriptionInstanceRelations.stream()
                    .collect(Collectors.toMap(PrescriptionInstanceRelation::getParentSn, v -> v, (v1, v2) -> v2));

            //获取健康服务方sn
            Set<String> healthSns = prescriptionInstanceRelations.stream()
                    .filter(v -> v.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                    .map(PrescriptionInstanceRelation::getInstanceSn)
                    .collect(toSet());
            //获取其他sn
            Set<String> otherSns = prescriptionInstanceRelations.stream()
                    .filter(v -> !v.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                    .map(PrescriptionInstanceRelation::getInstanceSn)
                    .collect(toSet());

            List<DrHealthPrescription> drHealthPrescriptions = CollUtil.isEmpty(healthSns) ? Lists.newArrayList() : healthPrescriptionMapper.listBySerialNumber(healthSns);
            drHealthPrescriptionMap = drHealthPrescriptions.stream().collect(toMap(DrHealthPrescription::getSerialNumber, v -> v, (v1, v2) -> v2));
            List<MedicationRecom> medicationRecoms = CollUtil.isEmpty(otherSns) ? Lists.newArrayList() : drMedicationRecomService.getBySerialNumbers(otherSns);
            medicationRecomMap = medicationRecoms.stream().collect(toMap(MedicationRecom::getSerialNumber, v -> v, (v1, v2) -> v2));


            Date now = DateUtil.getCurrentDate();
            preMap.forEach((prescriptionSn, relationList) -> {
                PrescriptionInstanceRelation relation = relationList.get(0); // 默认只取第一个
                String instanceSn = relation.getInstanceSn();
                Date expireAt = null;
                if (PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(relation.getInstanceType())) {
                    DrHealthPrescription healthPrescription = healthPrescriptionMapper.getByPrescriptionNote(instanceSn);
                    if (healthPrescription != null) {
                        expireAt = healthPrescription.getExpireAt();
                    }
                } else {
                    MedicationRecom medicationRecom = drMedicationRecomService.getBySerialNumber(instanceSn);
                    if (medicationRecom != null) {
                        expireAt = medicationRecom.getExpireAt();
                    }
                }
                boolean effective = expireAt != null && DateUtil.compareDate(now, expireAt) > 0;
                preStatusMap.put(prescriptionSn, effective);
            });
        }

        Map<Long, String> finalPrescriptionSnMap = prescriptionSnMap;
        Map<String, PrescriptionInstanceRelation> finalInstanceRelationOneMap = instanceRelationOneMap;
        Map<String, DrHealthPrescription> finalDrHealthPrescriptionMap = drHealthPrescriptionMap;
        Map<String, MedicationRecom> finalMedicationRecomMap = medicationRecomMap;
        Map<String, PrescriptionInstanceRelation> finalParentInstanceRelationMap = parentInstanceRelationMap;
        return records.stream().map(record -> {
            SimpleAdvanceMedicalRecordInfoVO recordInfoVO = new SimpleAdvanceMedicalRecordInfoVO();
            recordInfoVO.setCreatedAt(Date.from(record.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()));
            recordInfoVO.setAdvanceMedicalRecordId(record.getId());
            recordInfoVO.setRecordState(record.getRecordState());
            recordInfoVO.setAccompanyPatientsRecordId(record.getAccompanyPatientsRecordId());
            recordInfoVO.setScaleResultId(record.getScaleResultId());
            recordInfoVO.setUcDoctorId(record.getUcDoctorId());

            Integer medicalRecordType = record.getMedicalRecordType();
            String prescriptionParam = record.getPrescriptionParam();
            List<SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO> medicineDetailList = new ArrayList<>();
            recordInfoVO.setMedicalRecordType(medicalRecordType);
            if (ObjectUtil.equals(medicalRecordType, AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue())
                    || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), medicalRecordType)) {
                RecomParamVO recomParam = JSONUtil.toBean(prescriptionParam, RecomParamVO.class);
                recordInfoVO.setWesternDiagnoses(BeanUtil.copyToList(recomParam.getWesternDiagnosis(), DiagnosisVO.class));
                recordInfoVO.setChineseDiagnoses(BeanUtil.copyToList(recomParam.getChineseDiagnosis(), DiagnosisVO.class));

                // 添加西药项
                if (CollUtil.isNotEmpty(recomParam.getItems())) {
                    for (RecomItemParamVO item : recomParam.getItems()) {
                        medicineDetailList.add(buildMedicineDetailVO(item));
                    }
                }

                // 添加健康品
                if (CollUtil.isNotEmpty(recomParam.getHealthProducts())) {
                    for (SkuInfo product : recomParam.getHealthProducts()) {
                        medicineDetailList.add(buildMedicineDetailVO(product));
                    }
                }

                // 添加协定方
                if (CollUtil.isNotEmpty(recomParam.getAgreementPres())) {
                    Map<String, PrescriptionEntity> prescriptionMap = Optional.ofNullable(
                                    prescriptionService.selectBySnList(
                                            recomParam.getAgreementPres().stream()
                                                    .map(UnionPrescriptionInfoDTO::getPrescriptionSn)
                                                    .collect(Collectors.toList())
                                    )
                            ).orElse(Collections.emptyList())
                            .stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, Function.identity()));

                    for (UnionPrescriptionInfoDTO dto : recomParam.getAgreementPres()) {
                        PrescriptionEntity entity = prescriptionMap.get(dto.getPrescriptionSn());
                        SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO vo = new SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO();
                        vo.setSkuCode(dto.getPrescriptionSn());
                        vo.setSkuName(Optional.ofNullable(entity).map(PrescriptionEntity::getPrescriptionName).orElse(StrUtil.EMPTY));
                        vo.setQuantity(dto.getNum());
                        medicineDetailList.add(vo);
                    }
                }

                // 赋值就诊人信息
                if (ObjectUtil.isNotNull(recomParam.getPatientProfileId())) {
                    recordInfoVO.setPatientProfileId(recomParam.getPatientProfileId());
                }

            } else if (ObjectUtil.equals(medicalRecordType, AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue())) {
                ChineseMedicinePrescriptionAddVO cmpVO = JSONUtil.toBean(prescriptionParam, ChineseMedicinePrescriptionAddVO.class);
                recordInfoVO.setWesternDiagnoses(BeanUtil.copyToList(cmpVO.getWesternDiagnoses(), DiagnosisVO.class));
                recordInfoVO.setChineseDiagnoses(BeanUtil.copyToList(cmpVO.getDiagnoses(), DiagnosisVO.class));

                if (CollUtil.isNotEmpty(cmpVO.getMedicineDetails())) {
                    for (MedicineDetail detail : cmpVO.getMedicineDetails()) {
                        SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO vo = new SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO();
                        vo.setSkuId(detail.getId());
                        vo.setSkuCode(detail.getCode());
                        vo.setSkuName(detail.getName());
                        vo.setQuantity(detail.getDecoctionMilliGram().intValue());
                        medicineDetailList.add(vo);
                    }
                }
            }
            Optional.ofNullable(finalPrescriptionSnMap.get(record.getId()))
                    .filter(StrUtil::isNotEmpty)
                    .ifPresent(sn -> {
                        recordInfoVO.setPrescriptionSn(sn);
                        Optional.ofNullable(finalInstanceRelationOneMap.get(sn))
                                .ifPresent(p -> {
                                    PrescriptionInstanceRelation parentInstance = finalParentInstanceRelationMap.get(sn);
                                    if (PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(p.getInstanceType())) {
                                        DrHealthPrescription drHealthPrescription = finalDrHealthPrescriptionMap.get(p.getInstanceSn());
                                        recordInfoVO.setBuyState(getBuyState(drHealthPrescription, DrHealthPrescription::getInvalid, DrHealthPrescription::getStatus, DrHealthPrescription::getExpireAt, parentInstance));
                                    } else {
                                        MedicationRecom medicationRecom = finalMedicationRecomMap.get(p.getInstanceSn());
                                        recordInfoVO.setBuyState(getBuyState(medicationRecom, MedicationRecom::getInvalid, MedicationRecom::getStatus, MedicationRecom::getExpireAt, parentInstance));
                                    }
                                });
                    });
            recordInfoVO.setMedicineDetailVOList(medicineDetailList);
            return recordInfoVO;
        }).collect(Collectors.toList());
    }

    public <T> Integer getBuyState(
            T target,
            Function<T, Integer> invalidGetter,
            Function<T, Integer> statusGetter,
            Function<T, Date> expireAtGetter,
            PrescriptionInstanceRelation parentInstance) {

        //作废
        Integer invalid = invalidGetter.apply(target);
        if (invalid != null && invalid == 1) {
            return BdAccompanyRecomStatusEmun.INVALID.getCode();
        }

        if (Objects.isNull(parentInstance)) {
            return null;
        }
        //未购 过期 已购
        Integer status = parentInstance.getBuyState();
        if (status == null) {
            return null;
        }

        if (status < 2) {
            Date expireAt = expireAtGetter.apply(target);
            boolean isExpired = expireAt != null && expireAt.before(new Date());
            return isExpired
                    ? BdAccompanyRecomStatusEmun.CANCELED.getCode()
                    : BdAccompanyRecomStatusEmun.UN_PURCHASED.getCode();
        } else {
            return BdAccompanyRecomStatusEmun.ALL_PURCHASE.getCode();
        }
    }

    @Override
    public List<SimpleAdvanceMedicalRecordInfoVO> countByAccompanyPatientsRecordIds(List<Long> accompanyPatientsRecordIds) {
        if (CollUtil.isEmpty(accompanyPatientsRecordIds)) {
            return Lists.newArrayList();
        }
        List<AdvanceMedicalRecord> records = this.list(new LambdaQueryWrapper<AdvanceMedicalRecord>()
                .in(AdvanceMedicalRecord::getAccompanyPatientsRecordId, accompanyPatientsRecordIds)
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue()));

        return records.stream().map(record -> {
            SimpleAdvanceMedicalRecordInfoVO recordInfoVO = new SimpleAdvanceMedicalRecordInfoVO();
            recordInfoVO.setAdvanceMedicalRecordId(record.getId());
            recordInfoVO.setRecordState(record.getRecordState());
            recordInfoVO.setMedicalRecordType(record.getMedicalRecordType());
            return recordInfoVO;
        }).collect(Collectors.toList());
    }

    // 辅助构建方法
    private SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO buildMedicineDetailVO(RecomItemParamVO item) {
        SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO vo = new SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO();
        vo.setSkuId(item.getSkuId());
        vo.setSkuName(item.getProductName());
        vo.setQuantity(item.getQuantity());
        vo.setBackup(item.getBackup());
        vo.setDrugCycle(item.getDrugCycle());
        vo.setDrugCycleUnit(item.getDrugCycleUnit());
        vo.setUsageStr(item.getUsage());
        return vo;
    }

    private SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO buildMedicineDetailVO(SkuInfo sku) {
        SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO vo = new SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO();
        vo.setSkuId(sku.getSkuId());
        vo.setSkuName(sku.getSkuName());
        vo.setQuantity(sku.getQuantity());
        return vo;
    }

    private List<TreatmentPlanPriceRequest.RpMedicationInfo> buildChineseMedicineInfos(ChineseMedicinePrescriptionAddVO cmpVO) {
        List<MedicineDetail> medicineDetails = cmpVO.getMedicineDetails();
        Integer postsNum = cmpVO.getUsage().getPostsNum();
        List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = new ArrayList<>();

        for (MedicineDetail medicineDetail : medicineDetails) {
            TreatmentPlanPriceRequest.RpMedicationInfo info = TreatmentPlanPriceRequest.RpMedicationInfo.builder()
                    .rpSkuId(medicineDetail.getId())
                    .rpType(ProductTypeEnum.CHINESE.getCode())
                    .rpNum(NumberUtil.mul(medicineDetail.getDecoctionMilliGram(), postsNum))
                    .build();
            medicationInfos.add(info);
        }
        return medicationInfos;
    }

    private void processTreatmentPlanPrice(List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos, Object prescriptionVO, DoctorVO doctorVO) {
        TreatmentPlanPriceRequest request = new TreatmentPlanPriceRequest();
        request.setMedicationInfos(medicationInfos);
        request.setUcDoctorId(Optional.of(doctorVO).map(DoctorVO::getUcUserId).orElse(0L));
        TreatmentPlanPriceResponse response = instanceServicePolicyService.queryTreatmentPlanPrice(request);
        ServicePackageDetailVO matchServicePackage = mallServicePlus.matchServicePackage(Optional.of(doctorVO)
                .map(DoctorVO::getAgencyId)
                .map(Integer::longValue)
                .orElse(Long.valueOf(AgencyIdEnum.TONG_LU.getCode())), response.getPolicyFee());
        if (prescriptionVO instanceof RecomParamVO) {
            RecomParamVO vo = (RecomParamVO) prescriptionVO;
            vo.setMedicineFee(response.getDrugFee());
            vo.setPolicyFee(response.getPolicyFee());
            vo.setServicePackageFee(response.getCourseDiseaseServiceFee());
            vo.setPolicyPreferentialFee(response.getPolicyPreferentialFee());
            vo.setPreferentialPostServiceFee(BigDecimal.ZERO);
            vo.setServiceRoundOffFee(response.getPolicyPreferentialFee());
            vo.setEquityInfoList(BeanUtil.copyToList(matchServicePackage.getPackageServiceInfoList(), PackageServiceEquityInfoVO.class));
            vo.setDoctorSelfSetFee(BigDecimal.ZERO);
            vo.setPostServiceFee(response.getCourseDiseaseServiceFee());
        } else if (prescriptionVO instanceof ChineseMedicinePrescriptionAddVO) {
            ChineseMedicinePrescriptionAddVO vo = (ChineseMedicinePrescriptionAddVO) prescriptionVO;
            vo.setMedicineFee(response.getDrugFee());
            vo.setPolicyFee(response.getPolicyFee());
            vo.setServicePackageFee(response.getCourseDiseaseServiceFee());
            vo.setPolicyPreferentialFee(response.getPolicyPreferentialFee());
            vo.setPreferentialPostServiceFee(BigDecimal.ZERO);
            vo.setServiceRoundOffFee(response.getPolicyPreferentialFee());
            vo.setDoctorSelfSetFee(BigDecimal.ZERO);
            vo.setPostServiceFee(response.getCourseDiseaseServiceFee());
            vo.setEquityInfoList(BeanUtil.copyToList(matchServicePackage.getPackageServiceInfoList(), PackageServiceEquityInfoVO.class));
            if (!StrUtil.equals(vo.getFinalServicePackageCode(), matchServicePackage.getServicePackageCode())) {
                ServicePackageDetailVO finalServicePackageDetail = productRemotePlus.queryPackageDetail(vo.getFinalServicePackageCode());
                vo.setDoctorSelfSetFee(NumberUtil.sub(finalServicePackageDetail.getPrice(), matchServicePackage.getPrice()));
                vo.setEquityInfoList(BeanUtil.copyToList(finalServicePackageDetail.getPackageServiceInfoList(), PackageServiceEquityInfoVO.class));
            }
        }
    }

    @Override
    public List<SimpleAdvanceMedicalRecordInfoVO> getPatientNoPayRecordIds(List<Long> accompanyPatientsRecordIds) {
        log.info("getPatientNoPayRecordIds param:{}", accompanyPatientsRecordIds);
        List<SimpleAdvanceMedicalRecordInfoVO> medicalRecordInfoVOS = getByAccompanyPatientsRecordIds(accompanyPatientsRecordIds);
        return medicalRecordInfoVOS.stream()
                .filter(vo -> AdvanceMedicalRecordStateEnum.CONFIRMED.getValue().equals(vo.getRecordState()))
                .filter(vo -> InstanceBuyStateEnum.UN_PURCHASED.getValue().equals(vo.getBuyState()))
                .collect(Collectors.toList());
    }

    private AdvanceMedicalRecordDetailVO buildBaseVO(AdvanceMedicalRecord record, String parentInstanceSn) {
        AdvanceMedicalRecordDetailVO vo = new AdvanceMedicalRecordDetailVO();
        vo.setAdvanceMedicalRecordId(record.getId());
        vo.setParentInstanceSn(Optional.ofNullable(parentInstanceSn).orElse(StrUtil.EMPTY));
        vo.setMedicalRecordType(record.getMedicalRecordType());
        vo.setPdBinding(Boolean.FALSE);
        vo.setActionEventContent(record.getActionEventContent());
        return vo;
    }

    private List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> handleWesternMedicine(AdvanceMedicalRecordDetailVO vo, String param) {
        RecomParamVO recomParamVO = JSONUtil.toBean(param, RecomParamVO.class);
        vo.setWesternDiagnoses(BeanUtil.copyToList(recomParamVO.getWesternDiagnosis(), DiagnosisVO.class));
        vo.setChineseDiagnoses(BeanUtil.copyToList(recomParamVO.getChineseDiagnosis(), DiagnosisVO.class));
        vo.setEquityInfoList(recomParamVO.getEquityInfoList());
        if (ObjectUtil.isNotNull(recomParamVO.getRevisitRemindInfo())) {
            AdvanceMedicalRecordDetailVO.RevisitInfoVO revisitInfoVO = BeanUtil.copyProperties(recomParamVO.getRevisitRemindInfo(), AdvanceMedicalRecordDetailVO.RevisitInfoVO.class);
            revisitInfoVO.setReserveDateStr(getRevisitDateStr(revisitInfoVO.getReserveDate()));
            vo.setRevisitInfoVO(revisitInfoVO);
        }
        vo.setRemark(recomParamVO.getRemark());
        vo.setMainComplaint(recomParamVO.getMainComplaint());
        List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> list = new ArrayList<>();
        fillFromWesternItems(vo, list, recomParamVO);
        fillFromAgreements(vo, list, recomParamVO);
        fillFromHealthProducts(vo, list, recomParamVO);
        vo.setTaboo(recomParamVO.getTaboo());
        vo.setAdvice(recomParamVO.getAdvice());
        vo.setPatientAge(recomParamVO.getPatientAge());
        vo.setPatientName(recomParamVO.getPatientName());
        vo.setPatientGender(recomParamVO.getPatientGender());
        BigDecimal medicineFee = recomParamVO.getMedicineFee();
        vo.setServiceRoundOffFee(recomParamVO.getServiceRoundOffFee());
        vo.setPolicyPreferentialFee(recomParamVO.getPolicyPreferentialFee());
        vo.setMedicineFee(medicineFee);
        vo.setPolicyFee(recomParamVO.getPolicyFee());
        vo.setDoctorSelfSetFee(recomParamVO.getDoctorSelfSetFee());
        vo.setCureServiceAmount(
                Optional.of(recomParamVO)
                        .map(RecomParamVO::getRecommendCureParamVO)
                        .map(RecommendCureParamVO::getPayAmountYuan).orElse(BigDecimal.ZERO)
        );

        vo.setPostServiceFee(recomParamVO.getServicePackageFee());
        vo.setPreferentialPostServiceFee(NumberUtil.sub(recomParamVO.getServicePackageFee(), recomParamVO.getServiceRoundOffFee()));

        BigDecimal total = NumberUtil.add(BigDecimalUtil.Y2F(medicineFee), recomParamVO.getPolicyFee());
        vo.setSummationAmount(NumberUtil.add(BigDecimalUtil.F2Y(total), recomParamVO.getDoctorSelfSetFee(), Optional.of(recomParamVO).map(RecomParamVO::getRecommendCureParamVO).map(RecommendCureParamVO::getPayAmountYuan).orElse(BigDecimal.ZERO)));
        vo.setPatientId(recomParamVO.getPatientId());
        vo.setUcPatientId(recomParamVO.getUcPatientId());
        return list;
    }

    private List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> handleChineseMedicine(AdvanceMedicalRecordDetailVO vo, String param) {
        ChineseMedicinePrescriptionAddVO cmpVO = JSONUtil.toBean(param, ChineseMedicinePrescriptionAddVO.class);

        vo.setWesternDiagnoses(BeanUtil.copyToList(cmpVO.getWesternDiagnoses(), DiagnosisVO.class));
        vo.setChineseDiagnoses(BeanUtil.copyToList(cmpVO.getDiagnoses(), DiagnosisVO.class));

        vo.setEquityInfoList(cmpVO.getEquityInfoList());
        if (ObjectUtil.isNotNull(cmpVO.getRevisitRemindInfo())) {
            AdvanceMedicalRecordDetailVO.RevisitInfoVO revisitInfoVO = BeanUtil.copyProperties(cmpVO.getRevisitRemindInfo(), AdvanceMedicalRecordDetailVO.RevisitInfoVO.class);
            revisitInfoVO.setReserveDateStr(getRevisitDateStr(revisitInfoVO.getReserveDate()));
            vo.setRevisitInfoVO(revisitInfoVO);
        }
        vo.setRemark(cmpVO.getRemark());
        vo.setMainComplaint(cmpVO.getMainComplaint());
        vo.setChineseMedicines(JSONUtil.toJsonStr(cmpVO.getMedicineDetails()));
        vo.setTaboo(cmpVO.getTaboo());
        vo.setAdvice(cmpVO.getAdvice());
        vo.setUsage(JSONUtil.toJsonStr(cmpVO.getUsage()));
        vo.setPatientAge(cmpVO.getPatientAge());
        vo.setPatientName(cmpVO.getPatientName());
        vo.setPatientGender(cmpVO.getPatientGender());
        BigDecimal medicineFee = cmpVO.getMedicineFee();
        vo.setMedicineFee(medicineFee);
        vo.setPostServiceFee(cmpVO.getFinalServicePackageFee());
        vo.setPreferentialPostServiceFee(NumberUtil.sub(cmpVO.getFinalServicePackageFee(), cmpVO.getServiceRoundOffFee()));
        vo.setServiceRoundOffFee(cmpVO.getServiceRoundOffFee());
        vo.setPolicyPreferentialFee(cmpVO.getPolicyPreferentialFee());
        vo.setPolicyFee(cmpVO.getPolicyFee());
        vo.setDoctorSelfSetFee(cmpVO.getDoctorSelfSetFee());
        vo.setCureServiceAmount(
                Optional.of(cmpVO)
                        .map(ChineseMedicinePrescriptionAddVO::getRecommendCureParamVO)
                        .map(RecommendCureParamVO::getPayAmountYuan).orElse(BigDecimal.ZERO)
        );
        BigDecimal total = NumberUtil.add(BigDecimalUtil.Y2F(medicineFee), cmpVO.getPolicyFee());
        vo.setSummationAmount(NumberUtil.add(BigDecimalUtil.F2Y(total), cmpVO.getDoctorSelfSetFee(), Optional.of(cmpVO).map(ChineseMedicinePrescriptionAddVO::getRecommendCureParamVO).map(RecommendCureParamVO::getPayAmountYuan).orElse(BigDecimal.ZERO)));
        vo.setPatientId(cmpVO.getPatientId());
        vo.setUcPatientId(cmpVO.getUcPatientId());
        vo.setServicePackageCode(cmpVO.getServicePackageCode());
        vo.setFinalServicePackageCode(cmpVO.getFinalServicePackageCode());
        return cmpVO.getMedicineDetails().stream().map(md -> {
            AdvanceMedicalRecordDetailVO.MedicineDetailVO vo1 = new AdvanceMedicalRecordDetailVO.MedicineDetailVO();
            vo1.setSkuId(md.getId());
            vo1.setSkuCode(md.getCode());
            vo1.setSkuName(md.getName());
            vo1.setQuantity(md.getDecoctionGram());
            vo1.setSkuType(ProductTypeEnum.CHINESE.getCode());
            return vo1;
        }).collect(Collectors.toList());
    }

    private void fillFromWesternItems(AdvanceMedicalRecordDetailVO vo, List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> list, RecomParamVO recomParamVO) {
        List<RecomItemParamVO> items = recomParamVO.getItems();
        List<UnionPrescriptionInfoDTO> recommendPres = recomParamVO.getRecommendPres();
        List<RecomItemParamVO> westernMedicines = recomParamVO.getWesternMedicines();
        if (CollUtil.isNotEmpty(items)) {
            DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(vo.getDoctorId());
            Long agencyId = Optional.ofNullable(doctorVO)
                    .map(DoctorVO::getAgencyId)
                    .filter(Objects::nonNull)
                    .map(Long::valueOf)
                    .orElse(Long.valueOf(AgencyContant.TONGLU_AGENCY));

            List<Long> skuIds = items.stream().map(RecomItemParamVO::getSkuId).collect(Collectors.toList());
            Map<Long, MedicationDefaultUsageVO> medicinePackageSpecMap = getMedicinePackageSpecMap(skuIds, agencyId);
            List<RecommendSkuInfo> recommendSkuInfoList = skuIds.stream()
                    .map(skuId -> RecommendSkuInfo.builder().skuId(skuId).quantity(1).build())
                    .collect(Collectors.toList());

            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().agencyId(agencyId)
                    .enableCompatibleOld(Boolean.TRUE)
                    .allowQueryLabelInfo(Boolean.TRUE)
                    .recommendSkuInfoList(recommendSkuInfoList).build());
            Map<Long, MedicineDetailInfoVO> detailInfoMap = Stream.of(
                    medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuId, detail -> detail, (v1, v2) -> v1)),
                    medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getOldSkuId, detail -> detail, (v1, v2) -> v1))
            ).flatMap(map -> map.entrySet().stream()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));

            for (RecomItemParamVO item : items) {
                MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(item.getSkuId());
                item.setSkuCode(Optional.of(medicineDetailInfoVO).map(MedicineDetailInfoVO::getSkuCode).orElse(StrUtil.EMPTY));
                item.setImgUrl(Optional.of(medicineDetailInfoVO).map(MedicineDetailInfoVO::getImageUrl).orElse(StrUtil.EMPTY));
                List<SkuLabelInfoVO> skuLabelInfoVOS = Optional.of(medicineDetailInfoVO)
                        .map(MedicineDetailInfoVO::getSkuLabelInfoVOList)
                        .map(l -> BeanUtil.copyToList(l, SkuLabelInfoVO.class))
                        .orElse(Collections.emptyList());
                item.setSkuLabelInfoVOList(skuLabelInfoVOS);
                item.setDefaultUsage(medicinePackageSpecMap.get(item.getSkuId()));
                item.setSpec(medicineDetailInfoVO.getPackingSpec());
                AdvanceMedicalRecordDetailVO.MedicineDetailVO medicineDetailVO = new AdvanceMedicalRecordDetailVO.MedicineDetailVO();
                medicineDetailVO.setSkuId(item.getSkuId());
                medicineDetailVO.setSkuName(item.getProductName());
                medicineDetailVO.setQuantity(NumberUtil.toBigDecimal(item.getQuantity()));
                medicineDetailVO.setBackup(item.getBackup());
                medicineDetailVO.setDrugCycle(item.getDrugCycle());
                medicineDetailVO.setDrugCycleUnit(item.getDrugCycleUnit());
                medicineDetailVO.setUsageStr(item.getUsage());
                medicineDetailVO.setSkuType(ProductTypeEnum.MEDICINE.getCode());
                medicineDetailVO.setSkuLabelInfoVOList(skuLabelInfoVOS);
                medicineDetailVO.setSalePrice(BigDecimalUtil.F2Y(medicineDetailInfoVO.getPrice()));
                medicineDetailVO.setSkuCode(item.getSkuCode());
                list.add(medicineDetailVO);
            }
            if (CollUtil.isNotEmpty(westernMedicines)) {
                for (RecomItemParamVO westernMedicine : westernMedicines) {
                    MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(westernMedicine.getSkuId());
                    westernMedicine.setSkuCode(Optional.of(medicineDetailInfoVO).map(MedicineDetailInfoVO::getSkuCode).orElse(StrUtil.EMPTY));
                    westernMedicine.setImgUrl(Optional.of(medicineDetailInfoVO).map(MedicineDetailInfoVO::getImageUrl).orElse(StrUtil.EMPTY));
                    westernMedicine.setSkuLabelInfoVOList(Optional.of(medicineDetailInfoVO)
                            .map(MedicineDetailInfoVO::getSkuLabelInfoVOList)
                            .map(l -> BeanUtil.copyToList(l, SkuLabelInfoVO.class))
                            .orElse(Collections.emptyList()));
                    westernMedicine.setDefaultUsage(medicinePackageSpecMap.get(westernMedicine.getSkuId()));
                    westernMedicine.setSpec(medicineDetailInfoVO.getPackingSpec());
                }
                vo.setWesternMedicines(JSONUtil.toJsonStr(westernMedicines));
            }
            if (CollUtil.isNotEmpty(recommendPres)) {
                for (UnionPrescriptionInfoDTO recommendPre : recommendPres) {
                    List<RecomItemParamVO> preItems = recommendPre.getItems();
                    for (RecomItemParamVO preItem : preItems) {
                        MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(preItem.getSkuId());
                        preItem.setSkuCode(Optional.of(medicineDetailInfoVO).map(MedicineDetailInfoVO::getSkuCode).orElse(StrUtil.EMPTY));
                        preItem.setImgUrl(Optional.of(medicineDetailInfoVO).map(MedicineDetailInfoVO::getImageUrl).orElse(StrUtil.EMPTY));
                        preItem.setSkuLabelInfoVOList(Optional.of(medicineDetailInfoVO)
                                .map(MedicineDetailInfoVO::getSkuLabelInfoVOList)
                                .map(l -> BeanUtil.copyToList(l, SkuLabelInfoVO.class))
                                .orElse(Collections.emptyList()));
                        preItem.setDefaultUsage(medicinePackageSpecMap.get(preItem.getSkuId()));
                        preItem.setSpec(medicineDetailInfoVO.getPackingSpec());
                    }
                }
                vo.setRecommendPres(JSONUtil.toJsonStr(recommendPres));
            }
        }
    }

    private void fillFromAgreements(AdvanceMedicalRecordDetailVO vo, List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> list, RecomParamVO recomParamVO) {
        List<UnionPrescriptionInfoDTO> agreementPres = recomParamVO.getAgreementPres();
        vo.setAgreementPres(JSONUtil.toJsonStr(agreementPres));
        if (CollUtil.isNotEmpty(agreementPres)) {
            List<String> prescriptionSns = agreementPres.stream().map(UnionPrescriptionInfoDTO::getPrescriptionSn).collect(toList());
            List<PrescriptionVO> prescriptionVOS = prescriptionService.queryPrescriptionInfoByPrescriptionSns(prescriptionSns);
            Map<String, PrescriptionVO> prescriptionMap = Optional.ofNullable(prescriptionVOS)
                    .orElse(Collections.emptyList())
                    .stream()
                    .collect(Collectors.toMap(PrescriptionVO::getPrescriptionSn, Function.identity()));
            Map<String, ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntityMap = chinesePrescriptionInfoMapper.selectList(new LambdaQueryWrapper<ChinesePrescriptionInfoEntity>().in(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSns)
                    .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue())).stream().collect(toMap(ChinesePrescriptionInfoEntity::getPrescriptionSn, dto -> dto, (v1, v2) -> v1));
            for (UnionPrescriptionInfoDTO dto : agreementPres) {
                PrescriptionVO prescriptionVO = prescriptionMap.get(dto.getPrescriptionSn());
                AdvanceMedicalRecordDetailVO.MedicineDetailVO medicineDetailVO = new AdvanceMedicalRecordDetailVO.MedicineDetailVO();
                medicineDetailVO.setSkuCode(dto.getPrescriptionSn());
                medicineDetailVO.setSkuName(
                        Optional.ofNullable(prescriptionVO)
                                .map(PrescriptionVO::getPrescriptionName)
                                .orElse(StrUtil.EMPTY)
                );
                medicineDetailVO.setSkuType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
                medicineDetailVO.setQuantity(NumberUtil.toBigDecimal(dto.getNum()));
                if (ObjectUtil.isNotNull(chinesePrescriptionInfoEntityMap)) {
                    ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = chinesePrescriptionInfoEntityMap.get(dto.getPrescriptionSn());
                    medicineDetailVO.setSalePrice(BigDecimalUtil.F2Y(chinesePrescriptionInfoEntity.getPrice()));
                }
                if (DosageTypeEnum.DISPENSING_GRANULES.getType().equals(prescriptionVO.getDosageType())) {
                    prescriptionVO.setIconInfo(aggreementDispensingGranulesIcon);
                } else if (DosageTypeEnum.PILLS.getType().equals(prescriptionVO.getDosageType())) {
                    prescriptionVO.setIconInfo(aggreementPillsIcon);
                } else if (DosageTypeEnum.PULVIS.getType().equals(prescriptionVO.getDosageType())) {
                    prescriptionVO.setIconInfo(aggreementPulvisIcon);
                }
                Usage usage = dto.getUsage();
                usage.setMedicationFrequencyRemark(prescriptionVO.getUsageDosage().getMedicationFrequencyRemark());
                usage.setUseQuantityUnitRemark(prescriptionVO.getUsageDosage().getUseQuantityUnitRemark());
                usage.setUsageMethodRemark(prescriptionVO.getUsageDosage().getUsageMethodRemark());
                usage.setUsageTimeRemark(prescriptionVO.getUsageDosage().getUsageTimeRemark());
                if (usage.getUseQuantity() < 0) {
                    medicineDetailVO.setUsageStr(usage.getTakeMode() + "，" + usage.getTakeTime() + usage.getUsageTimeRemark() + "，" + usage.getMode() + usage.getUsageMethodRemark() + "，疗程" + usage.getCycle().intValue() + usage.getCycleUnit());
                } else {
                    medicineDetailVO.setUsageStr(usage.getMedicationFrequency() + usage.getMedicationFrequencyRemark() + "，每次" + usage.getUseQuantity().intValue() + usage.getUseQuantityUnit() + usage.getUseQuantityUnitRemark() + "，" + usage.getTakeTime() + usage.getUsageTimeRemark() + "，" + usage.getMode() + usage.getUsageMethodRemark() + "，疗程" + usage.getCycle().intValue() + usage.getCycleUnit());
                }
                list.add(medicineDetailVO);
            }
            vo.setAgreementPres(JSONUtil.toJsonStr(agreementPres));
        }
    }

    private void fillFromHealthProducts(AdvanceMedicalRecordDetailVO vo, List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> list, RecomParamVO recomParamVO) {
        List<SkuInfo> healthProducts = recomParamVO.getHealthProducts();
        vo.setHealthProducts(JSONUtil.toJsonStr(healthProducts));
        if (CollUtil.isNotEmpty(healthProducts)) {
            List<QueryAgencySkuRequest> queryAgencySkuRequestList = new ArrayList<>();
            for (SkuInfo healthProduct : healthProducts) {
                QueryAgencySkuRequest skuRequest = QueryAgencySkuRequest.builder()
                        .skuId(healthProduct.getSkuId()).agencyId(2L)
                        .quantity(1).recommendType(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()).build();
                queryAgencySkuRequestList.add(skuRequest);
            }
            List<SkuBaseDetailInfoResponse> skuBaseDetailInfoResponses = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
            for (SkuInfo healthProduct : healthProducts) {
                Map<Long, SkuBaseDetailInfoResponse> skuMap = skuBaseDetailInfoResponses.stream().collect(toMap(SkuBaseDetailInfoResponse::getSkuId, Function.identity()));
                SkuBaseDetailInfoResponse skuBaseDetailInfoResponse = skuMap.get(healthProduct.getSkuId());
                healthProduct.setUrl(Optional.of(skuBaseDetailInfoResponse).map(SkuBaseDetailInfoResponse::getMasterImageUrl).orElse(StrUtil.EMPTY));
                List<SkuLabelInfoVO> skuLabelInfoVOS = Optional.of(skuBaseDetailInfoResponse)
                        .map(SkuBaseDetailInfoResponse::getLabelDTOList)
                        .map(l -> BeanUtil.copyToList(l, SkuLabelInfoVO.class))
                        .orElse(Collections.emptyList());
                healthProduct.setSkuLabelInfoVOList(skuLabelInfoVOS);

                AdvanceMedicalRecordDetailVO.MedicineDetailVO medicineDetailVO = new AdvanceMedicalRecordDetailVO.MedicineDetailVO();
                medicineDetailVO.setSkuId(healthProduct.getSkuId());
                medicineDetailVO.setSkuCode(healthProduct.getSkuCode());
                medicineDetailVO.setSkuName(healthProduct.getSkuName());
                medicineDetailVO.setQuantity(NumberUtil.toBigDecimal(healthProduct.getQuantity()));
                medicineDetailVO.setSkuType(ProductTypeEnum.HEALTH.getCode());
                medicineDetailVO.setSkuLabelInfoVOList(skuLabelInfoVOS);
                medicineDetailVO.setSalePrice(BigDecimalUtil.F2Y(Long.valueOf(healthProduct.getSalePrice())));
                list.add(medicineDetailVO);
            }
            vo.setHealthProducts(JSONUtil.toJsonStr(healthProducts));
        }
    }


    private void setRecordStateAndCodeUrl(AdvanceMedicalRecordDetailVO vo, Integer recordState, String parentSn) {
        vo.setRecordState(recordState);
        if (StrUtil.isNotEmpty(parentSn)) {
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.listByParentSn(parentSn);
            if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
                log.error("预病历关联治疗方案，子处方不存在,parentSn:{}", parentSn);
                return;
            }
            PrescriptionInstanceRelation childRelation = prescriptionInstanceRelations.stream().findFirst().get();
            vo.setCodeUrl(advanceMedicalRecordProperties.getPrefixUrl()
                    + String.format(AdvanceMedicalRecordConstant.PRESCRIPTION_CODE_URL,
                    parentSn, childRelation.getUcDoctorId()));
            Date expireAt = null;
            if (ObjectUtil.equals(childRelation.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                DrHealthPrescription healthPrescription = healthPrescriptionMapper.getByPrescriptionNote(childRelation.getInstanceSn());
                expireAt = healthPrescription.getExpireAt();
            } else {
                MedicationRecom medicationRecom = drMedicationRecomService.getBySerialNumber(childRelation.getInstanceSn());
                expireAt = medicationRecom.getExpireAt();
            }
            boolean overdue = ObjectUtil.isNotNull(expireAt) && DateUtil.compareDate(DateUtil.getCurrentDate(), expireAt) > 0;
            if (!BooleanUtil.isTrue(overdue)) {
                vo.setTopConfirmDesc(AdvanceMedicalRecordConstant.ADVANCE_MEDICAL_RECORD_PROCESSED);
            }
        }
        if (ObjectUtil.equals(recordState, AdvanceMedicalRecordStateEnum.TO_BE_CONFIRMED.getValue())) {
            vo.setTopConfirmDesc(AdvanceMedicalRecordConstant.REMIND_DOCTOR_CHECK_ADVANCE_MEDICAL_RECORD_DESC);
        }
    }

    private void setConsultationSummary(AdvanceMedicalRecordDetailVO vo, Long medicalRecordId) {
        AdvanceConsultationSummary summary = advanceConsultationSummaryService.queryAdvanceConsultationSummary(medicalRecordId);
        if (ObjectUtil.isNull(summary)) {
            return;
        }
        AdvanceConsultationSummaryVO advanceConsultationSummaryVO = BeanUtil.copyProperties(summary, AdvanceConsultationSummaryVO.class);
        advanceConsultationSummaryVO.setMedicationSupplementDescribeStr(summary.getMedicationSupplementDescribe());
        vo.setAdvanceConsultationSummaryVO(advanceConsultationSummaryVO);
    }

    private void setScaleCenterConsultationSummary(AdvanceMedicalRecordDetailVO vo, Long scaleResultId, String scaleName) {
        FormFillDetailResponse formFillDetailResponse = customFormRemoteApiPlus.getFormFillById(scaleResultId);
        if (ObjectUtil.isNull(formFillDetailResponse)) {
            log.error("未获取到表单填写结果, scaleResultId: {}", scaleResultId);
            return;
        }
        cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(formFillDetailResponse.getFillJson());
        List<ScaleCenterAdvanceConsultationSummaryVO.EvaluationResult> evaluationResults = JSONUtil.parseArray(jsonObject.get("evaluationResults")).toList(ScaleCenterAdvanceConsultationSummaryVO.EvaluationResult.class);
        vo.setScaleCenterAdvanceConsultationSummaryVO(
                ScaleCenterAdvanceConsultationSummaryVO.builder()
                        .scaleName(scaleName)
                        .evaluationResults(evaluationResults)
                        .scaleResultUrl(String.format(recommendCommonConfig.getCustomFormFillDetailUrl(), formFillDetailResponse.getFormId(), scaleResultId))
                        .build());
    }


    private Map<Long, MedicationDefaultUsageVO> getMedicinePackageSpecMap(List<Long> skuIds, Long agencyId) {
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = skuIds.stream()
                .map(skuId -> {
                    QueryAgencySkuRequest request = new QueryAgencySkuRequest();
                    request.setSkuId(skuId);
                    request.setRecommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                    request.setAgencyId(Optional.ofNullable(agencyId).orElse(Long.valueOf(AgencyContant.TONGLU_AGENCY)));
                    return request;
                }).collect(Collectors.toList());
        List<SkuBaseDetailInfoResponse> skuBaseDetailInfoResponses = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
        if (CollUtil.isEmpty(skuBaseDetailInfoResponses)) {
            return MapUtil.empty();
        }

        Map<Long, Long> skuIdMap = skuBaseDetailInfoResponses.stream()
                .collect(Collectors.toMap(SkuBaseDetailInfoResponse::getSkuId, SkuBaseDetailInfoResponse::getOldSkuId, (v1, v2) -> v1));

        List<MedicationDefaultUsageBO> medicineDefaultUsage = mallServicePlus.getMedicineDefaultUsage(skuIdMap.keySet());
        if (CollUtil.isEmpty(medicineDefaultUsage)) {
            return MapUtil.empty();
        }

        Map<Long, MedicationDefaultUsageVO> result = new HashMap<>();
        for (MedicationDefaultUsageBO usageBO : medicineDefaultUsage) {
            MedicationDefaultUsageVO vo = BeanUtil.copyProperties(usageBO, MedicationDefaultUsageVO.class);
            vo.setMedicationCycle(Objects.equals(usageBO.getMedicationCycle(), 0) ? usageDefaultMedicationCycle : usageBO.getMedicationCycle());
            // 根据DosageCycleUnit的值进行判断和设置
            switch (usageBO.getDosageCycleUnit()) {
                case "需要时":
                case "必要时":
                    vo.setDosageStr(usageBO.getDosageCycleUnit());
                    break;
                case "隔日":
                    vo.setDosageCycle(1d);
                    break;
                default:
                    break;
            }
            result.putIfAbsent(usageBO.getSkuId(), vo);
            Long oldSkuId = skuIdMap.get(usageBO.getSkuId());
            if (oldSkuId != null && NumberUtil.isGreater(NumberUtil.toBigDecimal(oldSkuId), BigDecimal.ZERO)) {
                result.putIfAbsent(oldSkuId, vo);
            }
        }
        return result;
    }

    @Override
    public Long saveMedicationRecommendation(AdvanceMedicationRecommendationDTO medicationRecommendationDTO) {
        Long ucUserId = medicationRecommendationDTO.getUcUserId();
        DoctorVO doctorVO;
        Integer medicalRecordType = medicationRecommendationDTO.getMedicalRecordType();
        if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), medicalRecordType)) {
            // 用药建议逻辑兼容
            doctorVO = doctorFacadePlus.selectByUcDoctorId(ucUserId);
        } else {
            log.error("当前类型不符合用药建议新增逻辑，错误入参：medicationRecommendationDTO:{}", medicationRecommendationDTO);
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        AdvanceMedicalRecord advanceMedicalRecord = new AdvanceMedicalRecord();
        advanceMedicalRecord.setMedicalRecordType(medicalRecordType);
        advanceMedicalRecord.setUcDoctorId(doctorVO.getUcUserId());
        if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), medicalRecordType)) {
            // 用药建议只会是西药处方
            RecomParamVO recomParamVO = medicationRecommendationDTO.getRecomParamVO();
            recomParamVO.setDoctorId(doctorVO.getId());
            recomParamVO.setUcDoctorId(doctorVO.getUcUserId());
            List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = PrescriptionCalUtil.constructMedicationInfos(recomParamVO);
            processTreatmentPlanPrice(medicationInfos, recomParamVO, doctorVO);
            advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(recomParamVO));
        }
        advanceMedicalRecord.setCreatedBy(ucUserId);
        this.save(advanceMedicalRecord);
        return advanceMedicalRecord.getId();
    }

    @Override
    public AdvanceMedicalRecord queryMedicationAdviceById(Long medicationAdviceId, Integer recordState) {
        if (ObjectUtil.isNull(medicationAdviceId)) {
            return null;
        }
        LambdaQueryWrapper<AdvanceMedicalRecord> wrapper = Wrappers.<AdvanceMedicalRecord>lambdaQuery()
                .eq(AdvanceMedicalRecord::getId, medicationAdviceId)
                .eq(AdvanceMedicalRecord::getMedicalRecordType, AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue())
                .eq(ObjectUtil.isNotNull(recordState), AdvanceMedicalRecord::getRecordState, recordState)
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue());
        return this.getOne(wrapper);
    }

    @Override
    public void loseEfficacyAdvanceMedicalRecordById(Long id) {
        log.info("失效预病历,id:{}", id);
        if (ObjectUtil.isNull(id)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        this.update(Wrappers.<AdvanceMedicalRecord>lambdaUpdate()
                .eq(AdvanceMedicalRecord::getId, id)
                .eq(AdvanceMedicalRecord::getRecordState, AdvanceMedicalRecordStateEnum.TO_BE_CONFIRMED.getValue())
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue())
                .set(AdvanceMedicalRecord::getRecordState, AdvanceMedicalRecordStateEnum.LOSE_EFFICACY.getValue())
                .set(AdvanceMedicalRecord::getChangedAt, LocalDateTime.now()));
    }

    @Override
    public ShareMedicationRecommendationVO shareMedicationRecommendation(ShareMedicationRecommendationDTO medicationRecommendationDTO) {
        if (ObjectUtil.isNull(medicationRecommendationDTO) || ObjectUtil.isNull(medicationRecommendationDTO.getMedicationRecommendationId())) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        Long medicationRecommendationId = medicationRecommendationDTO.getMedicationRecommendationId();
        AdvanceMedicalRecord advanceMedicalRecord = this.queryMedicationAdviceById(medicationRecommendationId, null);
        if (ObjectUtil.isNull(advanceMedicalRecord)) {
            log.error("当前用药建议未正常开方，advanceMedicalRecord:{}", advanceMedicalRecord);
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        // 查询当前治疗方案关联的处方SN
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByAdvanceMedicalRecordId(medicationRecommendationId, null);
        if (ObjectUtil.isNull(amrRelationPrescription) || StrUtil.isEmpty(amrRelationPrescription.getPrescriptionSn())) {
            log.error("该用药建议未正常生成治疗方案error，medicationRecommendationId:{}", medicationRecommendationId);
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        String prescriptionSn = amrRelationPrescription.getPrescriptionSn();
        Integer shareType = medicationRecommendationDTO.getShareType();
        //更新分享方式
        amrRelationPrescription.setShareType(shareType);
        amrRelationPrescriptionService.updateById(amrRelationPrescription);

        if (ObjectUtil.equals(ShareMedicationRecommendationTypeEnum.MESSAGE.getCode(), shareType)) {
            log.info("短信分享用药建议，medicationRecommendationDTO:{}", medicationRecommendationDTO);
            // 校验一下手机号
            if (!MobileUtil.isMobileNum(medicationRecommendationDTO.getSharePhone())) {
                log.warn("[发送短信]--非法的手机号电话号码:{}", medicationRecommendationDTO.getSharePhone());
                throw new BusinessException("请输入正确手机号格式！");
            }
            // 更新用药建议关联治疗方案表中的是否通过短信发送字段
            try {
                amrRelationPrescription.setSendMessage(1);
                amrRelationPrescription.setSharePhone(medicationRecommendationDTO.getSharePhone());
                amrRelationPrescriptionService.updateById(amrRelationPrescription);
            } catch (Exception e) {
                log.error("更新用药建议关联治疗方案表中的是否通过短信发送字段错误，medicationRecommendationId：{}， 异常：", medicationRecommendationId, e);
            }
            // 发一个延迟MQ确保处方审核结束
            MedicationRecommendationSmsMqMsg medicationRecommendationSmsMqMsg = buildMedicationRecommendationSmsMqMsg(medicationRecommendationDTO, prescriptionSn);
            mqMessageHandler.sendDelyMsg(mqTopicConfig.getMedicationRecommendationSmsTopic(), mqTopicConfig.getMedicationRecommendationSmsTag(), MqDelayLevelEnum._10_SECOND.getDelayLevel(), medicationRecommendationSmsMqMsg);
            return ShareMedicationRecommendationVO.builder().build();
        } else if (ObjectUtil.equals(ShareMedicationRecommendationTypeEnum.WEIXIN.getCode(), shareType)) {
            log.info("微信分享用药建议，medicationRecommendationDTO:{}", medicationRecommendationDTO);
            String weiXinLink = String.format(patientMedicationAdviceWeiXinShare, prescriptionSn, UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE.getValue(), medicationRecommendationDTO.getUcUserId());
            MedicationRecommendationWeiXinVO medicationRecommendationWeiXinVO = buildMedicationRecommendationWeiXinVO(medicationRecommendationDTO.getUcUserId(), weiXinLink);
            return ShareMedicationRecommendationVO.builder().medicationRecommendationWeiXinVO(medicationRecommendationWeiXinVO).build();
        } else if (ObjectUtil.equals(ShareMedicationRecommendationTypeEnum.QR_CODE.getCode(), shareType)) {
            log.info("二维码分享用药建议，medicationRecommendationDTO:{}", medicationRecommendationDTO);
            MedicationRecommendationQrcodeVO medicationRecommendationQrcodeVO = buildMedicationRecommendationQrcodeVO(medicationRecommendationDTO.getUcUserId(), prescriptionSn);
            return ShareMedicationRecommendationVO.builder().medicationRecommendationQrcodeVO(medicationRecommendationQrcodeVO).build();
        } else {
            log.error("暂不支持该分享类型，medicationRecommendationDTO:{}", medicationRecommendationDTO);
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
    }

    private MedicationRecommendationSmsMqMsg buildMedicationRecommendationSmsMqMsg(ShareMedicationRecommendationDTO medicationRecommendationDTO, String prescriptionSn) {
        if (ObjectUtil.isNull(medicationRecommendationDTO)) {
            log.error("患者端用药建议短信入参为空, medicationRecommendationDTO:{}", medicationRecommendationDTO);
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        MedicationRecommendationSmsMqMsg medicationRecommendationSmsMqMsg = new MedicationRecommendationSmsMqMsg();
        medicationRecommendationSmsMqMsg.setMedicationRecommendationId(medicationRecommendationDTO.getMedicationRecommendationId());
        medicationRecommendationSmsMqMsg.setParentInstanceSn(prescriptionSn);
        medicationRecommendationSmsMqMsg.setShareType(medicationRecommendationDTO.getShareType());
        medicationRecommendationSmsMqMsg.setSharePhone(medicationRecommendationDTO.getSharePhone());
        medicationRecommendationSmsMqMsg.setUcUserId(medicationRecommendationDTO.getUcUserId());
        return medicationRecommendationSmsMqMsg;
    }

    public MedicationRecommendationQrcodeVO buildMedicationRecommendationQrcodeVO(Long ucDoctorId, String prescriptionSn) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            log.error("患者端用药建议二维码入参为空, ucDoctorId:{}", ucDoctorId);
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (Objects.isNull(doctorVO)) {
            throw new BusinessException("医生不存在");
        }
        return MedicationRecommendationQrcodeVO.builder()
                .doctorId(doctorVO.getId())
                .name(doctorVO.getName())
                .department(doctorVO.getDepartmentName())
                .hospital(doctorVO.getHospitalName())
                .headerImageUrl(imgUrl + doctorVO.getHeadUrl())
                .miniQrUrl(doctorVO.getQrCode())
                .qrUrl(String.format(patientMedicationAdviceDetailCode, prescriptionSn, UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_DETAIL_CODE.getValue(), doctorVO.getUcUserId()))
                .build();
    }


    private MedicationRecommendationWeiXinVO buildMedicationRecommendationWeiXinVO(Long ucDoctorId, String weiXinLink) {
        if (StrUtil.isEmpty(weiXinLink)) {
            log.error("患者端用药建议微信分享入参为空, weiXinLink:{}", weiXinLink);
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (Objects.isNull(doctorVO)) {
            throw new BusinessException("医生不存在");
        }
        return MedicationRecommendationWeiXinVO.builder()
                .defaultMinVersionLink(patientMedicationAdviceWeiXinDefaultMinVersionLink)
                .thumbCoverImage(patientMedicationAdviceWeiXinThumbCoverImage)
                .title(String.format(patientMedicationAdviceWeiXinTitle, doctorVO.getName()))
                .description(patientMedicationAdviceWeiXinDescription)
                .path(weiXinLink)
                .originalId(patientMedicationAdviceWeiXinOriginalId)
                .officialVersionFlag(patientMedicationAdviceWeiXinOfficialVersionFlag)
                .build();
    }

    private void checkPatientInfo(AdvanceMedicalRecordDTO medicalRecordDTO) {
        String patientName = StrUtil.EMPTY;
        Integer medicalRecordType = medicalRecordDTO.getMedicalRecordType();
        ChineseMedicinePrescriptionAddVO chineseMedicinePrescriptionAddVO = medicalRecordDTO.getChineseMedicinePrescriptionAddVO();
        RecomParamVO recomParamVO = medicalRecordDTO.getRecomParamVO();
        if (ObjectUtil.equals(medicalRecordType, AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue())) {
            patientName = recomParamVO.getPatientName();
        } else if (ObjectUtil.equals(medicalRecordType, AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue())) {
            patientName = chineseMedicinePrescriptionAddVO.getPatientName();
        }
        if (!LimitValueConfig.validateLimit(LimitValueConfig.PATIENT_NAME, patientName)) {
            log.warn("患者姓名长度不符合规定,patientName : {}", patientName);
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
        }
    }

    @Override
    public Integer countConfirmedAdvanceMedicalRecord(BdAccompanyQueryReq req) {
        log.info("根据时间查询已确认预病历数,req:{}", req);
        Ensure.that(req).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(req.getDoctorId()).isNotNull().orThrowBusinessException("医生id不能为空");
        Ensure.that(req.getStartDate()).isNotNullOrEmpty().orThrowBusinessException("开始时间不能为空");
        Ensure.that(req.getEndDate()).isNotNullOrEmpty().orThrowBusinessException("结束时间不能为空");
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(req.getDoctorId());
        Ensure.that(doctorVO).isNotNull().orThrowBusinessException("医生不存在");
        LambdaQueryWrapper<AdvanceMedicalRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdvanceMedicalRecord::getUcDoctorId, doctorVO.getUcUserId())
                .eq(AdvanceMedicalRecord::getRecordState, AdvanceMedicalRecordStateEnum.CONFIRMED.getValue())
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue())
                .in(AdvanceMedicalRecord::getMedicalRecordType, AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue(), AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue())
                .gt(AdvanceMedicalRecord::getAuditTime, req.getStartDate())
                .lt(AdvanceMedicalRecord::getAuditTime, req.getEndDate());
        return this.count(queryWrapper);
    }

    @Override
    public Integer getAdvanceMedicalRecordTypeById(Long id) {
        AdvanceMedicalRecord advanceMedicalRecord = this.getById(id);
        return Optional.ofNullable(advanceMedicalRecord).map(AdvanceMedicalRecord::getMedicalRecordType).orElse(null);
    }

    @Override
    public List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> getMedicalDetailVOForAdvice(RecomParamVO recomParamVO) {
        List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> list = new ArrayList<>();
        AdvanceMedicalRecordDetailVO vo = new AdvanceMedicalRecordDetailVO();
        vo.setDoctorId(recomParamVO.getDoctorId());
        fillFromWesternItems(vo, list, recomParamVO);
        fillFromAgreements(vo, list, recomParamVO);
        fillFromHealthProducts(vo, list, recomParamVO);
        return list;
    }

    @Override
    public void margeAdvanceMedicalRecord(List<Long> accompanyPatientsRecordIds) {
        log.info("合并预病历,accompanyPatientsRecordIds:{}", accompanyPatientsRecordIds);
        if (CollUtil.isEmpty(accompanyPatientsRecordIds)) {
            return;
        }
        LambdaUpdateWrapper<AdvanceMedicalRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(AdvanceMedicalRecord::getAccompanyPatientsRecordId, accompanyPatientsRecordIds.get(0))
                .in(AdvanceMedicalRecord::getAccompanyPatientsRecordId, accompanyPatientsRecordIds)
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue());
        this.update(wrapper);
    }

    private String getRevisitDateStr(Date date) {
        if (ObjectUtil.isNull(date)) {
            return StrUtil.EMPTY;
        }
        LocalDate localDate = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        String dateStr = localDate.format(DateTimeFormatter.ofPattern("M月d日", Locale.CHINA));
        int dayOfWeek = localDate.getDayOfWeek().getValue();
        String weekDay = weekDays[dayOfWeek];
        return dateStr + " " + weekDay;
    }

    @Override
    public List<AmrRelationPrescriptionVO> getPrescriptionSnListByAccompanyPatientsRecordIds(List<Long> accompanyPatientsRecordIds) {
        log.info("根据患者预病历id获取处方单号,accompanyPatientsRecordIds:{}", accompanyPatientsRecordIds);
        if (CollUtil.isEmpty(accompanyPatientsRecordIds)){
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<AdvanceMedicalRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(AdvanceMedicalRecord::getAccompanyPatientsRecordId, accompanyPatientsRecordIds)
                .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue());
        List<AdvanceMedicalRecord> advanceMedicalRecords = this.list(queryWrapper);
        List<Long> advanceMedicalRecordIds = advanceMedicalRecords.stream().map(AdvanceMedicalRecord::getId).collect(toList());
        if (CollUtil.isEmpty(advanceMedicalRecordIds)){
            return Lists.newArrayList();
        }
        List<AmrRelationPrescription> amrRelationPrescriptions = amrRelationPrescriptionService.getByAdvanceMedicalRecordIds(advanceMedicalRecordIds);
        return BeanUtil.copyToList(amrRelationPrescriptions, AmrRelationPrescriptionVO.class);
    }

    @Override
    public Boolean checkMedicationRecommendationClaimed(Long medicationRecommendationId) {
        if (ObjectUtil.isNull(medicationRecommendationId)) {
            return Boolean.FALSE;
        }
        AdvanceMedicalRecord advanceMedicalRecord = this.queryMedicationAdviceById(medicationRecommendationId, null);
        if (ObjectUtil.isNull(advanceMedicalRecord) || ObjectUtil.notEqual(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            log.error("该处方不是用药建议，medicationRecommendationId：{}", medicationRecommendationId);
            return Boolean.FALSE;
        }
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByAdvanceMedicalRecordId(medicationRecommendationId, null);
        if (ObjectUtil.isNull(amrRelationPrescription) || StrUtil.isEmpty(amrRelationPrescription.getPrescriptionSn())) {
            log.error("该用药建议未正常生成治疗方案error，medicationRecommendationId:{}", medicationRecommendationId);
            return Boolean.FALSE;
        }
        return ObjectUtil.equals(AdvanceMedicalRecordConstant.ARM_ALREADY_RECEIVE_STATE, amrRelationPrescription.getReceiveState());
    }

    @Override
    public void saveScaleCenterAdvanceMedicalRecord(ScaleCenterAdvanceMedicalRecordDTO dto) {
        log.info("新建量表测评预病历参数, dto:{}", JSONObject.toJSONString(dto));
        if (ObjectUtil.isNull(dto) || ObjectUtil.isNull(dto.getScaleCenterId()) || ObjectUtil.isNull(dto.getScaleResultId()) || ObjectUtil.isNull(dto.getScaleCenterPushDrugVO())) {
            return;
        }
        // 构建联合处方参数
        RecomParamVO vo = new RecomParamVO();
        // 其他参数
        setOtherInfoParamForRecommend(vo);
        // 赋值患者信息
        PatientVO patientVO = setPatientInfoParamForRecommend(vo, dto);
        if (ObjectUtil.isNull(patientVO)) {
            return;
        }
        // 赋值医生信息
        DoctorVO doctorVO = setDoctorInfoParamForRecommend(vo, dto, patientVO);
        if (ObjectUtil.isNull(doctorVO)) {
            return;
        }
        // 诊断参数
        ScaleCenterPushDrugVO scaleCenterPushDrugVO = dto.getScaleCenterPushDrugVO();
        setDiagnosisInfoParamForRecommend(vo, scaleCenterPushDrugVO);
        // 推荐方参数
        List<ScaleCenterDrugSettingVO> scaleCenterDrugSettingVOList = scaleCenterPushDrugVO.getScaleCenterDrugSettingVOList();
        setCombinationInfoParamForRecommend(vo, scaleCenterDrugSettingVOList);
        // 拼凑药品参数，供后续逻辑使用
        setMedicineInfoParamForRecommend(vo, scaleCenterDrugSettingVOList);
        // 复诊预约参数
        setRevisitInfoParamForRecommend(vo, scaleCenterDrugSettingVOList);
        // 费用参数
        List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = PrescriptionCalUtil.constructMedicationInfos(vo);
        processTreatmentPlanPrice(medicationInfos, vo, doctorVO);

        // 新建量表测评预病历
        AdvanceMedicalRecord advanceMedicalRecord = new AdvanceMedicalRecord();
        // 量表结果ID
        advanceMedicalRecord.setScaleResultId(dto.getScaleResultId());
        // 量表测评预病历类型
        advanceMedicalRecord.setMedicalRecordType(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue());
        advanceMedicalRecord.setUcDoctorId(doctorVO.getUcUserId());
        advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(vo));
        // 拼凑埋点逻辑
        PrescriptionActionEventContent prescriptionActionEventContent = buildPrescriptionActionEventContentParam(scaleCenterDrugSettingVOList);
        JSONConfig dateFormatConfig = JSONConfig.create().setDateFormat(DateUtil.DATE_TIME_FORMAT);
        advanceMedicalRecord.setActionEventContent(JSONUtil.toJsonStr(prescriptionActionEventContent, dateFormatConfig));
        this.save(advanceMedicalRecord);

        // 量表测评预病历待办生成
        backlogHandler.generateScaleCenterAdvanceMedicalRecordBacklog(advanceMedicalRecord.getId(), doctorVO, dto);

        // 回填填写量表记录（更新就诊人信息）
        UpdateScaleResultProfileDTO updateScaleResultProfileDTO = UpdateScaleResultProfileDTO.builder()
                .scaleResultId(dto.getScaleResultId())
                .patientProfileId(dto.getPatientProfileId())
                .build();
        ucUserFacadePlus.updateScaleCenterResultProfileInfo(updateScaleResultProfileDTO);
    }

    /**
     * 赋值其他信息（量表测评预病历参数封装)
     */
    private void setOtherInfoParamForRecommend(RecomParamVO vo) {
        vo.setType(1);
        vo.setTimestamp(System.currentTimeMillis());
        vo.setAutoRequire(Boolean.FALSE);
        vo.setCollectStatus(1);
        vo.setTaboo("无禁忌");
        vo.setRemark("");
        vo.setMainComplaint("");
        vo.setAdvice("");
    }

    /**
     * 赋值患者信息（量表测评预病历参数封装）
     */
    private PatientVO setPatientInfoParamForRecommend(RecomParamVO vo, ScaleCenterAdvanceMedicalRecordDTO dto) {
        vo.setPatientAge(dto.getPatientAge());
        vo.setPatientAgeUnit(dto.getPatientAgeUnit());
        vo.setPatientName(dto.getPatientName());
        vo.setPatientGender(dto.getPatientGender());
        // 就诊人ID
        vo.setPatientProfileId(dto.getPatientProfileId());

        // 患者ID和UcId
        Long patientId = dto.getPatientId();
        if (!PatientUtils.checkPatientIdExist(patientId)) {
            return null;
        }
        PatientVO patientVO = patientFacadePlus.selectById(patientId);
        if (ObjectUtil.isNull(patientVO)) {
            return null;
        }
        vo.setPatientId(patientId);
        vo.setUcPatientId(patientVO.getUcUserId());
        
        // 同步就诊人数据
        PatientProfileCommonDTO patientProfileCommonDTO = new PatientProfileCommonDTO();
        patientProfileCommonDTO.setPatientProfileId(dto.getPatientProfileId());
        patientProfileCommonDTO.setUcPatientId(patientVO.getUcUserId());
        patientProfileCommonDTO.setAge(dto.getPatientAge());
        patientProfileCommonDTO.setGender(dto.getPatientGender());
        patientProfileCommonDTO.setPatientProfileName(dto.getPatientName());
        patientFeignClientPlus.synPatientToProfileSelf(patientProfileCommonDTO);
        return patientVO;
    }

    /**
     * 赋值医生信息（量表测评预病历参数封装）
     */
    private DoctorVO setDoctorInfoParamForRecommend(RecomParamVO vo, ScaleCenterAdvanceMedicalRecordDTO dto, PatientVO patientVO) {
        Long doctorId = dto.getDoctorId();
        boolean needBindDoctorPatient = false;
        if (!DoctorUtil.checkDoctorIdExist(doctorId)) {
            // 没有医生ID，需要挂在张亚芬下面
            doctorId = recommendCommonConfig.getScaleCenterAdvanceMedicalRecordDoctorDefaultDoctorId();
            needBindDoctorPatient = true;
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
        if (ObjectUtil.isNull(doctorVO)) {
            return null;
        }
        vo.setDoctorId(doctorVO.getId());
        vo.setUcDoctorId(doctorVO.getUcUserId());
        vo.setDoctorName(doctorVO.getName());
        if (needBindDoctorPatient) {
            // 绑定医患关系
            BindDoctorRequest bindDoctorRequest = new BindDoctorRequest();
            bindDoctorRequest.setUcDoctorId(doctorVO.getUcUserId());
            bindDoctorRequest.setUcPatientId(patientVO.getUcUserId());
            bindDoctorRequest.setBindSource(UcUserSourceEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD_SOURCE.getValue());
            //创建医患绑定关系、三方群(返回医患群聊ID)
            patientFacadePlus.bindDoctorWithSource(bindDoctorRequest);
        }
        return doctorVO;
    }

    /**
     * 赋值诊断信息（量表测评预病历参数封装）
     */
    private void setDiagnosisInfoParamForRecommend(RecomParamVO vo, ScaleCenterPushDrugVO scaleCenterPushDrugVO) {
        if (ObjectUtil.isNull(scaleCenterPushDrugVO)) {
            return;
        }
        List<DiagnosisVO> westernDiagnosisVOList = scaleCenterPushDrugVO.getDiagnosisVOList();
        List<DiagnosisVO> chineseDiagnosisVOList = scaleCenterPushDrugVO.getChineseDiagnosisVOList();
        vo.setDiagnosis(westernDiagnosisVOList.stream().map(DiagnosisVO::getName).collect(Collectors.toList()));
        List<DiagnosisRecomVO> diagnosisRecomInfoList = westernDiagnosisVOList.stream().map(d -> {
            DiagnosisRecomVO diagnosisRecomVO = new DiagnosisRecomVO();
            diagnosisRecomVO.setDiagnosisId(d.getId());
            diagnosisRecomVO.setDiagnosisType(d.getDiagnosisType());
            diagnosisRecomVO.setDiagnosisName(d.getName());
            diagnosisRecomVO.setRemark(d.getRemark());
            return diagnosisRecomVO;
        }).collect(Collectors.toList());
        vo.setDiagnosisInfoList(diagnosisRecomInfoList);
        List<Diagnosis> w = westernDiagnosisVOList.stream().map(d -> {
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(d.getId());
            diagnosis.setDiagnosisType(d.getDiagnosisType());
            diagnosis.setName(d.getName());
            diagnosis.setRemark(d.getRemark());
            return diagnosis;
        }).collect(Collectors.toList());
        List<Diagnosis> c = chineseDiagnosisVOList.stream().map(d -> {
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(d.getId());
            diagnosis.setDiagnosisType(d.getDiagnosisType());
            diagnosis.setName(d.getName());
            diagnosis.setRemark(d.getRemark());
            return diagnosis;
        }).collect(Collectors.toList());
        vo.setWesternDiagnosis(w);
        vo.setChineseDiagnosis(c);
    }

    /**
     * 赋值推荐方参数（量表测评预病历参数封装）
     */
    private void setCombinationInfoParamForRecommend(RecomParamVO vo, List<ScaleCenterDrugSettingVO> scaleCenterDrugSettingVOList) {
        if (CollectionUtil.isEmpty(scaleCenterDrugSettingVOList)) {
            return;
        }
        // 查询配置药品关联的推荐方ID，获取对应的推荐方SN参数
        List<Long> combinationIdList = scaleCenterDrugSettingVOList.stream().map(ScaleCenterDrugSettingVO::getCombinationId).distinct().collect(toList());
        // 转换成推荐方SN
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = combinationPrescriptionService.listByIds(combinationIdList);
        if (CollectionUtil.isEmpty(combinationPrescriptionEntityList)) {
            return;
        }
        List<String> combinationSnList = combinationPrescriptionEntityList.stream().map(CombinationPrescriptionEntity::getCombinationSn).distinct().collect(toList());
        vo.setRecomTemplateSnList(combinationSnList);
    }

    /**
     * 赋值复诊预约参数（量表测评预病历参数封装）
     * 如果是单健康辅助方，没有对应的复诊日期参数
     */
    private void setRevisitInfoParamForRecommend(RecomParamVO vo, List<ScaleCenterDrugSettingVO> scaleCenterDrugSettingVOList) {
        // 获取对应的药品SN
        boolean isSingleHealth = scaleCenterDrugSettingVOList.stream()
                // 里面所有的药品都是健康用品
                .allMatch(s -> ObjectUtil.equals(ProductTypeEnum.HEALTH.getCode(), s.getBusinessCode()));
        if (isSingleHealth) {
            // 单健康用品不设置复诊预约信息
            log.info("当前是单健康辅助方，不需要设置复诊预约信息，scaleCenterDrugSettingVOList:{}", scaleCenterDrugSettingVOList);
            return;
        }
        //获取最大用药周期天数
        int maxDrugCycle = getMaxDrugCycle(vo);
        if (maxDrugCycle <= 0) {
            return;
        }
        //物流时间
        maxDrugCycle = maxDrugCycle + 2;
        RevisitRemindInfoBO revisitRemindInfoBO = new RevisitRemindInfoBO();
        revisitRemindInfoBO.setRevisitType(1);
        revisitRemindInfoBO.setReserveDateDetail(1);
        revisitRemindInfoBO.setReserveDate(DateUtils.addDays(new Date(), maxDrugCycle));
        revisitRemindInfoBO.setNotNeedReserve(false);
        revisitRemindInfoBO.setModifyReserveDateFlag(0);
        vo.setRevisitRemindInfo(revisitRemindInfoBO);
    }

    /**
     * 获取最大时间的用药周期
     */
    private Integer getMaxDrugCycle(RecomParamVO vo) {
        //用药周期单位转时间 小时需要除24转天  周需要*7  月需要*30
        BigDecimal maxDays = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(vo.getWesternMedicines())){
            for (RecomItemParamVO westernMedicine : vo.getWesternMedicines()) {
                if (westernMedicine.getDrugCycle() != null && westernMedicine.getDrugCycleUnit() != null){
                    BigDecimal itemDays = convertDrugCycleToDays(BigDecimal.valueOf(westernMedicine.getDrugCycle()), westernMedicine.getDrugCycleUnit());
                    if (itemDays.compareTo(maxDays) > 0) {
                        maxDays = itemDays;
                    }
                }
            }
        }
        if (CollUtil.isNotEmpty(vo.getAgreementPres())){
            for (UnionPrescriptionInfoDTO agreementPrescription : vo.getAgreementPres()) {
                if (Objects.nonNull(agreementPrescription.getUsage()) && agreementPrescription.getUsage().getCycle() != null && agreementPrescription.getUsage().getCycleUnit() != null) {
                    BigDecimal itemDays = convertDrugCycleToDays(BigDecimal.valueOf(agreementPrescription.getUsage().getCycle()), agreementPrescription.getUsage().getCycleUnit());
                    if (itemDays.compareTo(maxDays) > 0) {
                        maxDays = itemDays;
                    }
                }
            }
        }
        return maxDays.intValue();
    }

    /**
     * 计算用药周期通用方法
     */
    private BigDecimal convertDrugCycleToDays(BigDecimal drugCycle, String unit) {
        if (drugCycle == null || unit == null) {
            return BigDecimal.ZERO;
        }

        switch (unit) {
            case "小时":
                if (drugCycle.compareTo(BigDecimal.ONE) < 0) {
                    return BigDecimal.ONE;
                }
                BigDecimal fractionalDays = drugCycle.divide(BigDecimal.valueOf(24), 10, RoundingMode.HALF_UP);
                // 向上取整
                return fractionalDays.setScale(0, RoundingMode.UP);
            case "天":
                // 天不变
                return drugCycle;
            case "周":
                // 周转天：乘以7
                return drugCycle.multiply(BigDecimal.valueOf(7));
            case "月":
                // 月转天：乘以30
                return drugCycle.multiply(BigDecimal.valueOf(30));
            default:
                // 未知单位，返回0
                log.warn("未知的用药周期单位: {}", unit);
                return BigDecimal.ZERO;
        }
    }

    /**
     * 赋值药品参数（量表测评预病历参数封装）
     */
    private void setMedicineInfoParamForRecommend(RecomParamVO vo, List<ScaleCenterDrugSettingVO> scaleCenterDrugSettingVOList) {
        if (CollectionUtil.isEmpty(scaleCenterDrugSettingVOList)) {
            log.error("拼凑药品参数为, vo:{}", vo);
            return;
        }
        // 药品配置Map
        Map<String, ScaleCenterDrugSettingVO> drugSettingMap = scaleCenterDrugSettingVOList.stream().collect(toMap(ScaleCenterDrugSettingVO::getBusinessCode, dto -> dto, (v1, v2) -> v1));
        if (MapUtil.isEmpty(drugSettingMap)) {
            log.error("拼凑药品转换失败, scaleCenterDrugSettingVOList:{}", scaleCenterDrugSettingVOList);
            return;
        }
        // 根据类型划分药品模块
        Map<Integer, List<ScaleCenterDrugSettingVO>> typeDrugMap = scaleCenterDrugSettingVOList.stream().collect(groupingBy(ScaleCenterDrugSettingVO::getBusinessType));
        if (MapUtil.isEmpty(typeDrugMap)) {
            log.error("拼凑药品分类失败, scaleCenterDrugSettingVOList:{}", scaleCenterDrugSettingVOList);
            return;
        }
        // 获取对应的药品详情信息（用于拼参）
        List<String> skuCodeList = new ArrayList<>();
        // 西药
        List<String> westernCodeList = filterCodesByType(scaleCenterDrugSettingVOList, ProductTypeEnum.MEDICINE);
        // 健康用品
        List<String> healthCodeList = filterCodesByType(scaleCenterDrugSettingVOList, ProductTypeEnum.HEALTH);
        // 协定方
        List<String> prescriptionSnList = filterCodesByType(scaleCenterDrugSettingVOList, ProductTypeEnum.AGREEMENT_COMBINATION);
        if (CollectionUtil.isEmpty(westernCodeList) && CollectionUtil.isEmpty(healthCodeList) && CollectionUtil.isEmpty(prescriptionSnList)) {
            log.error("药品不存在，scaleCenterDrugSettingVOList:{}", scaleCenterDrugSettingVOList);
            return;
        }
        // 获取药品详情
        if (CollectionUtil.isNotEmpty(westernCodeList)) {
            skuCodeList.addAll(westernCodeList);
        }
        if (CollectionUtil.isNotEmpty(healthCodeList)) {
            skuCodeList.addAll(healthCodeList);
        }
        Map<String, MedicineDetailInfoVO> medicineDetailInfoMap = batchQueryMedicineDetail(skuCodeList);

        // 协定方结构拼参
        if (CollectionUtil.isNotEmpty(prescriptionSnList)) {
            // 查询协定方基本信息
            Map<String, PrescriptionVO> prescriptionMap = prescriptionService.queryAgreementPrescriptionVOMap(prescriptionSnList);
            List<UnionPrescriptionInfoDTO> dtoList = new ArrayList<>();
            prescriptionSnList.forEach(prescriptionSn -> {
                PrescriptionVO prescriptionVO = prescriptionMap.get(prescriptionSn);

                UnionPrescriptionInfoDTO unionPrescriptionInfoDTO = buildUnionPrescriptionInfo(prescriptionVO, prescriptionSn);
                if (ObjectUtil.isNull(unionPrescriptionInfoDTO)) {
                    log.error("协定方拼参失败，prescriptionVO:{}", prescriptionVO);
                    return;
                }

                ScaleCenterDrugSettingVO scaleCenterDrugSettingVO = drugSettingMap.get(prescriptionSn);
                if (ObjectUtil.isNull(scaleCenterDrugSettingVO)) {
                    log.error("获取推药配置数据为空，协定方拼参失败，prescriptionSn:{}", prescriptionSn);
                    return;
                }

                unionPrescriptionInfoDTO.setNum(scaleCenterDrugSettingVO.getBusinessNum());
                unionPrescriptionInfoDTO.getUsage().setPostsNum(scaleCenterDrugSettingVO.getBusinessNum());
                unionPrescriptionInfoDTO.getUsage().setCycle(unionPrescriptionInfoDTO.getUsage().getCycle() * scaleCenterDrugSettingVO.getBusinessNum());
                dtoList.add(unionPrescriptionInfoDTO);
            });
            vo.setAgreementPres(dtoList);
        }

        // 健康用品结构拼参
        if (CollectionUtil.isNotEmpty(healthCodeList)) {
            List<SkuInfo> skuInfoList = new ArrayList<>();
            healthCodeList.forEach(healthCode -> {
                MedicineDetailInfoVO medicineDetailInfoVO = medicineDetailInfoMap.get(healthCode);

                SkuInfo skuInfo = buildSkuInfo(medicineDetailInfoVO, healthCode);
                if (ObjectUtil.isNull(skuInfo)) {
                    log.error("健康用品拼参失败，skuInfo:{}", skuInfo);
                    return;
                }

                ScaleCenterDrugSettingVO scaleCenterDrugSettingVO = drugSettingMap.get(healthCode);
                if (ObjectUtil.isNull(scaleCenterDrugSettingVO)) {
                    log.error("获取推药配置数据为空，健康用品拼参失败，healthCode:{}", healthCode);
                    return;
                }

                skuInfo.setQuantity(scaleCenterDrugSettingVO.getBusinessNum());
                skuInfoList.add(skuInfo);
            });
            vo.setHealthProducts(skuInfoList);
        }

        // 西药结构拼参
        if (CollectionUtil.isNotEmpty(westernCodeList)) {
            List<RecomItemParamVO> recomItemParamVOList = new ArrayList<>();
            westernCodeList.forEach(westernCode -> {
                MedicineDetailInfoVO medicineDetailInfoVO = medicineDetailInfoMap.get(westernCode);

                RecomItemParamVO recomItemParamVO = buildRecomItemParam(medicineDetailInfoVO, westernCode);
                if (ObjectUtil.isNull(recomItemParamVO)) {
                    log.error("西药拼参失败，recomItemParamVO:{}", recomItemParamVO);
                    return;
                }

                ScaleCenterDrugSettingVO scaleCenterDrugSettingVO = drugSettingMap.get(westernCode);
                if (ObjectUtil.isNull(scaleCenterDrugSettingVO)) {
                    log.error("获取推药配置数据为空，西药拼参失败，westernCode:{}", westernCode);
                    return;
                }

                recomItemParamVO.setQuantity(scaleCenterDrugSettingVO.getBusinessNum());
                recomItemParamVO.setUsage(recomItemParamVO.getUsage().replaceFirst("疗程\\d+天", "疗程" + scaleCenterDrugSettingVO.getBusinessNum() * recomItemParamVO.getDrugCycle() + "天"));
                recomItemParamVO.setDrugCycle(ObjectUtil.isNotNull(recomItemParamVO.getDrugCycle()) ? recomItemParamVO.getDrugCycle() * scaleCenterDrugSettingVO.getBusinessNum() : 0d);
                recomItemParamVOList.add(recomItemParamVO);
            });
            vo.setWesternMedicines(recomItemParamVOList);

            // 赋值item结构，主要是赋值西药和推荐处方内容，推药逻辑中不会有推荐处方的结构
            List<RecomItemParamVO> itemDTO = voItemDeal(vo.getWesternMedicines(), null);
            vo.setItems(itemDTO);
        }
    }

    /**
     * 按类型过滤药品编码
     */
    private List<String> filterCodesByType(List<ScaleCenterDrugSettingVO> drugSettingList, ProductTypeEnum productType) {
        return drugSettingList.stream()
                .filter(s -> ObjectUtil.equals(productType.getCode(), s.getBusinessType()))
                .map(ScaleCenterDrugSettingVO::getBusinessCode)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 批量查询药品详情
     */
    private Map<String, MedicineDetailInfoVO> batchQueryMedicineDetail(List<String> skuCodes) {
        if (CollectionUtil.isEmpty(skuCodes)) {
            return Maps.newHashMap();
        }

        MedicineDetailReq request = MedicineDetailReq.builder()
                .recommendSkuInfoList(skuCodes.stream()
                        .map(code -> RecommendSkuInfo.builder().skuCode(code).build())
                        .collect(Collectors.toList()))
                .needQueryUsage(Boolean.TRUE)
                .build();

        List<MedicineDetailInfoVO> medicineDetails = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(request);
        if (CollectionUtil.isEmpty(medicineDetails)) {
            return Maps.newHashMap();
        }
        return medicineDetails.stream().collect(toMap(MedicineDetailInfoVO::getSkuCode, Function.identity(), (v1, v2) -> v1));
    }

    /**
     * 构建协定方信息DTO
     */
    private UnionPrescriptionInfoDTO buildUnionPrescriptionInfo(PrescriptionVO prescriptionVO, String prescriptionCode) {
        if (ObjectUtil.isNull(prescriptionVO)) {
            log.warn("协定方信息不存在, prescriptionCode:{}", prescriptionCode);
            return null;
        }

        UnionPrescriptionInfoDTO dto = new UnionPrescriptionInfoDTO();
        dto.setPrescriptionSn(prescriptionCode);
        dto.setPrescriptionName(prescriptionVO.getPrescriptionName());

        // 设置用量信息
        UsageDosageVO usageDosage = prescriptionVO.getUsageDosage();
        if (ObjectUtil.isNull(usageDosage)) {
            log.warn("协定方用量信息为空, prescriptionSn:{}", dto.getPrescriptionSn());
            return null;
        }

        Usage usage = BeanUtil.copyProperties(usageDosage, Usage.class);
        usage.setPostsNum(dto.getNum());
        usage.setMode(usageDosage.getUsageMethod());
        usage.setTakeMode(usageDosage.getMedicationFrequency() + "，" + usageDosage.getUseQuantityStr() + usageDosage.getUseQuantityUnit());
        usage.setTakeTime(usageDosage.getUsageTime());

        dto.setUsage(usage);
        // 设置禁忌信息
        String taboo = CollectionUtil.isNotEmpty(prescriptionVO.getTaboo()) ? prescriptionVO.getTaboo().stream().findFirst().orElse("") : "";
        dto.setTaboo(taboo);

        return dto;
    }

    /**
     * 构建SKU信息（健康用品）
     */
    private SkuInfo buildSkuInfo(MedicineDetailInfoVO medicineDetail, String skuCode) {
        if (ObjectUtil.isNull(medicineDetail)) {
            log.warn("药品详情信息不存在, skuCode:{}", skuCode);
            return null;
        }

        SkuInfo skuInfo = new SkuInfo();
        skuInfo.setSkuId(medicineDetail.getSkuId());
        skuInfo.setSkuCode(skuCode);
        skuInfo.setProductId(medicineDetail.getSkuId());
        skuInfo.setSkuName(medicineDetail.getSkuName());
        skuInfo.setSalePrice(Math.toIntExact(medicineDetail.getPrice()));
        skuInfo.setStoreId(medicineDetail.getStoreId());

        return skuInfo;
    }

    /**
     * 构建西药参数
     */
    private RecomItemParamVO buildRecomItemParam(MedicineDetailInfoVO medicineDetail, String skuCode) {
        if (ObjectUtil.isNull(medicineDetail)) {
            log.warn("西药详情信息不存在, skuCode:{}", skuCode);
            return null;
        }

        RecomItemParamVO recomItem = new RecomItemParamVO();

        // 设置基础信息
        recomItem.setProductId(medicineDetail.getSkuId());
        recomItem.setProductName(medicineDetail.getSkuName());
        recomItem.setSkuId(medicineDetail.getSkuId());
        recomItem.setSalePrice(String.valueOf(medicineDetail.getPrice()));
        recomItem.setUsage(medicineDetail.getUsageInfo());

        // 设置用量详情信息
        MedicineDetailInfoDTO skuInfoVO = BeanUtil.copyProperties(medicineDetail, MedicineDetailInfoDTO.class);
        UsageDetailDTO usageDetailVO = skuInfoVO.getUsageDetailVO();
        if (ObjectUtil.isNull(usageDetailVO)) {
            return null;
        }
        recomItem.setDosageCycle(Double.valueOf(usageDetailVO.getDosageCycle()));
        recomItem.setDosageCycleUnit(usageDetailVO.getDosageCycleUnit());
        recomItem.setDosageCount(usageDetailVO.getEachDosageCount());
        recomItem.setEachDosageCount(usageDetailVO.getEachDosageCount());
        recomItem.setEachDoseUnit(usageDetailVO.getEachDoseUnit());
        Double drugCycle = ObjectUtil.isNotNull(usageDetailVO.getMedicationCycle()) ? Double.valueOf(usageDetailVO.getMedicationCycle()) : 0d;
        recomItem.setDrugCycle(drugCycle);
        recomItem.setDrugCycleUnit(usageDetailVO.getMedicationCycleUnit());
        recomItem.setQuantityUnit(usageDetailVO.getPackingUnit());
        recomItem.setUsageMethod(usageDetailVO.getUsageMethod());
        recomItem.setUsageTime(usageDetailVO.getUsageTime());
        recomItem.setContainUsageDetail(Boolean.TRUE);
        String usageFullName = ObjectUtil.isNull(usageDetailVO.getDosageCycle()) || ObjectUtil.isEmpty(usageDetailVO.getDosageCycleUnit()) ? ""
                : usageDetailVO.getDosageCycleUnit() + usageDetailVO.getDosageCycle() + "次";
        recomItem.setUsageFullName(usageFullName);

        return recomItem;
    }

    /**
     * 西药和推荐处方相关处理
     */
    private List<RecomItemParamVO> voItemDeal(List<RecomItemParamVO> westernMedicinesDTO, List<UnionPrescriptionInfoDTO> recommendPresDTO) {
        List<RecomItemParamVO> items = new ArrayList<>();
        if (CollectionUtil.isEmpty(recommendPresDTO)){
            items.addAll(westernMedicinesDTO);
        }
        List<RecomItemParamVO> recommendItems = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(recommendPresDTO)) {
            recommendPresDTO.forEach(r -> {
                List<RecomItemParamVO> recommendItemVO = r.getItems().stream().map(i -> {
                    RecomItemParamVO vo = new RecomItemParamVO();
                    vo.setBackup(i.getBackup());
                    vo.setCommonName(i.getCommonName());
                    vo.setProductId(i.getProductId());
                    vo.setProductName(i.getProductName());
                    vo.setQuantity(i.getQuantity());
                    vo.setSkuId(i.getSkuId());
                    vo.setSalePrice(i.getSalePrice());
                    // 合并
                    vo.setUsage(i.getUsage());
                    vo.setDosageCount(i.getDosageCount());
                    vo.setDosageCycle(i.getDosageCycle());
                    vo.setUsageFullName(i.getUsageFullName());
                    // 合并
                    vo.setDrugCycle(i.getDrugCycle());
                    vo.setDrugCycleUnit(i.getDrugCycleUnit());
                    vo.setEachDosageCount(i.getEachDosageCount());
                    vo.setEachDoseUnit(i.getEachDoseUnit());
                    vo.setQuantityUnit(i.getQuantityUnit());
                    vo.setUsageMethod(i.getUsageMethod());
                    vo.setUsageTime(i.getUsageTime());
                    vo.setContainUsageDetail(i.isContainUsageDetail());
                    return vo;
                }).collect(toList());
                recommendItemVO.forEach(recommend -> {
                    recommend.setQuantity(recommend.getQuantity() * r.getNum());
                    recommend.setDrugCycle(recommend.getDrugCycle() * r.getNum());
                });
                recommendItems.addAll(recommendItemVO);
            });
        }
        Map<Long, RecomItemParamVO> westernItemParamVOMap = westernMedicinesDTO.stream().collect(toMap(RecomItemParamVO::getProductId, e -> e, (v1, v2) -> v1));
        recommendItems.forEach(recommend -> {
            RecomItemParamVO westernItem = westernItemParamVOMap.get(recommend.getProductId());
            if (westernItem != null) {
                westernItem.setQuantity(westernItem.getQuantity() + recommend.getQuantity());
                westernItem.setDrugCycle(westernItem.getDrugCycle() + recommend.getDrugCycle());
                String usage = westernItem.getUsage();
                //查找usage中周期x天，替换x为i.getDrugCycle()
                if (StrUtil.isNotEmpty(usage) && westernItem.getDrugCycle() != null) {
                    String updatedUsage = usage.replaceAll("(?<=周期)\\d+", String.valueOf(westernItem.getDrugCycle().intValue()));
                    westernItem.setUsage(updatedUsage);
                }
                items.add(westernItem);
            } else {
                items.add(recommend);
            }
        });
        // 将其他添加到items中
        westernItemParamVOMap.forEach((k, v) -> {
            if (!items.contains(v)) {
                items.add(v);
            }
        });
        return items;
    }

    /**
     * 开方埋点参数构建
     */
    private PrescriptionActionEventContent buildPrescriptionActionEventContentParam(List<ScaleCenterDrugSettingVO> scaleCenterDrugSettingVOList) {
        log.info("构建开方埋点参数，scaleCenterDrugSettingVOList:{}", scaleCenterDrugSettingVOList);
        if (CollectionUtil.isEmpty(scaleCenterDrugSettingVOList)) {
            return null;
        }
        PrescriptionActionEventContent prescriptionActionEventContent = new PrescriptionActionEventContent();
        // 构建埋点额外参数
        PrescriptionActionEventContent.ExtraInfo extraInfo = new PrescriptionActionEventContent.ExtraInfo();
        // 赋值基本参数
        extraInfo.setSystemRecommend(PrescriptionEventRecordConstant.YES_SYSTEM_RECOMMEND);
        extraInfo.setSelectRecommend(PrescriptionEventRecordConstant.YES_SELECT_RECOMMEND);
        extraInfo.setSystemVirtualRecommend(PrescriptionEventRecordConstant.NO_SYSTEM_RECOMMEND);
        extraInfo.setSelectVirtualRecommend(PrescriptionEventRecordConstant.NO_SELECT_RECOMMEND);

        List<Long> combinationIdList = scaleCenterDrugSettingVOList.stream().map(ScaleCenterDrugSettingVO::getCombinationId).distinct().collect(toList());
        // 推荐方ID关联药品Map
        Map<Long, List<ScaleCenterDrugSettingVO>> combinationDrugMap = scaleCenterDrugSettingVOList.stream().collect(groupingBy(ScaleCenterDrugSettingVO::getCombinationId));
        if (MapUtil.isEmpty(combinationDrugMap)) {
            log.error("获取推荐方ID关联药品Map失败，scaleCenterDrugSettingVOList:{}", scaleCenterDrugSettingVOList);
            return null;
        }
        // 获取对应的推荐方编码，转换成编码关联药品Map
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = combinationPrescriptionService.listByIds(combinationDrugMap.keySet());
        if (CollectionUtil.isEmpty(combinationPrescriptionEntityList)) {
            log.error("未找到对应的推荐方信息，combinationIds:{}", combinationDrugMap.keySet());
            return null;
        }
        Map<Long, CombinationPrescriptionEntity> combinationMap = combinationPrescriptionEntityList.stream().collect(toMap(CombinationPrescriptionEntity::getId, dto -> dto, (v1, v2) -> v1));

        // 构建用户行为列表和SKU来源列表
        List<PrescriptionActionEventContent.SkuInfo> skuInfoList = new ArrayList<>();
        List<PrescriptionActionEventContent.PreAction> userActionList = new ArrayList<>();

        for (Long combinationId : combinationIdList) {
            List<ScaleCenterDrugSettingVO> drugList = combinationDrugMap.get(combinationId);
            CombinationPrescriptionEntity combinationPrescriptionEntity = combinationMap.get(combinationId);

            if (ObjectUtil.isNull(drugList) || ObjectUtil.isNull(combinationPrescriptionEntity)) {
                continue;
            }

            // 构建SKU来源信息
            buildSkuInfoListForCombination(skuInfoList, drugList, combinationPrescriptionEntity);

            // 构建用户行为信息
            PrescriptionActionEventContent.PreAction action = buildPreAction(combinationPrescriptionEntity, drugList);
            if (ObjectUtil.isNotNull(action)) {
                userActionList.add(action);
            }
        }

        extraInfo.setSkuSourceList(skuInfoList);

        prescriptionActionEventContent.setExtraInfo(extraInfo);
        prescriptionActionEventContent.setUserActionList(userActionList);

        return prescriptionActionEventContent;
    }

    /**
     * 构建SKU来源信息
     */
    private void buildSkuInfoListForCombination(List<PrescriptionActionEventContent.SkuInfo> skuInfoList, List<ScaleCenterDrugSettingVO> drugList,
                                                CombinationPrescriptionEntity combinationPrescriptionEntity) {
        for (ScaleCenterDrugSettingVO drug : drugList) {
            PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
            skuInfo.setSkuCode(drug.getBusinessCode());
            skuInfo.setSkuNum(BigDecimal.valueOf(drug.getBusinessNum()));
            skuInfo.setProductType(drug.getBusinessType());
            skuInfo.setSourceType(EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode());
            skuInfo.setSourceCode(combinationPrescriptionEntity.getCombinationSn());
            skuInfoList.add(skuInfo);
        }
    }

    /**
     * 构建用户行为信息
     */
    private PrescriptionActionEventContent.PreAction buildPreAction(CombinationPrescriptionEntity combinationPrescriptionEntity, List<ScaleCenterDrugSettingVO> drugList) {
        PrescriptionActionEventContent.PreAction action = new PrescriptionActionEventContent.PreAction();

        // 设置基础信息
        action.setPageName("西/中成药");
        action.setButtonName("量表测评推荐方");
        action.setActionTime(new Date());
        action.setBusinessCode(combinationPrescriptionEntity.getCombinationSn());
        action.setBusinessNum(BigDecimal.valueOf(1));

        // 设置业务类型
        List<Integer> combinationType = combinationPrescriptionEntity.getCombinationType();
        if (CollectionUtil.isNotEmpty(combinationType) && combinationType.size() > 1) {
            action.setBusinessType(CombinationPrescriptionTypeEnum.UNION_USE_DRUG.getCode());
        } else {
            action.setBusinessType(CombinationPrescriptionTypeEnum.getCodeFromString(combinationType.toString()));
        }
        action.setBusinessTypeDesc(CombinationPrescriptionTypeEnum.getDescriptionByCode(action.getBusinessType()));

        // 设置用户行为信息
        List<PrescriptionActionEventContent.ActionContentInfo> actionContentInfoList = new ArrayList<>();
        for (ScaleCenterDrugSettingVO drug : drugList) {
            PrescriptionActionEventContent.ActionContentInfo actionContentInfo = new PrescriptionActionEventContent.ActionContentInfo();
            actionContentInfo.setBusinessCode(drug.getBusinessCode());
            actionContentInfo.setBusinessName(drug.getBusinessName());
            actionContentInfo.setBusinessNum(String.valueOf(drug.getBusinessNum()));
            actionContentInfo.setBusinessType(String.valueOf(drug.getBusinessType()));
            actionContentInfo.setBusinessTypeDesc(ProductTypeEnum.getValueByCode(drug.getBusinessType()));
            actionContentInfoList.add(actionContentInfo);
        }
        action.setContentInfos(actionContentInfoList);

        return action;
    }

    /**
     * 自动审核预病历
     *
     * @param saveAdvanceMedicalRecordDTO
     * @author liuqiuyi
     * @date 2025/11/19 10:30
     */
    @Override
    public void sendAutoAdvanceMedicalRecordMq(SaveAdvanceMedicalRecordDTO saveAdvanceMedicalRecordDTO) {
        log.info("自动审核预病历，预病历ID：{}", JSONUtil.toJsonStr(saveAdvanceMedicalRecordDTO));
        AutoAdvanceMedicalRecordMqMsg autoAdvanceMedicalRecordMqMsg = AutoAdvanceMedicalRecordMqMsg.builder()
                .advanceMedicalRecordId(saveAdvanceMedicalRecordDTO.getAdvanceMedicalRecordId())
                .accompanyPatientsRecordId(saveAdvanceMedicalRecordDTO.getAccompanyPatientsRecordId())
                .build();
        mqMessageHandler.sendMsg(mqTopicConfig.getAutoAdvanceMedicalRecordTopic(), null, autoAdvanceMedicalRecordMqMsg);
    }

    /**
     * 自动审核预病历
     *
     * @param autoAdvanceMedicalRecordMqMsg
     * @author liuqiuyi
     * @date 2025/11/19 10:46
     */
    @Override
    public void autoAdvanceMedicalRecord(AutoAdvanceMedicalRecordMqMsg autoAdvanceMedicalRecordMqMsg) {
        // 1.查询预病历信息
        Long advanceMedicalRecordId = autoAdvanceMedicalRecordMqMsg.getAdvanceMedicalRecordId();
        AdvanceMedicalRecord advanceMedicalRecord = getBaseMapper().selectById(advanceMedicalRecordId);
        if (ObjectUtil.isNull(advanceMedicalRecord)) {
            log.error("自动审核预病历失败，预病历不存在，预病历ID：{}", advanceMedicalRecordId);
            return;
        }
        // 2.查询陪诊记录，和之前的逻辑保持一致
        BdAccompanyQueryRes bdAccompanyQueryRes = assistantFeignPlus.queryBdAccompanyById(autoAdvanceMedicalRecordMqMsg.getAccompanyPatientsRecordId());
        // 3.拼接开方参数,调用开具处方接口
        try {
            RecomParamVO recomParamVO = JSONUtil.toBean(advanceMedicalRecord.getPrescriptionParam(), RecomParamVO.class);
            recomParamVO.setAdvanceMedicalRecordId(advanceMedicalRecordId);
            recomParamVO.setCurrentRoleId(AccountTypeEnum.DOCTOR.getValue());
            recomParamVO.setType(1);
            recomParamVO.setSystemAutoPrescription(Boolean.TRUE);
            List<String> diagnosis = recomParamVO.getDiagnosisInfoList().stream().map(DiagnosisRecomVO::getDiagnosisName).collect(toList());
            recomParamVO.setDiagnosis(diagnosis);
            RecomVO recomVO = recomCreaterService.safeSaveRecom(recomParamVO.getDoctorId(), recomParamVO);
            // 校验是否成功创建处方，未创建直接走人工处理预病历的流程
            if (ObjectUtil.isNull(recomVO) || StrUtil.isBlank(recomVO.getParentInstanceSn())) {
                log.error("自动审核预病历开方失败，走人工处理预病历的流程，参数为:{}，返回值为：{}，", JSONUtil.toJsonStr(recomParamVO), JSONUtil.toJsonStr(recomVO));
                backlogHandler.generateAdvanceMedicalRecordBacklog(advanceMedicalRecordId, bdAccompanyQueryRes);
                return;
            }
            log.info("自动审核预病历开方成功，预病历ID：{}，父处方编号为：{}", advanceMedicalRecordId, recomVO.getParentInstanceSn());
            // 4.生成医生预病历待办，状态为已处理
            backlogHandler.generateAdvanceMedicalRecordBacklogAsDone(advanceMedicalRecord, bdAccompanyQueryRes);
            // 5.处理埋点信息
            PrescriptionActionEventContent actionEventContent = JSONUtil.toBean(advanceMedicalRecord.getActionEventContent(), PrescriptionActionEventContent.class);
            actionEventContent.setUserActionBusinessCode(recomVO.getParentInstanceSn());
            eventTraceService.sendPrescriptionActionRecordMq(recomParamVO.getUcDoctorId(), actionEventContent);
        } catch (Exception e) {
            log.error("自动审核预病历异常，走人工处理预病历的流程，参数为:{}", JSONUtil.toJsonStr(autoAdvanceMedicalRecordMqMsg), e);
            backlogHandler.generateAdvanceMedicalRecordBacklog(advanceMedicalRecordId, bdAccompanyQueryRes);
        }
    }
}
