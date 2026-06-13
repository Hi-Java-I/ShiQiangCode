package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.request.CommunicatePatientsRequest;
import com.drstrong.health.common.request.CompleteBackLogRequest;
import com.drstrong.health.common.request.PrescriptionBacklogReq;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.response.CommunicatePatientsResponse;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.response.doctorassistant.PrescriptionBacklogInfoVO;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.scale.ScaleCenterResultVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRequireDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRequireDetailDao;
import com.naiterui.ehp.bs.recommend.dto.RequireMedicineStockDTO;
import com.naiterui.ehp.bs.recommend.handler.BacklogHandler;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomDetailMapper;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.mapper.PatientMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.CureConsultFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IAdAssistantFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.IAdvanceMedicalRecordService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.IMedicationRequireService;
import com.naiterui.ehp.bs.recommend.service.WorkbenchPrescriptionBacklogService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description WorkbenchPrescriptionBacklogServiceImpl
 * @since 2025/5/6
 */
@Service
@Slf4j
public class WorkbenchPrescriptionBacklogServiceImpl implements WorkbenchPrescriptionBacklogService {

    @Resource
    private DoctorAssistantRemotePlus doctorAssistantRemotePlus;

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private IMedicationRequireDao medicationRequireDao;

    @Resource
    private IMedicationRequireDetailDao medicationRequireDetailDao;

    @Resource
    private IMedicationRequireService medicationRequireService;

    @Resource
    private PrescriptionInstanceRelationMapper prescriptionInstanceRelationMapper;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private DrMedicationRecomDiagnosisMapper drMedicationRecomDiagnosisMapper;

    @Resource
    private DrMedicationRecomDetailMapper drMedicationRecomDetailMapper;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    private DoctorFacade doctorFacade;

    @Autowired
    private CureConsultFeignClient cureConsultFeignClient;

    @Autowired
    private BacklogHandler backlogHandler;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Autowired
    private RecomUtil recomUtil;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private IPatientFeignClientPlus patientFeignClientPlus;

    @Value("${bd.default.headUrl:https://file.drstrong.cn/user/6746656/feedback/006b057e47b34811bc07cff310a398ac}")
    private String defaultHeadUrl;

    @Value("#{'${xufang.quick.reply:}'.split(',')}")
    private List<String> quickReplyList;

    private static final String STOCK_NOT_ENOUGH_MSG = "库存不足";

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 医生工作台【续方/预病历】待办列表信息
     *
     * @param prescriptionBacklogReq
     * @return
     */
    @Override
    public List<PrescriptionBacklogInfoVO> getPrescriptionBacklogList(PrescriptionBacklogReq prescriptionBacklogReq) {
        log.info("start invoke getPrescriptionBacklogList,prescriptionBacklogReq:{}", JSONObject.toJSONString(prescriptionBacklogReq));
        QueryDoctorBacklogReq queryDoctorBacklogReq = QueryDoctorBacklogReq.builder()
                .backlogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .doctorUcId(UserUtil.getUserId())
                .backlogBusinessTypeList(Lists.newArrayList(prescriptionBacklogReq.getBusinessType()))
                .sortType(prescriptionBacklogReq.getSortType())
                .build();

//        // 处理就诊人 搜索
//        List<Long> patientProfileIds = recomUtil.getSearchPatientProfileIds(prescriptionBacklogReq.getPatientProfileSearchKey(), prescriptionBacklogReq.getDoctorUcId(), null);
//        if (StrUtil.isNotEmpty(prescriptionBacklogReq.getPatientProfileSearchKey()) && CollectionUtil.isEmpty(patientProfileIds)) {
//            // 搜索不到就诊人  直接返回
//            return Lists.newArrayList();
//        }
        if (StrUtil.isNotEmpty(prescriptionBacklogReq.getPatientProfileSearchKey()) && StrUtil.isEmpty(prescriptionBacklogReq.getPatientSearchKey())) {
            // 用老代码兼容老逻辑  新逻辑特殊处理
            prescriptionBacklogReq.setPatientSearchKey(prescriptionBacklogReq.getPatientProfileSearchKey());
        }

        List<BacklogVO> backlogVOList = doctorAssistantRemotePlus.doctorBacklogList(queryDoctorBacklogReq);
        if (CollectionUtils.isEmpty(backlogVOList)) {
            return Lists.newArrayList();
        }

        if (BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue() == prescriptionBacklogReq.getBusinessType()) {
            //续方
            List<Long> finalPatientUcIds = Lists.newArrayList();
            if (StrUtil.isNotEmpty(prescriptionBacklogReq.getPatientSearchKey())) {
                //患者过滤
                List<Long> patientUcIds = backlogVOList.stream().map(BacklogVO::getBacklogToUserId).distinct().collect(Collectors.toList());
                if (StrUtil.isEmpty(prescriptionBacklogReq.getPatientProfileSearchKey())) {
                    // 老版本时 才根据患者过滤  新版本在最后步骤根据就诊人id过滤
                    finalPatientUcIds.addAll(patientMapper.filterUcIds(UserUtil.getUserId(), patientUcIds, prescriptionBacklogReq.getPatientSearchKey()));
                    backlogVOList = backlogVOList.stream().filter(s -> finalPatientUcIds.contains(s.getBacklogToUserId())).collect(Collectors.toList());
                } else {
                    finalPatientUcIds.addAll(patientMapper.filterUcIdsV2(UserUtil.getUserId(), patientUcIds, prescriptionBacklogReq.getPatientProfileSearchKey()));
                    backlogVOList = backlogVOList.stream().filter(s -> finalPatientUcIds.contains(s.getBacklogToUserId())).collect(Collectors.toList());
                }
            } else {
                finalPatientUcIds.addAll(backlogVOList.stream().map(BacklogVO::getBacklogToUserId).distinct().collect(Collectors.toList()));
            }
            if (CollectionUtils.isEmpty(backlogVOList)) {
                return Lists.newArrayList();
            }
            return buildRequireMedicationInfo(backlogVOList, finalPatientUcIds, null);
        } else if (BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue() == prescriptionBacklogReq.getBusinessType()) {
            // 预病历
            List<AdvanceMedicalRecord> advanceMedicalRecords = advanceMedicalRecordService.listByIds(backlogVOList.stream().map(BacklogVO::getBusinessId).collect(Collectors.toList()));
            // 拆分出量表测评预病历
            if (CollectionUtil.isEmpty(advanceMedicalRecords)) {
                return Lists.newArrayList();
            }
            // BD陪诊预病历
            List<AdvanceMedicalRecord> bdAccompanyAdvanceMedicalRecordList = advanceMedicalRecords.stream().filter(a -> ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue(), a.getMedicalRecordType())
                    || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue(), a.getMedicalRecordType())).distinct().collect(Collectors.toList());
            // 量表测评预病历
            List<AdvanceMedicalRecord> scaleCenterAdvanceMedicalRecordList = advanceMedicalRecords.stream()
                    .filter(a -> ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), a.getMedicalRecordType())).distinct().collect(Collectors.toList());

            // 搜索逻辑
            if (StrUtil.isNotEmpty(prescriptionBacklogReq.getPatientSearchKey())) {
                // BD陪诊预病历逻辑
                DoctorVO doctorVO = doctorFacade.selectByUcUserId(prescriptionBacklogReq.getDoctorUcId()).getData();
                BdAccompanyQueryReq bdAccompanyQueryReq = BdAccompanyQueryReq.builder()
                        .content(prescriptionBacklogReq.getPatientSearchKey())
                        .doctorId(doctorVO.getId())
                        .build();
                List<BdAccompanyQueryRes> bdAccompanyQueryResList = assistantFeignPlus.queryList(bdAccompanyQueryReq);
                if (CollectionUtil.isNotEmpty(bdAccompanyQueryResList)) {
                    List<Long> bdAccompanyIdList = bdAccompanyQueryResList.stream().map(BdAccompanyQueryRes::getId).collect(Collectors.toList());
                    bdAccompanyAdvanceMedicalRecordList = bdAccompanyAdvanceMedicalRecordList.stream().filter(s -> bdAccompanyIdList.contains(s.getAccompanyPatientsRecordId())).collect(Collectors.toList());
                    if (CollectionUtil.isEmpty(bdAccompanyAdvanceMedicalRecordList)) {
                        bdAccompanyAdvanceMedicalRecordList = Lists.newArrayList();
                    }
                } else {
                    bdAccompanyAdvanceMedicalRecordList = Lists.newArrayList();
                }

                // 预病历流程，根据拼音、名称、电话号码查询
                List<ScaleCenterResultVO> scaleCenterResultVOList = ucUserFacadePlus.queryScaleCenterResultByNameAndFirstPinyin(prescriptionBacklogReq.getPatientSearchKey());
                if (CollectionUtil.isNotEmpty(scaleCenterResultVOList)) {
                    List<Long> scaleCenterResultIdList = scaleCenterResultVOList.stream().map(ScaleCenterResultVO::getScaleResultId).collect(Collectors.toList());
                    scaleCenterAdvanceMedicalRecordList = scaleCenterAdvanceMedicalRecordList.stream().filter(s -> scaleCenterResultIdList.contains(s.getScaleResultId())).collect(Collectors.toList());
                    if (CollectionUtil.isEmpty(scaleCenterAdvanceMedicalRecordList)) {
                        scaleCenterAdvanceMedicalRecordList = Lists.newArrayList();
                    }
                } else {
                    scaleCenterAdvanceMedicalRecordList = Lists.newArrayList();
                }

                // 获取总记录
                advanceMedicalRecords = new ArrayList<>();
                advanceMedicalRecords.addAll(bdAccompanyAdvanceMedicalRecordList);
                advanceMedicalRecords.addAll(scaleCenterAdvanceMedicalRecordList);

                List<Long> advanceMedicalRecordIdList = advanceMedicalRecords.stream().map(AdvanceMedicalRecord::getId).collect(Collectors.toList());
                backlogVOList = backlogVOList.stream().filter(s -> advanceMedicalRecordIdList.contains(s.getBusinessId())).collect(Collectors.toList());
                if (CollectionUtil.isEmpty(backlogVOList)) {
                    return Lists.newArrayList();
                }
            }
            return buildPrePrescriptionWaitAuditInfo(backlogVOList, advanceMedicalRecords);
        }
        return Lists.newArrayList();
    }

    /**
     * 医生工作台【续方/预病历】待办列表信息
     *
     * @param prescriptionBacklogReq
     * @return
     */
    @Override
    public PageResult<PrescriptionBacklogInfoVO> pageQueryPrescriptionBacklog(PrescriptionBacklogReq prescriptionBacklogReq) {
        log.info("start invoke pageQueryPrescriptionBacklog,prescriptionBacklogReq:{}", JSONObject.toJSONString(prescriptionBacklogReq));
        QueryDoctorBacklogReq queryDoctorBacklogReq = QueryDoctorBacklogReq.builder()
                .backlogStatus(prescriptionBacklogReq.getBacklogStatus())
                .doctorUcId(prescriptionBacklogReq.getDoctorUcId())
                .backlogBusinessTypeList(Lists.newArrayList(prescriptionBacklogReq.getBusinessType()))
                .sortType(prescriptionBacklogReq.getSortType())
                .build();
        queryDoctorBacklogReq.setPageNo(prescriptionBacklogReq.getPageNo());
        queryDoctorBacklogReq.setPageSize(prescriptionBacklogReq.getPageSize());

//        // 处理就诊人 搜索
//        List<Long> patientProfileIds = recomUtil.getSearchPatientProfileIds(prescriptionBacklogReq.getPatientProfileSearchKey(), prescriptionBacklogReq.getDoctorUcId(), null);
//        if (StrUtil.isNotEmpty(prescriptionBacklogReq.getPatientProfileSearchKey()) && CollectionUtil.isEmpty(patientProfileIds)) {
//            // 搜索不到就诊人  直接返回
//            return new PageResult<>(Lists.newArrayList(), 0, prescriptionBacklogReq.getPageSize(), prescriptionBacklogReq.getPageNo());
//        }
        if (StrUtil.isNotEmpty(prescriptionBacklogReq.getPatientProfileSearchKey()) && StrUtil.isEmpty(prescriptionBacklogReq.getPatientSearchKey())) {
            // 用老代码兼容老逻辑  新逻辑特殊处理
            prescriptionBacklogReq.setPatientSearchKey(prescriptionBacklogReq.getPatientProfileSearchKey());
        }

        if (StrUtil.isNotEmpty(prescriptionBacklogReq.getPatientSearchKey())) {
            if (BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue() == prescriptionBacklogReq.getBusinessType()) {
                List<Long> patientUcIds = new ArrayList<>();
                if (StrUtil.isEmpty(prescriptionBacklogReq.getPatientProfileSearchKey())) {
                    patientUcIds = patientMapper.filterUcIds(prescriptionBacklogReq.getDoctorUcId(), null, prescriptionBacklogReq.getPatientSearchKey());
                } else {
                    patientUcIds = patientMapper.filterUcIdsV2(prescriptionBacklogReq.getDoctorUcId(), null, prescriptionBacklogReq.getPatientProfileSearchKey());
                }
                if (CollectionUtil.isEmpty(patientUcIds)) {
                    return new PageResult<>(Lists.newArrayList(), 0, prescriptionBacklogReq.getPageSize(), prescriptionBacklogReq.getPageNo());
                }
                queryDoctorBacklogReq.setUcPatientIds(patientUcIds);
            } else if (BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue() == prescriptionBacklogReq.getBusinessType()) {
                List<AdvanceMedicalRecord> bdAccompanyAdvanceMedicalRecordList;
                List<AdvanceMedicalRecord> scaleCenterAdvanceMedicalRecordList;

                // BD陪诊预病历
                DoctorVO doctorVO = doctorFacade.selectByUcUserId(prescriptionBacklogReq.getDoctorUcId()).getData();
                BdAccompanyQueryReq bdAccompanyQueryReq = BdAccompanyQueryReq.builder()
                        .content(prescriptionBacklogReq.getPatientSearchKey())
                        .doctorId(doctorVO.getId())
                        .build();
                List<BdAccompanyQueryRes> bdAccompanyQueryResList = assistantFeignPlus.queryList(bdAccompanyQueryReq);
                if (CollectionUtil.isEmpty(bdAccompanyQueryResList)) {
                    bdAccompanyAdvanceMedicalRecordList = Lists.newArrayList();
                } else {
                    bdAccompanyAdvanceMedicalRecordList = advanceMedicalRecordService.list(new LambdaQueryWrapper<AdvanceMedicalRecord>()
                            .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue())
                            .in(AdvanceMedicalRecord::getAccompanyPatientsRecordId, bdAccompanyQueryResList.stream().map(BdAccompanyQueryRes::getId).collect(Collectors.toList())));
                }

                // 量表测评预病历
                List<ScaleCenterResultVO> scaleCenterResultVOList = ucUserFacadePlus.queryScaleCenterResultByNameAndFirstPinyin(prescriptionBacklogReq.getPatientSearchKey());
                if (CollectionUtil.isEmpty(scaleCenterResultVOList)) {
                    scaleCenterAdvanceMedicalRecordList = Lists.newArrayList();
                } else {
                    scaleCenterAdvanceMedicalRecordList = advanceMedicalRecordService.list(new LambdaQueryWrapper<AdvanceMedicalRecord>()
                            .eq(AdvanceMedicalRecord::getDelFlag, DelFlagEnum.NO.getValue())
                            .in(AdvanceMedicalRecord::getScaleResultId, scaleCenterResultVOList.stream().map(ScaleCenterResultVO::getScaleResultId).collect(Collectors.toList())));
                }

                List<AdvanceMedicalRecord> advanceMedicalRecords = new ArrayList<>();
                advanceMedicalRecords.addAll(bdAccompanyAdvanceMedicalRecordList);
                advanceMedicalRecords.addAll(scaleCenterAdvanceMedicalRecordList);

                if (CollectionUtil.isEmpty(advanceMedicalRecords)) {
                    return new PageResult<>(Lists.newArrayList(), 0, prescriptionBacklogReq.getPageSize(), prescriptionBacklogReq.getPageNo());
                }
                queryDoctorBacklogReq.setBussinessIdList(advanceMedicalRecords.stream().map(AdvanceMedicalRecord::getId).collect(Collectors.toList()));
            }
        }
        PageResult<BacklogVO> backlogVOPageResult = doctorAssistantRemotePlus.pageQueryDoctorBacklogInfo(queryDoctorBacklogReq);
        List<PrescriptionBacklogInfoVO> prescriptionBacklogInfoVOList = Lists.newArrayList();
        List<BacklogVO> backlogVOList = backlogVOPageResult.getList();
        if (CollectionUtil.isNotEmpty(backlogVOList)) {
            List<Long> finalPatientUcIds = backlogVOList.stream().map(BacklogVO::getBacklogToUserId).collect(Collectors.toList());
            if (BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue() == prescriptionBacklogReq.getBusinessType()) {
                //续方
                prescriptionBacklogInfoVOList.addAll(buildRequireMedicationInfo(backlogVOList, finalPatientUcIds, null));
            } else if (BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue() == prescriptionBacklogReq.getBusinessType()) {
                // 预病历
                List<AdvanceMedicalRecord> advanceMedicalRecords = advanceMedicalRecordService.listByIds(backlogVOList.stream().map(BacklogVO::getBusinessId).collect(Collectors.toList()));
                prescriptionBacklogInfoVOList.addAll(buildPrePrescriptionWaitAuditInfo(backlogVOList, advanceMedicalRecords));
            }
        }
        return new PageResult<>(prescriptionBacklogInfoVOList, backlogVOPageResult.getTotalCount(), backlogVOPageResult.getPageSize(), backlogVOPageResult.getCurrPage());
    }

    /**
     * 构建续方待办详情信息
     *
     * @param backlogVOList
     * @param patientProfileIds
     * @return
     */
    private List<PrescriptionBacklogInfoVO> buildRequireMedicationInfo(List<BacklogVO> backlogVOList, List<Long> finalPatientUcIds, List<Long> patientProfileIds) {
        //患者详情信息查询
        Map<Long, PatientVO> patientVOMap = patientFacadePlus.selectByUcUserIds(finalPatientUcIds).stream().collect(Collectors.toMap(PatientVO::getUcUserId, Function.identity()));
        List<PrescriptionBacklogInfoVO> prescriptionBacklogInfoVOList = Lists.newArrayList();
        List<MedicationRequire> medicationRequireListByIdList = medicationRequireDao.getMedicationRequireListByIdList(backlogVOList.stream().map(BacklogVO::getBusinessId).collect(Collectors.toList()));
        if (CollectionUtil.isEmpty(medicationRequireListByIdList)) {
            return prescriptionBacklogInfoVOList;
        }

        // 处理就诊人 过滤 medicationRequireListByIdList
        if (CollectionUtil.isNotEmpty(patientProfileIds)) {
            medicationRequireListByIdList = medicationRequireListByIdList.stream().filter(s -> patientProfileIds.contains(s.getPatientProfileId())).collect(Collectors.toList());
        }

        Map<Long, MedicationRequire> medicationRequireMap = medicationRequireListByIdList.stream().collect(Collectors.toMap(MedicationRequire::getId, Function.identity()));
        List<String> parentInstanceSnList = medicationRequireListByIdList.stream().filter(s -> StrUtil.isNotEmpty(s.getParentInstanceSn()) && s.getParentInstanceSn().contains("L")).map(MedicationRequire::getParentInstanceSn).collect(Collectors.toList());
        List<Long> recommendIdList = medicationRequireListByIdList.stream().filter(s -> StrUtil.isBlank(s.getParentInstanceSn()) || s.getParentInstanceSn().contains("R")).map(MedicationRequire::getFormerRecommendId).collect(Collectors.toList());
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = Lists.newArrayList();
        Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = Maps.newHashMap();
        Map<Long, PrescriptionInstanceRelation> instanceRelationMap = Maps.newHashMap();
        Map<Long, List<SkuLabelInfoVO>> skuIdAndlabelInfoMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(recommendIdList)) {
            prescriptionInstanceRelations.addAll(prescriptionInstanceRelationMapper.selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                    .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .in(PrescriptionInstanceRelation::getInstanceId, recommendIdList)
                    .ne(PrescriptionInstanceRelation::getInstanceType, PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())));
            List<MedicationRecomDetail> medicationRecomDetailList = drMedicationRecomDetailMapper.selectList(new LambdaQueryWrapper<MedicationRecomDetail>().in(MedicationRecomDetail::getRecommendId, recommendIdList));
            medicationRecomDetailMap.putAll(medicationRecomDetailList.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId)));
            instanceRelationMap.putAll(prescriptionInstanceRelations.stream().collect(Collectors.toMap(PrescriptionInstanceRelation::getInstanceId, dto -> dto, (v1, v2) -> v1)));

            DoctorVO doctorVO = doctorFacade.selectByUcUserId(UserUtil.getUserId()).getData();
            skuIdAndlabelInfoMap.putAll(productFeignPlus.getSkuLabelInfo(medicationRecomDetailList.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet()), Boolean.TRUE, doctorVO.getAgencyId().longValue()));
        }
        Map<String, List<PrescriptionInstanceRelation>> prescriptionInstanceRelationMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(parentInstanceSnList)) {
            List<PrescriptionInstanceRelation> relationList = prescriptionInstanceRelationMapper.selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                    .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .in(PrescriptionInstanceRelation::getParentSn, parentInstanceSnList));
            prescriptionInstanceRelationMap.putAll(relationList.stream().collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn)));
            prescriptionInstanceRelations.addAll(relationList);
        }
        //药品信息
        List<PrescriptionInstanceMedicationPolicy> medicationPolicyList = Lists.newArrayList();
        Map<String, List<PrescriptionInstanceMedicationPolicy>> medicationPolicyMap = Maps.newHashMap();
        Map<Long, List<MedicationRecomDetail>> medicationDetailMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(prescriptionInstanceRelations)) {
            medicationPolicyList.addAll(prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet())));
            medicationPolicyMap.putAll(medicationPolicyList.stream().collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn)));
            medicationDetailMap.putAll(drMedicationRecomDetailMapper.selectList(new LambdaQueryWrapper<MedicationRecomDetail>().in(MedicationRecomDetail::getRecommendId, prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet())))
                    .stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId)));
        }

        //药品标签信息
        Map<String, List<SkuLabelInfoVO>> labelInfoMap = Maps.newHashMap();
        List<PrescriptionInstanceMedicationPolicy> westernMedicationPolicyList = medicationPolicyList.stream().filter(s -> PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(s.getInstanceType())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(westernMedicationPolicyList)) {
            labelInfoMap.putAll(productFeignPlus.getLabelInfoBySkuCode(westernMedicationPolicyList.stream().map(PrescriptionInstanceMedicationPolicy::getSkuCode).collect(Collectors.toSet())));
        }
        //诊断信息
        Map<Long, List<DrMedicationRecomDiagnosis>> drMedicationRecomDiagnosisMap = Maps.newHashMap();
                Set<Long> nonHealthRelationIds= prescriptionInstanceRelations.stream().filter(s -> !PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceType())).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(nonHealthRelationIds)) {
            drMedicationRecomDiagnosisMap.putAll(drMedicationRecomDiagnosisMapper.selectList(new LambdaQueryWrapper<DrMedicationRecomDiagnosis>().in(DrMedicationRecomDiagnosis::getRecommendId, nonHealthRelationIds))
                    .stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId)));
        }
        for (BacklogVO backlogVO : backlogVOList) {
            AtomicReference<Integer> prescriptionType = new AtomicReference<>(AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue());
            MedicationRequire medicationRequire = medicationRequireMap.get(backlogVO.getBusinessId());
            if (Objects.nonNull(medicationRequire)) {
                List<PrescriptionBacklogInfoVO.MedicineInfoVO> medicineInfoVOList = Lists.newArrayList();
                List<PrescriptionBacklogInfoVO.DiagnosisInfoVO> diagnosisInfoVOList = Lists.newArrayList();
                if (StrUtil.isNotEmpty(medicationRequire.getParentInstanceSn()) && medicationRequire.getParentInstanceSn().contains("L")) {
                    prescriptionInstanceRelationMap.getOrDefault(medicationRequire.getParentInstanceSn(), Lists.newArrayList())
                            .stream().filter(s -> !PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceType()))
                            .forEach(s -> {
                                diagnosisInfoVOList.addAll(drMedicationRecomDiagnosisMap.getOrDefault(s.getInstanceId(), Lists.newArrayList()).stream().map(dia -> {
                                    return PrescriptionBacklogInfoVO.DiagnosisInfoVO.builder()
                                            .diagnosisId(dia.getDiagnosisId())
                                            .diagnosisType(dia.getDiagnosisType())
                                            .diagnosisName(dia.getName())
                                            .build();
                                }).collect(Collectors.toList()));
                            });
                    prescriptionInstanceRelationMap.getOrDefault(medicationRequire.getParentInstanceSn(), Lists.newArrayList()).stream().forEach(s -> {

                        List<PrescriptionBacklogInfoVO.MedicineInfoVO> medicineInfoVOS = medicationPolicyMap.getOrDefault(s.getInstanceSn(), Lists.newArrayList()).stream().map(po -> {
                            PrescriptionBacklogInfoVO.MedicineInfoVO medicineInfoVO = PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                    .skuId(po.getSkuId())
                                    .skuCode(po.getSkuCode())
                                    .skuName(po.getSkuName())
                                    .quantity(po.getQuantity())
                                    .build();
                            if (PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(po.getInstanceType()) && po.getBusinessType().equals(0)) {
                                medicineInfoVO.setQuantity(BigDecimalUtil.mg2g(medicineInfoVO.getQuantity()));
                                prescriptionType.set(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue());
                            }
                            List<SkuLabelInfoVO> skuLabelInfoVOS = labelInfoMap.getOrDefault(po.getSkuCode(), Lists.newArrayList());
                            medicineInfoVO.setSkuLabelInfoList(BeanUtil.copyToList(skuLabelInfoVOS, com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class));
                            return medicineInfoVO;
                        }).collect(Collectors.toList());
                        if (CollectionUtils.isEmpty(medicineInfoVOS)) {
                            medicineInfoVOS.addAll(medicationDetailMap.getOrDefault(s.getInstanceId(), Lists.newArrayList()).stream().map(ds -> {
                                PrescriptionBacklogInfoVO.MedicineInfoVO medicineInfoVO = PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                        .skuId(ds.getSkuId())
                                        .skuName(ds.getName())
                                        .quantity(BigDecimal.valueOf(ds.getQuantity()))
                                        .build();
                                if (PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(s.getInstanceType())) {
                                    medicineInfoVO.setQuantity(BigDecimalUtil.mg2g(medicineInfoVO.getQuantity()));
                                    prescriptionType.set(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue());
                                }
                                return medicineInfoVO;
                            }).collect(Collectors.toList()));
                        }
                        medicineInfoVOList.addAll(medicineInfoVOS);
                    });
                } else if (Objects.nonNull(medicationRequire.getFormerRecommendId())) {
                    diagnosisInfoVOList.addAll(drMedicationRecomDiagnosisMap.getOrDefault(medicationRequire.getFormerRecommendId(), Lists.newArrayList()).stream().map(dia -> {
                        return PrescriptionBacklogInfoVO.DiagnosisInfoVO.builder()
                                .diagnosisId(dia.getDiagnosisId())
                                .diagnosisType(dia.getDiagnosisType())
                                .diagnosisName(dia.getName())
                                .build();
                    }).collect(Collectors.toList()));
                    PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationMap.get(medicationRequire.getFormerRecommendId());
                    medicineInfoVOList.addAll(medicationRecomDetailMap.get(medicationRequire.getFormerRecommendId()).stream().map(po -> {
                        PrescriptionBacklogInfoVO.MedicineInfoVO medicineInfoVO = PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                .skuId(po.getSkuId())
                                .skuName(po.getName())
                                .quantity(BigDecimal.valueOf(po.getQuantity()))
                                .build();
                        if (PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceType())) {
                            medicineInfoVO.setQuantity(BigDecimalUtil.mg2g(medicineInfoVO.getQuantity()));
                            prescriptionType.set(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue());
                        }
                        List<SkuLabelInfoVO> skuLabelInfoVOS = skuIdAndlabelInfoMap.getOrDefault(po.getSkuId(), Lists.newArrayList());
                        medicineInfoVO.setSkuLabelInfoList(BeanUtil.copyToList(skuLabelInfoVOS, com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class));
                        return medicineInfoVO;
                    }).collect(Collectors.toList()));
                }
                PatientVO patientVO = patientVOMap.getOrDefault(backlogVO.getBacklogToUserId(), new PatientVO());
                MedicationRequire require = medicationRequireMap.getOrDefault(backlogVO.getBusinessId(), new MedicationRequire());
                Boolean inventoryNotEnoughFlag = isInventoryNotEnough(require);
                PrescriptionBacklogInfoVO prescriptionBacklogInfoVO = PrescriptionBacklogInfoVO.builder()
                        .patientId(patientVO.getId())
                        .patientUcId(patientVO.getUcUserId())
                        .patientHeadUrl(StrUtil.isEmpty(patientVO.getHeadUrl()) ? defaultHeadUrl : patientVO.getHeadUrl())
                        .patientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName())
                        .patientAge(patientVO.getAge())
                        .patientGender(patientVO.getGender())
                        .businessType(BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue())
                        .prescriptionType(prescriptionType.get())
                        .businessId(backlogVO.getBusinessId())
                        .backlogStatus(backlogVO.getBacklogStatus())
                        .diagnosisInfoVOList(Lists.newArrayList(diagnosisInfoVOList.stream().collect(Collectors.toMap(PrescriptionBacklogInfoVO.DiagnosisInfoVO::getDiagnosisName, dto -> dto, (v1, v2) -> v1)).values()))
                        .medicineInfoVOList(medicineInfoVOList)
                        .createTime(backlogVO.getCreatedAt())
                        .expiredRemainSeconds(getExpiredRemainSeconds(backlogVO.getExpiredTime()))
                        .applySubStatus(require.getApplySubStatus())
                        .instanceSn(require.getParentInstanceSn())
                        .reminderMsg(getReminderMsg(inventoryNotEnoughFlag))
                        .showButtons(getShowButtonsDeal(require, inventoryNotEnoughFlag))
                        .newInstanceSn(require.getNewParentInstanceSn())
                        .inventoryNotEnoughFlag(inventoryNotEnoughFlag)
                        .patientProfileId(require.getPatientProfileId())
                        .build();
                prescriptionBacklogInfoVOList.add(prescriptionBacklogInfoVO);
            }
        }

        // 处理就诊人  列表
        List<PrescriptionBacklogInfoVO> toFillData = prescriptionBacklogInfoVOList.stream().filter(i -> i.getPatientProfileCommonVO() == null).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(toFillData)) {
            List<Long> ucPatientIds = toFillData.stream().map(PrescriptionBacklogInfoVO::getPatientUcId).distinct().collect(Collectors.toList());
            List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
            toFillData.forEach(s -> {
                s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getPatientUcId(), s.getPatientProfileId(), profileCommonVOS));
                if (s.getPatientProfileCommonVO() != null) {
                    s.setPatientAge(s.getPatientProfileCommonVO().getAge());
                    s.setPatientName(s.getPatientProfileCommonVO().getPatientProfileName());
                    s.setPatientGender(s.getPatientProfileCommonVO().getGender());
                }
            });
        }

        return prescriptionBacklogInfoVOList;
    }

    private String getReminderMsg(Boolean inventoryNotEnoughFlag) {
        return inventoryNotEnoughFlag ? STOCK_NOT_ENOUGH_MSG : StrUtil.EMPTY;
    }

    private Boolean isInventoryNotEnough(MedicationRequire require) {
        //从redis中获取该续方是否存在库存不足
        String dateKey = LocalDate.now().toString();
        String todayKey = RedisKeyGenerator.XUFANG_INVENTORY_NOT_ENOUGH + ":" + dateKey;
        ListOperations<String, Object> opsForList = redisTemplate.opsForList();
        List<Object> range = opsForList.range(todayKey, 0, -1);
        List<RequireMedicineStockDTO> result = convertListToStockDTOList(range);
        return result.stream().anyMatch(dto -> require.getId().equals(dto.getRequireId()));
    }

    private List<RequireMedicineStockDTO> convertListToStockDTOList(List<Object> data) {
        List<RequireMedicineStockDTO> allStocks = new ArrayList<>();
        if (data != null) {
            for (Object record : data) {
                if (record instanceof List) {
                    List<?> rawList = (List<?>) record;
                    for (Object item : rawList) {
                        if (item instanceof RequireMedicineStockDTO) {
                            allStocks.add((RequireMedicineStockDTO) item);
                        }
                    }
                }
            }
        }
        return allStocks;
    }


    /**
     * 按钮展示: 1-一键续方,2-调整处方，3-沟通患者,4-已开方,5-暂停用药
     *
     * @param medicationRequire
     * @return
     */
    private List<Integer> getShowButtonsDeal(MedicationRequire medicationRequire, Boolean inventoryNotEnoughFlag) {
        List<Integer> showButtons = new ArrayList<>();

        //固定按钮  沟通患者、已开方、暂停用药
        if (medicationRequire == null || medicationRequire.getApplySubStatus() == null) {
            return showButtons;
        }
        // 使用枚举替代魔术数字
        MedicationRequireApplySubStatusEnum status =
                MedicationRequireApplySubStatusEnum.getByValue(medicationRequire.getApplySubStatus());

        // 处理未知状态
        if (status == null) {
            return showButtons;
        }


        if (inventoryNotEnoughFlag) {
            //调整处方
            showButtons.add(DoctorBacklogButtonsEnum.ADJUST_PRESCRIPTION.getCode());
        } else {
            //一键续方
            showButtons.add(DoctorBacklogButtonsEnum.ONE_KEY_RENEWAL.getCode());
        }

        showButtons.addAll(Lists.newArrayList(DoctorBacklogButtonsEnum.COMMUNICATE_PATIENT.getCode(), DoctorBacklogButtonsEnum.OPEN_PRESCRIPTION.getCode(), DoctorBacklogButtonsEnum.PAUSE_PRESCRIPTION.getCode()));
        return showButtons;
    }

    /**
     * 构建预病历待办详情信息
     *
     * @param backlogVOList
     * @return
     */
    private List<PrescriptionBacklogInfoVO> buildPrePrescriptionWaitAuditInfo(List<BacklogVO> backlogVOList, List<AdvanceMedicalRecord> advanceMedicalRecords) {
        List<PrescriptionBacklogInfoVO> prescriptionBacklogInfoVOList = Lists.newArrayList();
        Map<Long, AdvanceMedicalRecord> advanceMedicalRecordMap = advanceMedicalRecords.stream().collect(Collectors.toMap(AdvanceMedicalRecord::getId, Function.identity()));
        if (MapUtil.isEmpty(advanceMedicalRecordMap)) {
            return Lists.newArrayList();
        }

        // BD陪诊预病历
        List<AdvanceMedicalRecord> bdAccompanyAdvanceMedicalRecordList = advanceMedicalRecords.stream().filter(a -> ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue(), a.getMedicalRecordType())
                || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue(), a.getMedicalRecordType())).distinct().collect(Collectors.toList());
        // 量表测评预病历
        List<AdvanceMedicalRecord> scaleCenterAdvanceMedicalRecordList = advanceMedicalRecords.stream()
                .filter(a -> ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), a.getMedicalRecordType())).distinct().collect(Collectors.toList());

        if (CollectionUtil.isEmpty(bdAccompanyAdvanceMedicalRecordList) && CollectionUtil.isEmpty(scaleCenterAdvanceMedicalRecordList)) {
            return Lists.newArrayList();
        }

        // 陪诊Map
        Map<Long, BdAccompanyQueryRes> accompanyQueryResMap = Maps.newHashMap();
        List<BdAccompanyQueryRes> bdAccompanyQueryResList = assistantFeignPlus.queryBdAccompanyByIds(bdAccompanyAdvanceMedicalRecordList.stream().map(AdvanceMedicalRecord::getAccompanyPatientsRecordId).collect(Collectors.toList()));
        if (CollectionUtil.isNotEmpty(bdAccompanyQueryResList)) {
            accompanyQueryResMap = bdAccompanyQueryResList.stream().collect(Collectors.toMap(BdAccompanyQueryRes::getId, Function.identity()));
        }

        // 量表测评结果Map
        Map<Long, ScaleCenterResultVO> scaleCenterResultMap = Maps.newHashMap();
        Map<Long, PatientProfileCommonVO> patientProfileCommonMap = Maps.newHashMap();
        Map<Long, PatientVO> patientVOMap = Maps.newHashMap();
        List<ScaleCenterResultVO> scaleCenterResultVOList = ucUserFacadePlus.queryScaleCenterResultByResultIds(scaleCenterAdvanceMedicalRecordList.stream().map(AdvanceMedicalRecord::getScaleResultId).collect(Collectors.toList()));
        if (CollectionUtil.isNotEmpty(scaleCenterResultVOList)) {
            scaleCenterResultMap = scaleCenterResultVOList.stream().collect(Collectors.toMap(ScaleCenterResultVO::getScaleResultId, Function.identity()));

            // 查询就诊人Map（获取对应的名称、性别、年龄）
            List<Long> patientProfileIdList = scaleCenterResultVOList.stream().map(ScaleCenterResultVO::getWritingProfileId).distinct().collect(Collectors.toList());
            PatientProfileListCommonDTO dto = new PatientProfileListCommonDTO();
            dto.setPatientProfileIds(patientProfileIdList);
            List<PatientProfileCommonVO> patientProfileCommonVOList = patientFeignClientPlus.listPatientProfileCommonBatch(dto);
            if (CollectionUtil.isNotEmpty(patientProfileCommonVOList)) {
                patientProfileCommonMap = patientProfileCommonVOList.stream().collect(Collectors.toMap(PatientProfileCommonVO::getPatientProfileId, Function.identity()));
            }

            // 查询患者信息，获取对应ID
            List<Long> ucPatientIdList = scaleCenterResultVOList.stream().filter(s -> ObjectUtil.equals(AccountTypeEnum.PATIENT.getValue(), s.getWritingUserType()))
                    .map(ScaleCenterResultVO::getWritingUserId).collect(Collectors.toList());
            List<PatientVO> patientVOList = patientFacadePlus.selectByUcUserIds(ucPatientIdList);
            if (CollectionUtil.isNotEmpty(patientVOList)) {
                patientVOMap = patientVOList.stream().collect(Collectors.toMap(PatientVO::getUcUserId, Function.identity()));
            }
        }
        for (BacklogVO backlogVO : backlogVOList) {
            List<PrescriptionBacklogInfoVO.MedicineInfoVO> medicineInfoVOList = Lists.newArrayList();
            List<PrescriptionBacklogInfoVO.DiagnosisInfoVO> diagnosisInfoVOList = Lists.newArrayList();
            AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordMap.get(backlogVO.getBusinessId());
            if (Objects.isNull(advanceMedicalRecord)) {
                continue;
            }
            PatientVO patientVO = new PatientVO();
            if (ObjectUtil.equals(advanceMedicalRecord.getMedicalRecordType(), AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue())) {
                BdAccompanyQueryRes bdAccompanyQueryRes = accompanyQueryResMap.get(advanceMedicalRecord.getAccompanyPatientsRecordId());
                if (Objects.isNull(bdAccompanyQueryRes)) {
                    continue;
                }
                RecomParamVO recomParamVO = JSONObject.parseObject(advanceMedicalRecord.getPrescriptionParam(), RecomParamVO.class);
                patientVO.setId(recomParamVO.getPatientId());
                patientVO.setUcUserId(recomParamVO.getUcPatientId());
                patientVO.setName(recomParamVO.getPatientName());
                patientVO.setAge(recomParamVO.getPatientAge());
                patientVO.setGender(recomParamVO.getPatientGender());
                patientVO.setAge(recomParamVO.getPatientAge());
                patientVO.setHeadUrl(bdAccompanyQueryRes.getHeadUrl());
                if (CollectionUtil.isNotEmpty(recomParamVO.getHealthProducts())) {
                    medicineInfoVOList.addAll(recomParamVO.getHealthProducts().stream().map(s -> {
                        PrescriptionBacklogInfoVO.MedicineInfoVO medicineInfoVO = PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                .skuId(s.getSkuId())
                                .skuCode(s.getSkuCode())
                                .skuName(s.getSkuName())
                                .quantity(BigDecimal.valueOf(s.getQuantity()))
                                .build();
                        medicineInfoVO.setSkuLabelInfoList(BeanUtil.copyToList(s.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class));
                        return medicineInfoVO;
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getWesternMedicines())) {
                    medicineInfoVOList.addAll(recomParamVO.getWesternMedicines().stream().map(s -> {
                        PrescriptionBacklogInfoVO.MedicineInfoVO medicineInfoVO = PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                .skuId(s.getSkuId())
                                .skuName(s.getProductName())
                                .quantity(BigDecimal.valueOf(s.getQuantity()))
                                .build();
                        medicineInfoVO.setSkuLabelInfoList(BeanUtil.copyToList(s.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class));
                        return medicineInfoVO;
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getAgreementPres())) {
                    medicineInfoVOList.addAll(recomParamVO.getAgreementPres().stream().map(s -> {
                        return PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                .skuCode(s.getPrescriptionSn())
                                .skuName(s.getPrescriptionName())
                                .quantity(BigDecimal.valueOf(s.getNum()))
                                .build();
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getRecommendPres())) {
                    recomParamVO.getRecommendPres().stream().forEach(s -> {
                        medicineInfoVOList.addAll(s.getItems().stream().map(item -> {
                            PrescriptionBacklogInfoVO.MedicineInfoVO medicineInfoVO = PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                    .skuId(item.getSkuId())
                                    .skuName(item.getProductName())
                                    .quantity(BigDecimal.valueOf(item.getQuantity()))
                                    .build();
                            medicineInfoVO.setSkuLabelInfoList(BeanUtil.copyToList(item.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class));
                            return medicineInfoVO;
                        }).collect(Collectors.toList()));
                    });
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getChineseDiagnosis())) {
                    diagnosisInfoVOList.addAll(recomParamVO.getChineseDiagnosis().stream().map(s -> {
                        return PrescriptionBacklogInfoVO.DiagnosisInfoVO.builder()
                                .diagnosisId(s.getId())
                                .diagnosisType(s.getDiagnosisType())
                                .diagnosisName(s.getName())
                                .build();
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getWesternDiagnosis())) {
                    diagnosisInfoVOList.addAll(recomParamVO.getWesternDiagnosis().stream().map(s -> {
                        return PrescriptionBacklogInfoVO.DiagnosisInfoVO.builder()
                                .diagnosisId(s.getId())
                                .diagnosisType(s.getDiagnosisType())
                                .diagnosisName(s.getName())
                                .build();
                    }).collect(Collectors.toList()));
                }
            } else if (ObjectUtil.equals(advanceMedicalRecord.getMedicalRecordType(), AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue())) {
                BdAccompanyQueryRes bdAccompanyQueryRes = accompanyQueryResMap.get(advanceMedicalRecord.getAccompanyPatientsRecordId());
                if (Objects.isNull(bdAccompanyQueryRes)) {
                    continue;
                }
                ChineseMedicinePrescriptionAddVO cmpVO = JSONObject.parseObject(advanceMedicalRecord.getPrescriptionParam(), ChineseMedicinePrescriptionAddVO.class);
                patientVO.setId(cmpVO.getPatientId());
                patientVO.setUcUserId(cmpVO.getUcPatientId());
                patientVO.setName(cmpVO.getPatientName());
                patientVO.setAge(cmpVO.getPatientAge());
                patientVO.setGender(cmpVO.getPatientGender());
                patientVO.setAge(cmpVO.getPatientAge());
                patientVO.setHeadUrl(bdAccompanyQueryRes.getHeadUrl());
                if (CollectionUtil.isNotEmpty(cmpVO.getMedicineDetails())) {
                    medicineInfoVOList.addAll(cmpVO.getMedicineDetails().stream().map(s -> {
                        return PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                .skuId(s.getId())
                                .skuCode(s.getCode())
                                .skuName(s.getName())
                                .quantity(BigDecimalUtil.mg2g(s.getDecoctionMilliGram()))
                                .build();
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(cmpVO.getDiagnoses())) {
                    diagnosisInfoVOList.addAll(cmpVO.getDiagnoses().stream().map(s -> {
                        return PrescriptionBacklogInfoVO.DiagnosisInfoVO.builder()
                                .diagnosisId(s.getId())
                                .diagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS)
                                .diagnosisName(s.getName())
                                .build();
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(cmpVO.getWesternDiagnoses())) {
                    diagnosisInfoVOList.addAll(cmpVO.getWesternDiagnoses().stream().map(s -> {
                        return PrescriptionBacklogInfoVO.DiagnosisInfoVO.builder()
                                .diagnosisId(s.getId())
                                .diagnosisType(DiagnosisConstant.DIAGNOSIS)
                                .diagnosisName(s.getName())
                                .build();
                    }).collect(Collectors.toList()));
                }
            } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
                // 量表测评预病历
                ScaleCenterResultVO scaleCenterResultVO = scaleCenterResultMap.get(advanceMedicalRecord.getScaleResultId());
                if (ObjectUtil.isNull(scaleCenterResultVO)) {
                    continue;
                }
                // 患者ID
                Long writingUserId = scaleCenterResultVO.getWritingUserId();
                PatientVO writingPatientVO = patientVOMap.get(writingUserId);
                if (ObjectUtil.isNull(writingPatientVO)) {
                    continue;
                }
                RecomParamVO recomParamVO = JSONObject.parseObject(advanceMedicalRecord.getPrescriptionParam(), RecomParamVO.class);
                patientVO.setId(recomParamVO.getPatientId());
                patientVO.setUcUserId(recomParamVO.getUcPatientId());
                patientVO.setName(recomParamVO.getPatientName());
                patientVO.setAge(recomParamVO.getPatientAge());
                patientVO.setGender(recomParamVO.getPatientGender());
                patientVO.setHeadUrl(writingPatientVO.getHeadUrl());
                if (CollectionUtil.isNotEmpty(recomParamVO.getHealthProducts())) {
                    medicineInfoVOList.addAll(recomParamVO.getHealthProducts().stream().map(s -> {
                        PrescriptionBacklogInfoVO.MedicineInfoVO medicineInfoVO = PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                .skuId(s.getSkuId())
                                .skuCode(s.getSkuCode())
                                .skuName(s.getSkuName())
                                .quantity(BigDecimal.valueOf(s.getQuantity()))
                                .build();
                        medicineInfoVO.setSkuLabelInfoList(BeanUtil.copyToList(s.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class));
                        return medicineInfoVO;
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getWesternMedicines())) {
                    medicineInfoVOList.addAll(recomParamVO.getWesternMedicines().stream().map(s -> {
                        PrescriptionBacklogInfoVO.MedicineInfoVO medicineInfoVO = PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                .skuId(s.getSkuId())
                                .skuName(s.getProductName())
                                .quantity(BigDecimal.valueOf(s.getQuantity()))
                                .build();
                        medicineInfoVO.setSkuLabelInfoList(BeanUtil.copyToList(s.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class));
                        return medicineInfoVO;
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getAgreementPres())) {
                    medicineInfoVOList.addAll(recomParamVO.getAgreementPres().stream().map(s -> {
                        return PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                .skuCode(s.getPrescriptionSn())
                                .skuName(s.getPrescriptionName())
                                .quantity(BigDecimal.valueOf(s.getNum()))
                                .build();
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getRecommendPres())) {
                    recomParamVO.getRecommendPres().stream().forEach(s -> {
                        medicineInfoVOList.addAll(s.getItems().stream().map(item -> {
                            PrescriptionBacklogInfoVO.MedicineInfoVO medicineInfoVO = PrescriptionBacklogInfoVO.MedicineInfoVO.builder()
                                    .skuId(item.getSkuId())
                                    .skuName(item.getProductName())
                                    .quantity(BigDecimal.valueOf(item.getQuantity()))
                                    .build();
                            medicineInfoVO.setSkuLabelInfoList(BeanUtil.copyToList(item.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class));
                            return medicineInfoVO;
                        }).collect(Collectors.toList()));
                    });
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getChineseDiagnosis())) {
                    diagnosisInfoVOList.addAll(recomParamVO.getChineseDiagnosis().stream().map(s -> {
                        return PrescriptionBacklogInfoVO.DiagnosisInfoVO.builder()
                                .diagnosisId(s.getId())
                                .diagnosisType(s.getDiagnosisType())
                                .diagnosisName(s.getName())
                                .build();
                    }).collect(Collectors.toList()));
                }
                if (CollectionUtil.isNotEmpty(recomParamVO.getWesternDiagnosis())) {
                    diagnosisInfoVOList.addAll(recomParamVO.getWesternDiagnosis().stream().map(s -> {
                        return PrescriptionBacklogInfoVO.DiagnosisInfoVO.builder()
                                .diagnosisId(s.getId())
                                .diagnosisType(s.getDiagnosisType())
                                .diagnosisName(s.getName())
                                .build();
                    }).collect(Collectors.toList()));
                }
            }
            PrescriptionBacklogInfoVO prescriptionBacklogInfoVO = PrescriptionBacklogInfoVO.builder()
                    .patientId(patientVO.getId())
                    .patientUcId(patientVO.getUcUserId())
                    .patientHeadUrl(StrUtil.isEmpty(patientVO.getHeadUrl()) ? defaultHeadUrl : patientVO.getHeadUrl())
                    .patientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName())
                    .patientAge(patientVO.getAge())
                    .patientGender(patientVO.getGender())
                    .businessType(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())
                    .prescriptionType(advanceMedicalRecord.getMedicalRecordType())
                    .businessId(backlogVO.getBusinessId())
                    .backlogStatus(backlogVO.getBacklogStatus())
                    .diagnosisInfoVOList(diagnosisInfoVOList)
                    .medicineInfoVOList(medicineInfoVOList)
                    .createTime(backlogVO.getCreatedAt())
                    .expiredRemainSeconds(getExpiredRemainSeconds(backlogVO.getExpiredTime()))
                    .build();
            prescriptionBacklogInfoVOList.add(prescriptionBacklogInfoVO);
        }
        return prescriptionBacklogInfoVOList;
    }

    /**
     * 根据过期时间返回剩余时间
     *
     * @param expiredTime 过期时间
     * @return 秒
     */
    public Long getExpiredRemainSeconds(Date expiredTime) {
        return (expiredTime.getTime() - new Date().getTime()) / 1000;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommunicatePatientsResponse communicatePatients(CommunicatePatientsRequest request) {
        log.info("getCommunicatePatients request: {}", request);
        Long ucDoctorId = UserUtil.getUserId();

        // 处理就诊人
        Long patientProfileId = recomUtil.getPatientProfileId(ucDoctorId, null, request.getPatientUcId());

        Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(ucDoctorId, request.getPatientUcId(), ConsultSourceEnum.PATIENT_AUTO_RENEWAL.getValue(), patientProfileId);
        log.info("consultIdForXuFang: {}", consultIdForXuFang);
        GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(ucDoctorId, StrUtil.toString(request.getPatientUcId()), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
        Ensure.that(groupBaseInfoVO).isNotNull().orThrowBusinessException("群组信息不存在");
        //更新续方信息
        //医生点击完成待办、一键开方/调整处方都会完成待办
        //更新状态为医患正在沟通并保存问诊id
        MedicationRequire medicationRequire = medicationRequireDao.get(request.getBusinessId());
        Ensure.that(medicationRequire).isNotNull().orThrowBusinessException("续方信息不存在");
        //获取库存
        Boolean inventoryNotEnoughFlag = getInventoryNotEnoughFlag(medicationRequire);
        //如果状态为0,2,4才能更新
        List<Integer> status = Lists.newArrayList(MedicationRequireApplySubStatusEnum.MANUAL_WAIT.getValue(), MedicationRequireApplySubStatusEnum.AUTO_FAIL_STOCK_NOT_ENOUGH.getValue(), MedicationRequireApplySubStatusEnum.COMMUNICATING.getValue());
        if (!status.contains(medicationRequire.getApplySubStatus())) {
            return CommunicatePatientsResponse.builder().consultId(consultIdForXuFang).inventoryNotEnoughFlag(inventoryNotEnoughFlag).groupId(groupBaseInfoVO.getGroupId()).build();
        }
        medicationRequire.setConsultId(consultIdForXuFang);
        medicationRequire.setApplySubStatus(MedicationRequireApplySubStatusEnum.COMMUNICATING.getValue());
        medicationRequire.setChangedAt(new Date());
        medicationRequireDao.update(medicationRequire);
        return CommunicatePatientsResponse.builder().consultId(consultIdForXuFang).inventoryNotEnoughFlag(inventoryNotEnoughFlag).groupId(groupBaseInfoVO.getGroupId()).build();
    }

    private Boolean getInventoryNotEnoughFlag(MedicationRequire medicationRequire) {
        List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.listByParentSn(medicationRequire.getParentInstanceSn());
        List<PrescriptionInstanceRelation> chineseInstances = instanceRelations.stream()
                .filter(i -> ObjectUtil.equal(i.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && ObjectUtil.equal(i.getInstanceBusinessType(), 0))
                .collect(Collectors.toList());
        List<PrescriptionInstanceRelation> agreementInstances = instanceRelations.stream()
                .filter(pr -> PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(pr.getInstanceType()) && pr.getInstanceBusinessType() == 1)
                .collect(Collectors.toList());
        AtomicReference<Integer> chinesePostsNum = new AtomicReference<>(0);
        if (CollUtil.isNotEmpty(chineseInstances)){
            Set<String> serialNumbers = chineseInstances.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
            List<MedicationRecom> medicationRecoms = drMedicationRecomService.getBySerialNumbers(serialNumbers);
            medicationRecoms.stream().findFirst().ifPresent(i -> {
                chinesePostsNum.set(i.getPostsNum());
            });
        }
        AtomicReference<Integer> agreementsPostsNum = new AtomicReference<>(0);
        if (CollUtil.isNotEmpty(agreementInstances)){
            Set<String> serialNumbers = agreementInstances.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
            List<MedicationRecom> medicationRecoms = drMedicationRecomService.getBySerialNumbers(serialNumbers);
            medicationRecoms.stream().findFirst().ifPresent(i -> {
                agreementsPostsNum.set(i.getPostsNum());
            });
        }

        List<MedicationRequireDetail> medicationRequireDetails = medicationRequireDetailDao.getDetailsByRequireId(medicationRequire.getId());
        List<RequireMedicineStockDTO> stockDTOList = medicationRequireDetails.stream()
                .map(m -> {
                            RequireMedicineStockDTO requireMedicineStockDTO = new RequireMedicineStockDTO();
                            requireMedicineStockDTO.setDoctorId(medicationRequire.getDoctorId());
                            requireMedicineStockDTO.setUcDoctorId(medicationRequire.getUcDoctorId());
                            requireMedicineStockDTO.setMedicineName(m.getName());
                            requireMedicineStockDTO.setSkuCode(m.getSkuCode());
                            if (m.getProductType() == 2) {
                                //中药
                                requireMedicineStockDTO.setMedicineType(2);
                                requireMedicineStockDTO.setQuantity(new BigDecimal(m.getQuantity()).multiply(new BigDecimal(chinesePostsNum.get())));
                                requireMedicineStockDTO.setSkuId(m.getSkuId());
                            } else if (m.getProductType() == 7) {
                                //协定方
                                requireMedicineStockDTO.setMedicineType(3);
                                requireMedicineStockDTO.setQuantity(new BigDecimal(m.getQuantity()));
                                requireMedicineStockDTO.setAgreementPostsNum(agreementsPostsNum.get());
                            } else {
                                //西药/健康用品
                                requireMedicineStockDTO.setMedicineType(1);
                                requireMedicineStockDTO.setQuantity(new BigDecimal(m.getQuantity()));
                                requireMedicineStockDTO.setSkuId(m.getSkuId());
                            }
                            return requireMedicineStockDTO;
                        }
                ).collect(Collectors.toList());

        List<RequireMedicineStockDTO> notStockList = medicationRequireService.getRequireMedicineStockDTOS(stockDTOList);
        if (CollUtil.isNotEmpty(notStockList)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeBacklog(CompleteBackLogRequest request) {
        log.info("completeBacklog request: {}", request);
        Ensure.that(request.getRequireId()).isNotNull().orThrowBusinessException("续方id不能为空");

        //更新续方状态
        MedicationRequire medicationRequire = medicationRequireDao.get(request.getRequireId());
        Ensure.that(medicationRequire).isNotNull().orThrowBusinessException("续方信息不存在");
        medicationRequire.setApplyStatus(MedicationRequireApplyStatusEnum.ALREADY_RENEWED.getValue());
        medicationRequire.setApplySubStatus(MedicationRequireApplySubStatusEnum.COMMUNICATING_FINISH.getValue());
        medicationRequire.setChangedAt(new Date());
        medicationRequireDao.update(medicationRequire);

        try {
            log.info("医生点击已开方 完成续方工单 requireId:{}", medicationRequire.getId());
            adAssistantFeignClient.completeWorkerOrderByRequireMedicationId(medicationRequire.getId());
        } catch (Exception e) {
            log.error("医生点击已开方 完成续方工单失败 requireId:{} e:", medicationRequire.getId(), e);
        }

        //关闭续方待办
        backlogHandler.closePatientApplyXuFangBacklog(request.getRequireId());
    }

    @Override
    public List<String> quickReply() {
        if (CollUtil.isEmpty(quickReplyList)){
            return Lists.newArrayList();
        }
        return quickReplyList;
    }
}
