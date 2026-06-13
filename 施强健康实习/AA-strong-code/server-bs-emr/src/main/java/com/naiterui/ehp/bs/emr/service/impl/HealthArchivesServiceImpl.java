package com.naiterui.ehp.bs.emr.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.HandleWorkOrderMqMsg;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.PatientMedicalRecordVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.HandleActivityFollowupDTO;
import com.drstrong.health.followup.remote.domain.dto.MedicationCycleGenerateDTO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.MessageDadaDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.emr.controller.usercenter.util.PatientUtil;
import com.naiterui.ehp.bs.emr.entity.mongo.ImgFile;
import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecord;
import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecordDoctor;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.enums.NoMedicationEnum;
import com.naiterui.ehp.bs.emr.enums.PatientDeleteEnum;
import com.naiterui.ehp.bs.emr.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.emr.handler.PatientProfileHandler;
import com.naiterui.ehp.bs.emr.manage.WorkOrderManage;
import com.naiterui.ehp.bs.emr.mapper.ActivityTemplateMapper;
import com.naiterui.ehp.bs.emr.mq.MqMessageHandler;
import com.naiterui.ehp.bs.emr.remote.ICmsFeign;
import com.naiterui.ehp.bs.emr.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import com.naiterui.ehp.bs.emr.remote.plus.CureFeignPlus;
import com.naiterui.ehp.bs.emr.remote.plus.SkuBusinessPlus;
import com.naiterui.ehp.bs.emr.repository.mongo.MedicalRecordRepository;
import com.naiterui.ehp.bs.emr.repository.mongo.PatientDiseaseRepository;
import com.naiterui.ehp.bs.emr.service.IHealthArchivesService;
import com.naiterui.ehp.bs.emr.service.ILogService;
import com.naiterui.ehp.bs.emr.service.offlinecase.impl.PatientDiseaseServiceImpl;
import com.naiterui.ehp.bs.emr.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.emr.utils.PatientProfileUtil;
import com.naiterui.ehp.bs.emr.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.emr.vo.DiseaseMessageVO;
import com.naiterui.ehp.bs.emr.vo.UnifiedMedicalRecordV2VO;
import com.naiterui.ehp.bs.emr.vo.UnifiedMedicalRecordVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.*;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.BusinessIdDTO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.ChineseMedicationDTO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.PresOfflineSubmitDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @Author zkp
 * @Date 2022/6/14 20:40
 **/
@Slf4j
@Service
public class HealthArchivesServiceImpl implements IHealthArchivesService {

    /**
     *医院签章图片地址
     */
    private static final String IMG_URL = ConfigUtil.getString("img.url");

    @Value("${emr.img.url}")
    private String filePrefix;

    @Value("${sunshine.settlement.version:4.5.2}")
    private String sunshineSettlementVersion;

    @Value(value = "${rocketmq.topic.offline-case-handle-work-order-topic}")
    private String handleWorkOrderTopic;

    @Value(value = "${rocketmq.topic.offline-case-handle-work-order-tag}")
    private String handleWorkOrderTag;

    @Value("${sunshine_settlement.work.order.switch:false}")
    private Boolean sunshineSettlementWorkOrderSwitch;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private PatientDiseaseRepository patientDiseaseRepository;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private IRecommendFeignClient recommendFeignClient;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private ICmsFeign cmsFeign;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    private ILogService logService;

    @Autowired
    private ActivityTemplateMapper activityTemplateMapper;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private WorkOrderManage workOrderManage;

    @Resource
    SkuBusinessPlus skuBusinessPlus;

    @Autowired
    private CureFeignPlus cureFeignPlus;

    @Resource
    PatientDiseaseServiceImpl patientDiseaseService;

    @Resource
    private MongoTemplate mongoTemplate;


    @Resource
    private PatientFacade patientFacade;

    @Resource
    private DoctorFacade doctorFacade;

    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Autowired
    private PatientProfileHandler patientProfileHandler;

    @Override
    public void saveRelationCase(OnlineCaseDetailVO param) {
        MedicalRecord medicalRecord = MedicalRecord.newBuilder().build();
        BeanUtil.copyProperties(param, medicalRecord);
        medicalRecord.setCaseType(MedicalRecord.CASETYPE_DOCTORRECORD_RECOM);
        medicalRecord.setCreateAt(new Date());
        medicalRecord.setChangeAt(new Date());
        medicalRecord.setCreateBy(medicalRecord.getDoctorName());
        medicalRecord.setChangeBy(medicalRecord.getDoctorName());

        // 处理就诊人
        if (param.getPatientProfileId() == null || param.getPatientProfileId() == 0) {
            Long patientProfileId = patientProfileHandler.getPatientProfileId(param.getUcDoctorId(), param.getPatientId(), param.getUcPatientId());
            medicalRecord.setPatientProfileId(patientProfileId);
        }
        medicalRecord.setPatientProfileId(medicalRecord.getPatientProfileId());

        medicalRecordRepository.save(medicalRecord);

        //调用日志服务，存储操作日志
        try {
            log.info("开方关联生成线上病历");
            logService.pushOnlineCaseLog(medicalRecord, HealthLogConstant.ACTION_ADD + HealthLogConstant.CONTENT_ONLINE_CASE, HealthArchivesActionTypeEnum.ADD.getActionType());
        } catch (Exception e) {
            log.error("开方关联生成线上病历日志失败：{}", medicalRecord, e);
        }

        // 发送MQ完成预约病历工单
        workOrderManage.sendReserveMedicalRrecordEventCompletedEventMqMsg(medicalRecord.getUcDoctorId(), medicalRecord.getUcPatientId(), WorkOrderConstant.COMPLETE_TYPE_A);

    }

    @Override
    public CommonResponse<PageResult<OnlineCaseVO>> getOnlineCaseList(HealthArchivesParam param) throws BusinessException{
        HealthArchivesParam.checkCaseListParam(param);
        PageRequest pageRequest = PageRequest.of(param.getPageNo() == 0 ? 0 : param.getPageNo() - 1, param.getPageSize(), Sort.by(Sort.Order.desc("createAt")));
        List<Integer> caseList = new ArrayList<>();
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD_RECOM);
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD);
        Page<MedicalRecord> medicalRecordPage = null;

        // 兼容历史数据 历史数据的处理逻辑都是处理为本人 本次查询中一定会有ucPatientId 因此如果patientProfileId 为本人时 不需要该查询条件即可兼容未处理的历史数据 只有当patientProfileId为非本人时 加上该查询条件
        boolean isNullPatientProfileId = param.getPatientProfileId() == null || param.getPatientProfileId() == 0;
        boolean isSelf = false;
        PatientProfileCommonVO profileCommonVO = patientProfileUtil.getPatientProfileById(param.getPatientProfileId());
        if (profileCommonVO != null && profileCommonVO.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode())) {
            isSelf = true;
        }

        //医助、患者 根据患者查询, 医生、销售根据医生+患者查询
        if (AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(param.getRole()) || AccountTypeEnum.CMS.getValue().equals(param.getRole())) {
            if (isNullPatientProfileId || isSelf) {
                medicalRecordPage = medicalRecordRepository.findByUcPatientIdAndCaseTypeIn(param.getUcPatientId(), caseList, pageRequest);
            }else {
                medicalRecordPage = medicalRecordRepository.findByUcPatientIdAndCaseTypeInAndPatientProfileId(param.getUcPatientId(), caseList, pageRequest, param.getPatientProfileId());
            }
        }else if (AccountTypeEnum.PATIENT.getValue().equals(param.getRole())){
            if (isNullPatientProfileId || isSelf) {
                medicalRecordPage = medicalRecordRepository.findPatientNotDeletedByUcPatientIdAndCaseTypeIn(param.getUcPatientId(), caseList, pageRequest);
            }else {
                medicalRecordPage = medicalRecordRepository.findPatientNotDeletedByUcPatientIdAndCaseTypeInAndPatientProfileId(param.getUcPatientId(), caseList, pageRequest, param.getPatientProfileId());
            }
        }else {
            if (isNullPatientProfileId || isSelf) {
                medicalRecordPage = medicalRecordRepository.findByUcDoctorIdAndUcPatientIdAndCaseTypeIn(param.getUcDoctorId(), param.getUcPatientId(), caseList, pageRequest);
            }else {
                medicalRecordPage = medicalRecordRepository.findByUcDoctorIdAndUcPatientIdAndCaseTypeInAndPatientProfileId(param.getUcPatientId(),param.getUcPatientId(), caseList, pageRequest, param.getPatientProfileId());
            }
        }
        PageResult<OnlineCaseVO> pageResult = buildOnlineCaseVOList(medicalRecordPage);
        return CommonResponse.success(pageResult);
    }

    @Override
    public CommonResponse<PageResult<PatientMedicalRecordVO>> getPatientMedicalRecordList(Long doctorUcId, Integer pageNo, Integer pageSize, String patientProfileSearchKey) {
        if (Objects.isNull(doctorUcId)) {
            return CommonResponse.success();
        }
        PatientVO patientVO = patientFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        Long patientId = patientVO.getId();


        List<Long> ids = null;
        // 判断随访量表列表搜索字段
        if (!StringUtils.isEmpty(patientProfileSearchKey)) {
            ids = patientProfileUtil.searchPatientProfileIdsResponseVO(doctorUcId, patientProfileSearchKey, patientVO.getUcUserId());
            log.info("搜索患者ids:{}", ids);
            if (CollectionUtils.isEmpty(ids)) {
                return CommonResponse.success(new PageResult<>(Collections.emptyList(), 0, pageNo, pageSize));
            }
        }


        //线上病历列表
        List<Integer> caseList = new ArrayList<>();
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD_RECOM);
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD);
        Criteria medicalRecordCriteria = Criteria.where("patientId").is(patientId).and("ucDoctorId").is(doctorUcId).and("caseType").in(caseList);
        Query medicalRecordQuery = Query.query(medicalRecordCriteria).with(Sort.by(Sort.Direction.DESC, "id"));
        List<MedicalRecord> medicalRecords = medicalRecordRepository.find(medicalRecordQuery);
        //门诊病历列表
        Criteria criteria = Criteria.where("patientId").is(patientId).and("ucDoctorId").is(doctorUcId);
        Query query = Query.query(criteria).with(Sort.by(Sort.Direction.DESC, "id"));
        List<PatientDisease> patientDiseases = patientDiseaseRepository.find(query);
        List<PatientMedicalRecordVO> patientMedicalRecordVOList = Lists.newArrayList();

        // 处理就诊人  列表
        List<Long> ucPatientIds = medicalRecords.stream().map(MedicalRecord::getUcPatientId).distinct().collect(toList());
        ucPatientIds.addAll(patientDiseases.stream().map(PatientDisease::getUcPatientId).distinct().collect(toList()));
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileUtil.listPatientProfileCommonBatch(patientVO.getUcUserId(), ucPatientIds);
        medicalRecords.forEach(s -> {
            if (s.getPatientProfileId() == null || s.getPatientProfileId() == 0) {
                PatientProfileCommonVO patientProfileCommonVO = patientProfileUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS);
                if (patientProfileCommonVO != null) {
                    s.setPatientProfileId(patientProfileCommonVO.getPatientProfileId());
                }
            }
        });
        for (MedicalRecord medicalRecord : medicalRecords) {
            PatientMedicalRecordVO build = PatientMedicalRecordVO.builder()
                    .id(medicalRecord.getId())
                    .ucDoctorId(medicalRecord.getUcDoctorId())
                    .type(1)
                    .createTime(medicalRecord.getCreateAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime())
                    .build();
            if (ids == null || ids.contains(medicalRecord.getPatientProfileId())) {
                build.setPatientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(medicalRecord.getUcPatientId(), medicalRecord.getPatientProfileId(), profileCommonVOS));
                patientMedicalRecordVOList.add(build);
            }
        }

        patientDiseases.forEach(s -> {
            if (s.getPatientProfileId() == null || s.getPatientProfileId() == 0) {
                PatientProfileCommonVO patientProfileCommonVO = patientProfileUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS);
                if (patientProfileCommonVO != null) {
                    s.setPatientProfileId(patientProfileCommonVO.getPatientProfileId());
                }
            }
        });

        for (PatientDisease patientDisease : patientDiseases) {
            PatientMedicalRecordVO build = PatientMedicalRecordVO.builder()
                    .id(patientDisease.getId())
                    .ucDoctorId(patientDisease.getUcDoctorId())
                    .type(2)
                    .createTime(patientDisease.getCreateAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime())
                    .build();
            if (ids == null || ids.contains(patientDisease.getPatientProfileId())) {
                build.setPatientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(patientDisease.getUcPatientId(), patientDisease.getPatientProfileId(), profileCommonVOS));
                patientMedicalRecordVOList.add(build);
            }
        }
        if (CollectionUtil.isEmpty(patientMedicalRecordVOList)) {
            return CommonResponse.success();
        }
        patientMedicalRecordVOList = patientMedicalRecordVOList.stream().sorted(Comparator.comparing(PatientMedicalRecordVO::getCreateTime).reversed()).collect(Collectors.toList());
        int start = (pageNo - 1) * pageSize > patientMedicalRecordVOList.size() ? patientMedicalRecordVOList.size() : (pageNo - 1) * pageSize;
        int end = pageNo * pageSize > patientMedicalRecordVOList.size() ? patientMedicalRecordVOList.size() : pageNo * pageSize;
        List<PatientMedicalRecordVO> result = patientMedicalRecordVOList.subList(start, end);
        Map<Long, DoctorVO> doctorVOMap = doctorFacade.selectByUcUserIds(result.stream().map(PatientMedicalRecordVO::getUcDoctorId).distinct().collect(Collectors.toList())).getData().stream()
                .collect(Collectors.toMap(DoctorVO::getUcUserId, Function.identity()));
        for (PatientMedicalRecordVO patientMedicalRecordVO : result) {
            patientMedicalRecordVO.setPatientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
            patientMedicalRecordVO.setPatientAge(patientVO.getAge());
            patientMedicalRecordVO.setPatientGender(patientVO.getGender());
            patientMedicalRecordVO.setDoctorName(doctorVOMap.getOrDefault(patientMedicalRecordVO.getUcDoctorId(),new DoctorVO()).getName());
        }
        PageResult<PatientMedicalRecordVO> pageResult = new PageResult<>(result, (int) patientMedicalRecordVOList.size(), pageNo, pageSize);
        return CommonResponse.success(pageResult);
    }

    @Override
    public List<OnlineCaseVO> getOnlineCaseList(List<String> idList) {
        List<MedicalRecord> medicalRecordList = new ArrayList<>();
        if (CollUtil.isNotEmpty(idList)) {
            medicalRecordList = medicalRecordRepository.findByIdList(idList);
        }
        return this.buildOnlineCaseVOListByMedicalRecordList(medicalRecordList);
    }


    /**
     * 构建病历返回VO
     * @param medicalRecordPage
     * @return
     */
    private PageResult<OnlineCaseVO> buildOnlineCaseVOList(Page<MedicalRecord> medicalRecordPage) throws BusinessException{
        List<MedicalRecord> medicalRecordList = medicalRecordPage.getContent();
        if (CollUtil.isEmpty(medicalRecordList)){
            return new PageResult(new ArrayList<>(), (int)medicalRecordPage.getTotalElements(), medicalRecordPage.getSize(), medicalRecordPage.getNumber());
        }
        List<OnlineCaseVO> onlineCaseVOS = this.buildOnlineCaseVOListByMedicalRecordList(medicalRecordList);
        if (!sunshineSettlementWorkOrderSwitch) {
            onlineCaseVOS = onlineCaseVOS.stream().filter(s -> StrUtil.isBlank(s.getPrescriptionName())).collect(toList());
        }

        // 处理就诊人  列表
        List<Long> ucPatientIds = medicalRecordList.stream().map(MedicalRecord::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        onlineCaseVOS.forEach(s -> s.setPatientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        log.info("线上病例列表，onlineCaseVOS={}", onlineCaseVOS);

        return new PageResult<>(onlineCaseVOS, (int) medicalRecordPage.getTotalElements(), medicalRecordPage.getSize(), medicalRecordPage.getNumber() + 1);
    }

    private List<OnlineCaseVO> buildOnlineCaseVOListByMedicalRecordList(List<MedicalRecord> medicalRecordList) {
        return medicalRecordList.stream().map(medicalRecord -> {
            OnlineCaseVO build = OnlineCaseVO.builder().build();
            BeanUtil.copyProperties(medicalRecord, build);
            build.setHospitalName(AgencyNewContant.getNameByCode(medicalRecord.getAgencyId(), medicalRecord.getCreateAt()));
            //非处方病历 先去除诊断对象，在拼接备注
            MedicalRecordDoctor recordDoctor = medicalRecord.getRecordDoctor();
            if (Objects.nonNull(recordDoctor) && medicalRecord.getCaseType() == HealthArchivesConstants.CASE_TYPE_COMMON) {
                //设置诊断默认值
                build.setDiagnosisNames(recordDoctor.getDiagnosisList().stream().filter(StringUtils::isNotBlank).collect(Collectors.joining(HealthArchivesConstants.DIAGNOSIS_JOIN_STR)));
                //如有备注 则更新
                List<DiagnosisRecomBO> diagnosisRecomBOList = recordDoctor.getDiagnosisInfoList();
                if (CollectionUtils.isNotEmpty(diagnosisRecomBOList)) {
                    List<DiagnosisRecomVO> diagnosisInfoList = diagnosisRecomBOList.stream()
                            .map(bo -> {
                                DiagnosisRecomVO recomVO = new DiagnosisRecomVO();
                                recomVO.setDiagnosisName(bo.getDiagnosisName());
                                recomVO.setRemark(bo.getRemark());
                                recomVO.setDiagnosisType(bo.getDiagnosisType());
                                return recomVO;
                            }).collect(toList());
                    joinRemark(build, diagnosisInfoList);
                    build.setDiagnosisStr(String.join("|", build.getAllDiagnosisName()));
                    build.setDiagnosisInfoList(diagnosisInfoList.stream().distinct().collect(toList()));
                }
            } else {
                //带处方病历 直接拼接备注
                List<DiagnosisRecomVO> diagnosisInfoList = build.getDiagnosisInfoList();
                if (CollectionUtils.isNotEmpty(diagnosisInfoList)) {
                    joinRemark(build, diagnosisInfoList);
                }
                build.setDiagnosisStr(String.join("|", build.getAllDiagnosisName()));
                build.setDiagnosisInfoList(diagnosisInfoList.stream().distinct().collect(toList()));
            }
            if (CollectionUtils.isNotEmpty(build.getDiagnosisInfoList()) && build.getDiagnosisInfoList().stream().allMatch(s -> Objects.isNull(s.getDiagnosisType()))) {
                if (build.getChineseMedicine() == 1) {
                    build.setChineseDiagnosis(build.getDiagnosisInfoList());
                } else {
                    build.setWesternDiagnosis(build.getDiagnosisInfoList());
                }
            }
            return build;
        }).collect(toList());
    }

    private void buildDiagnosis(OnlineCaseVO build){
        List<DiagnosisRecomVO> diagnosisInfoList = build.getDiagnosisInfoList();
        build.setWesternDiagnosis(distinguishDiagnosis(diagnosisInfoList, ChineseConstant.WESTERN));
        build.setChineseDiagnosis(distinguishDiagnosis(diagnosisInfoList, ChineseConstant.CHINESE));
    }

    public OnlineCaseDetailVO getOnlineCaseDetailById(String id) {
        MedicalRecord medicalRecord = medicalRecordRepository.findById(id).orElse(null);
        log.info("病历详情: id:{}, medicalRecord:{}", id, medicalRecord);
        AssertUtils.notNull(medicalRecord, BusinessExceptionEnum.CASE_PARAM_CASE_DETAIL_EMPTY.getValue());
        OnlineCaseDetailVO build = new OnlineCaseDetailVO();
        BeanUtil.copyProperties(medicalRecord, build);

        //填充线上病历
        this.fillOnlineCaseDetailVo(medicalRecord, build);

        return build;
    }

    /**
     * 填充线上病历，原代码逻辑
     */
    private void fillOnlineCaseDetailVo(MedicalRecord medicalRecord, OnlineCaseDetailVO build) {
        //签章图片 默认桐庐
        Integer agencyId = medicalRecord.getAgencyId();
        build.setHospitalSealUrl(IMG_URL + AgencyNewContant.getHistoryUrlByCode(agencyId, medicalRecord.getCreateAt()));
        build.setHospitalName(AgencyNewContant.getNameByCode(agencyId, medicalRecord.getCreateAt()));
        //普通病历 按原逻辑获取
        if (MedicalRecord.CASETYPE_DOCTORRECORD == medicalRecord.getCaseType()) {
            buildOnlineCaseDetailVO(medicalRecord, build);
        } else {
            //带处方病历，根据skuId获取skuId编码
            if (Objects.nonNull(build.getChineseMedicine()) && Objects.nonNull(build.getChineseMedicineInfo()) && HealthArchivesConstants.YES == build.getChineseMedicine()) {
                //获取 中药 sku 编码
                List<OnlineCaseDetailVO.ChineseMedicineDetail> medicineDetails = build.getChineseMedicineInfo().getMedicineDetail();
                if (CollectionUtils.isNotEmpty(medicineDetails)) {
                    List skuIds = medicineDetails.stream().filter(chineseMedicineDetail -> Objects.nonNull(chineseMedicineDetail.getSkuId())).map(OnlineCaseDetailVO.ChineseMedicineDetail::getSkuId).collect(toList());
                    if (CollectionUtils.isNotEmpty(skuIds)) {
                        List<ChineseMedicationDTO> chineseMedicationList = recommendFeignClient.getChineseMedication(skuIds, medicalRecord.getAgencyId());
                        if (CollectionUtils.isNotEmpty(chineseMedicationList)) {
                            Map<Long, ChineseMedicationDTO> medicationDTOMap = chineseMedicationList.stream().collect(Collectors.toMap(ChineseMedicationDTO::getId, Function.identity()));
                            medicineDetails.forEach(detail -> {
                                ChineseMedicationDTO chineseMedicationDTO = medicationDTOMap.get(detail.getSkuId());
                                detail.setCode(Objects.isNull(chineseMedicationDTO) ? null : chineseMedicationDTO.getCode());
                            });
                        }
                    }
                    //中药10毫克单位转化为克
                    for (OnlineCaseDetailVO.ChineseMedicineDetail chineseMedicineDetail : medicineDetails) {
                        chineseMedicineDetail.setGram(new BigDecimal(chineseMedicineDetail.getGram())
                                .divide(new BigDecimal("100"), 2, RoundingMode.CEILING).toString());
                    }
                }
            } else {
                //获取 西药 sku 编码
                List<OnlineCaseDetailVO.WesternMedicine> westernMedicines = build.getWesternMedicineList();
                if (CollectionUtils.isNotEmpty(westernMedicines)) {
                    Set skuIds = westernMedicines.stream().filter(s -> Objects.nonNull(s.getSkuId())).map(OnlineCaseDetailVO.WesternMedicine::getSkuId).collect(Collectors.toSet());
                    if (CollectionUtils.isNotEmpty(skuIds)) {
                        List<Map<Long, String>> skuList = cmsFeign.getskuNumber(skuIds, HealthArchivesConstants.RECOM_TYPE_WEST);
                        if (CollectionUtils.isNotEmpty(skuList)) {
                            Map<Long, String> stringMap = skuList.get(0);
                            westernMedicines.forEach(westernMedicine -> {
                                westernMedicine.setSkuNumber(stringMap.get(westernMedicine.getSkuId()));
                            });
                        }
                    }
                }
            }
        }

        //处理药房备注
        if (Objects.nonNull(build.getPrescriptionId())) {
            final MedicationRecomBO result = this.recommendFeignClient.getRecom(build.getPrescriptionId());
            log.info("处方信息：{}", result);
            final String pharmacyRemark = Optional.ofNullable(result)
                    .map(MedicationRecomBO::getPharmacyRemark).orElse(null);
            if (CharSequenceUtil.isNotBlank(pharmacyRemark) && Objects.nonNull(build.getChineseMedicineInfo())) {
                build.getChineseMedicineInfo().setPharmacyRemark(pharmacyRemark);
            }
        }
    }

    @Override
    public CommonResponse<OnlineCaseDetailVO> getOnlineCaseDetail(String id) throws BusinessException{
        MedicalRecord medicalRecord = medicalRecordRepository.findById(id).orElse(null);
        log.info("病历详情: id:{}, medicalRecord:{}", id, medicalRecord);
        AssertUtils.notNull(medicalRecord, BusinessExceptionEnum.CASE_PARAM_CASE_DETAIL_EMPTY.getValue());
        // 患者查看自己的已删除的病例，提示"当前病历不存在"
        if (AccountTypeEnum.isPatient(UserUtil.getRole()) && PatientDeleteEnum.DELETED.getValue().equals(medicalRecord.getPatientDelete())) {
            return CommonResponse.fail("当前病历不存在");
        }
        OnlineCaseDetailVO build = new OnlineCaseDetailVO();
        BeanUtil.copyProperties(medicalRecord, build);

        // 获取就诊人信息
        log.info("线上病例详情，获取就诊人信息：ucPatientId:{}", medicalRecord.getUcPatientId());
        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(medicalRecord.getUcPatientId(), null);
        // 填充就诊人信息
        build.setPatientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(build.getUcPatientId(), build.getPatientProfileId(), commonVOList));
        log.info("线上病理详情，就诊人填充之后：build:{}", build);

        //4.5.1 版本兼容
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (StrUtil.isNotBlank(version) && StrUtil.isNotBlank(medicalRecord.getPrescriptionName()) && VersionUtil.compareVersion(sunshineSettlementVersion, version) == 1) {
            build.setInstanceBusinessType(1);
        }
        if (CollectionUtils.isNotEmpty(build.getProtocolPrescriptionInfos())) {
            for (MedicalRecord.ChineseMedicine protocolPrescriptionInfo : build.getProtocolPrescriptionInfos()) {
                protocolPrescriptionInfo.setUsageDosage(protocolPrescriptionInfo.getUsageDosage() + "，疗程" + protocolPrescriptionInfo.getUsage().getCycle().intValue() + protocolPrescriptionInfo.getUsage().getCycleUnit());
            }
        }
        //签章图片 默认桐庐
        Integer agencyId = medicalRecord.getAgencyId();
        build.setHospitalSealUrl(IMG_URL + AgencyNewContant.getHistoryUrlByCode(agencyId, medicalRecord.getCreateAt()));
        build.setHospitalName(AgencyNewContant.getNameByCode(agencyId, medicalRecord.getCreateAt()));
        if (Objects.nonNull(build.getChineseMedicineInfo()) && Objects.nonNull(build.getChineseMedicineInfo().getDosageType())) {
            build.getChineseMedicineInfo().setDosageTypeStr(DosageTypeEnum.getNameByType(build.getChineseMedicineInfo().getDosageType()));
        }
        //普通病历 按原逻辑获取
        if (MedicalRecord.CASETYPE_DOCTORRECORD == medicalRecord.getCaseType()){
            buildOnlineCaseDetailVO(medicalRecord, build);
        }else {
            //带处方病历，根据skuId获取skuId编码
            if (Objects.nonNull(build.getChineseMedicine()) && Objects.nonNull(build.getChineseMedicineInfo()) && HealthArchivesConstants.YES == build.getChineseMedicine()){
                //获取 中药 sku 编码
                List<OnlineCaseDetailVO.ChineseMedicineDetail> medicineDetails = build.getChineseMedicineInfo().getMedicineDetail();
                if (CollectionUtils.isNotEmpty(medicineDetails)) {
                    List skuIds = medicineDetails.stream().filter(chineseMedicineDetail -> Objects.nonNull(chineseMedicineDetail.getSkuId())).map(OnlineCaseDetailVO.ChineseMedicineDetail::getSkuId).collect(toList());
                    if (CollectionUtils.isNotEmpty(skuIds)){
                        List<ChineseMedicationDTO> chineseMedicationList = recommendFeignClient.getChineseMedication(skuIds, medicalRecord.getAgencyId());
                        if (CollectionUtils.isNotEmpty(chineseMedicationList)){
                            Map<Long, ChineseMedicationDTO> medicationDTOMap = chineseMedicationList.stream().collect(Collectors.toMap(ChineseMedicationDTO::getId, Function.identity()));
                            medicineDetails.forEach(detail -> {
                                ChineseMedicationDTO chineseMedicationDTO = medicationDTOMap.get(detail.getSkuId());
                                detail.setCode(Objects.isNull(chineseMedicationDTO) ? null : chineseMedicationDTO.getCode());
                            });
                        }
                    }
                    //中药10毫克单位转化为克
                    for (OnlineCaseDetailVO.ChineseMedicineDetail chineseMedicineDetail : medicineDetails) {
                        chineseMedicineDetail.setGram(new BigDecimal(chineseMedicineDetail.getGram())
                                .divide(new BigDecimal("100"), 2, RoundingMode.CEILING).toString());
                    }
                }
            }else {
                //获取 西药 sku 编码
                List<OnlineCaseDetailVO.WesternMedicine> westernMedicines = build.getWesternMedicineList();
                if (CollectionUtils.isNotEmpty(westernMedicines)){
                    List<QueryAgencySkuRequest> agencySkuRequestList = westernMedicines.stream().map(westernMedicine -> QueryAgencySkuRequest.builder()
                            .skuId(westernMedicine.getSkuId())
                            .agencyId(Long.valueOf(medicalRecord.getAgencyId()))
                            .recommendType(RecomTypeEnum.RECOM_TYPE_WESTERN.getValue())
                            .build()).collect(toList());
                    List<ProductDetailInfoDTO> productDetailInfoDTOS = skuBusinessPlus.queryProductDetailsByAgencySku(agencySkuRequestList);
                    if (CollectionUtils.isNotEmpty(productDetailInfoDTOS)) {
                        Map<Long, ProductDetailInfoDTO> skuIdAndProductDetailInfoDTOMap = productDetailInfoDTOS.stream().collect(Collectors.toMap(ProductDetailInfoDTO::getSkuId, Function.identity()));
                        Map<Long, ProductDetailInfoDTO> oldSkuIdAndProductDetailInfoDTOMap = productDetailInfoDTOS.stream().filter(p -> ObjectUtil.notEqual(p.getOldSkuId(), 0L)).collect(Collectors.toMap(ProductDetailInfoDTO::getOldSkuId, Function.identity()));
                        for (OnlineCaseDetailVO.WesternMedicine westernMedicine : westernMedicines) {
                            ProductDetailInfoDTO productDetailInfoDTO = skuIdAndProductDetailInfoDTOMap.get(westernMedicine.getSkuId());
                            if (Objects.isNull(productDetailInfoDTO)) {
                                productDetailInfoDTO = oldSkuIdAndProductDetailInfoDTOMap.get(westernMedicine.getSkuId());
                            }
                            if (Objects.isNull(productDetailInfoDTO)) {
                                log.warn("productDetailInfoDTO is null");
                                continue;
                            }
                            westernMedicine.setSkuNumber(productDetailInfoDTO.getSkuCode());
                        }
                    }
                }
            }
        }

        //处理药房备注
        if (Objects.nonNull(build.getPrescriptionId())) {
            final MedicationRecomBO result = this.recommendFeignClient.getRecom(build.getPrescriptionId());
            log.info("处方信息：{}", result);
            final String pharmacyRemark = Optional.ofNullable(result)
                    .map(MedicationRecomBO::getPharmacyRemark).orElse(null);
            if (CharSequenceUtil.isNotBlank(pharmacyRemark) && Objects.nonNull(build.getChineseMedicineInfo())) {
                build.getChineseMedicineInfo().setPharmacyRemark(pharmacyRemark);
            }
        }
        //协定方诊断处理
        buildOnlineCaseDiagnosis(build);
        return CommonResponse.success(build);
    }



    private void buildOnlineCaseDiagnosis(OnlineCaseDetailVO caseDetailVO) {
        List<DiagnosisRecomVO> diagnosisInfoList = caseDetailVO.getDiagnosisInfoList();
        if (CollUtil.isEmpty(diagnosisInfoList)) {
            return;
        }
        caseDetailVO.setChineseDiagnosis(distinguishDiagnosis(diagnosisInfoList, ChineseConstant.CHINESE));
        caseDetailVO.setWesternDiagnosis(distinguishDiagnosis(diagnosisInfoList, ChineseConstant.WESTERN));
        caseDetailVO.setDiagnosisStr(String.join("|", caseDetailVO.getAllDiagnosisName()));
        caseDetailVO.setDiagnosisInfoList(diagnosisInfoList.stream().distinct().collect(toList()));
        if (CollectionUtils.isNotEmpty(diagnosisInfoList) && diagnosisInfoList.stream().allMatch(s -> Objects.isNull(s.getDiagnosisType()))) {
            if (caseDetailVO.getChineseMedicine() == 1) {
                caseDetailVO.setChineseDiagnosis(diagnosisInfoList);
            } else {
                caseDetailVO.setWesternDiagnosis(diagnosisInfoList);
            }
        }
    }

    private List<DiagnosisRecomVO> distinguishDiagnosis(List<DiagnosisRecomVO> diagnosisList, Integer diagnosisType){
        List<DiagnosisRecomVO> diagnosisRecomVOS = Optional.ofNullable(diagnosisList).map(d -> d.stream()
                .filter(diagnosis -> ObjectUtil.equals(diagnosisType, diagnosis.getDiagnosisType()))
                .collect(toList())).orElse(Collections.emptyList());
        return diagnosisRecomVOS;
    }

    /**
     * 构建 线上病历详情VO（普通病历）
     * @param build
     */
    private void buildOnlineCaseDetailVO(MedicalRecord medicalRecord, OnlineCaseDetailVO build){
        MedicalRecordDoctor recordDoctor = medicalRecord.getRecordDoctor();
        if (Objects.nonNull(recordDoctor)){
            BeanUtil.copyProperties(recordDoctor, build);
        }
        //图片处理
        List<ImgFile> imgList = recordDoctor.getImgList();
        if (!CollectionUtils.isEmpty(imgList)){
            imgList.forEach(imgFile -> {
                imgFile.setUrl(ImageUrlUtil.getMedicalRecordImg(imgFile.getUrl()));
            });
        }
        build.setImgList(imgList);

        //诊断赋值
        List<String> diagnosisList = recordDoctor.getDiagnosisList();
        if (!CollectionUtils.isEmpty(diagnosisList)){
            String dio =  diagnosisList.stream().map(String::valueOf).collect(Collectors.joining(HealthArchivesConstants.DIAGNOSIS_JOIN_STR));
            build.setDiagnosisNames(dio);
        }
        // 智能处方优化，返回值增加诊断备注
        List<DiagnosisRecomBO> diagnosisRecomBOList = recordDoctor.getDiagnosisInfoList();
        if (CollectionUtils.isNotEmpty(diagnosisRecomBOList)) {
            List<DiagnosisRecomVO> diagnosisInfoList = diagnosisRecomBOList.stream().map(diagnosisRecomBO ->{
                        DiagnosisRecomVO recomVO = new DiagnosisRecomVO();
                        recomVO.setDiagnosisName(diagnosisRecomBO.getDiagnosisName());
                        recomVO.setRemark(diagnosisRecomBO.getRemark());
                        recomVO.setDiagnosisType(diagnosisRecomBO.getDiagnosisType());
                        return recomVO;
                    }).collect(toList());
            joinRemark(build, diagnosisInfoList);
        }
        build.setMember(medicalRecord.getRelation());
    }


    /**
     * 诊断拼接备注信息
     * @param build
     * @param diagnosisInfoList
     */
    private void joinRemark(OnlineCaseVO build, List<DiagnosisRecomVO> diagnosisInfoList) {
        String diagnosisNames = diagnosisInfoList.stream().map(diagnosisRecomBO -> {
            String diagnosisName = diagnosisRecomBO.getDiagnosisName();
            if (StringUtils.isNotBlank(diagnosisRecomBO.getRemark())) {
                diagnosisName = diagnosisRecomBO.getDiagnosisName() + "【" + diagnosisRecomBO.getRemark() + "】";
            }
            return diagnosisName;
        }).collect(Collectors.joining(HealthArchivesConstants.DIAGNOSIS_JOIN_STR));
        build.setDiagnosisNames(diagnosisNames);
        buildDiagnosis(build);
    }

    @Override
    public CommonResponse<PageResult<OfflineCaseVO>> getOfflineCaseList(HealthArchivesParam param) throws BusinessException{
        HealthArchivesParam.checkCaseListParam(param);
        PageRequest pageRequest = PageRequest.of(param.getPageNo() == 0 ? 0 : param.getPageNo() - 1, param.getPageSize(), Sort.by(Sort.Order.desc("createAt")));
        Page<PatientDisease> patientDiseasePage = null;
        //医助、患者 根据患者查询, 医生、销售根据医生+患者查询
        switch (param.getRole()){
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR:
                patientDiseasePage = patientDiseaseRepository.findAllByUcDoctorIdAndUcPatientId(param.getUcDoctorId(), param.getUcPatientId(), pageRequest);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_PATIENT:
                patientDiseasePage = patientDiseaseRepository.findAllByUcPatientIdAndPatientPermissionIn(param.getUcPatientId(), Arrays.asList(HealthArchivesConstants.YES, null),pageRequest);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT:
                if (CollectionUtil.isEmpty(param.getPermissionStatusList())) {
                    param.setPermissionStatusList(Arrays.asList(HealthArchivesConstants.YES, null));
                }
                patientDiseasePage = patientDiseaseRepository.findAllByUcPatientIdAndDoctorAssistantPermissionIn(param.getUcPatientId(), param.getPermissionStatusList(), pageRequest);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT:
                if (CollectionUtil.isEmpty(param.getPermissionStatusList())) {
                    param.setPermissionStatusList(Arrays.asList(HealthArchivesConstants.YES, null));
                }
                // 合并his病历
                List<PatientDisease> assistantDiseaseList = patientDiseaseRepository.findAllByUcDoctorIdAndUcPatientIdAndAssistPermissionIn(param.getUcDoctorId(), param.getUcPatientId(),  param.getPermissionStatusList());
                patientDiseasePage = patientDiseaseService.getPatientDiseasePage(param, pageRequest, assistantDiseaseList);
                break;
            default:
        }
        assert patientDiseasePage != null;
        PageResult<OfflineCaseVO> offlineCaseVOPageResult = buildOfflineCaseVOList(patientDiseasePage, param.getRole());
        return CommonResponse.success(offlineCaseVOPageResult);
    }

    @Override
    public List<OfflineCaseVO> getOfflineCaseListByIdList(List<String> idList) {
        List<PatientDisease> patientDiseaseList = new ArrayList<>();
        if (CollUtil.isNotEmpty(idList)) {
            patientDiseaseList = patientDiseaseRepository.findAllByIdIn(idList);
        }
        return this.buildOfflineCaseVOList(patientDiseaseList);
    }

    private PageResult<OfflineCaseVO> buildOfflineCaseVOList(Page<PatientDisease> patientDiseasePage, Integer role) {
        List<PatientDisease> patientDiseaseList = patientDiseasePage.getContent();
        List<OfflineCaseVO> offlineCaseVOS = this.buildOfflineCaseVOList(patientDiseaseList);

        // 获取复诊日期,判断处方药品是否对当前角色可见
        List<String> businessIds = offlineCaseVOS.stream().filter(vo -> Objects.equals(Boolean.FALSE, vo.getNotNeedReserve()))
                .map(OfflineCaseVO::getId).collect(toList());
        Map<Long, LocalDateTime> reserveIdDateMap = patientDiseaseService.queryReserveIdDateMap(businessIds);
        offlineCaseVOS.forEach(offlineCaseVO -> {
            // 判断是否可见
            if (!offlineCaseVO.checkCurrentRolePermission(role)) {
                offlineCaseVO.setMedicationNames(null);
            }
            // 历史的数据处理为无需复诊
            if (Objects.isNull(offlineCaseVO.getNotNeedReserve())) {
                offlineCaseVO.setNotNeedReserve(Boolean.TRUE);
            }
            // 设置复诊日期
            if (Objects.equals(Boolean.TRUE, offlineCaseVO.getNotNeedReserve())) {
                return;
            }
            LocalDateTime time = reserveIdDateMap.get(offlineCaseVO.getReserveId());
            offlineCaseVO.setNotNeedReserve(Objects.isNull(time));
            offlineCaseVO.setReserveDate(time);
        });

        //页码从0开始，+1
        return new PageResult<>(offlineCaseVOS, (int) patientDiseasePage.getTotalElements(), patientDiseasePage.getSize(), patientDiseasePage.getNumber() + 1);
    }

    private List<OfflineCaseVO> buildOfflineCaseVOList(List<PatientDisease> patientDiseaseList) {
        List<OfflineCaseVO> offlineCaseVOS = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(patientDiseaseList)) {
            //外层药品信息赋值
            Map<String, PatientDisease> patientDiseaseMap = patientDiseaseList.stream().collect(Collectors.toMap(PatientDisease::getId, Function.identity()));
            offlineCaseVOS = BeanUtil.copyToList(patientDiseaseList, OfflineCaseVO.class);
            offlineCaseVOS.forEach(o -> {
                PatientDisease patientDisease = patientDiseaseMap.get(o.getId());
                PatientDisease.PrescriptionInfo prescriptionInfo = patientDisease.getPrescriptionInfo();
                if (Objects.nonNull(prescriptionInfo)) {
                    o.setMedicationNames(prescriptionInfo.getMedicationNames());
                    o.setNoMedication(NoMedicationEnum.NO.getValue());
                }else {
                    o.setNoMedication(NoMedicationEnum.YES.getValue());
                }
                if(CollectionUtil.isNotEmpty(patientDisease.getDiagnosisList())){
                    o.setDiagnosisStr(String.join("|", patientDisease.getDiagnosisList().stream().map(PatientDisease.Diagnosis::getDiagnosisName).collect(toList())));
                }
                // 设置his诊断
                if (HospitalHisDiseaseTypeEnum.JH_HIS_OFFICE_MEDICAL.getType().equals(o.getOperateType())) {
                    o.setDiagnosisStr(StringUtils.isNotBlank(o.getOfflineDiagnosis()) ? StringUtils.replace(o.getOfflineDiagnosis(), "；", "|") : null);
                }
            });
        }
        //校验是否可编辑
        checkAudit(offlineCaseVOS);
        return offlineCaseVOS;
    }


    @Override
    public CommonResponse<OfflineCaseDetailVO> getOfflineCaseDetail(String id) throws BusinessException{
        PatientDisease patientDisease = patientDiseaseRepository.findById(id).orElse(null);
        AssertUtils.notNull( patientDisease, BusinessExceptionEnum.CASE_PARAM_CASE_DETAIL_EMPTY.getValue());
        OfflineCaseDetailVO offlineCaseDetailVO = new OfflineCaseDetailVO();
        BeanUtil.copyProperties(patientDisease, offlineCaseDetailVO);
        //兼容以前的患者上传的线下病历权限，默认都可见
        offlineCaseDetailVO.dealPermission();
        Integer role = UserUtil.getRole();
        //权限字段非空，且为 0 时 无权查看
        //各个端特殊处理上传人
        switch (role){
            case HealthArchivesConstants.ACCOUNT_TYPE_PATIENT:
                AssertUtils.notTrue(Objects.nonNull(patientDisease.getPatientPermission()) &&
                        HealthArchivesConstants.NO == patientDisease.getPatientPermission()
                        , BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
                //患者端查看，若患者自己上传则展示去掉角色
                if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_PATIENT, offlineCaseDetailVO.getUploaderType())){
                    offlineCaseDetailVO.setCreateBy(offlineCaseDetailVO.getUploader());
                }else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT, offlineCaseDetailVO.getUploaderType()) ||
                        Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT, offlineCaseDetailVO.getUploaderType())){
                    //医助、销售上传 展示 “医生助手”
                    offlineCaseDetailVO.setCreateBy(AccountTypeEnum.DOCTOR_ASSISTANT.getDescription());
                }
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR:
                offlineCaseDetailVO.dealUploader();
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT:
                AssertUtils.notTrue(Objects.nonNull(patientDisease.getAssistPermission()) &&
                                HealthArchivesConstants.NO == patientDisease.getAssistPermission()
                        , BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT:
                AssertUtils.notTrue(Objects.nonNull(patientDisease.getDoctorAssistantPermission()) &&
                                HealthArchivesConstants.NO == patientDisease.getDoctorAssistantPermission()
                        , BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
                break;
            default:
        }
        //校验是否可编辑
        checkAudit(Collections.singletonList(offlineCaseDetailVO));
        //图片加前缀
        convertImgUrl(offlineCaseDetailVO);
        offlineCaseDetailVO = checkNoMedication(offlineCaseDetailVO);
        return CommonResponse.success(offlineCaseDetailVO);
    }

    private OfflineCaseDetailVO checkNoMedication(OfflineCaseDetailVO offlineCaseDetailVO){
        if(Objects.nonNull(offlineCaseDetailVO.getNoMedication())){
            return offlineCaseDetailVO;
        }
        if(Objects.isNull(offlineCaseDetailVO.getNoMedication())){
            if(CollectionUtils.isEmpty(offlineCaseDetailVO.getMedicationNames())){
                offlineCaseDetailVO.setNoMedication(NoMedicationEnum.YES.getValue());
            }else {
                offlineCaseDetailVO.setNoMedication(NoMedicationEnum.NO.getValue());
            }
        }
        return offlineCaseDetailVO;
    }

    @Override
    public CommonResponse<OfflineCaseDetailVO> getOfflineCaseDetailNoPermission(String id) throws BusinessException{
        PatientDisease patientDisease = patientDiseaseRepository.findById(id).orElse(null);
        AssertUtils.notNull(patientDisease, BusinessExceptionEnum.CASE_PARAM_CASE_DETAIL_EMPTY.getValue());
        OfflineCaseDetailVO offlineCaseDetailVO = new OfflineCaseDetailVO();
        BeanUtil.copyProperties(patientDisease, offlineCaseDetailVO);
        //图片加前缀
        convertImgUrl(offlineCaseDetailVO);
        return CommonResponse.success(offlineCaseDetailVO);
    }


    private void convertImgUrl(OfflineCaseDetailVO caseDetailVO){
        //病历图片
        List<String> imgFileUrls = ImageUrlUtil.getResultImgUrls(caseDetailVO.getImgUrlList(), caseDetailVO.getImgUrls());
        if (CollectionUtils.isNotEmpty(imgFileUrls)) {
            caseDetailVO.setImgUrls(replaceUrlAddPrefix(imgFileUrls));
        }
        ImageUrlUtil.replaceUrlAddPrefix(caseDetailVO.getImgUrlList(), filePrefix);
        //检查单图片
        List<String> checkList = ImageUrlUtil.getResultImgUrls(caseDetailVO.getChecklistFileList(), caseDetailVO.getCheckList());
        if (CollectionUtils.isNotEmpty(checkList)) {
            caseDetailVO.setCheckList(replaceUrlAddPrefix(checkList));
        }
        ImageUrlUtil.replaceUrlAddPrefix(caseDetailVO.getChecklistFileList(), filePrefix);
        //处方图片
        OfflineCaseVO.PrescriptionInfo prescriptionInfo = caseDetailVO.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo) && (CollectionUtils.isNotEmpty(prescriptionInfo.getPrescriptionImages()))) {
            prescriptionInfo.setPrescriptionImages(replaceUrlAddPrefix(caseDetailVO.getPrescriptionInfo().getPrescriptionImages()));
            caseDetailVO.setPrescriptionInfo(prescriptionInfo);
        }
    }

    /**
     * 加前缀
     *
     * @param picUrls
     * @return
     */
    private List<String> replaceUrlAddPrefix(List<String> picUrls) {
        List<String> list = new ArrayList<>();
        for (String url : picUrls) {
            if (!url.contains(filePrefix)) {
                // 不包含前缀  为相对路径时，加上前缀
                list.add(filePrefix + url);
            } else {
                // 否则不加前缀
                list.add(url);
            }
        }
        return list;
    }


    /**
     * 去前缀
     *
     * @param picUrls
     * @return
     */
    private List<String> replaceUrlRemovePrefix(List<String> picUrls) {
        List<String> list = new ArrayList<>();
        for (String url : picUrls) {
            if (url.contains(filePrefix)) {
                // 包含前缀  去除
                list.add(url.replace(filePrefix, ""));
            } else {
                // 否则不处理
                list.add(url);
            }
        }
        return list;
    }


    /**
     * 编辑校验：
     *  1、上传人本人 2、非临观 3、没有生成随访计划 可编辑
     *  销售不可编辑
     * @param caseVOList
     */
    private void checkAudit(List<OfflineCaseVO> caseVOList){
        if (CollectionUtils.isEmpty(caseVOList)){
            return;
        }
        for (OfflineCaseVO offlineCaseVO : caseVOList) {
            //列表、详情接口年龄单位默认值统一在次处理
            offlineCaseVO.setPatientAgeUnit(Objects.nonNull(offlineCaseVO.getPatientAgeUnit()) ? offlineCaseVO.getPatientAgeUnit() : "岁");

            Integer uploaderType = offlineCaseVO.getUploaderType();
            Long uploaderId = offlineCaseVO.getUploaderId();

            Long userId = UserUtil.getUserId();
            Integer role = UserUtil.getRole();
            //销售端默认不可编辑
            if (AccountTypeEnum.ASSISTANT.getValue().equals(role)){
                offlineCaseVO.setAudit(HealthArchivesConstants.NO);
                log.info("销售不可编辑线下病历 caseId：{}", offlineCaseVO.getId());
                continue;
            }
            //非本人 不可编辑
            if (Objects.isNull(uploaderId) || !Objects.equals(userId, uploaderId) || !Objects.equals(uploaderType, role)) {
                offlineCaseVO.setAudit(HealthArchivesConstants.NO);
                log.info("非本人上传，不可编辑线下病历 caseId：{}, 上传人：{}， 当前人：{}", offlineCaseVO.getId(), uploaderId, userId);
                continue;
            }
            //临观 不可编辑 (更新为参加活动时不校验)
            if (HealthArchivesConstants.YES == offlineCaseVO.getIsFollowup() && Objects.isNull(offlineCaseVO.getUpdateFlag())){
                offlineCaseVO.setAudit(HealthArchivesConstants.NO);
                log.info("参加活动不可编辑线下病历 caseId：{}", offlineCaseVO.getId());
                continue;
            }
            //有权限
            offlineCaseVO.setAudit(HealthArchivesConstants.YES);
        }
    }

    @Override
    public CommonResponse<OfflineCaseVO> getOfflineCaseInitInfo(HealthArchivesParam param) throws BusinessException{
        //校验参数
        HealthArchivesParam.checkInitCaseParam(param);
        BusinessIdDTO businessId = PatientUtil.getBusinessId(param.getUcDoctorId(), param.getUcPatientId());
        Long doctorId = businessId.getDoctorId();
        Long patientId = businessId.getPatientId();


        //获取医生、患者基本信息
        RecomUserInfoBO userInfoForRecom = doctorFeignClient.getUserInfoForRecom(doctorId, patientId, null);

        RecomDoctorBO doctor = userInfoForRecom.getDoctor();
        RecomPatientBO patient = userInfoForRecom.getPatient();
        OfflineCaseVO build = OfflineCaseVO.builder()
                .doctorId(doctorId)
                .ucDoctorId(param.getUcDoctorId())
                .patientId(patientId)
                .ucPatientId(param.getUcPatientId())
                .offlineDoctor(Objects.nonNull(doctor) ? doctor.getName() : StringUtils.EMPTY)
                .offlineDepartment(Objects.nonNull(doctor) ? doctor.getDepartmentName() : StringUtils.EMPTY)
                .departmentId(Objects.nonNull(doctor) ? doctor.getDepartmentId().longValue() : 0L)
                .offlineHospital(Objects.nonNull(doctor) ? doctor.getHospitalName() : StringUtils.EMPTY)
                .departmentInfo(OfflineCaseVO.DepartmentInfo.builder()
                        .departmentId(Objects.nonNull(doctor) ? doctor.getDepartmentId().longValue() : 0L)
                        .departmentName(Objects.nonNull(doctor) ? doctor.getDepartmentName() : StringUtils.EMPTY)
                        .parentDepartmentId(Objects.nonNull(doctor) ? doctor.getParentDepartmentId().longValue() : 0L)
                        .parentDepartmentName(Objects.nonNull(doctor) ? doctor.getParentDepartmentName() : StringUtils.EMPTY).build())
                .build();
        if (Objects.nonNull(patient)) {
            build.setPatientName(patient.getName());
            build.setPatientAge(patient.getAge());
            build.setPatientAgeUnit(patient.getPreciseAgeUnit());
            build.setPatientGender(patient.getGender());
        }
        return CommonResponse.success(build);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<String> addOfflineCase(OfflineCaseDetailVO detailVO) throws BusinessException{
        //1、参数校验
        this.checkOfflineCase(detailVO);

        //2、防重复提交 同一个上传人，同一个患者 10秒内只能提交一次
        String key = RedisKeyGenerator.genRcomOfflineSubmitKey(detailVO.getUploaderId(), detailVO.getUcPatientId());
        boolean existsKey = RedisUtil.keyOps().existsKey(key);
        AssertUtils.notTrue(existsKey, BusinessExceptionEnum.CASE_REPEATED_SUBMIT.getValue());
        RedisUtil.valueOps().set(key, "1");
        RedisUtil.keyOps().expire(key, 10);

        //3、保存线下病历
        PatientDisease patientDisease = new PatientDisease();
        BeanUtil.copyProperties(detailVO, patientDisease);
        PatientDisease save = patientDiseaseRepository.save(patientDisease);

        //4、如果是销售端建档，更新患者的建档状态
        synPatientArchiveStatusIfAssistantArchive(detailVO.getOperateType(), detailVO.getPatientId(), detailVO.getDoctorId());

        //5、患者上传 发送 IM 消息
        if (AccountTypeEnum.PATIENT.getValue().equals(UserUtil.getRole())){
            // 只发送到医患群
            sendDiseaseMsgToDoctorPatientGroup(detailVO, patientDisease);
        }

        log.info("保存线下病历成功，id：{}", save.getId());
        //6、保存线下处方
        this.emrSaveOfflinePrescription(detailVO, save);

        //7、记录历史诊断
        List<DiagnosisDTO> diagnosisList = detailVO.getDiagnosisList();
        this.saveHistoryDiagnosis(diagnosisList, detailVO.getUploaderId());

        //8、调用日志服务，存储操作日志
        try {
            logService.pushOfflineCaseLog(save, HealthLogConstant.ACTION_UPLOAD + HealthLogConstant.CONTENT_OFFLINE_CASE, HealthArchivesActionTypeEnum.UPLOAD.getActionType());
        } catch (Exception e) {
            log.info("线下病历日志失败：{}", save, e);
        }

        //9、上传线下病历，发送完成建档工单消息
        handelWorkOrder(detailVO, WorkOrderConstant.WORK_ORDER_TYPE_REGISTER_BUILD);
        return CommonResponse.success(save.getId());
    }

    /**
     * 线下病历保存线下处方
     */
    private void emrSaveOfflinePrescription(OfflineCaseDetailVO detailVO, PatientDisease save) {
        if (Objects.nonNull(save.getPrescriptionInfo())) {
            try {
                PresOfflineSubmitDTO presOfflineSubmitDTO = buildOfflinePrescription(detailVO);
                presOfflineSubmitDTO.setOfflineCaseId(save.getId());
                log.info("关联生成线下处方 param：{}", presOfflineSubmitDTO);
                String serialNumber = recommendFeignClient.emrSaveOfflinePrescription(presOfflineSubmitDTO);

                // 处理临观随访计划 医助和患者都可见，处理生成线下临观随访
                if (detailVO.getIsFollowup() == HealthArchivesConstants.YES
                        && ObjectUtils.equals(HealthArchivesConstants.YES, detailVO.getDoctorAssistantPermission())
                        && ObjectUtils.equals(HealthArchivesConstants.YES, detailVO.getPatientPermission())) {
                    if (detailVO.getPrescriptionInfo().getEndTime().after(new Date())) {
                        HandleActivityFollowupDTO dto = new HandleActivityFollowupDTO();
                        Set<String> serialNumberSet = new HashSet<>();
                        serialNumberSet.add(serialNumber);
                        dto.setSerialNumbers(serialNumberSet);
                        followupServiceApi.handleActivityFollowupPlan(dto);
                    }
                }
            } catch (Exception e) {
                patientDiseaseRepository.deleteById(save.getId());
                log.error("关联生成线下处方失败", e);
                throw new BusinessException(-1, e.getMessage());
            }
        }
    }

    /**
     * 销售端建档操作，同步更新患者的建档操作
     *
     * @param operateType 操作类型
     * @param patientId   患者id
     * @param doctorId    医生id
     */
    private void synPatientArchiveStatusIfAssistantArchive(Integer operateType, Long patientId, Long doctorId) {
        if (!AccountTypeEnum.isAssistant(UserUtil.getRole())) {
            return;
        }
        if (!Objects.equals(HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_FILE, operateType)){
            return;
        }
    }

    private PresOfflineSubmitDTO buildOfflinePrescription(OfflineCaseDetailVO detailVO){
        OfflineCaseDetailVO.PrescriptionInfo prescriptionInfo = detailVO.getPrescriptionInfo();
        if (Objects.isNull(prescriptionInfo)){
            return null;
        }
        Long activityId = prescriptionInfo.getActivityId();
        PresOfflineSubmitDTO build = PresOfflineSubmitDTO.builder()
                .activityTemplateId(Objects.nonNull(activityId) ? activityId : HealthArchivesConstants.OFFLINE_NO_ACTIVITY)
                .activityTemplateName(prescriptionInfo.getActivityName())
                .caseDiagnosisList(detailVO.getDiagnosisList())
                .spuIds(prescriptionInfo.getSpuIds())
                .purchaseTime(prescriptionInfo.getBeginTime())
                .medicineCycle(prescriptionInfo.getMedicineCycle())
                .prescriptionPicUrls(prescriptionInfo.getPrescriptionImages())
                .medicationNames(prescriptionInfo.getMedicationNames())
                .checklistUrls(detailVO.getCheckList())
                .uploaderId(detailVO.getUploaderId())
                .userRole(detailVO.getUploaderType())
                .isFollowup(detailVO.getIsFollowup())
                .departmentId(detailVO.getDepartmentId())
                .offlineCaseId(detailVO.getId())
                .doctorName(detailVO.getOfflineDoctor())
                .build();
        BeanUtil.copyProperties(detailVO, build);
        return build;
    }

    private void sendDiseaseMsgToDoctorPatientGroup(OfflineCaseDetailVO paramVO, PatientDisease patientDisease) {
        CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setFrom(patientDisease.getUcPatientId().toString());
        customMessageDTO.setFromType(UserTypeEnum.PATIENT);
        customMessageDTO.setDoctorId(patientDisease.getUcDoctorId());
        customMessageDTO.setPatientId(patientDisease.getUcPatientId());
        customMessageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
        customMessageDTO.setData(getDiseaseMsgContentMap(paramVO, patientDisease));
        log.info("上传线下病历，使用医患id发送im消息，消息内容={}", customMessageDTO);
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessageDTO);
        log.info("上传线下病历，使用医患id发送im消息，结果={}", commonResponse);

        MsgVO data = commonResponse.getData();
        String msgId = data.getMsgId();
        patientDisease.setMsgId(msgId);
        patientDiseaseRepository.update(patientDisease);
    }

    private Map getDiseaseMsgContentMap(OfflineCaseDetailVO paramVO, PatientDisease patientDisease) {
        DiseaseMessageVO messageVO = new DiseaseMessageVO();
        BeanUtils.copyProperties(paramVO, messageVO);
        OfflineCaseDetailVO.PrescriptionInfo prescriptionInfo = paramVO.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo)){
            List<String> medicationNames = prescriptionInfo.getMedicationNames();
            messageVO.setMedicationNames(CollectionUtils.isNotEmpty(medicationNames)?
                    String.join("，", medicationNames) : "");
        }
        List<String> imgUrls = replaceUrlAddPrefix(paramVO.getImgUrls());
        String imgStr = JSON.toJSONString(imgUrls);
        messageVO.setImgUrls(imgStr);
        messageVO.setId(patientDisease.getId());
        return JSON.parseObject(JSON.toJSONString(messageVO), Map.class);
    }

    /**
     * 保存历史诊断
     * @param diagnosisList
     * @param businessId
     */
    private void saveHistoryDiagnosis(List<DiagnosisDTO> diagnosisList, Long businessId){
        //西医诊断
        List<DiagnosisDTO> westDiagnosis = diagnosisList.stream().filter(diagnosisDTO -> diagnosisDTO.getDiagnosisType() == HealthArchivesConstants.DIAGNOSIS_TYPE_WEST)
                .collect(toList());
        //中医诊断
        List<DiagnosisDTO> chineseDiagnosis = diagnosisList.stream().filter(diagnosisDTO -> diagnosisDTO.getDiagnosisType() == HealthArchivesConstants.DIAGNOSIS_TYPE_CHINESE)
                .collect(toList());
        HistoryDiagnosisParam build = HistoryDiagnosisParam.builder().businessId(businessId)
                .role(UserUtil.getRole())
                .build();
        if (CollUtil.isNotEmpty(westDiagnosis)){
            build.setWestDiagnosis(westDiagnosis);
        }
        if (CollUtil.isNotEmpty(chineseDiagnosis)){
            build.setChineseDiagnosis(chineseDiagnosis);
        }
        log.info("记录历史诊断：pram：{}", build);
        recommendFeignClient.saveHistoryDiagnosis(build);
    }

    private void checkOfflineCase(OfflineCaseDetailVO detailVO) throws BusinessException {
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();

        AssertUtils.notNull(detailVO.getUploader(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_UPLOADER_NOT_EXIT.getValue());

        //上传人信息
        detailVO.setUploaderId(userId);
        detailVO.setUploaderType(role);
        detailVO.setCreateAt(new Date());
        detailVO.setCreateBy(AccountTypeEnum.getByValue(role).getDescription() + "-" +detailVO.getUploader());


        //设置默认值
        detailVO.setIsFollowup(HealthArchivesConstants.NO);
        detailVO.setIsPrescription(HealthArchivesConstants.NO);

        //基础信息校验
        checkSaveOfflineBaseInfo(detailVO);

        //校验 图片参数
        checkImgUrl(detailVO);

        //根据角色校验参数、赋值
        log.info("根据角色校验参数，当前角色：{}", role);
        switch (role){
            case HealthArchivesConstants.ACCOUNT_TYPE_PATIENT:
                AssertUtils.isTrue(HealthArchivesConstants.OPERATE_TYPE_PATIENT_UPLOAD == detailVO.getOperateType() ||
                        HealthArchivesConstants.OPERATE_TYPE_PATIENT_DESCRIPTION == detailVO.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SAVE.getValue());
                AssertUtils.notNull(detailVO.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                detailVO.setUcPatientId(String.valueOf(userId));
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR:
                AssertUtils.isTrue(HealthArchivesConstants.OPERATE_TYPE_DOCTOR_UPLOAD == detailVO.getOperateType() ||
                        HealthArchivesConstants.OPERATE_TYPE_DOCTOR_OFFLINE_OBSERVATION == detailVO.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SAVE.getValue());
                AssertUtils.notNull(detailVO.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                detailVO.setUcDoctorId(userId);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT:
                AssertUtils.isTrue(HealthArchivesConstants.OPERATE_TYPE_DOCTOR_ASSISTANT_UPLOAD == detailVO.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SAVE.getValue());
                AssertUtils.notNull(detailVO.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(detailVO.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT:
                AssertUtils.isTrue(HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_UPLOAD == detailVO.getOperateType() ||
                        HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_FILE == detailVO.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SAVE.getValue());
                AssertUtils.notNull(detailVO.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(detailVO.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                break;
            default:
                break;
        }

        BusinessIdDTO businessId = PatientUtil.getBusinessId(detailVO.getUcDoctorId(), detailVO.getUcPatientId());
        Long doctorId = businessId.getDoctorId();
        Long patientId = businessId.getPatientId();
        log.info("业务id转换，doctorId={}， patientId={}", doctorId, patientId);
        if (Objects.isNull(doctorId) || Objects.isNull(patientId)){
            log.error("上传线下病历医患id转换异常！,ucPatientId:{}, ucDoctorId:{}, patientId:{}, doctorId:{}",detailVO.getUcDoctorId(), detailVO.getUcPatientId(), patientId, doctorId);
            throw new BusinessException(BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getCode(), "医患信息获取异常！请联系客服处理");
        }
        detailVO.setDoctorId(doctorId);
        detailVO.setPatientId(patientId);

        if(Objects.equals(detailVO.getNoMedication(), 0)){
            if(CollectionUtils.isEmpty(detailVO.getMedicationNames())){
                throw new BusinessException(BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getCode(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            }
        }

        //权限相关
        checkSaveOfflinePermission(detailVO);
    }

    /**
     * 校验基本信息，名称信息赋值
     * @param detailVO
     * @throws BusinessException
     */
    private void checkSaveOfflineBaseInfo(OfflineCaseDetailVO detailVO) throws BusinessException {
        AssertUtils.notNull(detailVO.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_OPERATE_TYPE_NOT_EXIT.getValue());
        //患者、医生信息校验
        AssertUtils.notNull(detailVO.getPatientName(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getValue());
        AssertUtils.notNull(detailVO.getPatientGender(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getValue());
        AssertUtils.notNull(detailVO.getPatientAge(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getValue());
        AssertUtils.notNull(detailVO.getDiagnosisList(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_DIAGNOSIS_MISS.getValue());
        //年龄单位处理
        detailVO.setPatientAgeUnit(Objects.nonNull(detailVO.getPatientAgeUnit()) ? detailVO.getPatientAgeUnit() : "岁");
        AssertUtils.notTrue(detailVO.getDiagnosisList().size() > HealthArchivesConstants.OFFLINE_LIMIT, BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_LIMIT.getValue());
        //诊断名称提取
        List<DiagnosisDTO> diagnosisList = detailVO.getDiagnosisList();
        detailVO.setOfflineDiagnosis(diagnosisList.stream().map(DiagnosisDTO::getDiagnosisName).collect(Collectors.joining(HealthArchivesConstants.DIAGNOSIS_JOIN_STR)));
        if (Objects.nonNull(detailVO.getDepartmentInfo())){
            //科室信息提取
            detailVO.setOfflineDepartment(detailVO.getDepartmentInfo().getDepartmentName());
            detailVO.setDepartmentId(detailVO.getDepartmentInfo().getDepartmentId());
        }
        //处方信息处理
        OfflineCaseDetailVO.PrescriptionInfo prescriptionInfo = detailVO.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo)){
            AssertUtils.notNull(prescriptionInfo.getMedicationNames(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notNull(prescriptionInfo.getBeginTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notNull(prescriptionInfo.getMedicineCycle(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notNull(prescriptionInfo.getEndTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notTrue(prescriptionInfo.getMedicationNames().size() > HealthArchivesConstants.OFFLINE_LIMIT, BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_LIMIT.getValue());

            detailVO.setIsPrescription(HealthArchivesConstants.YES);
            detailVO.setMedicationNames(prescriptionInfo.getMedicationNames());
            //活动id不为 0
            Long activityId = Objects.nonNull(prescriptionInfo.getActivityId()) ? prescriptionInfo.getActivityId() : HealthArchivesConstants.OFFLINE_NO_ACTIVITY;
            //活动id赋值
            prescriptionInfo.setActivityId(activityId);

            //校验活动状态
            this.checkActivityStatus(activityId);

            if(prescriptionInfo.getActivityId() == HealthArchivesConstants.OFFLINE_NO_ACTIVITY
            || prescriptionInfo.getActivityId() == HealthArchivesConstants.OFFLINE_NO_ACTIVITY_BACK){
                //医助端不参加活动兼容处理 (-1 -> 0)
                activityId = HealthArchivesConstants.OFFLINE_NO_ACTIVITY;
                prescriptionInfo.setActivityId(HealthArchivesConstants.OFFLINE_NO_ACTIVITY);
                prescriptionInfo.setActivityName(HealthArchivesConstants.OFFLINE_NO_ACTIVITY_STR);
            }
            detailVO.setPrescriptionInfo(prescriptionInfo);
            if (Objects.nonNull(activityId) && !Objects.equals(HealthArchivesConstants.OFFLINE_NO_ACTIVITY, activityId)){
                detailVO.setIsFollowup(HealthArchivesConstants.YES);
                AssertUtils.notNull(prescriptionInfo.getSpuIds(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_MISS.getValue());
            }
        }
    }

    /**
     * 校验活动状态
     */
    private void checkActivityStatus(Long activityId) {
        if (Objects.nonNull(activityId) && activityId > 0L) {
            LambdaQueryWrapper<ActivityTemplate> wrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                    .eq(ActivityTemplate::getId, activityId)
                    .eq(ActivityTemplate::getTemplateStatus, YesNoEnum.NO.getValue())
                    .eq(ActivityTemplate::getDeleteFlag, YesNoEnum.NO.getValue())
                    .le(ActivityTemplate::getBeginTime, new Date())
                    .ge(ActivityTemplate::getEndTime, new Date());
            ActivityTemplate activityTemplate = activityTemplateMapper.selectOne(wrapper);
            AssertUtils.notNull(activityTemplate, BusinessExceptionEnum.CASE_PARAM_OFFLINE_ACTIVITY_OVER.getValue());
        }
    }

    /**
     * 处理图片信息
     * @param caseDetailVO
     * @throws BusinessException
     */
    private void checkImgUrl(OfflineCaseDetailVO caseDetailVO) throws BusinessException {
        //病历图片
        if (CollectionUtils.isNotEmpty(caseDetailVO.getImgUrls())){
            caseDetailVO.setImgUrls(replaceUrlRemovePrefix(caseDetailVO.getImgUrls()));
        }
        //检查单图片
        if (CollectionUtils.isNotEmpty(caseDetailVO.getCheckList())){
            caseDetailVO.setCheckList(replaceUrlRemovePrefix(caseDetailVO.getCheckList()));
        }
        //处方图片
        OfflineCaseDetailVO.PrescriptionInfo prescriptionInfo = caseDetailVO.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo)){
            if (CollectionUtils.isNotEmpty(prescriptionInfo.getPrescriptionImages())){
                prescriptionInfo.setPrescriptionImages(replaceUrlRemovePrefix(prescriptionInfo.getPrescriptionImages()));
                caseDetailVO.setPrescriptionInfo(prescriptionInfo);
            }
        }
    }


    /**
     * 根据操作类型校验参数
     * @param detailVO
     */
    private void checkSaveOfflinePermission(OfflineCaseDetailVO detailVO) throws BusinessException {
        //根据操作类型校验参数、赋值
        switch (detailVO.getOperateType()){
            case HealthArchivesConstants.OPERATE_TYPE_DOCTOR_UPLOAD:
                AssertUtils.notNull(detailVO.getPatientPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(detailVO.getDoctorAssistantPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_DOCTOR_ASSISTANT_NOT_EXIT.getValue());
                log.info("医生上传线下处方，设置医助、患者权限, DoctorAssistantPermission={}, PatientPermission={}, createBy={}", detailVO.getDoctorAssistantPermission(), detailVO.getPatientPermission(),detailVO.getCreateBy() + detailVO.getUploader());
                //医助权限与销售一致
                detailVO.setAssistPermission(detailVO.getDoctorAssistantPermission());
                detailVO.setDoctorPermission(HealthArchivesConstants.YES);
                break;
            case HealthArchivesConstants.OPERATE_TYPE_DOCTOR_OFFLINE_OBSERVATION:
                //线下观察，处方信息必填
                checkOfflinePrescription(detailVO);
                AssertUtils.notNull(detailVO.getPatientPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(detailVO.getDoctorAssistantPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_DOCTOR_ASSISTANT_NOT_EXIT.getValue());
                log.info("医生线下观察，设置医助、患者权限, DoctorAssistantPermission={}, PatientPermission={}, createBy={}", detailVO.getDoctorAssistantPermission(), detailVO.getPatientPermission(),detailVO.getCreateBy() + detailVO.getUploader());
                detailVO.setAssistPermission(detailVO.getDoctorAssistantPermission());
                detailVO.setDoctorPermission(HealthArchivesConstants.YES);
                break;
            case HealthArchivesConstants.OPERATE_TYPE_PATIENT_UPLOAD:
                log.info("患者上传线下处方，所有人可见, createBy={}", detailVO.getCreateBy() + detailVO.getUploader());
                setAllSee(detailVO);
                break;
            case HealthArchivesConstants.OPERATE_TYPE_PATIENT_DESCRIPTION:
                AssertUtils.notNull(detailVO.getDescription(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_DESCRIPTION_NOT_EXIT.getValue());
                log.info("患者填写病情描述，所有人可见, createBy={}", detailVO.getCreateBy() + detailVO.getUploader());
                setAllSee(detailVO);
                break;
            case HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_FILE:
                log.info("销售建档，设置患者权限：PatientPermission={} createBy={}", detailVO.getPatientPermission(), detailVO.getCreateBy() + detailVO.getUploader());
                detailVO.setAssistPermission(HealthArchivesConstants.YES);
                detailVO.setDoctorAssistantPermission(HealthArchivesConstants.YES);
                detailVO.setDoctorPermission(HealthArchivesConstants.YES);
                break;
            case HealthArchivesConstants.OPERATE_TYPE_DOCTOR_ASSISTANT_UPLOAD:
            case HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_UPLOAD:
                log.info("医助/销售上传线下处方，设置患者权限：PatientPermission={}, createBy={}", detailVO.getPatientPermission(),detailVO.getCreateBy() + detailVO.getUploader());
                detailVO.setAssistPermission(HealthArchivesConstants.YES);
                detailVO.setDoctorAssistantPermission(HealthArchivesConstants.YES);
                detailVO.setDoctorPermission(HealthArchivesConstants.YES);
                break;
            default:
                break;
        }
    }

    /**
     * 校验处方信息
     * @param detailVO
     */
    private void checkOfflinePrescription(OfflineCaseDetailVO detailVO) throws BusinessException {
        AssertUtils.notNull(detailVO.getPrescriptionInfo(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_MISS.getValue());
        OfflineCaseDetailVO.PrescriptionInfo prescriptionInfo = detailVO.getPrescriptionInfo();
        AssertUtils.notNull(prescriptionInfo.getActivityId(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_ACTIVITY_MISS.getValue());
        AssertUtils.notNull(prescriptionInfo.getActivityName(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_ACTIVITY_MISS.getValue());
        AssertUtils.notNull(prescriptionInfo.getBeginTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_BEGIN_MISS.getValue());
        AssertUtils.notNull(prescriptionInfo.getMedicineCycle(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_CYCLE_MISS.getValue());
        AssertUtils.notNull(prescriptionInfo.getEndTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_END_MISS.getValue());
    }

    private void setAllSee(OfflineCaseDetailVO detailVO){
        //销售建档、患者上传所有人可见
        detailVO.setDoctorPermission(HealthArchivesConstants.YES);
        detailVO.setPatientPermission(HealthArchivesConstants.YES);
        detailVO.setAssistPermission(HealthArchivesConstants.YES);
        detailVO.setDoctorAssistantPermission(HealthArchivesConstants.YES);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<String> updateOfflineCase(OfflineCaseDetailVO detailVO) throws BusinessException{
        //更新标识
        detailVO.setUpdateFlag(HealthArchivesConstants.YES);
        String caseId = detailVO.getId();
        //参数校验
        checkOfflineCase(detailVO);
        //编辑权限校验
        checkAudit(Collections.singletonList(detailVO));
        log.info("更新线下病历，获取权限信息，id：{}， audit：{}", detailVO.getId(), detailVO.getAudit());
        AssertUtils.isTrue(HealthArchivesConstants.YES == detailVO.getAudit(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_UPDATE.getValue());

        PatientDisease patientDisease = patientDiseaseRepository.get(caseId);

        OfflineCaseDetailVO oldOfflineCaseDetailVO = new OfflineCaseDetailVO();
        BeanUtil.copyProperties(patientDisease, oldOfflineCaseDetailVO);

        //更新 MongoDB
        PatientDisease updatedPatientDisease = new PatientDisease();
        BeanUtil.copyProperties(detailVO, updatedPatientDisease);
        updatedPatientDisease.setMsgId(patientDisease.getMsgId());
        patientDiseaseRepository.update(updatedPatientDisease);

        //记录更新日志
        try {
            logService.pushOfflineCaseLog(updatedPatientDisease, HealthLogConstant.ACTION_AUDIT + HealthLogConstant.CONTENT_OFFLINE_CASE, HealthArchivesActionTypeEnum.COMPILE.getActionType());
        } catch (Exception e) {
            log.info("更新线下病历日志失败：{}", updatedPatientDisease, e);
        }

        //患者更新，同时更新IM卡片消息
        if (detailVO.getUploaderType() == HealthArchivesConstants.ACCOUNT_TYPE_PATIENT){
            updateIm(updatedPatientDisease, detailVO);
        }

        //历史诊断是否更新校验
        if (!CollectionUtils.isEqualCollection(oldOfflineCaseDetailVO.getDiagnosisList(), detailVO.getDiagnosisList())){
            //记录历史诊断
            List<DiagnosisDTO> diagnosisList = detailVO.getDiagnosisList();
            saveHistoryDiagnosis(diagnosisList, detailVO.getUploaderId());
        }

        // 更新处方信息

        //原病历 处方信息
        PresOfflineSubmitDTO oldPresOfflineSubmitDTO = buildOfflinePrescription(oldOfflineCaseDetailVO);
        //更新病历 处方信息
        PresOfflineSubmitDTO newPresOfflineSubmitDTO = buildOfflinePrescription(detailVO);


        /**
         * 1、旧 null，      新 null     不处理
         * 2、旧 非 null，   新 null     标记删除
         * 3、旧 null ，     新 非 null   插入
         * 4、旧 非 null，   新 非 null   更新
         *
         *
         * 更新时：
         * 原来不参加活动，新参加活动，插入活动表信息
         * 旧 参加活动   业务禁止
         */


        //1、无处方信息
        if(Objects.isNull(oldPresOfflineSubmitDTO) && Objects.isNull(newPresOfflineSubmitDTO)){
            return CommonResponse.success(caseId);
        }

        //2、更新为不带处方
        if (Objects.nonNull(oldPresOfflineSubmitDTO) && Objects.isNull(newPresOfflineSubmitDTO)){
            //标记删除
            newPresOfflineSubmitDTO = new PresOfflineSubmitDTO();
            BeanUtils.copyProperties(oldPresOfflineSubmitDTO, newPresOfflineSubmitDTO);
            newPresOfflineSubmitDTO.setOfflineCaseId(caseId);
            newPresOfflineSubmitDTO.setDelFlag(HealthArchivesConstants.YES);
            recommendFeignClient.updateOfflinePrescription(newPresOfflineSubmitDTO);
            return CommonResponse.success(caseId);
        }

        newPresOfflineSubmitDTO.setDelFlag(HealthArchivesConstants.NO);

        //3、更新为带处方
        //旧无处方、新有处方，直接调用关联生成线下处方接口
        if (Objects.isNull(oldPresOfflineSubmitDTO)){
            String serialNumber = recommendFeignClient.emrSaveOfflinePrescription(newPresOfflineSubmitDTO);
            MedicationCycleGenerateDTO medicationCycleGenerateDTO = new MedicationCycleGenerateDTO();
            medicationCycleGenerateDTO.setSerialNumber(serialNumber);
            medicationCycleGenerateDTO.setBeginTime(detailVO.getPrescriptionInfo().getBeginTime());
            medicationCycleGenerateDTO.setMedicationCycle(detailVO.getPrescriptionInfo().getMedicineCycle());

            // 处理临观随访计划 处理生成线下临观随访  （医助和患者都可见  这个条件原代码没有？待确认）
            if (detailVO.getIsFollowup() == HealthArchivesConstants.YES
                    && detailVO.getPrescriptionInfo().getEndTime().after(new Date())) {
                HandleActivityFollowupDTO dto = new HandleActivityFollowupDTO();
                Set<String> serialNumberSet = new HashSet<>();
                serialNumberSet.add(serialNumber);
                dto.setSerialNumbers(serialNumberSet);
                followupServiceApi.handleActivityFollowupPlan(dto);
            }
            return CommonResponse.success(caseId);
        }

        // 4、更新处方信息
        if (Objects.nonNull(oldOfflineCaseDetailVO.getPrescriptionInfo()) && Objects.nonNull(detailVO.getPrescriptionInfo())){
            if (!oldPresOfflineSubmitDTO.equals(newPresOfflineSubmitDTO)){
                //更新 flag 赋值
                checkUpdateFlag(oldOfflineCaseDetailVO, detailVO, newPresOfflineSubmitDTO);

                newPresOfflineSubmitDTO.setActivityFlag(HealthArchivesConstants.NO);
                //不参加活动改为参加活动（已参加活动不可修改）

                Long oldActivityId = oldOfflineCaseDetailVO.getPrescriptionInfo().getActivityId();
                Long updateActivityId = detailVO.getPrescriptionInfo().getActivityId();

                if( Objects.nonNull(oldActivityId) && Objects.equals(HealthArchivesConstants.OFFLINE_NO_ACTIVITY, oldActivityId) &&
                        Objects.nonNull(updateActivityId) && !Objects.equals(HealthArchivesConstants.OFFLINE_NO_ACTIVITY, updateActivityId)){
                    //设置 插入活动信息标识 （处方服务使用）
                    newPresOfflineSubmitDTO.setActivityFlag(HealthArchivesConstants.YES);
                }

                log.info("调用处方服务更新线下处方信息，presOfflineSubmitDTO:{}", newPresOfflineSubmitDTO);
                recommendFeignClient.updateOfflinePrescription(newPresOfflineSubmitDTO);
                String serialNumber = recommendFeignClient.getSerialNumber(newPresOfflineSubmitDTO);

                if (detailVO.getIsFollowup() == HealthArchivesConstants.YES) {
                    // 删除原来临观随访计划
                    followupServiceApi.offlinePresDeleteActivityFollowupPlan(serialNumber);

                    // 处理临观随访计划 处理生成线下临观随访
                    if ((ObjectUtils.equals(HealthArchivesConstants.YES, detailVO.getDoctorAssistantPermission())
                            && ObjectUtils.equals(HealthArchivesConstants.YES, detailVO.getPatientPermission()))
                            && detailVO.getPrescriptionInfo().getEndTime().after(new Date())) {
                        HandleActivityFollowupDTO dto = new HandleActivityFollowupDTO();
                        Set<String> serialNumberSet = new HashSet<>();
                        serialNumberSet.add(serialNumber);
                        dto.setSerialNumbers(serialNumberSet);
                        followupServiceApi.handleActivityFollowupPlan(dto);
                    }
                }
            }
        }
        return CommonResponse.success(caseId);
    }

    private void updateIm(PatientDisease patientDisease, OfflineCaseDetailVO detailVO){
        MessageDadaDTO messageDadaDTO = new MessageDadaDTO();
        messageDadaDTO.setCaseId(patientDisease.getId());
        messageDadaDTO.setUcUserId(UserUtil.getUserId().toString());
        messageDadaDTO.setMsgId(patientDisease.getMsgId());
        Map<String, Object> diseaseMsgContentMap = getDiseaseMsgContentMap(detailVO, patientDisease);
        messageDadaDTO.setData(diseaseMsgContentMap);
        log.info("调用IM更新卡片消息：messageDadaDTO:{}", messageDadaDTO);
        CommonResponse<Void> commonResponse = null;
        try {
            commonResponse = imServiceApi.updateMessageData(messageDadaDTO);
        } catch (Exception e) {
            log.error("调用IM服务更新卡片消息异常", e);
        }
        log.info("患者更新病历同步更新卡片消息：messageId:{},code:{}", patientDisease.getMsgId(), commonResponse.getCode());
    }

    /**
     * 校验权限、处方图片、处方信息、药品信息、诊断信息、检查单图片否更新
     * @param old
     * @param update
     */
    private void  checkUpdateFlag(OfflineCaseDetailVO old, OfflineCaseDetailVO update, PresOfflineSubmitDTO newPresOfflineSubmitDTO) throws BusinessException {

        //默认不更新
        newPresOfflineSubmitDTO.setPermissionFlag(HealthArchivesConstants.NO);
        newPresOfflineSubmitDTO.setPrescriptionFlag(HealthArchivesConstants.NO);
        newPresOfflineSubmitDTO.setMedicationFlag(HealthArchivesConstants.NO);
        newPresOfflineSubmitDTO.setCaseDiagnosisFlag(HealthArchivesConstants.NO);
        newPresOfflineSubmitDTO.setPrescriptionPicUrlsFlag(HealthArchivesConstants.NO);
        newPresOfflineSubmitDTO.setChecklistUrlsFlag(HealthArchivesConstants.NO);


        //权限更新校验
        if (!Objects.equals(update.getPatientPermission(), old.getPatientPermission())) {
            log.info("更新线下病历Id:{}，患者权限更新为：{}", update.getId(), update.getPatientPermission());
            newPresOfflineSubmitDTO.setPermissionFlag(HealthArchivesConstants.YES);
        }

        if (!Objects.equals(update.getDoctorPermission(), old.getDoctorPermission())) {
            log.info("更新线下病历Id:{}，医生权限更新为：{}", update.getId(), update.getDoctorPermission());
            newPresOfflineSubmitDTO.setPermissionFlag(HealthArchivesConstants.YES);
        }

        if (!Objects.equals(update.getDoctorAssistantPermission(), old.getDoctorAssistantPermission())) {
            log.info("更新线下病历Id:{}，医助权限更新为：{}", update.getId(), update.getDoctorAssistantPermission());
            newPresOfflineSubmitDTO.setPermissionFlag(HealthArchivesConstants.YES);
        }

        if (!Objects.equals(update.getAssistPermission(), old.getAssistPermission())) {
            log.info("更新线下病历Id:{}，销售权限更新为：{}", update.getId(), update.getAssistPermission());
            newPresOfflineSubmitDTO.setPermissionFlag(HealthArchivesConstants.YES);
        }

        OfflineCaseDetailVO.PrescriptionInfo oldPrescriptionInfo = old.getPrescriptionInfo();
        OfflineCaseDetailVO.PrescriptionInfo updatePrescriptionInfo = update.getPrescriptionInfo();

        //处方图片更新校验
        if (!Objects.equals(oldPrescriptionInfo.getPrescriptionImages(), updatePrescriptionInfo.getPrescriptionImages())){
                newPresOfflineSubmitDTO.setPrescriptionPicUrlsFlag(HealthArchivesConstants.YES);
        }

        //处方信息更新校验
        if (!Objects.equals(oldPrescriptionInfo.getBeginTime(), updatePrescriptionInfo.getBeginTime()) ||
                !Objects.equals(oldPrescriptionInfo.getMedicineCycle(), updatePrescriptionInfo.getMedicineCycle()) ||
                !Objects.equals(old.getDepartmentId(), update.getDepartmentId())){
            newPresOfflineSubmitDTO.setPrescriptionFlag(HealthArchivesConstants.YES);
        }

        //药品信息更新校验
        if (!CollectionUtils.isEqualCollection(oldPrescriptionInfo.getMedicationNames(), updatePrescriptionInfo.getMedicationNames())){
            newPresOfflineSubmitDTO.setMedicationFlag(HealthArchivesConstants.YES);
        }

        //诊断信息更新校验
        if (!CollectionUtils.isEqualCollection(old.getDiagnosisList(), update.getDiagnosisList())){
            newPresOfflineSubmitDTO.setCaseDiagnosisFlag(HealthArchivesConstants.YES);
        }

        //校验检查单是否更新
        if (!CollectionUtils.isEqualCollection(old.getCheckList(), update.getCheckList())){
            newPresOfflineSubmitDTO.setChecklistUrlsFlag(HealthArchivesConstants.YES);
        }
    }

    @Override
    public CommonResponse<Void> patientDeleteMedicalRecord(String medicalRecordId) {
        MedicalRecord medicalRecord = this.medicalRecordRepository.get(medicalRecordId);
        medicalRecord.setPatientDelete(PatientDeleteEnum.DELETED.getValue());
        medicalRecordRepository.update(medicalRecord);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Boolean> checkUpdateOfflineCase(String caseId) {
        AssertUtils.isTrue(Objects.nonNull(caseId), ResultStatus.PARAM_ERROR.getMessage());
        //1.查询病历
        PatientDisease patientDisease = patientDiseaseRepository.get(caseId);
        if (Objects.isNull(patientDisease)) {
            return CommonResponse.success(Boolean.FALSE);
        }
        //2.编辑权限校验
        OfflineCaseVO detailVO = BeanMapper.map(patientDisease, OfflineCaseVO.class);
        checkAudit(Collections.singletonList(detailVO));
        return CommonResponse.success(YesNoEnum.isYes(detailVO.getAudit()));
    }

    @Override
    public Result<Void> pushOfflineCase(String patientDiseaseId, Long ucUserId, Integer uploadType) {
        //1.查询线下病历
        PatientDisease patientDisease = patientDiseaseRepository.get(patientDiseaseId);
        AssertUtils.notNull(patientDisease, BusinessExceptionEnum.CASE_PARAM_CASE_DETAIL_EMPTY.getValue());

        //2.上传人更新
        SimpleUcUserVO simpleUcUserVO = ucUserFacade.getUcUserInfoById(ucUserId).getData();
        String name = Optional.ofNullable(simpleUcUserVO).map(x -> CharSequenceUtil.isNotBlank(x.getRealName()) ? x.getRealName()
                        : CharSequenceUtil.isNotBlank(x.getNickname()) ? x.getNickname() : x.getId().toString())
                .orElse("");
        log.info("上传人姓名：{}", name);
        patientDisease.setUploaderId(ucUserId);
        patientDisease.setUploaderType(uploadType);
        patientDisease.setUploader(name);

        //3.更新病历
        patientDiseaseRepository.update(patientDisease);
        return Result.success();
    }

    @Override
    public PageResult<UnifiedMedicalRecordVO> unifiedMedicalRecordList(HealthArchivesParam param) throws BusinessException {

        HealthArchivesParam healthArchivesParam = BeanUtil.toBean(param, HealthArchivesParam.class);
        healthArchivesParam.setPageNo(1);
        healthArchivesParam.setPageSize(9999);

        List<UnifiedMedicalRecordVO> unifiedMedicalRecordVO = new ArrayList<>();

        handleOnlineCaseList(unifiedMedicalRecordVO, this.getOnlineCaseList(healthArchivesParam));

        handleOfflineCaseList(unifiedMedicalRecordVO, this.getOfflineCaseList(healthArchivesParam));

        List<UnifiedMedicalRecordVO> unifiedMedicalRecordList = ListUtil.page(param.getPageNo() - 1, param.getPageSize(), unifiedMedicalRecordVO);

        return new PageResult<>(unifiedMedicalRecordList, unifiedMedicalRecordList.size(), param.getPageSize(), param.getPageNo());
    }

    @Override
    public PageResult<UnifiedMedicalRecordV2VO> unifiedMedicalRecordListV2(HealthArchivesParam param) {
        HealthArchivesParam healthArchivesParam = BeanUtil.toBean(param, HealthArchivesParam.class);
        healthArchivesParam.setPageNo(1);
        healthArchivesParam.setPageSize(9999);
        // 全病程优化 1.4-补充诊疗记录优化,这里手动传入需要的权限 status
        healthArchivesParam.setPermissionStatusList(Lists.newArrayList(HealthArchivesConstants.NO, HealthArchivesConstants.YES, null));

        List<UnifiedMedicalRecordV2VO> unifiedMedicalRecordV2VO = new ArrayList<>();

        // 得到就诊人列表
        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(param.getUcPatientId(), null);

        handleOnlineCaseListV2(unifiedMedicalRecordV2VO, this.getOnlineCaseList(healthArchivesParam), commonVOList);

        handleOfflineCaseListV2(unifiedMedicalRecordV2VO, this.getOfflineCaseList(healthArchivesParam), commonVOList);

        // 如果传递了就诊人ID，就进行筛选
        if (param.getPatientProfileId() != null) {
            unifiedMedicalRecordV2VO = unifiedMedicalRecordV2VO.stream().filter(x -> x.getPatientProfileId().equals(param.getPatientProfileId())).collect(toList());
        }
        List<UnifiedMedicalRecordV2VO> unifiedMedicalRecordList = ListUtil.page(param.getPageNo() - 1, param.getPageSize(), unifiedMedicalRecordV2VO.stream().sorted(Comparator.comparing(UnifiedMedicalRecordV2VO::getCreateAt).reversed()).collect(toList()));

        return new PageResult<>(unifiedMedicalRecordList, unifiedMedicalRecordList.size(), param.getPageSize(), param.getPageNo());
    }


    private void handleOnlineCaseListV2(List<UnifiedMedicalRecordV2VO> unifiedMedicalRecordV2VO, CommonResponse<PageResult<OnlineCaseVO>> onlineCaseList, List<PatientProfileCommonVO> patientProfileCommonVOS) {
        if (onlineCaseList.isSuccess() && CollUtil.isNotEmpty(onlineCaseList.getData().getList())) {
            for (OnlineCaseVO onlineCaseVO : onlineCaseList.getData().getList()) {
                    UnifiedMedicalRecordV2VO medicalRecordV2 = BeanUtil.toBean(onlineCaseVO, UnifiedMedicalRecordV2VO.class);
                    medicalRecordV2.setMedicalRecordType(2);
                    medicalRecordV2.setOnlineId(onlineCaseVO.getId());
                    // 得到就诊人详情
                    medicalRecordV2.setPatientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(onlineCaseVO.getUcPatientId(), onlineCaseVO.getPatientProfileId(), patientProfileCommonVOS));
                    unifiedMedicalRecordV2VO.add(medicalRecordV2);
                }
            }
        }

    private void handleOfflineCaseListV2(List<UnifiedMedicalRecordV2VO> unifiedMedicalRecordV2VO, CommonResponse<PageResult<OfflineCaseVO>> offlineCaseList, List<PatientProfileCommonVO> patientProfileCommonVOS) {
        if (offlineCaseList.isSuccess()) {
            for (OfflineCaseVO offlineCase : offlineCaseList.getData().getList()) {
                    UnifiedMedicalRecordV2VO medicalRecordVOV2 = BeanUtil.toBean(offlineCase, UnifiedMedicalRecordV2VO.class);
                    medicalRecordVOV2.setMedicalRecordType(3);
                    medicalRecordVOV2.setOfflineId(offlineCase.getId());
                    // 得到就诊人详情
                    medicalRecordVOV2.setPatientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(offlineCase.getUcPatientId(), offlineCase.getPatientProfileId(), patientProfileCommonVOS));
                    unifiedMedicalRecordV2VO.add(medicalRecordVOV2);
                }
            }
        }
    private void handleOnlineCaseList(List<UnifiedMedicalRecordVO> unifiedMedicalRecordVOS, CommonResponse<PageResult<OnlineCaseVO>> onlineCaseList) {
        if (onlineCaseList.isSuccess() && CollUtil.isNotEmpty(onlineCaseList.getData().getList())) {
            List<Long> recommendIdList = onlineCaseList.getData().getList().stream().map(OnlineCaseVO::getPrescriptionId).collect(toList());
            List<OnlinePrescriptionVO> onlinePrescriptionList = recommendFeignClient.getOnlinePrescriptionList(recommendIdList);
            Map<Long, OnlinePrescriptionVO> onlinePrescriptionVOMap = CollUtil.isNotEmpty(onlinePrescriptionList) ? onlinePrescriptionList.stream().collect(Collectors.toMap(OnlinePrescriptionVO::getId, o -> o, (k1, k2) -> k1)) : new HashMap<>();

            for (OnlineCaseVO onlineCaseVO : onlineCaseList.getData().getList()) {
                UnifiedMedicalRecordVO unifiedMedicalRecordVO = BeanUtil.toBean(onlineCaseVO, UnifiedMedicalRecordVO.class);
                unifiedMedicalRecordVO.setMedicalRecordType(2);
                unifiedMedicalRecordVO.setDiagnosis(onlineCaseVO.getDiagnosisNames());
                unifiedMedicalRecordVO.setMedicationNames(Collections.singletonList(onlineCaseVO.getPrescriptionName()));
                unifiedMedicalRecordVO.setPlanEndDate(Optional.ofNullable(onlinePrescriptionVOMap.get(onlineCaseVO.getPrescriptionId())).map(OnlinePrescriptionVO::getPlanEndDate).orElse(null));
                unifiedMedicalRecordVO.setDiagnosisInfoList(CollectionUtil.isNotEmpty(onlineCaseVO.getDiagnosisInfoList()) ? onlineCaseVO.getDiagnosisInfoList().stream().map(o -> {
                    DiagnosisRecomBO diagnosisRecomBO = BeanUtil.toBean(o, DiagnosisRecomBO.class);
                    diagnosisRecomBO.setId(o.getDiagnosisId());
                    return diagnosisRecomBO;
                }).collect(toList()) : new ArrayList<>());
                unifiedMedicalRecordVOS.add(unifiedMedicalRecordVO);
            }
        }
    }

    private void handleOfflineCaseList(List<UnifiedMedicalRecordVO> unifiedMedicalRecordVOS, CommonResponse<PageResult<OfflineCaseVO>> offlineCaseList) {
        if (offlineCaseList.isSuccess()) {
            for (OfflineCaseVO offlineCase : offlineCaseList.getData().getList()) {
                UnifiedMedicalRecordVO unifiedMedicalRecordVO = BeanUtil.toBean(offlineCase, UnifiedMedicalRecordVO.class);
                unifiedMedicalRecordVO.setMedicalRecordType(3);
                unifiedMedicalRecordVO.setDepartment(Optional.ofNullable(offlineCase.getDepartmentInfo()).map(OfflineCaseVO.DepartmentInfo::getDepartmentName).orElse(StrUtil.EMPTY));
                unifiedMedicalRecordVO.setName(offlineCase.getPatientName());
                unifiedMedicalRecordVO.setDoctorName(offlineCase.getOfflineDoctor());
                unifiedMedicalRecordVO.setGender(offlineCase.getPatientGender());
                unifiedMedicalRecordVO.setDiagnosis(offlineCase.getOfflineDiagnosis());

                CureReserveDTO cureReserveDTO = cureFeignPlus.getCureReserveDTOByBusinessTypeAndId(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD, offlineCase.getId());
                if (cureReserveDTO != null && cureReserveDTO.getReserveDate() != null) {
                    unifiedMedicalRecordVO.setPlanEndDate(Date.from(cureReserveDTO.getReserveDate().atZone(ZoneId.systemDefault()).toInstant()));

                }

                unifiedMedicalRecordVOS.add(unifiedMedicalRecordVO);
            }
        }
    }


    private void handelWorkOrder(OfflineCaseDetailVO detail, Integer workOrderType){
        HandleWorkOrderMqMsg workOrderMqMsg = HandleWorkOrderMqMsg.builder()
                .patientId(detail.getPatientId())
                .ucPatientId(detail.getUcPatientId())
                .ucDoctorId(detail.getUcDoctorId())
                .doctorId(detail.getDoctorId())
                .ucDoctorId(detail.getUcDoctorId())
                .workOrderType(workOrderType)
                .build();
        mqMessageHandler.sendMsg(handleWorkOrderTopic, handleWorkOrderTag, workOrderMqMsg);
    }

    @Override
    public Result<Void> invalidByParentInstanceSn(String parentInstanceSn) {
        mongoTemplate.updateFirst(Query.query(Criteria.where("unionPreParentSn").is(parentInstanceSn)), Update.update("invalid", 1), MedicalRecord.class);
        return Result.success();
    }
}
