package com.naiterui.ehp.bs.recommend.service.combination.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.SortRuleDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.request.combination.*;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.response.prescription.OperationPrescriptionFailResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.SortRuleUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.combination.*;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.prescription.ProtocolPrescriptionVO;
import com.drstrong.health.common.vo.recom.*;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.drstrong.health.product.model.dto.product.GenerateCombinedProductCodeDTO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.dto.product.PackageInfoVO;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.drstrong.health.product.model.entity.product.PmsStoreSkuDiagnosis;
import com.drstrong.health.product.model.enums.ProductDiagnosisTypeEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.PackageDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.SimpleSearchProductListRequest;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.enums.ActivityProjectStatusEnum;
import com.drstrong.health.user.enums.AgencyEnum;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.ware.enums.SkuStatusEnum;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.ChineseDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecommendationRelation;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionDetailEntity;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionDiagnosisEntity;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationSnapshotPrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.*;
import com.naiterui.ehp.bs.recommend.constant.CombinationPrescriptionConstant;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.dao.IChineseDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dto.CombinationMedicineSetDTO;
import com.naiterui.ehp.bs.recommend.dto.CombinationPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.RepairCombinationDataDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.PrescriptionRecommendHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendationRelationMapper;
import com.naiterui.ehp.bs.recommend.mapper.combination.CombinationPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.UcUserFacadePlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.combination.*;
import com.naiterui.ehp.bs.recommend.service.prescription.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.util.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author Zan
 * @Create 2024/12/31 11:05
 * @ClassName: CombinationPrescriptionServiceImpl
 * @Description : 组合方主表ServiceImpl
 */
@Service
@Slf4j
public class CombinationPrescriptionServiceImpl extends ServiceImpl<CombinationPrescriptionMapper, CombinationPrescriptionEntity> implements ICombinationPrescriptionService {

    @Resource
    private ICombinationPrescriptionDetailService combinationPrescriptionDetailService;

    @Resource
    private ICombinationPrescriptionDiagnosisService combinationPrescriptionDiagnosisService;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private PrescriptionOperationLogService prescriptionOperationLogService;

    @Resource
    private IChinesePrescriptionInfoService chinesePrescriptionInfoService;

    @Resource
    private IDrDiagnosisService drDiagnosisService;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private CombinationPrescriptionMapper combinationPrescriptionMapper;

    @Resource
    private PrescriptionRecommendationRelationMapper prescriptionRecommendationRelationMapper;

    @Resource
    private IPrescriptionRecommendationRelationService prescriptionRecommendationRelationService;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private PrescriptionRecommendHandler prescriptionRecommendHandler;

    @Resource
    private AdsHuihuiEffectResultStatService adsHuihuiEffectResultStatService;

    @Resource
    private IPrescriptionRecomDetailService prescriptionRecomDetailService;

    @Resource
    private IPrescriptionRecomDiagnosisService prescriptionRecomDiagnosisService;

    @Resource
    private ICombinationSnapshotPrescriptionService combinationSnapshotPrescriptionService;

    @Resource
    private IChineseDiagnosisDao chineseDiagnosisDao;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private ICombinationPrescriptionCategoryService combinationPrescriptionCategoryService;

    @Resource
    private IDrDiagnosisService diagnosisService;

    @Value("${combination.prescription.recommend.show:true}")
    private Boolean combinationPrescriptionRecommendShow;

    @Value("${combination.prescription.enable.limit:true}")
    private Boolean combinationPrescriptionEnableLimit;

    @Value("${combination.prescription.limit.count:3}")
    private Integer combinationPrescriptionLimitCount;

    @Value("${combination.prescription.cms.limit.count:500}")
    private Integer combinationPrescriptionCMSLimitCount;

    @Value("${combination.recommended.sort.rule.v2}")
    private String sortRuleList;

    @Value("${combination.recommend.display.part.one:true}")
    private Boolean combinationRecommendDisplayPartOne;

    @Value("${combination.prescription.part.one.list}")
    private String combinationPrescriptionPartOneList;

    @Value("${aggreement.dispensing.granules.icon}")
    private String aggreementDispensingGranulesIcon;

    @Value("${aggreement.pills.icon}")
    private String aggreementPillsIcon;

    @Value("${aggreement.pulvis.icon}")
    private String aggreementPulvisIcon;

    @Value("#{'${protocol.diagnosis.special.list:}'.split(',')}")
    private List<String> protocolDiagnosisSpecialList;

    @Value("#{'${protocol.syndrome.special.list:}'.split(',')}")
    private List<String> protocolSyndromeSpecialList;

    @Value("${bs.recommend.deduplicate.project.sort:{\"2\": 200, \"3\": 100}}")
    private String deduplicateProjectSort;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateCombinationPrescription(SaveOrUpdateCombinationRequest request) {
        log.info("批量/单次 保存/修改组合方 saveOrUpdateCombinationPrescription request:{}", request);
        Long loginUserId = request.getOperatorUcId();
        Date date = new Date();
        // 保存or修改组合方(批量)
        checkSaveOrUpdateCombinationPrescription(request);
        Integer agencyId = request.getAgencyId();
        List<DiagnosisVO> diagnosisList = request.getDiagnosisList();
        List<CombinationPrescriptionVO> combinationPrescriptionList = request.getCombinationPrescriptionList();
        List<Long> combinationIdList = combinationPrescriptionList.stream().filter(c -> ObjectUtil.isNotEmpty(c.getCombinationId())).map(CombinationPrescriptionVO::getCombinationId).distinct().collect(Collectors.toList());
        Map<Long, CombinationPrescriptionEntity> map = new HashMap<>();
        if (CollectionUtils.isNotEmpty(combinationIdList)) {
            List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = this.listByIds(combinationIdList);
            map = combinationPrescriptionEntityList.stream().collect(Collectors.toMap(CombinationPrescriptionEntity::getId, dto -> dto, (v1, v2) -> v1));
        }
        for (CombinationPrescriptionVO combinationPrescription : combinationPrescriptionList) {
            Boolean saveOrUpdateFlag = Boolean.FALSE;
            CombinationPrescriptionEntity combinationPrescriptionEntity = new CombinationPrescriptionEntity();
            combinationPrescriptionEntity.setAgencyId(agencyId);
            List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntityList = new ArrayList<>();
            List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisEntityList = new ArrayList<>();
            if (ObjectUtil.isNotEmpty(combinationPrescription.getCombinationId())) {
                CombinationPrescriptionEntity entity = map.get(combinationPrescription.getCombinationId());
                if (ObjectUtil.isNotEmpty(entity)) {
                    BeanUtils.copyProperties(entity, combinationPrescriptionEntity);
                } else {
                    combinationPrescriptionEntity.setId(combinationPrescription.getCombinationId());
                }
                combinationPrescriptionEntity.setChangedAt(date);
                combinationPrescriptionEntity.setChangedBy(loginUserId);
            } else {
                // 新增
                GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder()
                        .code(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getCode()).date(DateUtil.getCurrentDate()).build();
                List<GenerateCombinedProductCodeDTO> productCodeDTOS = productFeignPlus.generateCombinedProductCode(Collections.singletonList(codeDTO));
                String combinationSn = productCodeDTOS.stream().findFirst().get().getSn();
                combinationPrescriptionEntity.setCreatedAt(date);
                combinationPrescriptionEntity.setChangedAt(date);
                combinationPrescriptionEntity.setCreatedBy(loginUserId);
                combinationPrescriptionEntity.setChangedBy(loginUserId);
                combinationPrescriptionEntity.setCombinationSn(combinationSn);
                if (ObjectUtil.notEqual(BuildStatusEnum.AUTOMATIC_OPERATION.getValue(), combinationPrescriptionEntity.getBuildStatus())) {
                    combinationPrescriptionEntity.setBuildStatus(BuildStatusEnum.MANUAL_OPERATION.getValue());
                }
                saveOrUpdateFlag = Boolean.TRUE;
            }
            combinationPrescriptionEntity.setCombinationPrescriptionName(combinationPrescription.getCombinationPrescriptionName());
            combinationPrescriptionEntity.setSuggestWeight(combinationPrescription.getSort());
            combinationPrescriptionEntity.setSingleTreatmentDays(combinationPrescription.getSingleTreatmentDays());
            combinationPrescriptionEntity.setRecommendedMinTreatments(combinationPrescription.getRecommendedMinTreatments());
            // 如果修改为null，那么要变成0，变回原来的
            if (ObjectUtil.isEmpty(combinationPrescription.getRecommendedMaxTreatments())) {
                combinationPrescriptionEntity.setRecommendedMaxTreatments(0);
            } else {
                combinationPrescriptionEntity.setRecommendedMaxTreatments(combinationPrescription.getRecommendedMaxTreatments());
            }
            List<CombinationMedicationVO> combinationMedicationList = combinationPrescription.getCombinationMedicationList();
            List<Integer> newMedicationTypes = combinationMedicationList.stream()
                    .collect(Collectors.groupingBy(CombinationMedicationVO::getMedicationType))
                    .keySet().stream()
                    .map(medicationType -> CombinationPrescriptionTypeEnum.convertToCombinationPrescriptionTypeEnum(medicationType).getCode())
                    .distinct()
                    .collect(Collectors.toList());

            combinationPrescriptionEntity.setCombinationType(newMedicationTypes); // [1, 4, 5] json格式
            // 组合方主表
            this.saveOrUpdate(combinationPrescriptionEntity); // 为了获取组合方ID来批量插入诊断和明细
            Long combinationPrescriptionId = combinationPrescriptionEntity.getId();

            // 明细信息
            combinationMedicationList.forEach(combinationMedicationVO -> {
                CombinationPrescriptionDetailEntity combinationPrescriptionDetailEntity = new CombinationPrescriptionDetailEntity();
                combinationPrescriptionDetailEntity.setCreatedBy(loginUserId);
                combinationPrescriptionDetailEntity.setCombinationId(combinationPrescriptionId);
                combinationPrescriptionDetailEntity.setAgencyId(agencyId);
                combinationPrescriptionDetailEntity.setMedicineType(combinationMedicationVO.getMedicationType());
                combinationPrescriptionDetailEntity.setMedicineCode(combinationMedicationVO.getMedicationCode());
                combinationPrescriptionDetailEntity.setMedicineNum(combinationMedicationVO.getMedicationNum());
                // 协定方
                CombinationUsageDosageVO combinationUsageDosageVO = new CombinationUsageDosageVO();
                combinationUsageDosageVO.setUsageDosage(ObjectUtil.isEmpty(combinationMedicationVO.getUsageDosage()) ? null : combinationMedicationVO.getUsageDosage());
                combinationUsageDosageVO.setMedicineUsageDetail(ObjectUtil.isEmpty(combinationMedicationVO.getMedicineUsageDetail()) ? null : combinationMedicationVO.getMedicineUsageDetail());
                combinationUsageDosageVO.setUsageInfo(StrUtil.isEmpty(combinationMedicationVO.getUsageInfo()) ? null : combinationMedicationVO.getUsageInfo());
                combinationPrescriptionDetailEntity.setUsageDosage(combinationUsageDosageVO);
                combinationPrescriptionDetailEntityList.add(combinationPrescriptionDetailEntity);
            });
            List<CombinationPrescriptionDetailEntity> detailList = combinationPrescriptionDetailService.list(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery().eq(CombinationPrescriptionDetailEntity::getCombinationId, combinationPrescriptionId));
            List<Long> combinationPrescriptionDetailIdList = detailList.stream().map(CombinationPrescriptionDetailEntity::getId).collect(Collectors.toList());
            combinationPrescriptionDetailService.removeByIds(combinationPrescriptionDetailIdList);
            combinationPrescriptionDetailService.saveBatch(combinationPrescriptionDetailEntityList);

            // 诊断信息
            diagnosisList.forEach(diagnosisVO -> {
                CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosisEntity = new CombinationPrescriptionDiagnosisEntity();
                combinationPrescriptionDiagnosisEntity.setCombinationId(combinationPrescriptionId);
                combinationPrescriptionDiagnosisEntity.setDiagnosisType(diagnosisVO.getDiagnosisType());
                combinationPrescriptionDiagnosisEntity.setDiagnosisId(diagnosisVO.getId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisName(diagnosisVO.getName());
                combinationPrescriptionDiagnosisEntity.setCreatedBy(loginUserId);
                combinationPrescriptionDiagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
            });
            // 先将这个推荐方下的所有诊断delFlag置为1，然后再插入
            List<CombinationPrescriptionDiagnosisEntity> list = combinationPrescriptionDiagnosisService.list(Wrappers.<CombinationPrescriptionDiagnosisEntity>lambdaQuery().eq(CombinationPrescriptionDiagnosisEntity::getCombinationId, combinationPrescriptionId));
            List<Long> combinationPrescriptionDiagnosisIds = list.stream().map(CombinationPrescriptionDiagnosisEntity::getId).collect(Collectors.toList());
            combinationPrescriptionDiagnosisService.removeByIds(combinationPrescriptionDiagnosisIds);
            combinationPrescriptionDiagnosisService.saveBatch(combinationPrescriptionDiagnosisEntityList);

            //协定方快照
            saveSnapshot(combinationPrescriptionEntity, detailList, combinationPrescriptionDetailEntityList, combinationPrescriptionDiagnosisEntityList);

            // 保存操作日志
            if (saveOrUpdateFlag) {
                // 新增
                addCombinationOperationLog(OperateLogTypeEnum.INSERT.getCode(), String.valueOf(combinationPrescriptionId), request.getOperatorUcName());
            } else {
                // 修改
                addCombinationOperationLog(OperateLogTypeEnum.UPDATE.getCode(), String.valueOf(combinationPrescriptionId), request.getOperatorUcName());
            }
        }
    }

    /**
     * 协定方快照保存
     *  1.不是首次快照,则比较数量是否变化
     *  2.是首次快照,直接插入
     * @param combinationPrescriptionEntity
     * @param beforeDetailList
     * @param afterDetailList
     * @param diagnosisEntityList
     */
    private void saveSnapshot(CombinationPrescriptionEntity combinationPrescriptionEntity,
                               List<CombinationPrescriptionDetailEntity> beforeDetailList, List<CombinationPrescriptionDetailEntity> afterDetailList,
                               List<CombinationPrescriptionDiagnosisEntity> diagnosisEntityList) {
        CombinationSnapshotPrescriptionEntity beforeCombinationSnapshotPrescriptionEntity = combinationSnapshotPrescriptionService.getBaseMapper().selectOne(new LambdaQueryWrapper<CombinationSnapshotPrescriptionEntity>()
                .eq(CombinationSnapshotPrescriptionEntity::getCombinationSn, combinationPrescriptionEntity.getCombinationSn())
                .eq(CombinationSnapshotPrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByAsc(CombinationSnapshotPrescriptionEntity::getId)
                .last("limit 1"));
        Boolean saveFlag = Boolean.FALSE;
        Date date = new Date();
        CombinationSnapshotPrescriptionEntity combinationSnapshotPrescriptionEntity = new CombinationSnapshotPrescriptionEntity();
        if (Objects.nonNull(beforeCombinationSnapshotPrescriptionEntity)) {
            Map<String, CombinationPrescriptionDetailEntity> beforeDetailMap = beforeDetailList.stream().collect(Collectors.toMap(CombinationPrescriptionDetailEntity::getMedicineCode, Function.identity()));
            for (CombinationPrescriptionDetailEntity detailEntity : afterDetailList) {
                CombinationPrescriptionDetailEntity entity = beforeDetailMap.get(detailEntity.getMedicineCode());
                if (Objects.nonNull(entity) && !entity.getMedicineNum().equals(detailEntity.getMedicineNum())) {
                    saveFlag = Boolean.TRUE;
                    break;
                }
            }
            if (saveFlag) {
                beforeCombinationSnapshotPrescriptionEntity.setEndTime(date);
                beforeCombinationSnapshotPrescriptionEntity.setChangedAt(date);
                combinationSnapshotPrescriptionService.updateById(beforeCombinationSnapshotPrescriptionEntity);
            }
        } else {
            saveFlag = Boolean.TRUE;
        }
        if (saveFlag) {
            BeanUtils.copyProperties(combinationPrescriptionEntity, combinationSnapshotPrescriptionEntity, CombinationSnapshotPrescriptionEntity.class);
            combinationSnapshotPrescriptionEntity.setDetailInfo(JSON.toJSONString(afterDetailList));
            combinationSnapshotPrescriptionEntity.setDiagnosisInfo(JSON.toJSONString(diagnosisEntityList));
            combinationSnapshotPrescriptionEntity.setCreatedAt(date);
            combinationSnapshotPrescriptionEntity.setChangedAt(date);
            combinationSnapshotPrescriptionEntity.setStartTime(date);
            combinationSnapshotPrescriptionEntity.setEndTime(java.sql.Date.valueOf(LocalDate.now().plusYears(100)));
            combinationSnapshotPrescriptionService.save(combinationSnapshotPrescriptionEntity);
        }
    }

    /**
     * 新增入库判断子类型是医生自研/科室合作/平台协定方
     */
    private static RecommendPrescriptionBussinessTypeEnum getRecommendPrescriptionBussinessTypeEnum(PrescriptionVO prescriptionVO, Long loginUserId, RecommendPrescriptionBussinessTypeEnum recommendPrescriptionBussinessTypeEnum) {
        if (ObjectUtil.isNotEmpty(prescriptionVO)) {
            // 首先得是合作（下面有自研和科室）
            if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), prescriptionVO.getSourceType())) {
                // 判断自研和科室
                if (ObjectUtil.notEqual(prescriptionVO.getSourceUcId(), 0L) && ObjectUtil.equals(prescriptionVO.getSourceUcId(), loginUserId)) {
                    // 自研
                    recommendPrescriptionBussinessTypeEnum = RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION;
                } else if (CollectionUtil.isNotEmpty(prescriptionVO.getSelfRecommendDoctorIds())
                        && prescriptionVO.getSelfRecommendDoctorIds().contains(loginUserId)
                        && ObjectUtil.notEqual(recommendPrescriptionBussinessTypeEnum, RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION)) {
                    // 科室
                    recommendPrescriptionBussinessTypeEnum = RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION;
                }
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.PLATFORM.getValue(), prescriptionVO.getSourceType())
                    && ObjectUtil.notEqual(recommendPrescriptionBussinessTypeEnum, RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION)
                    && ObjectUtil.notEqual(recommendPrescriptionBussinessTypeEnum, RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION)) {
                // 平台
                recommendPrescriptionBussinessTypeEnum = RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM;
            }
        }
        return recommendPrescriptionBussinessTypeEnum;
    }

    /**
     * 校验保存or修改组合方入参
     */
    private void checkSaveOrUpdateCombinationPrescription(SaveOrUpdateCombinationRequest request) {
        if (Objects.isNull(request)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "入参为空");
        }
        // 互联网医院
        if (Objects.isNull(request.getAgencyId())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "互联网医院ID为空");
        }
        // 推荐诊断（最多1000个）/ 推荐中医证型（10个）
        if (Objects.isNull(request.getDiagnosisList())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐诊断为空");
        }
        List<DiagnosisVO> diagnosisList = request.getDiagnosisList();
        Map<Integer, List<DiagnosisVO>> map = diagnosisList.stream().collect(Collectors.groupingBy(DiagnosisVO::getDiagnosisType));
        if (Objects.nonNull(map.get(CombinationPrescriptionConstant.DIAGNOSIS)) && map.get(CombinationPrescriptionConstant.DIAGNOSIS).size() > CombinationPrescriptionConstant.MAX_DIAGNOSIS) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐诊断限1-1000个");
        }
        if (Objects.nonNull(map.get(CombinationPrescriptionConstant.CHINESE_DIAGNOSIS)) && map.get(CombinationPrescriptionConstant.CHINESE_DIAGNOSIS).size() > CombinationPrescriptionConstant.MAX_CHINESE_DIAGNOSIS) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "中医证型限1-10个");
        }
        List<CombinationPrescriptionVO> combinationPrescriptionList = request.getCombinationPrescriptionList();
        if (combinationPrescriptionList.size() > CombinationPrescriptionConstant.MAX_COMBINATION_PRESCRIPTION_SIZE) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "组合方最多添加20个");
        }
        List<String> combinationNameList = combinationPrescriptionList.stream().map(CombinationPrescriptionVO::getCombinationPrescriptionName).collect(Collectors.toList());
        // 推荐方名（20字符，不能重复，每一个都需要检测一下）
        for (String name : combinationNameList) {
            if (name.length() > CombinationPrescriptionConstant.MAX_NAME_LENGTH) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "推荐方名称限20个字符");
            }
        }
        // 判断一下这个名称是否有重复
        if (ObjectUtil.notEqual(new HashSet<>(combinationNameList).size(), combinationNameList.size())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐方名称重复");
        }
        List<CombinationPrescriptionEntity> list = this.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .in(CollUtil.isNotEmpty(combinationNameList), CombinationPrescriptionEntity::getCombinationPrescriptionName, combinationNameList)
                // 增加的所有都要去判断，修改才不去判断
                .ne(Objects.nonNull(combinationPrescriptionList.get(0).getCombinationId()), CombinationPrescriptionEntity::getId, combinationPrescriptionList.get(0).getCombinationId()));
        if (!list.isEmpty()) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐方名称重复");
        }
        // 修改（不进行校验）
        combinationPrescriptionList.forEach(combinationPrescription -> {
            // 排序值
            if (Objects.isNull(combinationPrescription.getSort())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "排序值为空");
            }
            Integer sort = combinationPrescription.getSort();
            if (sort < CombinationPrescriptionConstant.MIN_SORT || sort > CombinationPrescriptionConstant.MAX_SORT) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "排序值限1-100000000");
            }
            // 单疗程天数
            if (Objects.isNull(combinationPrescription.getSingleTreatmentDays())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "单疗程天数为空");
            }
            Integer singleTreatmentDays = combinationPrescription.getSingleTreatmentDays();
            if (singleTreatmentDays < CombinationPrescriptionConstant.MIN_SINGLE_TREATMENT_DAYS || singleTreatmentDays > CombinationPrescriptionConstant.MAX_SINGLE_TREATMENT_DAYS) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "单疗程天数限1-1000");
            }
            // 校验产品数量 <= 6
            List<CombinationMedicationVO> combinationMedicationList = combinationPrescription.getCombinationMedicationList();
            if (combinationMedicationList.size() > CombinationPrescriptionConstant.MAX_MEDICATION_SIZE) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "药品数量最多15个");
            }
            if (Objects.nonNull(combinationPrescription.getRecommendedMinTreatments())) {
                Integer recommendedMinTreatments = combinationPrescription.getRecommendedMinTreatments();
                // 推荐最小疗程数
                if (recommendedMinTreatments < CombinationPrescriptionConstant.MIN_RECOMMEND_TREATMENT || recommendedMinTreatments > CombinationPrescriptionConstant.MAX_RECOMMEND_TREATMENT) {
                    throw new BusinessException(BaseExceptionCodes.FAILED, "推荐疗程数限1-100");
                }
                // 推荐最大疗程数
                if (Objects.nonNull(combinationPrescription.getRecommendedMaxTreatments())) {
                    Integer recommendedMaxTreatments = combinationPrescription.getRecommendedMaxTreatments();
                    if (recommendedMaxTreatments < CombinationPrescriptionConstant.MIN_RECOMMEND_TREATMENT || recommendedMaxTreatments > CombinationPrescriptionConstant.MAX_RECOMMEND_TREATMENT) {
                        throw new BusinessException(BaseExceptionCodes.FAILED, "推荐疗程数限1-100");
                    }
                    if (recommendedMaxTreatments < recommendedMinTreatments) {
                        throw new BusinessException(BaseExceptionCodes.FAILED, "推荐最大疗程数要小于推荐最小疗程数");
                    }
                }
            }
        });
    }

    @Override
    public PageResult<CombinationPrescriptionInfoVO> queryCombinationPage(QueryCombinationPrescriptionRequest request) {
        log.info("分页查询组合方 queryCombinationPage request:{}", request);
        List<CombinationPrescriptionInfoVO> combinationPrescriptionInfoList = new ArrayList<>();
        Page<CombinationPrescriptionEntity> pageParam = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<CombinationPrescriptionEntity> combinationPrescriptionEntityIPage = combinationPrescriptionMapper.queryCombinationPage(pageParam, request);
        // 批量查明细和诊断
        List<CombinationPrescriptionEntity> list = combinationPrescriptionEntityIPage.getRecords();
        List<Long> ids = list.stream().map(CombinationPrescriptionEntity::getId).distinct().collect(Collectors.toList());
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationIds(ids);
        Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = combinationPrescriptionDiagnosisService.selectDetailToMapByCombinationIds(ids);
        // 批量查询所有的药品信息(拿出所有组合方下的药品编码code)
        Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap = detailMap.values().stream()
                .flatMap(List::stream) // 展开每个组合方下的药品列表
                .collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineType));
        // 除协定方的skuInfo信息(该组合方下的所有药品信息)
        Set<String> codes = medicationDetailMap.values().stream().flatMap(List::stream).map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toSet());
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).build());
        Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
        // 协定方信息
        List<String> prescriptionSns = medicationDetailMap.getOrDefault(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(),
                Lists.newArrayList()).stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).distinct().collect(Collectors.toList());
        List<PrescriptionEntity> prescriptionEntities = prescriptionService.selectBySnList(prescriptionSns);
        Map<String, PrescriptionEntity> prescriptionEntityMap = prescriptionEntities.stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, p -> p, (v1, v2) -> v1));
        // 批量查询信息
        for (CombinationPrescriptionEntity combinationPrescriptionEntity : list) {
            CombinationPrescriptionInfoVO combinationPrescriptionInfoVO = new CombinationPrescriptionInfoVO();
            combinationPrescriptionInfoVO.setId(combinationPrescriptionEntity.getId());
            combinationPrescriptionInfoVO.setCombinationSn(combinationPrescriptionEntity.getCombinationSn());
            combinationPrescriptionInfoVO.setSort(combinationPrescriptionEntity.getSuggestWeight());
            combinationPrescriptionInfoVO.setCombinationPrescriptionName(combinationPrescriptionEntity.getCombinationPrescriptionName());
            combinationPrescriptionInfoVO.setAgencyId(combinationPrescriptionEntity.getAgencyId());
            combinationPrescriptionInfoVO.setEfficientStatus(combinationPrescriptionEntity.getEfficientStatus());
            combinationPrescriptionInfoVO.setUseState(combinationPrescriptionEntity.getUseState());
            combinationPrescriptionInfoVO.setCreateAt(combinationPrescriptionEntity.getCreatedAt());
            combinationPrescriptionInfoVO.setContainsPrescription(Boolean.FALSE);
            combinationPrescriptionInfoVO.setSingleTreatmentDays(combinationPrescriptionEntity.getSingleTreatmentDays());
            combinationPrescriptionInfoVO.setRecommendedMinTreatments(combinationPrescriptionEntity.getRecommendedMinTreatments());
            combinationPrescriptionInfoVO.setRecommendedMaxTreatments(combinationPrescriptionEntity.getRecommendedMaxTreatments());

            List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(combinationPrescriptionEntity.getId());
            List<CombinationMedicationVO> combinationMedicationVOList = new ArrayList<>();
            List<Integer> sourceTypeList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDetailList)) {
                for (CombinationPrescriptionDetailEntity combinationPrescriptionDetail : combinationPrescriptionDetailList) {
                    CombinationMedicationVO combinationMedicationVO = new CombinationMedicationVO();
                    if (Objects.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), combinationPrescriptionDetail.getMedicineType())) {
                        // 协定方
                        combinationPrescriptionInfoVO.setContainsPrescription(Boolean.TRUE);
                        PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (Objects.nonNull(prescriptionEntity)) {
                            combinationMedicationVO.setMedicationName(prescriptionEntity.getPrescriptionName());
                            sourceTypeList.add(prescriptionEntity.getSourceType());
                        }
                    } else {
                        List<MedicineDetailInfoVO> skuInfoVOS = skuInfoVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                            MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0); // 信息都一致，数量不同
                            combinationMedicationVO.setMedicationName(skuInfoVO.getSkuName());
                        }
                    }
                    combinationMedicationVO.setMedicationType(combinationPrescriptionDetail.getMedicineType());
                    combinationMedicationVO.setMedicationCode(combinationPrescriptionDetail.getMedicineCode());
                    combinationMedicationVO.setMedicationNum(combinationPrescriptionDetail.getMedicineNum());
                    CombinationUsageDosageVO usageDosage = combinationPrescriptionDetail.getUsageDosage();
                    if (Objects.nonNull(usageDosage)) {
                        combinationMedicationVO.setUsageDosage(usageDosage.getUsageDosage());
                        combinationMedicationVO.setMedicineUsageDetail(usageDosage.getMedicineUsageDetail());
                        combinationMedicationVO.setUsageInfo(usageDosage.getUsageInfo());
                    }
                    combinationMedicationVOList.add(combinationMedicationVO);
                }
            }
            // 只有协定方类型展示(不包含逗号，包含7)
            if ((!combinationPrescriptionEntity.getCombinationType().toString().contains(",") && combinationPrescriptionEntity.getCombinationType().toString().contains(CombinationPrescriptionTypeEnum.PROTOCOL_PRESCRIPTION.getCode().toString()))
                    && CollectionUtil.isNotEmpty(sourceTypeList) && sourceTypeList.size() == 1) {
                combinationPrescriptionInfoVO.setSourceType(sourceTypeList.get(0));
            }
            combinationPrescriptionInfoVO.setCombinationMedicationList(combinationMedicationVOList);
            // 由于list解析有问题，直接判断有无逗号即可判断是否有多个
            List<Integer> combinationType = combinationPrescriptionEntity.getCombinationType();
            if (CollectionUtil.isNotEmpty(combinationType) && combinationType.toString().contains(",")) {
                combinationPrescriptionInfoVO.setCombinationType(CombinationPrescriptionTypeEnum.UNION_USE_DRUG.getCode());
            } else {
                combinationPrescriptionInfoVO.setCombinationType(CombinationPrescriptionTypeEnum.getCodeFromString(combinationType.toString()));
            }
            List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
            List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList = diagnosisMap.get(combinationPrescriptionEntity.getId());
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDiagnosisList)) {
                combinationPrescriptionDiagnosisList.forEach(combinationPrescriptionDiagnosis -> {
                    DiagnosisVO diagnosisVO = new DiagnosisVO();
                    diagnosisVO.setId(combinationPrescriptionDiagnosis.getDiagnosisId());
                    diagnosisVO.setName(combinationPrescriptionDiagnosis.getDiagnosisName());
                    diagnosisVO.setDiagnosisType(combinationPrescriptionDiagnosis.getDiagnosisType());
                    diagnosisVOList.add(diagnosisVO);
                });
            }
            combinationPrescriptionInfoVO.setDiagnosisList(diagnosisVOList);
            combinationPrescriptionInfoList.add(combinationPrescriptionInfoVO);
        }
        return new PageResult<>(combinationPrescriptionInfoList, (int) combinationPrescriptionEntityIPage.getTotal(), request.getPageSize(), request.getPageNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchOperationPrescriptionResponse deleteCombinationPrescription(DelCombinationRequest request) {
        log.info("单次/批量删除组合方 deleteCombinationPrescription, request:{}", request);
        BatchOperationPrescriptionResponse response = new BatchOperationPrescriptionResponse(0, 0);
        if (Objects.isNull(request) || (ObjectUtil.isNotEmpty(request) && CollectionUtil.isEmpty(request.getCombinationIds()))) {
            log.warn("组合方Id为空，不进行删除");
            return response;
        }
        List<Long> combinationIds = request.getCombinationIds();
        response.setTotal(combinationIds.size());
        // 查询组合方
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = this.listByIds(combinationIds);
        // 判断一下是否是不使用状态
        List<OperationPrescriptionFailResponse> failInfoList = new ArrayList<>();
        List<Long> idsToRemove = combinationPrescriptionEntityList.stream()
                .filter(entity -> {
                    if (ObjectUtil.equals(PrescriptionUseStateEnum.NOT_USED.getCode(), entity.getUseState())
                            || ObjectUtil.equals(PrescriptionUseStateEnum.NOT_USED_AUTOMATIC.getCode(), entity.getUseState())) {
                        return Boolean.TRUE;
                    }
                    OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                    failResponse.setId(entity.getId());
                    failResponse.setPresentationSn(entity.getCombinationSn());
                    failResponse.setName(entity.getCombinationPrescriptionName());
                    failResponse.setFailReason("当前推荐方正在使用中，无法删除");
                    failInfoList.add(failResponse);
                    return Boolean.FALSE;
                })
                .map(CombinationPrescriptionEntity::getId)
                .collect(Collectors.toList());
        // 执行删除操作(删除不使用的组合方)
        if (!idsToRemove.isEmpty()) {
            this.removeByIds(idsToRemove);
            // 该组合方下面的明细和诊断也都需要删除
            combinationPrescriptionDetailService.remove(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery().in(CombinationPrescriptionDetailEntity::getCombinationId, idsToRemove));
            combinationPrescriptionDiagnosisService.remove(Wrappers.<CombinationPrescriptionDiagnosisEntity>lambdaQuery().in(CombinationPrescriptionDiagnosisEntity::getCombinationId, idsToRemove));
            for (Long combinationId : idsToRemove) {
                addCombinationOperationLog(OperateLogTypeEnum.DELETE.getCode(), String.valueOf(combinationId), request.getOperatorUcName());
            }
            response.setSuccessCnt(idsToRemove.size());
        }
        response.setFailInfoList(failInfoList);
        return response;
    }

    @Override
    public CombinationPrescriptionDetailVO selectCombinationPrescriptionDetail(Long combinationId) {
        CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = new CombinationPrescriptionDetailVO();
        if (Objects.isNull(combinationId)) {
            log.info("查询组合方详情入参为空");
            return combinationPrescriptionDetailVO;
        }
        CombinationPrescriptionEntity combinationPrescriptionEntity = this.getById(combinationId);
        if (Objects.isNull(combinationPrescriptionEntity)) {
            log.info("查询组合方详情为空, combinationId:{}", combinationId);
            return combinationPrescriptionDetailVO;
        }
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationIds(Collections.singletonList(combinationId));
        Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = combinationPrescriptionDiagnosisService.selectDetailToMapByCombinationIds(Collections.singletonList(combinationId));
        // 批量查询所有的药品信息(拿出所有组合方下的药品编码code)
        Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap = detailMap.values().stream()
                .flatMap(List::stream) // 展开每个组合方下的药品列表
                .collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineType));
        // 除协定方的skuInfo信息(该组合方下的所有药品信息)
        Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap = getSkuInfoEntityMap(medicationDetailMap);
        // 协定方信息
        List<String> prescriptionSns = medicationDetailMap.getOrDefault(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(),
                Lists.newArrayList()).stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toList());
        Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryPrescriptionInfoMap(prescriptionSns);

        combinationPrescriptionDetailVO.setAgencyId(combinationPrescriptionEntity.getAgencyId());
        combinationPrescriptionDetailVO.setCombinationSn(combinationPrescriptionEntity.getCombinationSn());
        combinationPrescriptionDetailVO.setEfficientStatus(combinationPrescriptionEntity.getEfficientStatus());
        combinationPrescriptionDetailVO.setUseState(combinationPrescriptionEntity.getUseState());
        combinationPrescriptionDetailVO.setFrequency(combinationPrescriptionEntity.getFrequency());
        combinationPrescriptionDetailVO.setBuildStatus(combinationPrescriptionEntity.getBuildStatus());

        List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList = diagnosisMap.get(combinationPrescriptionEntity.getId());
        List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
        if (CollectionUtil.isEmpty(combinationPrescriptionDiagnosisList)) {
            log.warn("该推荐方没有诊断信息(异常数据), combinationId:{}", combinationId);
            return combinationPrescriptionDetailVO;
        }
        combinationPrescriptionDiagnosisList.forEach(combinationPrescriptionDiagnosis -> {
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            diagnosisVO.setId(combinationPrescriptionDiagnosis.getDiagnosisId());
            diagnosisVO.setName(combinationPrescriptionDiagnosis.getDiagnosisName());
            diagnosisVO.setDiagnosisType(combinationPrescriptionDiagnosis.getDiagnosisType());
            diagnosisVOList.add(diagnosisVO);
        });

        combinationPrescriptionDetailVO.setDiagnosisList(diagnosisVOList);
        combinationPrescriptionDetailVO.setCombinationId(combinationPrescriptionEntity.getId());
        combinationPrescriptionDetailVO.setCombinationPrescriptionName(combinationPrescriptionEntity.getCombinationPrescriptionName());
        combinationPrescriptionDetailVO.setSort(combinationPrescriptionEntity.getSuggestWeight());

        List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(combinationPrescriptionEntity.getId());
        if (CollectionUtil.isEmpty(combinationPrescriptionDetailList)) {
            log.warn("该推荐方没有药品信息(异常数据), combinationId:{}", combinationId);
            return combinationPrescriptionDetailVO;
        }
        Map<String, EffectiveRateVO> codeToEffectiveRateMap = new HashMap<>();
        try {
            List<String> codeList = combinationPrescriptionDetailList.stream()
                    .filter(c -> !Objects.equals(c.getMedicineType(), ProductTypeEnum.HEALTH.getCode()))
                    .map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toList());
            //获取有效率治愈率
            List<EffectiveRateVO> effectiveRateVOS = adsHuihuiEffectResultStatService.selectMedicineEffectiveRate(codeList);
            codeToEffectiveRateMap = effectiveRateVOS.stream().collect(Collectors.toMap(EffectiveRateVO::getBusinessCode, o -> o));
        } catch (Exception e) {
            log.error("获取有效率失败", e);
        }
        List<CombinationMedicationVO> combinationMedicationVOList = new ArrayList<>();
        for (CombinationPrescriptionDetailEntity combinationPrescriptionDetail : combinationPrescriptionDetailList) {
            CombinationMedicationVO combinationMedicationVO = new CombinationMedicationVO();
            if (Objects.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), combinationPrescriptionDetail.getMedicineType())) {
                // 协定方
                PrescriptionVO prescriptionVO = prescriptionVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                if (Objects.nonNull(prescriptionVO)) {
                    combinationMedicationVO.setMedicationName(prescriptionVO.getPrescriptionName());
                    combinationMedicationVO.setSourceType(prescriptionVO.getSourceType());
                    combinationMedicationVO.setSourceUcId(prescriptionVO.getSourceUcId());
                    // 合作类型展示
                    if ((ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), prescriptionVO.getSourceType()) || ObjectUtil.equals(PrescriptionSourceTypeEnum.PLATFORM.getValue(), prescriptionVO.getSourceType())) && ObjectUtil.isNotEmpty(prescriptionVO.getSourceUcId()) && ObjectUtil.notEqual(0L, prescriptionVO.getSourceUcId())) {
                        combinationMedicationVO.setSourceTypeDesc(PrescriptionSourceTypeEnum.getNameByCode(prescriptionVO.getSourceType()) + "（" + prescriptionVO.getSourceUcId() + "）");
                    } else {
                        combinationMedicationVO.setSourceTypeDesc(PrescriptionSourceTypeEnum.getNameByCode(prescriptionVO.getSourceType()));
                    }
                }
            } else {
                List<MedicineDetailInfoVO> skuInfoVOS = skuInfoVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                    MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0); // 信息都一致，数量不同
                    combinationMedicationVO.setMedicationName(skuInfoVO.getSkuName());
                }
            }
            combinationMedicationVO.setEffectiveRateVO(codeToEffectiveRateMap.get(combinationPrescriptionDetail.getMedicineCode()));
            combinationMedicationVO.setMedicationType(combinationPrescriptionDetail.getMedicineType());
            combinationMedicationVO.setMedicationCode(combinationPrescriptionDetail.getMedicineCode());
            combinationMedicationVO.setMedicationNum(combinationPrescriptionDetail.getMedicineNum());
            CombinationUsageDosageVO usageDosage = combinationPrescriptionDetail.getUsageDosage();
            if (Objects.nonNull(usageDosage)) {
                combinationMedicationVO.setUsageDosage(usageDosage.getUsageDosage());
                combinationMedicationVO.setMedicineUsageDetail(usageDosage.getMedicineUsageDetail());
                combinationMedicationVO.setUsageInfo(usageDosage.getUsageInfo());
            }
            combinationMedicationVOList.add(combinationMedicationVO);
        }
        CheckCombinationMedicationInfoVO checkCombinationMedicationInfoVO = checkCombinationMedication(combinationMedicationVOList);
        List<CheckMedicationDetailVO> checkMedicationDetailVOList = checkCombinationMedicationInfoVO.getCheckMedicationDetailVOList();
        if (CollectionUtil.isNotEmpty(checkMedicationDetailVOList)) {
            Map<String, CheckMedicationDetailVO> codeToDetailVOMap = checkMedicationDetailVOList.stream()
                    .collect(Collectors.toMap(CheckMedicationDetailVO::getMedicationCode, c -> c, (v1, v2) -> v1));
            if (MapUtil.isNotEmpty(codeToDetailVOMap)) {
                combinationMedicationVOList.forEach(c -> {
                    CheckMedicationDetailVO checkMedicationDetailVO = codeToDetailVOMap.get(c.getMedicationCode());
                    c.setCheckStatus(checkMedicationDetailVO.getCheckStatus());
                    c.setCheckErrorStr(checkMedicationDetailVO.getCheckErrorStr());
                });
            }
        }
        combinationPrescriptionDetailVO.setCombinationMedicationList(combinationMedicationVOList);

        combinationPrescriptionDetailVO.setSingleTreatmentDays(combinationPrescriptionEntity.getSingleTreatmentDays());
        combinationPrescriptionDetailVO.setRecommendedMinTreatments(combinationPrescriptionEntity.getRecommendedMinTreatments());
        combinationPrescriptionDetailVO.setRecommendedMaxTreatments(combinationPrescriptionEntity.getRecommendedMaxTreatments());
        CalculateCombinationTotalPriceRequest calculateCombinationTotalPriceRequest = new CalculateCombinationTotalPriceRequest();
        calculateCombinationTotalPriceRequest.setCombinationMedicationList(combinationMedicationVOList);
        BigDecimal totalPrice = this.calculateCombinationPrescriptionTotalPrice(calculateCombinationTotalPriceRequest);
        combinationPrescriptionDetailVO.setTotalPrice(BigDecimalUtil.F2Y(totalPrice.longValue()) + "元");
        return combinationPrescriptionDetailVO;
    }

    @Override
    public CombinationPrescriptionDetailVO queryCombinationPrescriptionDetail(String combinationSn) {
        CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = new CombinationPrescriptionDetailVO();
        if (StrUtil.isEmpty(combinationSn)) {
            log.info("查询组合方详情入参为空");
            return combinationPrescriptionDetailVO;
        }
        CombinationPrescriptionEntity combinationPrescriptionEntity = this.getOne(Wrappers.<CombinationPrescriptionEntity>lambdaQuery().eq(CombinationPrescriptionEntity::getCombinationSn, combinationSn));
        if (Objects.isNull(combinationPrescriptionEntity)) {
            log.info("查询组合方详情为空, combinationSn:{}", combinationSn);
            return combinationPrescriptionDetailVO;
        }
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationSnList(Collections.singletonList(combinationSn));
        Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = combinationPrescriptionDiagnosisService.selectDetailToMapByCombinationSnList(Collections.singletonList(combinationSn));
        // 批量查询所有的药品信息(拿出所有组合方下的药品编码code)
        Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap = detailMap.values().stream()
                .flatMap(List::stream) // 展开每个组合方下的药品列表
                .collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineType));
        // 除协定方的skuInfo信息(该组合方下的所有药品信息)
        Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap = getSkuInfoEntityMap(medicationDetailMap);
        // 协定方信息
        List<String> prescriptionSns = medicationDetailMap.getOrDefault(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(),
                Lists.newArrayList()).stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toList());
        Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryPrescriptionInfoMap(prescriptionSns);

        combinationPrescriptionDetailVO.setAgencyId(combinationPrescriptionEntity.getAgencyId());
        combinationPrescriptionDetailVO.setCombinationSn(combinationPrescriptionEntity.getCombinationSn());
        combinationPrescriptionDetailVO.setEfficientStatus(combinationPrescriptionEntity.getEfficientStatus());
        combinationPrescriptionDetailVO.setUseState(combinationPrescriptionEntity.getUseState());
        combinationPrescriptionDetailVO.setFrequency(combinationPrescriptionEntity.getFrequency());
        combinationPrescriptionDetailVO.setBuildStatus(combinationPrescriptionEntity.getBuildStatus());

        List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList = diagnosisMap.get(combinationPrescriptionEntity.getId());
        List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(combinationPrescriptionDiagnosisList)) {
            for (CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosis : combinationPrescriptionDiagnosisList) {
                DiagnosisVO diagnosisVO = new DiagnosisVO();
                diagnosisVO.setId(combinationPrescriptionDiagnosis.getDiagnosisId());
                diagnosisVO.setName(combinationPrescriptionDiagnosis.getDiagnosisName());
                diagnosisVO.setDiagnosisType(combinationPrescriptionDiagnosis.getDiagnosisType());
                diagnosisVOList.add(diagnosisVO);
            }
        }
        combinationPrescriptionDetailVO.setDiagnosisList(diagnosisVOList);
        combinationPrescriptionDetailVO.setCombinationId(combinationPrescriptionEntity.getId());
        combinationPrescriptionDetailVO.setCombinationPrescriptionName(combinationPrescriptionEntity.getCombinationPrescriptionName());
        combinationPrescriptionDetailVO.setSort(combinationPrescriptionEntity.getSuggestWeight());

        List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(combinationPrescriptionEntity.getId());
        List<CombinationMedicationVO> combinationMedicationVOList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(combinationPrescriptionDetailList)) {
            for (CombinationPrescriptionDetailEntity combinationPrescriptionDetail : combinationPrescriptionDetailList) {
                CombinationMedicationVO combinationMedicationVO = new CombinationMedicationVO();
                if (Objects.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), combinationPrescriptionDetail.getMedicineType())) {
                    // 协定方
                    PrescriptionVO prescriptionVO = prescriptionVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                    if (Objects.nonNull(prescriptionVO)) {
                        combinationMedicationVO.setMedicationName(prescriptionVO.getPrescriptionName());
                        combinationMedicationVO.setSourceType(prescriptionVO.getSourceType());
                    }
                } else {
                    List<MedicineDetailInfoVO> skuInfoVOS = skuInfoVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                    if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                        MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0); // 信息都一致，数量不同
                        combinationMedicationVO.setMedicationName(skuInfoVO.getSkuName());
                    }
                }
                combinationMedicationVO.setMedicationType(combinationPrescriptionDetail.getMedicineType());
                combinationMedicationVO.setMedicationCode(combinationPrescriptionDetail.getMedicineCode());
                combinationMedicationVO.setMedicationNum(combinationPrescriptionDetail.getMedicineNum());
                CombinationUsageDosageVO usageDosage = combinationPrescriptionDetail.getUsageDosage();
                if (Objects.nonNull(usageDosage)) {
                    combinationMedicationVO.setUsageDosage(usageDosage.getUsageDosage());
                    combinationMedicationVO.setMedicineUsageDetail(usageDosage.getMedicineUsageDetail());
                    combinationMedicationVO.setUsageInfo(usageDosage.getUsageInfo());
                }
                combinationMedicationVOList.add(combinationMedicationVO);
            }
        }
        combinationPrescriptionDetailVO.setCombinationMedicationList(combinationMedicationVOList);

        combinationPrescriptionDetailVO.setSingleTreatmentDays(combinationPrescriptionEntity.getSingleTreatmentDays());
        combinationPrescriptionDetailVO.setRecommendedMinTreatments(combinationPrescriptionEntity.getRecommendedMinTreatments());
        combinationPrescriptionDetailVO.setRecommendedMaxTreatments(combinationPrescriptionEntity.getRecommendedMaxTreatments());
        CalculateCombinationTotalPriceRequest calculateCombinationTotalPriceRequest = new CalculateCombinationTotalPriceRequest();
        calculateCombinationTotalPriceRequest.setCombinationMedicationList(combinationMedicationVOList);
        BigDecimal totalPrice = this.calculateCombinationPrescriptionTotalPrice(calculateCombinationTotalPriceRequest);
        combinationPrescriptionDetailVO.setTotalPrice(BigDecimalUtil.F2Y(totalPrice.longValue()) + "元");
        return combinationPrescriptionDetailVO;
    }

    @Override
    public List<Long> selectIdsByCombinationSnList(List<String> combinationSnList) {
        if (CollectionUtil.isEmpty(combinationSnList)) {
            return Lists.newArrayList();
        }
        List<CombinationPrescriptionEntity> list = this.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .in(CombinationPrescriptionEntity::getCombinationSn, combinationSnList)
                .eq(CombinationPrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(list)) {
            return Lists.newArrayList();
        }
        return list.stream().map(CombinationPrescriptionEntity::getId).collect(Collectors.toList());
    }

    @Override
    public PageResult<PrescriptionOperationLogVO> queryCombinationOperationLogList(PrescriptionOperationLogRequest request) {
        return prescriptionOperationLogService.operationLogList(request);
    }

    @Override
    public void addCombinationOperationLog(Integer operateType, String businessId, String createdBy) {
        log.info("开始存储推荐方(组合方)操作日志, businessId:{}", businessId);
        PrescriptionOperationLogEntity prescriptionOperationLog = PrescriptionOperationLogEntity.builder()
                .businessId(businessId)
                .businessType(3)
                .operateType(operateType)
                .operateContent(OperateLogTypeEnum.DELETE.getCode() == operateType
                        || OperateLogTypeEnum.USE.getCode() == operateType
                        || OperateLogTypeEnum.UN_USE.getCode() == operateType ? StrUtil.EMPTY : buildCombinationOperationContent(businessId))
                .createdAt(new Date())
                .createdBy(createdBy)
                .build();
        prescriptionOperationLogService.save(prescriptionOperationLog);
    }

    /**
     * 构建组合方日志Str
     */
    private String buildCombinationOperationContent(String businessId) {
        try {
            if (StrUtil.isEmpty(businessId)) {
                return StrUtil.EMPTY;
            }
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = this.selectCombinationPrescriptionDetail(Long.valueOf(businessId));
            return JSONUtil.toJsonStr(combinationPrescriptionDetailVO);
        } catch (Exception e) {
            log.error("业务ID:{}, 业务类型:{}, e:", businessId, ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getValue(), e);
        }
        return StrUtil.EMPTY;
    }

    @Override
    public CombinationPrescriptionDetailVO queryCombinationOperationLogDetail(Long operationId) {
        if (Objects.isNull(operationId)) {
            log.info("查询组合方操作日志详情入参为空");
            return null;
        }
        PrescriptionOperationLogEntity prescriptionOperationLogEntity = prescriptionOperationLogService.getById(operationId);
        if (Objects.isNull(prescriptionOperationLogEntity)) {
            log.info("查询组合方操作日志详情为空");
            return null;
        }
        if (prescriptionOperationLogEntity.getOperateType() == OperateLogTypeEnum.INSERT.getCode()
                || prescriptionOperationLogEntity.getOperateType() == OperateLogTypeEnum.UPDATE.getCode()
                || prescriptionOperationLogEntity.getOperateType() == OperateLogTypeEnum.INSERT_IMPORT.getCode()
                || prescriptionOperationLogEntity.getOperateType() == OperateLogTypeEnum.UPDATE_IMPORT.getCode()
                || prescriptionOperationLogEntity.getOperateType() == OperateLogTypeEnum.SYSTEM.getCode()
                || prescriptionOperationLogEntity.getOperateType() == OperateLogTypeEnum.SYSTEM_UPDATE.getCode()) {
            String operateContent = prescriptionOperationLogEntity.getOperateContent();
            return JSON.parseObject(StrUtil.isNotEmpty(operateContent) ? operateContent : "", CombinationPrescriptionDetailVO.class);
        }
        return null;
    }

    @Override
    public List<CombinationPrescriptionInfoDTO> queryCombinationAndDetail(List<String> recomTemplateSnList) {
        return combinationPrescriptionMapper.queryCombinationAndDetail(recomTemplateSnList);
    }

    @Override
    public BigDecimal calculateCombinationPrescriptionTotalPrice(CalculateCombinationTotalPriceRequest request) {
        log.info("计算组合方总价, request:{}", JSON.toJSONString(request));
        BigDecimal totalPrice = new BigDecimal(0);
        if (Objects.isNull(request) || (ObjectUtil.isNotEmpty(request) && CollectionUtil.isEmpty(request.getCombinationMedicationList()))) {
            log.info("计算组合方总价入参为空error, request:{}", JSONObject.toJSONString(request));
            return totalPrice;
        }
        // 校验入参
        List<CombinationMedicationVO> combinationMedicationList = request.getCombinationMedicationList();
        List<CombinationMedicationVO> prescriptionList = combinationMedicationList.stream().filter(c -> ObjectUtil.isNotEmpty(c.getMedicationType()) && ObjectUtil.isNotEmpty(c.getMedicationNum()) && StrUtil.isNotEmpty(c.getMedicationCode()) && ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicationType())).collect(Collectors.toList());
        List<CombinationMedicationVO> otherMedicationList = combinationMedicationList.stream().filter(c -> ObjectUtil.isNotEmpty(c.getMedicationType()) && ObjectUtil.isNotEmpty(c.getMedicationNum()) && StrUtil.isNotEmpty(c.getMedicationCode()) && ObjectUtil.notEqual(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicationType())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(prescriptionList)) {
            // 先计算协定方价格
            log.info("计算协定方价格, combinationId:{}, prescriptionList:{}", request.getCombinationId(), JSON.toJSONString(prescriptionList));
            List<String> prescriptionSns = prescriptionList.stream().map(CombinationMedicationVO::getMedicationCode).collect(Collectors.toList());
            Map<String, ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntityMap = chinesePrescriptionInfoService.queryMapByPrescriptionSnList(prescriptionSns);
            for (CombinationMedicationVO combinationMedicationVO : prescriptionList) {
                if (ObjectUtil.isNotEmpty(chinesePrescriptionInfoEntityMap)) {
                    ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = chinesePrescriptionInfoEntityMap.get(combinationMedicationVO.getMedicationCode());
                    if (ObjectUtil.isNotEmpty(chinesePrescriptionInfoEntity)) {
                        totalPrice = totalPrice.add(BigDecimal.valueOf(combinationMedicationVO.getMedicationNum()).multiply(BigDecimal.valueOf(chinesePrescriptionInfoEntity.getPrice())));
                    }
                }
            }
        }
        if (CollectionUtil.isNotEmpty(otherMedicationList)) {
            // 再计算其他类型的价格（牵涉到套餐）
            List<PackageInfoVO> packageInfoVOList = productFeignPlus.queryPackageInfoVOList(otherMedicationList);
            // 说明有套餐
            Set<String> medicationCodesToRemove = new HashSet<>();
            if (CollectionUtil.isNotEmpty(packageInfoVOList)) {
                log.info("计算其他药品价格(有套餐), combinationId:{}, otherMedicationList:{}", request.getCombinationId(), JSON.toJSONString(otherMedicationList));
                Map<String, PackageInfoVO> packageInfoVOMap = packageInfoVOList.stream().collect(Collectors.toMap(PackageInfoVO::getSkuCode, p -> p, (v1, v2) -> v1));
                for (CombinationMedicationVO combinationMedicationVO : otherMedicationList) {
                    PackageInfoVO packageInfoVO = packageInfoVOMap.get(combinationMedicationVO.getMedicationCode());
                    if (Objects.nonNull(packageInfoVO)) {
                        // 计算药品数量和单价的总价
                        int fullPackageCount = combinationMedicationVO.getMedicationNum() / packageInfoVO.getAmount(); // 完整套餐数量
                        int remainingCount = combinationMedicationVO.getMedicationNum() % packageInfoVO.getAmount(); // 剩余药品数量
                        if (remainingCount == 0) {
                            // 说明整个套餐，直接用套餐值
                            totalPrice = totalPrice.add(BigDecimal.valueOf(packageInfoVO.getActivityPackagePrice()).multiply(BigDecimal.valueOf(fullPackageCount)));
                        } else {
                            // 计算每个完整套餐的价格和剩余药品的价格
                            BigDecimal fullPackagePrice = BigDecimal.valueOf(fullPackageCount).multiply(BigDecimal.valueOf(packageInfoVO.getActivityPackagePrice()));
                            BigDecimal remainingPrice = BigDecimal.valueOf(remainingCount).multiply(BigDecimal.valueOf(packageInfoVO.getSkuPrice()));
                            // 累加到总价格
                            totalPrice = totalPrice.add(fullPackagePrice).add(remainingPrice);
                        }
                        // 可能会有一个有套餐，一个没套餐的情况，因此有套餐的，就直接过滤掉
                        medicationCodesToRemove.add(combinationMedicationVO.getMedicationCode());
                    }
                }
            }
            // 没有套餐
            otherMedicationList = otherMedicationList.stream().filter(c -> !medicationCodesToRemove.contains(c.getMedicationCode())).collect(Collectors.toList());
            Map<Integer, List<CombinationMedicationVO>> medicationDetailMap = otherMedicationList.stream()
                    .collect(Collectors.groupingBy(CombinationMedicationVO::getMedicationType));
            Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap = getSkuInfoVOMap(medicationDetailMap);
            for (CombinationMedicationVO combinationMedicationVO : otherMedicationList) {
                log.info("计算其他药品价格(没有套餐), combinationId:{}, otherMedicationList:{}", request.getCombinationId(), JSON.toJSONString(otherMedicationList));
                List<MedicineDetailInfoVO> skuInfoVOS = skuInfoVOMap.get(combinationMedicationVO.getMedicationCode());
                if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                    MedicineDetailInfoVO matchedSku = skuInfoVOS.get(0);
                    if (matchedSku != null) {
                        BigDecimal tempPrice = BigDecimal.valueOf(matchedSku.getPrice()).multiply(BigDecimal.valueOf(combinationMedicationVO.getMedicationNum()));
                        totalPrice = totalPrice.add(tempPrice);
                    }
                }
            }
        }
        return totalPrice;
    }

    @Override
    public CheckCombinationMedicationInfoVO checkCombinationMedication(List<CombinationMedicationVO> combinationMedicationList) {
        CheckCombinationMedicationInfoVO result = new CheckCombinationMedicationInfoVO();
        if (CollectionUtil.isEmpty(combinationMedicationList)) {
            log.warn("校验组合方下药品情况入参药品为空");
            return result;
        }
        List<CheckMedicationDetailVO> checkMedicationDetailList = new ArrayList<>();
        boolean checkFlag = Boolean.TRUE;
        List<CombinationMedicationVO> prescriptionList = combinationMedicationList.stream().filter(c -> ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicationType())).collect(Collectors.toList());
        List<CombinationMedicationVO> otherMedicationList = combinationMedicationList.stream().filter(c -> ObjectUtil.notEqual(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicationType())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(prescriptionList)) {
            // 协定方
            List<String> prescriptionSns = prescriptionList.stream().map(CombinationMedicationVO::getMedicationCode).collect(Collectors.toList());
            Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryPrescriptionInfoMap(prescriptionSns);
            if (Objects.nonNull(prescriptionVOMap)) {
                for (CombinationMedicationVO combinationMedicationVO : prescriptionList) {
                    PrescriptionVO prescriptionVO = prescriptionVOMap.get(combinationMedicationVO.getMedicationCode());
                    boolean flag = ((ObjectUtil.equals(PrescriptionUseStateEnum.USED.getCode(), prescriptionVO.getUseState())
                            || ObjectUtil.equals(PrescriptionUseStateEnum.USED_AUTOMATIC.getCode(), prescriptionVO.getUseState()))
                            && ObjectUtil.equals(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue(), prescriptionVO.getEfficientStatus())
                            && ObjectUtil.equals(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue(), prescriptionVO.getAuditStatus()));
                    CheckMedicationDetailVO checkMedicationDetailVO = CheckMedicationDetailVO.builder()
                            .medicationType(combinationMedicationVO.getMedicationType())
                            .medicationCode(combinationMedicationVO.getMedicationCode())
                            .checkStatus(flag ? Boolean.TRUE : Boolean.FALSE)
                            .checkErrorStr(flag ? "" : CombinationPrescriptionConstant.PRESCRIPTION_TIPS_ERROR)
                            .build();
                    checkMedicationDetailList.add(checkMedicationDetailVO);
                    checkFlag = checkFlag && flag;
                }
            }
        }
        if (CollectionUtil.isNotEmpty(otherMedicationList)) {
            // 中西药品 + 健康用品
            List<String> codes = otherMedicationList.stream().map(CombinationMedicationVO::getMedicationCode).collect(Collectors.toList());
            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(
                    MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(codes)).needQueryStock(Boolean.TRUE).build());
            if (CollectionUtil.isNotEmpty(medicineDetailInfoVOS)) {
                Map<String, MedicineDetailInfoVO> medicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuCode, m -> m, (v1, v2) -> v1));
                for (CombinationMedicationVO combinationMedicationVO : otherMedicationList) {
                    MedicineDetailInfoVO medicineDetailInfoVO = medicineDetailInfoVOMap.get(combinationMedicationVO.getMedicationCode());
                    if (ObjectUtil.isNotEmpty(medicineDetailInfoVO)) {
                        boolean skuStatusFlag = ObjectUtil.equals(SkuStatusEnum.SKU_UP.getCode(), medicineDetailInfoVO.getSkuStatus());
                        boolean stockFlag = ObjectUtil.isNotEmpty(medicineDetailInfoVO.getSkuCanStockDTOList())
                                && medicineDetailInfoVO.getSkuCanStockDTOList().stream().anyMatch(sku -> sku.getAvailableQuantity() != null && sku.getAvailableQuantity() > 0);
                        boolean stockCountFlag = stockFlag && medicineDetailInfoVO.getSkuCanStockDTOList().stream()
                                .anyMatch(sku -> sku.getAvailableQuantity() > combinationMedicationVO.getMedicationNum());
                        CheckMedicationDetailVO checkMedicationDetailVO = CheckMedicationDetailVO.builder()
                                .medicationType(combinationMedicationVO.getMedicationType())
                                .medicationCode(combinationMedicationVO.getMedicationCode())
                                .checkStatus((skuStatusFlag && stockFlag) ? Boolean.TRUE : Boolean.FALSE)
                                .checkErrorStr(
                                        !skuStatusFlag ? CombinationPrescriptionConstant.SKU_STATUS_TIPS_ERROR  // 优先判断商品是否下架
                                                : !stockFlag ? CombinationPrescriptionConstant.STOCK_TIPS_ERROR          // 然后判断是否有库存
                                                : !stockCountFlag ? CombinationPrescriptionConstant.STOCK_NOT_ENOUGH_TIPS_ERROR  // 最后判断库存是否足够
                                                : "")
                                .build();
                        checkMedicationDetailList.add(checkMedicationDetailVO);
                        checkFlag = checkFlag && skuStatusFlag && stockFlag && stockCountFlag;
                    }
                }
            }
        }
        result.setCheckFlag(checkFlag);
        result.setCheckMedicationDetailVOList(checkMedicationDetailList);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchOperationPrescriptionResponse updateCombinationUseStateByIds(UpdateUseStateCombinationRequest request) {
        BatchOperationPrescriptionResponse response = new BatchOperationPrescriptionResponse(0, 0);
        if (Objects.isNull(request) || (ObjectUtil.isNotEmpty(request) && CollectionUtil.isEmpty(request.getCombinationIds()))) {
            log.info("修改状态入参为空，修改失败");
            return response;
        }
        List<Long> combinationIds = request.getCombinationIds();
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationIds(combinationIds);
        response.setTotal(combinationIds.size());
        Integer useState = request.getUseState();
        // 日志
        Integer operateType = useState == 1 ? OperateLogTypeEnum.USE.getCode() : OperateLogTypeEnum.UN_USE.getCode();
        List<OperationPrescriptionFailResponse> failInfoList = new ArrayList<>();
        List<CombinationPrescriptionEntity> list = new ArrayList<>();
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = this.listByIds(combinationIds);
        if (CollectionUtil.isNotEmpty(combinationPrescriptionEntityList)) {
            Map<Long, CombinationPrescriptionEntity> map = combinationPrescriptionEntityList.stream().collect(Collectors.toMap(CombinationPrescriptionEntity::getId, entity -> entity));
            for (Long combinationId : combinationIds) {
                CombinationPrescriptionEntity newCombinationPrescriptionEntity = new CombinationPrescriptionEntity();
                CombinationPrescriptionEntity combinationPrescriptionEntity = map.get(combinationId);
                List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntityList = detailMap.get(combinationId);
                if (ObjectUtil.equals(combinationPrescriptionEntity.getUseState(), useState)
                        || ObjectUtil.equals(combinationPrescriptionEntity.getUseState(), PrescriptionUseStateEnum.getAutoCodeByManualCode(useState))) {
                    // 一样，说明修改有误
                    OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                    failResponse.setId(combinationPrescriptionEntity.getId());
                    failResponse.setPresentationSn(combinationPrescriptionEntity.getCombinationSn());
                    failResponse.setName(combinationPrescriptionEntity.getCombinationPrescriptionName());
                    if (useState == 1) {
                        // 使用中状态
                        failResponse.setFailReason(CombinationPrescriptionConstant.UPDATE_USED);
                    } else {
                        failResponse.setFailReason(CombinationPrescriptionConstant.UPDATE_UN_USED);
                    }
                    failInfoList.add(failResponse);
                } else if (ObjectUtil.equals(PrescriptionUseStateEnum.USED.getCode(), useState)
                        && ObjectUtil.equals(PrescriptionEfficientStatusEnum.INVALID.getValue(), combinationPrescriptionEntity.getEfficientStatus())) {
                    // 要修改为使用状态，但是是失效的，不能修改
                    OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                    failResponse.setId(combinationPrescriptionEntity.getId());
                    failResponse.setPresentationSn(combinationPrescriptionEntity.getCombinationSn());
                    failResponse.setName(combinationPrescriptionEntity.getCombinationPrescriptionName());
                    failResponse.setFailReason("推荐方已失效，无法使用");
                    failInfoList.add(failResponse);
                } else {
                    // 可以修改，校验库存
                    Boolean b = Boolean.TRUE;
                    if (ObjectUtil.equals(PrescriptionUseStateEnum.USED.getCode(), useState)) {
                        // 要改成使用中，才需要校验
                        b = checkCombinationMedicationStatus(combinationPrescriptionDetailEntityList, combinationPrescriptionEntity, failInfoList);
                    }
                    if (b) {
                        newCombinationPrescriptionEntity.setId(combinationPrescriptionEntity.getId());
                        newCombinationPrescriptionEntity.setUseState(useState);
                        if (useState == 0) {
                            newCombinationPrescriptionEntity.setOfflineTime(new Date());
                        }
                        addCombinationOperationLog(operateType, String.valueOf(combinationId), request.getOperatorUcName());
                        list.add(newCombinationPrescriptionEntity);
                    }
                }
            }
        }
        this.updateBatchById(list);
        response.setSuccessCnt(list.size());
        response.setFailInfoList(failInfoList);
        return response;
    }

    /**
     * 判断组合方下的所有药品、健康用品、协定方是上架/使用/有库存的状态
     */
    private Boolean checkCombinationMedicationStatus(List<CombinationPrescriptionDetailEntity> list, CombinationPrescriptionEntity combinationPrescriptionEntity, List<OperationPrescriptionFailResponse> failInfoList) {
        OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
        Boolean flag = Boolean.FALSE;
        if (CollectionUtil.isEmpty(list)) {
            failResponse.setFailReason("组合方下的所有药品信息为空");
            failInfoList.add(failResponse);
            return flag;
        }
        if (ObjectUtil.isEmpty(combinationPrescriptionEntity)) {
            failResponse.setFailReason("组合方为空");
            failInfoList.add(failResponse);
            return flag;
        }
        failResponse.setId(combinationPrescriptionEntity.getId());
        failResponse.setPresentationSn(combinationPrescriptionEntity.getCombinationSn());
        failResponse.setName(combinationPrescriptionEntity.getCombinationPrescriptionName());
        // 协定方
        List<CombinationPrescriptionDetailEntity> prescriptionList = list.stream().filter(c -> ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicineType())).collect(Collectors.toList());
        // 中西药品+健康用品
        List<CombinationPrescriptionDetailEntity> otherMedicationList = list.stream().filter(c -> ObjectUtil.notEqual(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicineType())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(prescriptionList) && CollectionUtil.isEmpty(otherMedicationList)) {
            failResponse.setFailReason("组合方下的所有药品信息为空");
            failInfoList.add(failResponse);
            return flag;
        }
        if (CollectionUtil.isNotEmpty(prescriptionList)) {
            List<String> prescriptionSns = prescriptionList.stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toList());
            Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryPrescriptionInfoMap(prescriptionSns);
            for (CombinationPrescriptionDetailEntity c : prescriptionList) {
                // 判断所有的协定方药品情况
                PrescriptionVO prescriptionVO = prescriptionVOMap.get(c.getMedicineCode());
                if (Objects.isNull(prescriptionVO)
                        || (ObjectUtil.notEqual(prescriptionVO.getUseState(), PrescriptionUseStateEnum.USED.getCode())
                        && ObjectUtil.notEqual(prescriptionVO.getUseState(), PrescriptionUseStateEnum.USED_AUTOMATIC.getCode()))
                        || ObjectUtil.notEqual(prescriptionVO.getEfficientStatus(), PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())) {
                    failResponse.setFailReason("协定方信息为空/不在使用中");
                    failInfoList.add(failResponse);
                    return flag;
                }
            }
        }
        if (CollectionUtil.isNotEmpty(otherMedicationList)) {
            List<String> codes = otherMedicationList.stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toList());
            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(codes)).needQueryStock(Boolean.TRUE).build());
            if (Objects.isNull(medicineDetailInfoVOS)) {
                failResponse.setFailReason("药品信息为空");
                failInfoList.add(failResponse);
                return flag;
            }
            Map<String, MedicineDetailInfoVO> medicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuCode, m -> m, (v1, v2) -> v1));
            for (CombinationPrescriptionDetailEntity c : otherMedicationList) {
                MedicineDetailInfoVO medicineDetailInfoVO = medicineDetailInfoVOMap.get(c.getMedicineCode());
                if (Objects.isNull(medicineDetailInfoVO)
                        || Objects.isNull(medicineDetailInfoVO.getSkuCanStockDTOList())
                        || ObjectUtil.notEqual(SkuStatusEnum.SKU_UP.getCode(), medicineDetailInfoVO.getSkuStatus())
                        || (ObjectUtil.isNotEmpty(medicineDetailInfoVO.getSkuCanStockDTOList()) && medicineDetailInfoVO.getSkuCanStockDTOList().stream().allMatch(s -> s.getAvailableQuantity() < c.getMedicineNum()))) {
                    failResponse.setFailReason("药品不存在/药品下架/没有库存/库存不足");
                    failInfoList.add(failResponse);
                    return flag;
                }
            }
        }
        flag = Boolean.TRUE;
        return flag;
    }

    private Map<String, List<MedicineDetailInfoVO>> getSkuInfoEntityMap(Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap) {
        Map<String, List<MedicineDetailInfoVO>> result = new HashMap<>();
        // 按组遍历
        medicationDetailMap.forEach((k, medicationDetailList) -> {
            Set<String> codes = medicationDetailList.stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toSet());
            Map<String, Map<String, CombinationPrescriptionDetailEntity>> medicationRelatioinMap = medicationDetailList.stream()
                    .collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineCode, Collectors.toMap(CombinationPrescriptionDetailEntity::getMedicineCode, Function.identity(), (r1, r2) -> r2)));
            if (isValidProductType(k)) {
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder()
                        .recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).needQueryStock(Boolean.TRUE).allowQueryLabelInfo(Boolean.TRUE).needQueryUsage(Boolean.TRUE).build());
                if (CollUtil.isEmpty(medicineDetailInfoVOS)) {
                    return;
                }
                // 直接在获取到的 medicineDetailInfoVOS 中处理并 put 到 result 中
                medicineDetailInfoVOS.forEach(detailInfoVO -> {
                    Map<String, CombinationPrescriptionDetailEntity> businessMap = medicationRelatioinMap.get(detailInfoVO.getSkuCode());
                    if (MapUtil.isEmpty(businessMap)) {
                        return;
                    }
                    businessMap.forEach((medicationCode, v) -> {
                        result.computeIfAbsent(medicationCode, key -> new ArrayList<>())
                                .add(buildMedicineDetailInfoVO(detailInfoVO)); // 直接添加
                    });
                });
            }
        });
        return result;
    }

    // 判断是否为有效的产品类型
    private boolean isValidProductType(Integer productTypeCode) {
        return ObjectUtil.equal(productTypeCode, ProductTypeEnum.MEDICINE.getCode()) ||
                ObjectUtil.equal(productTypeCode, ProductTypeEnum.CHINESE_PATENT.getCode()) ||
                ObjectUtil.equal(productTypeCode, ProductTypeEnum.HEALTH.getCode());
    }

    // 用于构建 MedicineDetailInfoVO 的方法
    private MedicineDetailInfoVO buildMedicineDetailInfoVO(MedicineDetailInfoVO detailInfoVO) {
        return MedicineDetailInfoVO.builder()
                .skuId(detailInfoVO.getSkuId())
                .skuCode(detailInfoVO.getSkuCode())
                .skuName(detailInfoVO.getSkuName())
                .skuStatus(detailInfoVO.getSkuStatus())
                .imageUrl(detailInfoVO.getImageUrl())
                .price(detailInfoVO.getPrice())
                .skuCanStockDTOList(detailInfoVO.getSkuCanStockDTOList())
                .skuLabelInfoVOList(detailInfoVO.getSkuLabelInfoVOList())
                .packageInfoVOList(detailInfoVO.getPackageInfoVOList())
                .usageDetailVO(detailInfoVO.getUsageDetailVO())
                .usageInfo(detailInfoVO.getUsageInfo())
                .build();
    }

    private List<RecommendSkuInfo> buildRecommendSkuInfoList(List<String> codes) {
        if (CollectionUtil.isEmpty(codes)) {
            return Lists.newArrayList();
        }
        return codes.stream()
                .map(s -> RecommendSkuInfo.builder().skuCode(s).build())
                .collect(Collectors.toList());
    }

    private Map<String, List<MedicineDetailInfoVO>> getSkuInfoVOMap(Map<Integer, List<CombinationMedicationVO>> medicationDetailMap) {
        Map<String, List<MedicineDetailInfoVO>> result = new HashMap<>();
        //按组遍历
        medicationDetailMap.forEach((k, medicationDetailList) -> {
            //当前药品类型的所有code编码
            Set<String> codes = medicationDetailList.stream().map(CombinationMedicationVO::getMedicationCode).collect(Collectors.toSet());
            //药品编码->（处方编码->关联关系）
            Map<String, Map<String, CombinationMedicationVO>> medicationRelatioinMap = medicationDetailList.stream()
                    .collect(Collectors.groupingBy(CombinationMedicationVO::getMedicationCode, Collectors.toMap(CombinationMedicationVO::getMedicationCode, Function.identity(), (r1, r2) -> r2)));
            if (isValidProductType(k)) {
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(
                        MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).needQueryStock(Boolean.TRUE).allowQueryLabelInfo(Boolean.TRUE).build());
                if (CollUtil.isEmpty(medicineDetailInfoVOS)) {
                    return;
                }
                // 直接在获取到的 medicineDetailInfoVOS 中处理并 put 到 result 中
                medicineDetailInfoVOS.forEach(detailInfoVO -> {
                    Map<String, CombinationMedicationVO> businessMap = medicationRelatioinMap.get(detailInfoVO.getSkuCode());
                    if (MapUtil.isEmpty(businessMap)) {
                        return;
                    }
                    businessMap.forEach((medicationCode, v) -> {
                        result.computeIfAbsent(medicationCode, key -> new ArrayList<>())
                                .add(buildMedicineDetailInfoVO(detailInfoVO)); // 直接添加
                    });
                });
            }
        });
        return result;
    }

    /**
     * 通过诊断名称like查出所有的诊断ID以及类型组合方ID
     * 通过组合方ID查找到组合方信息以及对应的药品信息
     * 排序规则：
     * 联合用药（医生自研协定方） > 联合用药（科室合作协定方） > 联合用药（平台协定方） > 协定方（医生自研/科室合作协定方） > 正常分类（中西成药、健康用品、协定方） -> 推荐处方（医生自荐）
     * 合作协定方对于医生本人不可见（不能显示）
     * 排序完后进行校验里面的药品信息（上架+库存）
     */
    @Override
    public List<PrescriptionRecommendedVO> recommendedListV2(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【医生端】开方推荐药品列表V2 CombinationPrescriptionServiceImpl recommendedListV2 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        List<DiagnosisVO> diagnosisVOList = prescriptionRecommendedReq.getDiagnosisVOList();
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || CollectionUtil.isEmpty(diagnosisVOList)) {
            return Lists.newArrayList();
        }
        Long ucDoctorId = prescriptionRecommendedReq.getUcDoctorId();
        Integer agencyId = doctorFeignClient.getDoctorAgencyIdByUcDoctorId(ucDoctorId);
        List<Long> diagnosisIdList = getDiagnosisIds(prescriptionRecommendedReq);
        if (CollectionUtil.isEmpty(diagnosisIdList)) {
            return Lists.newArrayList();
        }
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(prescriptionRecommendedReq.getDoctorId())
                .ucDoctorId(ucDoctorId)
                .diagnosisIdList(diagnosisIdList)
                .diagnosisVOList(diagnosisVOList)
                .agencyId(ObjectUtil.isNotEmpty(agencyId) ? agencyId : AgencyEnum.ALL.getCode())
                .efficientStatusFlag(Boolean.TRUE)
                .efficientStatusValue(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                .useStateFlag(Boolean.TRUE)
                .useStateCode(PrescriptionUseStateEnum.USED.getCode())
                .currentRoleId(prescriptionRecommendedReq.getCurrentRoleId())
                .build();
        List<PrescriptionRecommendedVO> resultList = syncQueryCombinationInfoList(queryrPrescriptionListReq, Boolean.TRUE);
        // 去重规则
        resultList = deduplicateRecommendations(resultList, ucDoctorId);
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSortingAndLimit(resultList, combinationPrescriptionEnableLimit);
        //有效率治愈率
        convertEffectiveRateVO(resultList, diagnosisVOList);
        // 进行校验(判断是否有库存，上架1)
        validateStockAndStatus(resultList, Boolean.FALSE);
        log.info("【医生端】开方推荐药品列表V2 CombinationPrescriptionServiceImpl recommendedListV2 resultList.size:{}", resultList.size());
        return resultList;
    }

    @Override
    public IPage<PrescriptionRecommendedVO> recommendedPageV2(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【医生端】导入推荐处方列表V2 CombinationPrescriptionServiceImpl recommendedListV2 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        List<DiagnosisVO> diagnosisVOList = prescriptionRecommendedReq.getDiagnosisVOList();
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || CollectionUtil.isEmpty(diagnosisVOList)) {
            return PageUtil.newPage(Lists.newArrayList(), prescriptionRecommendedReq);
        }
        Long ucDoctorId = prescriptionRecommendedReq.getUcDoctorId();
        Integer agencyId = doctorFeignClient.getDoctorAgencyIdByUcDoctorId(ucDoctorId);
        List<Long> diagnosisIdList = getDiagnosisIds(prescriptionRecommendedReq);
        if (CollectionUtil.isEmpty(diagnosisIdList)) {
            return PageUtil.newPage(Collections.emptyList(), prescriptionRecommendedReq);
        }
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(prescriptionRecommendedReq.getDoctorId())
                .ucDoctorId(ucDoctorId)
                .diagnosisIdList(diagnosisIdList)
                .diagnosisVOList(diagnosisVOList)
                .agencyId(ObjectUtil.isNotEmpty(agencyId) ? agencyId : AgencyEnum.ALL.getCode())
                .efficientStatusFlag(Boolean.TRUE)
                .efficientStatusValue(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                .useStateFlag(Boolean.TRUE)
                .useStateCode(PrescriptionUseStateEnum.USED.getCode())
                .currentRoleId(prescriptionRecommendedReq.getCurrentRoleId())
                .build();
        List<PrescriptionRecommendedVO> resultList = syncQueryCombinationInfoList(queryrPrescriptionListReq, Boolean.TRUE);
        if (prescriptionRecommendedReq.getOnlyQueryRecommendedPrescription()) {
            resultList = resultList.stream().filter(s -> RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType().equals(s.getPrescriptionBusinessType())).collect(Collectors.toList());
        }
        // 去重规则
        resultList = deduplicateRecommendations(resultList, ucDoctorId);
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSortingAndLimit(resultList, Boolean.FALSE);
        //有效率治愈率
        convertEffectiveRateVO(resultList, diagnosisVOList);
        // 进行校验(判断是否有库存，上架1)
        validateStockAndStatus(resultList, Boolean.FALSE);
        return PageUtil.newPage(resultList, prescriptionRecommendedReq);
    }

    /**
     * 批量查询诊断ID
     */
    private List<Long> getDiagnosisIds(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        List<Long> diagnosisIdList = Lists.newArrayList();
        Set<String> allDiagnosesList = prescriptionRecommendedReq.getDiagnosisVOList().stream()
                .filter(s -> s.getDiagnosisType().equals(DiagnosisConstant.DIAGNOSIS))
                .map(DiagnosisVO::getName)
                .collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(allDiagnosesList)) {
            List<DrStandardDiagnosis> standardDiagnosisList = drDiagnosisService.queryAllByName(allDiagnosesList);
            diagnosisIdList = standardDiagnosisList.stream().map(DrStandardDiagnosis::getId).collect(Collectors.toList());
        }
        diagnosisIdList.addAll(prescriptionRecommendedReq.getDiagnosisVOList().stream()
                .filter(s -> s.getDiagnosisType().equals(DiagnosisConstant.CHINESE_DIAGNOSIS))
                .map(DiagnosisVO::getId)
                .collect(Collectors.toSet()));
        return diagnosisIdList;
    }

    /**
     * 异步根据诊断获取推荐药品信息(协定方/推荐处方/健康用品/中西药品)
     */
    public List<PrescriptionRecommendedVO> syncQueryCombinationInfoList(QueryrPrescriptionListReq queryrPrescriptionListReq, Boolean effectiveRateFlag) {
        // 一号方特殊处理
        if (combinationRecommendDisplayPartOne) {
            List<String> combinationSnList = Arrays.stream(combinationPrescriptionPartOneList.split(",")).collect(Collectors.toList());
            queryrPrescriptionListReq.setPrescriptionSnList(combinationSnList);
        }
        List<PrescriptionRecommendedVO> combinationRecommendedList = Lists.newArrayList();
        combinationRecommendedList.addAll(this.queryCombinationRecommendedList(queryrPrescriptionListReq, Boolean.FALSE, Boolean.FALSE, effectiveRateFlag));
        if (combinationPrescriptionRecommendShow) {
            if (CollectionUtil.isEmpty(queryrPrescriptionListReq.getDiagnosisIdList())) {
                return combinationRecommendedList;
            }
            // 推荐处方列表, 由于之后也没有了，因此这里为了防止报错，给个默认值
            if (ObjectUtil.isEmpty(queryrPrescriptionListReq.getAgencyId())) {
                queryrPrescriptionListReq.setAgencyId(AgencyTypeEnum.TONGLU.getCode());
            }
            queryrPrescriptionListReq.setPrescriptionSnList(null);
            // 20250618 预病历版本号兼容逻辑 （医生端接口给BD端用）
            combinationRecommendedList.addAll(prescriptionRecommendService.recommendedList(queryrPrescriptionListReq));
        }
        return combinationRecommendedList;
    }

    /**
     * 查询推荐组合方药品信息
     */
    private List<PrescriptionRecommendedVO> queryCombinationRecommendedList(QueryrPrescriptionListReq queryrPrescriptionListReq, Boolean combinationRecommendDisplayPartOneTemp, Boolean detailInfoShowFlag, Boolean effectiveRateFlag) {
        List<PrescriptionRecommendedVO> resultList = new ArrayList<>();
        Long ucDoctorId = queryrPrescriptionListReq.getUcDoctorId();
        // 查找对应的组合方ID(去重)
        List<DiagnosisVO> diagnosisVOList = queryrPrescriptionListReq.getDiagnosisVOList();
        List<String> prescriptionSnList = queryrPrescriptionListReq.getPrescriptionSnList();
        String combinationPrescriptionNameKey = queryrPrescriptionListReq.getCombinationPrescriptionNameKey();
        List<Long> combinationIds = new ArrayList<>();
        Set<Long> mainCombinationIdSet = new HashSet<>();
        if (CollectionUtil.isEmpty(diagnosisVOList) && CollectionUtil.isEmpty(prescriptionSnList)) {
            return Lists.newArrayList();
        }
        if (CollectionUtil.isNotEmpty(diagnosisVOList)) {
            DiagnosisVO mainDiagnosis = diagnosisVOList.get(0);
            List<Long> mainIds = combinationPrescriptionDiagnosisService.selectCombinationIdByDiagnosisVO(Collections.singletonList(mainDiagnosis));
            // 主诊断推荐方ID
            mainCombinationIdSet.addAll(mainIds);
            combinationIds.addAll(mainIds);

            List<DiagnosisVO> otherDiagnoses = diagnosisVOList.subList(1, diagnosisVOList.size());
            if (CollectionUtil.isNotEmpty(otherDiagnoses)) {
                List<Long> otherIds = combinationPrescriptionDiagnosisService.selectCombinationIdByDiagnosisVO(otherDiagnoses);
                combinationIds.addAll(otherIds);
            }
        }
        if (CollectionUtil.isNotEmpty(prescriptionSnList)) {
            List<Long> combinationIdList = this.selectCombinationIdBySnList(prescriptionSnList);
            combinationIds.addAll(combinationIdList);
        }
        if (StrUtil.isNotEmpty(combinationPrescriptionNameKey)) {
            List<Long> combinationIdList = this.selectCombinationIdByNameKey(combinationPrescriptionNameKey);
            combinationIds.addAll(combinationIdList);
        }
        if (CollectionUtil.isEmpty(combinationIds)) {
            return Lists.newArrayList();
        }
        combinationIds = combinationIds.stream().distinct().collect(Collectors.toList());
        // 查找对应的组合方信息
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = getCombinationPrescriptionEntities(queryrPrescriptionListReq, combinationIds);
        if (CollectionUtil.isEmpty(combinationPrescriptionEntityList)) {
            return Lists.newArrayList();
        }
        // 明细Map
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationIdsV2(combinationIds);
        // 诊断Map
        Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = combinationPrescriptionDiagnosisService.selectDiagnosisToMapByCombinationIdsV2(combinationIds);
        // 批量查询所有的药品信息(拿出所有组合方下的药品编码code)
        Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap = detailMap.values().stream().flatMap(List::stream).collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineType));
        // 除协定方的skuInfo信息(该组合方下的所有药品信息)
        Set<String> codes = medicationDetailMap.values().stream().flatMap(List::stream).map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toSet());
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder()
                .recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).needQueryStock(Boolean.TRUE).allowQueryLabelInfo(Boolean.TRUE).needQueryUsage(Boolean.TRUE).build());
        Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
        // 协定方信息
        List<String> prescriptionSns = medicationDetailMap.getOrDefault(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), Lists.newArrayList()).stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).distinct().collect(Collectors.toList());
        // 协定方Map
        Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryPrescriptionInfoMap(prescriptionSns);
        // 发货信息
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = prescriptionService.getOnlyDeliveryMsg(new HashSet<>(prescriptionSns));
        // 协定方的成分信息
        Map<String, List<AgreementIngredientInfoVO>> agreementIngredientInfoByMap = prescriptionService.getAgreementIngredientInfoByMap(prescriptionSns, queryrPrescriptionListReq.getUcDoctorId(), queryrPrescriptionListReq.getCurrentRoleId());
        // 查询当前医生所在的项目ID
        List<ActivityJoinResponse> activityJoinResponses = ucUserFacadePlus.joinProjectDoctorAndPatient(AccountTypeEnum.DOCTOR.getValue(), ucDoctorId);
        List<Long> doctorProjectIdList = activityJoinResponses.stream().filter(a -> ObjectUtil.equals(ActivityProjectStatusEnum.IN_PROGRESS.getValue(), a.getProjectStatus())).map(ActivityJoinResponse::getProjectId).distinct().collect(Collectors.toList());
        List<CalculateCombinationTotalPriceRequest> calculatePriceRequestList = new ArrayList<>();
        // 详情数据单独处理
        Map<String, Integer> doctorUseNumMap = Maps.newHashMap();
        if (detailInfoShowFlag) {
            // 使用人数
            doctorUseNumMap = prescriptionInstanceRelationService.getDoctorUseNumProtocolByPrescriptionSnBatch(prescriptionSns);
        }
        for (CombinationPrescriptionEntity combinationPrescriptionEntity : combinationPrescriptionEntityList) {
            boolean filterSourceDoctor = Boolean.FALSE;
            PrescriptionRecommendedVO vo = new PrescriptionRecommendedVO();
            if (!checkProjectCombinationPrescription(combinationPrescriptionEntity, doctorProjectIdList, ucDoctorId, vo)) {
                continue;
            }
            vo.setFromMainDiagnosis(mainCombinationIdSet.contains(combinationPrescriptionEntity.getId()));
            vo.setBusinessName(combinationPrescriptionEntity.getCombinationPrescriptionName());
            vo.setId(combinationPrescriptionEntity.getId());
            vo.setBusinessCode(combinationPrescriptionEntity.getCombinationSn());
            vo.setAgencyId(queryrPrescriptionListReq.getAgencyId());
            List<Integer> combinationType = combinationPrescriptionEntity.getCombinationType();
            if (CollectionUtil.isNotEmpty(combinationType) && combinationType.toString().contains(",")) {
                vo.setPrescriptionBusinessType(CombinationPrescriptionTypeEnum.UNION_USE_DRUG.getCode());
            } else {
                vo.setPrescriptionBusinessType(CombinationPrescriptionTypeEnum.getCodeFromString(combinationType.toString()));
            }
            vo.setSuggestWeight(combinationPrescriptionEntity.getSuggestWeight());
            // 用药周期
            vo.setMedicalCycle(combinationPrescriptionEntity.getSingleTreatmentDays() + "天");
            // 明细
            List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(combinationPrescriptionEntity.getId());
            List<CombinationMedicationVO> combinationMedicationVOList = new ArrayList<>();
            List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOList = new ArrayList<>();
            List<PrescriptionVO> prescriptionVOList = new ArrayList<>();
            filterSourceDoctor = convertCombinationPrescriptionDetail(combinationRecommendDisplayPartOneTemp, combinationPrescriptionDetailList, prescriptionVOMap, agreementDeliveryInfoMap, ucDoctorId, prescriptionVOList, filterSourceDoctor, skuInfoVOMap, combinationMedicationVOList, recommendedDetailVOList, vo, doctorUseNumMap, agreementIngredientInfoByMap);
            if (filterSourceDoctor) {
                continue;
            }
            vo.setPrescriptionVOList(prescriptionVOList.stream().filter(p -> Objects.nonNull(p.getPrescriptionSn())).collect(Collectors.toList()));
            vo.setRecommendedDetailVOList(recommendedDetailVOList.stream().filter(r -> Objects.nonNull(r.getSkuCode())).collect(Collectors.toList()));
            vo.setDiagnosesVOList(buildDiagnosisVO(diagnosisMap.getOrDefault(combinationPrescriptionEntity.getId(), Lists.newArrayList())));
            // 价格请求
            CalculateCombinationTotalPriceRequest calculateCombinationTotalPriceRequest = new CalculateCombinationTotalPriceRequest();
            calculateCombinationTotalPriceRequest.setCombinationMedicationList(combinationMedicationVOList);
            calculateCombinationTotalPriceRequest.setCombinationId(combinationPrescriptionEntity.getId());
            calculatePriceRequestList.add(calculateCombinationTotalPriceRequest);

            convertPrescriptionSortTypeToVO(vo);
            resultList.add(vo);
        }
        // 填充价格
        convertTotalPrice(calculatePriceRequestList, resultList);
        return resultList;
    }

    private List<Long> selectCombinationIdByNameKey(String combinationPrescriptionNameKey) {
        if (StrUtil.isEmpty(combinationPrescriptionNameKey)) {
            return Lists.newArrayList();
        }
        List<CombinationPrescriptionEntity> list = this.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .like(CombinationPrescriptionEntity::getCombinationPrescriptionName, combinationPrescriptionNameKey)
                .eq(CombinationPrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .select(CombinationPrescriptionEntity::getId));
        return list.stream()
                .map(CombinationPrescriptionEntity::getId)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<DiagnosisVO> buildDiagnosisVO(List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList) {
        return combinationPrescriptionDiagnosisList.stream().filter(c -> ObjectUtil.equals(DiagnosisVO.DIAGNOSIS, c.getDiagnosisType())).map(entity -> {
            DiagnosisVO vo = new DiagnosisVO();
            vo.setId(entity.getDiagnosisId());
            vo.setName(StringUtils.defaultString(entity.getDiagnosisName()));
            vo.setDiagnosisType(DiagnosisVO.DIAGNOSIS);
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 项目推荐方的优先判断
     * 是项目推荐方+专科医生，如果该医生不是，则需要剔除，返回false
     * 普通推荐方+项目推荐方，进行展示，返回true
     */
    private boolean checkProjectCombinationPrescription(CombinationPrescriptionEntity combinationPrescriptionEntity, List<Long> doctorProjectIdList, Long ucDoctorId, PrescriptionRecommendedVO vo) {
        // 1.先判断projectId是否一致，一致走项目推荐方逻辑
        List<Long> combinationProjectIds = combinationPrescriptionEntity.getProjectIds();
        vo.setProjectIds(combinationProjectIds);
        vo.setRelationCombinationSnList(combinationPrescriptionEntity.getRelationCombinationSn());
        // 医生所在项目下包含的所有项目推荐方（包括专科医生） disjoint()方法有共同的元素，返回false
        if (CollectionUtil.isNotEmpty(combinationProjectIds)) {
            if (combinationProjectIds.stream().noneMatch(doctorProjectIdList::contains)) {
                // 推荐方是另外的项目推荐方，不是这个医生所处项目的项目推荐方，需要剔除
                return Boolean.FALSE;
            }
            // 是项目推荐方
            // 2.判断一下uc_doctor_ids是否为null，如果不是，判断一下当前医生是不是在里面，在里面赋值
            List<Long> ucDoctorIds = combinationPrescriptionEntity.getUcDoctorIds();
            if (CollectionUtil.isEmpty(ucDoctorIds)) {
                // 普通的项目推荐方
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROJECT_COMBINATION_PRESCRIPTION.getType());
            } else if (ucDoctorIds.contains(ucDoctorId)) {
                // 3.赋值，fromProjectCombination = true（项目推荐方+药品【专科医生】）
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.SPECIALIST_PROJECT_COMBINATION_PRESCRIPTION.getType());
            } else {
                // 专科医生，但是该医生不在里面（不进行展示）
                return Boolean.FALSE;
            }
        }
        // 普通推荐方 / 项目推荐方 / 项目推荐方专科医生
        return Boolean.TRUE;
    }

    private boolean convertCombinationPrescriptionDetail(Boolean combinationRecommendDisplayPartOneTemp, List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList, Map<String, PrescriptionVO> prescriptionVOMap, Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap, Long ucDoctorId, List<PrescriptionVO> prescriptionVOList, boolean filterSourceDoctor, Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap, List<CombinationMedicationVO> combinationMedicationVOList, List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOList, PrescriptionRecommendedVO vo, Map<String, Integer> doctorUseNumMap, Map<String, List<AgreementIngredientInfoVO>> agreementIngredientInfoByMap) {
        if (CollectionUtil.isEmpty(combinationPrescriptionDetailList)) {
            return filterSourceDoctor;
        }
        RecommendPrescriptionBussinessTypeEnum recommendPrescriptionBussinessTypeEnum = null;
        for (CombinationPrescriptionDetailEntity combinationPrescriptionDetail : combinationPrescriptionDetailList) {
            CombinationMedicationVO combinationMedicationVO = new CombinationMedicationVO();
            PrescriptionRecommendedVO.RecommendedDetailVO recommendedDetailVO = new PrescriptionRecommendedVO.RecommendedDetailVO();
            if (Objects.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), combinationPrescriptionDetail.getMedicineType())) {
                // 协定方
                PrescriptionVO sourcePrescription = prescriptionVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                PrescriptionVO prescriptionVO = new PrescriptionVO();
                BeanUtils.copyProperties(sourcePrescription, prescriptionVO);
                // 协定方类型处理
                recommendPrescriptionBussinessTypeEnum = getRecommendPrescriptionBussinessTypeEnum(prescriptionVO, ucDoctorId, recommendPrescriptionBussinessTypeEnum);
                AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.get(combinationPrescriptionDetail.getMedicineCode());
                if (Objects.nonNull(prescriptionVO)) {
                    if (Objects.nonNull(agreementDeliveryInfoVO)) {
                        prescriptionVO.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                    }
                    ChinesePrescriptionInfoVO chinesePrescriptionInfo = prescriptionVO.getChinesePrescriptionInfo();
                    // 额外信息填充
                    if (ObjectUtil.isNotEmpty(chinesePrescriptionInfo)) {
                        chinesePrescriptionInfo.setDosageTypeStr(DosageTypeEnum.getNameByType(chinesePrescriptionInfo.getDosageType()));
                        Integer doctorUseNumProtocol = doctorUseNumMap.get(prescriptionVO.getPrescriptionSn());
                        chinesePrescriptionInfo.setDoctorUseNum(prescriptionRecommendHandler.getDoctorUseNumProtocolByMap(doctorUseNumProtocol, chinesePrescriptionInfo.getDoctorUseNum()));
                        chinesePrescriptionInfo.setPrice(BigDecimalUtil.F2Y(chinesePrescriptionInfo.getPrice().longValue()));
                        prescriptionVO.setFrequency(prescriptionVO.getFrequency() + chinesePrescriptionInfo.getBaseFrequencyNum());
                        if (DosageTypeEnum.DISPENSING_GRANULES.getType().equals(chinesePrescriptionInfo.getDosageType())) {
                            prescriptionVO.setIconInfo(aggreementDispensingGranulesIcon);
                        } else if (DosageTypeEnum.PILLS.getType().equals(chinesePrescriptionInfo.getDosageType())) {
                            prescriptionVO.setIconInfo(aggreementPillsIcon);
                        } else if (DosageTypeEnum.PULVIS.getType().equals(chinesePrescriptionInfo.getDosageType())) {
                            prescriptionVO.setIconInfo(aggreementPulvisIcon);
                        }
                    }
                    List<AgreementIngredientInfoVO> agreementIngredientInfoVOS = agreementIngredientInfoByMap.get(prescriptionVO.getPrescriptionSn());
                    prescriptionVO.setIngredientInfo(agreementIngredientInfoVOS);
                    prescriptionVO.setQuantity(combinationPrescriptionDetail.getMedicineNum());
                    // 判断子类型11:医生自研合作 12:科室合作 13:平台
                    // 首先得是合作（下面有自研和科室）
                    if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), prescriptionVO.getSourceType())) {
                        // 判断自研和科室
                        if (ObjectUtil.notEqual(prescriptionVO.getSourceUcId(), 0L) && ObjectUtil.equals(prescriptionVO.getSourceUcId(), ucDoctorId)) {
                            // 自研
                            prescriptionVO.setSourceSubType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType());
                        } else if (CollectionUtil.isNotEmpty(prescriptionVO.getSelfRecommendDoctorIds()) && prescriptionVO.getSelfRecommendDoctorIds().contains(ucDoctorId)) {
                            // 科室
                            prescriptionVO.setSourceSubType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType());
                        }
                    } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.PLATFORM.getValue(), prescriptionVO.getSourceType())) {
                        // 平台
                        prescriptionVO.setSourceSubType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType());
                    }
                    prescriptionVOList.add(prescriptionVO);
                    combinationMedicationVO.setMedicationName(prescriptionVO.getPrescriptionName());
                    // !医生本人 (说明需要过滤) && !科室合作的selfRecommendDoctorIds
                    if (!combinationRecommendDisplayPartOneTemp
                            && (ObjectUtil.notEqual(0L, prescriptionVO.getSourceUcId()) && ObjectUtil.notEqual(prescriptionVO.getSourceUcId(), ucDoctorId))
                            && (CollectionUtil.isEmpty(prescriptionVO.getSelfRecommendDoctorIds()) || CollectionUtil.isNotEmpty(prescriptionVO.getSelfRecommendDoctorIds()) && !prescriptionVO.getSelfRecommendDoctorIds().contains(ucDoctorId))) {
                        filterSourceDoctor = Boolean.TRUE;
                    }
                }
            } else {
                List<MedicineDetailInfoVO> skuInfoVOS = skuInfoVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                    MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0); // 信息都一致，数量不同
                    combinationMedicationVO.setMedicationName(skuInfoVO.getSkuName());
                    recommendedDetailVO.setSkuId(skuInfoVO.getSkuId());
                    recommendedDetailVO.setSkuName(skuInfoVO.getSkuName());
                    recommendedDetailVO.setSkuStatus(skuInfoVO.getSkuStatus());
                    recommendedDetailVO.setPrice(BigDecimalUtil.F2Y(skuInfoVO.getPrice()));
                    recommendedDetailVO.setImageUrl(skuInfoVO.getImageUrl());
                    recommendedDetailVO.setUsageInfo(skuInfoVO.getUsageInfo());
                    recommendedDetailVO.setSkuLabelInfoVOList(BeanUtil.copyToList(skuInfoVO.getSkuLabelInfoVOList(), SkuLabelInfoVO.class));
                    recommendedDetailVO.setSkuCanStockDTOList(BeanUtil.copyToList(skuInfoVO.getSkuCanStockDTOList(), SkuCanStockDTO.class));
                    UsageDetailDTO medicationDefaultUsageVO = BeanUtil.copyProperties(skuInfoVO.getUsageDetailVO(), UsageDetailDTO.class);
                    recommendedDetailVO.setMedicationDefaultUsageVO(medicationDefaultUsageVO);
                }
                recommendedDetailVO.setProductType(combinationPrescriptionDetail.getMedicineType());
                recommendedDetailVO.setSkuCode(combinationPrescriptionDetail.getMedicineCode());
                recommendedDetailVO.setQuantity(combinationPrescriptionDetail.getMedicineNum());
            }
            combinationMedicationVO.setMedicationType(combinationPrescriptionDetail.getMedicineType());
            combinationMedicationVO.setMedicationCode(combinationPrescriptionDetail.getMedicineCode());
            combinationMedicationVO.setMedicationNum(combinationPrescriptionDetail.getMedicineNum());
            combinationMedicationVOList.add(combinationMedicationVO);

            recommendedDetailVOList.add(recommendedDetailVO);
        }
        if (Objects.nonNull(recommendPrescriptionBussinessTypeEnum)) {
            vo.setPrescriptionBusinessSubType(recommendPrescriptionBussinessTypeEnum.getType());
        }
        return filterSourceDoctor;
    }

    private static void convertPrescriptionSkuMap(List<PrescriptionRecommendedVO> prescriptionRecommendedVOList, Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap, Map<String, List<String>> prescriptionSkuMap) {
        for (PrescriptionRecommendedVO prescriptionRecommendedVO : prescriptionRecommendedVOList) {
            List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(prescriptionRecommendedVO.getId());
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDetailList)) {
                List<String> skuCodes = combinationPrescriptionDetailList.stream()
                        .filter(c -> !ProductTypeEnum.HEALTH.getCode().equals(c.getMedicineType()))
                        .map(CombinationPrescriptionDetailEntity::getMedicineCode)
                        .collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(skuCodes)) {
                    prescriptionSkuMap.put(prescriptionRecommendedVO.getBusinessCode(), skuCodes);
                }
            }
        }
    }

    private List<CombinationPrescriptionEntity> getCombinationPrescriptionEntities(QueryrPrescriptionListReq queryrPrescriptionListReq, List<Long> combinationIds) {
        return this.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(combinationIds), CombinationPrescriptionEntity::getId, combinationIds)
                .in(queryrPrescriptionListReq.getUseStateFlag(), CombinationPrescriptionEntity::getUseState, Arrays.asList(queryrPrescriptionListReq.getUseStateCode(), PrescriptionUseStateEnum.getAutoCodeByManualCode(queryrPrescriptionListReq.getUseStateCode())))
                .eq(queryrPrescriptionListReq.getEfficientStatusFlag(), CombinationPrescriptionEntity::getEfficientStatus, queryrPrescriptionListReq.getEfficientStatusValue())
                .eq(ObjectUtil.isNotEmpty(queryrPrescriptionListReq.getAgencyId()), CombinationPrescriptionEntity::getAgencyId, queryrPrescriptionListReq.getAgencyId())
                .eq(CombinationPrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    /**
     * 通过SN查询推荐方IdList
     */
    private List<Long> selectCombinationIdBySnList(List<String> prescriptionSnList) {
        if (CollectionUtil.isEmpty(prescriptionSnList)) {
            return Lists.newArrayList();
        }
        List<CombinationPrescriptionEntity> list = this.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .in(CombinationPrescriptionEntity::getCombinationSn, prescriptionSnList)
                .eq(CombinationPrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .select(CombinationPrescriptionEntity::getId));
        return list.stream()
                .map(CombinationPrescriptionEntity::getId)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 给返回的vo类设置对应的排序Sort值（供排序所用）
     * 处方来源类型 1:平台 2:医生 3:合作
     * 合作下面有自研和科室
     */
    private void convertPrescriptionSortTypeToVO(PrescriptionRecommendedVO vo) {
        // 有项目ID，说明是项目推荐方，不进行赋值
        if (CollectionUtil.isNotEmpty(vo.getProjectIds())) {
            // 项目推荐方
            return;
        } else if (ObjectUtil.equals(CombinationPrescriptionTypeEnum.UNION_USE_DRUG.getCode(), vo.getPrescriptionBusinessType())) {
            // 联合用药
            if (ObjectUtil.equals(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType(), vo.getPrescriptionBusinessSubType())) {
                // 医生自研
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_SC_AND_RECOMMENDED_PRESCRIPTION_P.getType());
            } else if (ObjectUtil.equals(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType(), vo.getPrescriptionBusinessSubType())) {
                // 科室合作
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_DC_AND_RECOMMENDED_PRESCRIPTION_P.getType());
            } else if (ObjectUtil.equals(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType(), vo.getPrescriptionBusinessSubType())) {
                // 平台
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_P_AND_OTHER.getType());
            } else {
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.OTHERS.getType());
            }
        } else if (ObjectUtil.equals(CombinationPrescriptionTypeEnum.PROTOCOL_PRESCRIPTION.getCode(), vo.getPrescriptionBusinessType())) {
            // 协定方
            if (ObjectUtil.equals(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType(), vo.getPrescriptionBusinessSubType())) {
                // 医生自研
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType());
            } else if (ObjectUtil.equals(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType(), vo.getPrescriptionBusinessSubType())) {
                // 科室合作
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType());
            } else {
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.OTHERS.getType());
            }
        } else if (ObjectUtil.notEqual(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType(), vo.getPrescriptionBusinessType())) {
            vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.OTHERS.getType());
        } else if (ObjectUtil.equals(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType(), vo.getPrescriptionBusinessType())) {
            if (ObjectUtil.equals(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION_DOCTOR.getType(), vo.getPrescriptionBusinessSubType())) {
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.RECOMMENDED_PRESCRIPTION_DOCTOR.getType());
            }
        }
        // 单独的1号方
        if (combinationRecommendDisplayPartOne) {
            List<String> combinationSnList = Arrays.stream(combinationPrescriptionPartOneList.split(",")).collect(Collectors.toList());
            if (combinationSnList.contains(vo.getBusinessCode())) {
                vo.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_PART_ONE.getType());
            }
        }
        if (ObjectUtil.isEmpty(vo.getPrescriptionSortType())) {
            // 没有符合类型（放在最后面，目前限定99）
            vo.setPrescriptionSortType(99);
        }
    }

    /**
     * 填充价格
     */
    private void convertTotalPrice(List<CalculateCombinationTotalPriceRequest> calculatePriceRequestList, List<PrescriptionRecommendedVO> resultList) {
        Map<Long, CalculateCombinationTotalPriceVO> map = calculateCombinationPrescriptionTotalPrices(calculatePriceRequestList);
        Map<String, PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOMap;
        for (PrescriptionRecommendedVO r : resultList) {
            Map<String, PackageInfoDTO> packageInfoDTOMap = new HashMap<>();
            CalculateCombinationTotalPriceVO calculateCombinationTotalPriceVO = map.get(r.getId());
            if (Objects.isNull(calculateCombinationTotalPriceVO)) {
                continue;
            }
            // 计算总价格并设置
            BigDecimal totalPrice = calculateCombinationTotalPriceVO.getTotalPrice();
            r.setTotalPrice(BigDecimalUtil.F2Y(totalPrice.longValue()));

            // 处理套餐数据
            List<PackageInfoDTO> packageInfoDTOList = calculateCombinationTotalPriceVO.getPackageInfoDTOList();
            if (CollectionUtil.isNotEmpty(packageInfoDTOList)) {
                packageInfoDTOList.forEach(packageInfoDTO -> packageInfoDTOMap.put(packageInfoDTO.getSkuCode(), packageInfoDTO));
            }
            // 获取推荐的详情并更新套餐信息
            recommendedDetailVOMap = r.getRecommendedDetailVOList().stream()
                    .collect(Collectors.toMap(PrescriptionRecommendedVO.RecommendedDetailVO::getSkuCode, p -> p, (v1, v2) -> v1));
            recommendedDetailVOMap.forEach((skuCode, recommendedDetailVO) -> {
                PackageInfoDTO packageInfoDTO = packageInfoDTOMap.get(skuCode);
                if (Objects.nonNull(packageInfoDTO)) {
                    recommendedDetailVO.setActivityPackageFlag(Boolean.TRUE);
                    recommendedDetailVO.setActivityPackageName(packageInfoDTO.getActivityPackageName());
                    recommendedDetailVO.setActivityPackageCode(packageInfoDTO.getActivityPackageCode());
                }
            });
        }
    }

    /**
     * 批量计算价格
     * 最小精度误差的方案，例如：你这里有个18盒的套餐，当你推荐方中有18盒的这个商品，那就直接用这个套餐的总价，也就是2500。如果是19盒，那么就是18盒的套餐总价+1盒的套餐单价（2500+138.89）
     */
    public Map<Long, CalculateCombinationTotalPriceVO> calculateCombinationPrescriptionTotalPrices(List<CalculateCombinationTotalPriceRequest> requests) {
        Map<Long, CalculateCombinationTotalPriceVO> map = new HashMap<>();
        if (CollectionUtil.isEmpty(requests)) {
            log.info("批量计算组合方总价入参为空");
            return map;
        }
        List<CombinationMedicationVO> allCombinationMedications = requests.stream().flatMap(request -> request.getCombinationMedicationList().stream()).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(allCombinationMedications)) {
            log.info("所有请求中药品列表为空");
            return map;
        }
        // 分类药品
        List<CombinationMedicationVO> combinationPrescriptionList = allCombinationMedications.stream()
                .filter(c -> ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicationType()))
                .collect(Collectors.toList());
        List<CombinationMedicationVO> otherCombinationMedicationList = allCombinationMedications.stream()
                .filter(c -> ObjectUtil.notEqual(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicationType()))
                .collect(Collectors.toList());
        // 批量查询协定方药品价格
        Map<String, ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntityMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(combinationPrescriptionList)) {
            List<String> prescriptionSns = combinationPrescriptionList.stream()
                    .map(CombinationMedicationVO::getMedicationCode)
                    .distinct()
                    .collect(Collectors.toList());
            chinesePrescriptionInfoEntityMap = chinesePrescriptionInfoService.queryMapByPrescriptionSnList(prescriptionSns);
        }
        // 批量查询套餐信息
        List<PackageInfoVO> packageInfoVOList = productFeignPlus.queryPackageInfoVOList(otherCombinationMedicationList);
        Map<String, List<PackageInfoVO>> packageInfoVOMap = CollectionUtil.isNotEmpty(packageInfoVOList)
                ? packageInfoVOList.stream().collect(Collectors.groupingBy(PackageInfoVO::getSkuCode))
                : Maps.newHashMap();
        // 批量查询其他药品的 SKU 信息
        Map<Integer, List<CombinationMedicationVO>> medicationDetailMap = otherCombinationMedicationList.stream()
                .collect(Collectors.groupingBy(CombinationMedicationVO::getMedicationType));
        Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap = getSkuInfoVOMap(medicationDetailMap);

        // 遍历每个请求并计算总价
        for (CalculateCombinationTotalPriceRequest request : requests) {
            List<PackageInfoDTO> packageInfoDTOList = new ArrayList<>();
            BigDecimal totalPrice = BigDecimal.ZERO;
            CalculateCombinationTotalPriceVO calculateCombinationTotalPriceVO = new CalculateCombinationTotalPriceVO();
            List<CombinationMedicationVO> combinationMedicationList = request.getCombinationMedicationList();
            List<CombinationMedicationVO> prescriptionList = combinationMedicationList.stream().filter(c -> ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicationType())).collect(Collectors.toList());
            List<CombinationMedicationVO> otherMedicationList = combinationMedicationList.stream().filter(c -> ObjectUtil.notEqual(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), c.getMedicationType())).collect(Collectors.toList());
            // 计算协定方价格
            if (!prescriptionList.isEmpty() && !chinesePrescriptionInfoEntityMap.isEmpty()) {
                for (CombinationMedicationVO combinationMedicationVO : prescriptionList) {
                    ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = chinesePrescriptionInfoEntityMap.get(combinationMedicationVO.getMedicationCode());
                    if (chinesePrescriptionInfoEntity != null) {
                        totalPrice = totalPrice.add(BigDecimal.valueOf(combinationMedicationVO.getMedicationNum()).multiply(BigDecimal.valueOf(chinesePrescriptionInfoEntity.getPrice())));
                    }
                }
            }
            // 计算其他药品的价格（涉及套餐）
            Set<String> medicationCodesToRemove = new HashSet<>();
            if (!packageInfoVOMap.isEmpty()) {
                for (CombinationMedicationVO combinationMedicationVO : otherMedicationList) {
                    // 这个code有多个套餐，匹配一下最近的
                    List<PackageInfoVO> packageInfoVOS = packageInfoVOMap.get(combinationMedicationVO.getMedicationCode());
                    PackageInfoVO packageInfoVO = null;
                    // 批量查的时候还需要判断一下数量是否符合规则
                    if (CollectionUtil.isNotEmpty(packageInfoVOS)) {
                        List<PackageInfoVO> packageList = packageInfoVOS.stream().filter(s -> combinationMedicationVO.getMedicationNum() >= s.getAmount()).sorted(Comparator.comparing(PackageInfoVO::getAmount).reversed()).collect(Collectors.toList());
                        packageInfoVO = CollectionUtil.isNotEmpty(packageList) ? packageList.iterator().next() : null;
                    }
                    if (Objects.nonNull(packageInfoVO) && packageInfoVO.getAmount() <= combinationMedicationVO.getMedicationNum()) {
                        // 计算药品数量和单价的总价
                        int fullPackageCount = combinationMedicationVO.getMedicationNum() / packageInfoVO.getAmount(); // 完整套餐数量
                        int remainingCount = combinationMedicationVO.getMedicationNum() % packageInfoVO.getAmount(); // 剩余药品数量
                        if (remainingCount == 0) {
                            // 说明整个套餐，直接用套餐值
                            totalPrice = totalPrice.add(BigDecimal.valueOf(packageInfoVO.getActivityPackagePrice()).multiply(BigDecimal.valueOf(fullPackageCount)));
                        } else {
                            // 计算每个完整套餐的价格和剩余药品的价格
                            BigDecimal fullPackagePrice = BigDecimal.valueOf(fullPackageCount).multiply(BigDecimal.valueOf(packageInfoVO.getActivityPackagePrice()));
                            BigDecimal remainingPrice = BigDecimal.valueOf(remainingCount).multiply(BigDecimal.valueOf(packageInfoVO.getSkuPrice()));
                            // 累加到总价格
                            totalPrice = totalPrice.add(fullPackagePrice).add(remainingPrice);
                        }
                        // 可能会有一个有套餐，一个没套餐的情况，因此有套餐的，就直接过滤掉
                        medicationCodesToRemove.add(combinationMedicationVO.getMedicationCode());
                        // 由于是批量获取，导致只要有就符合，因此需要在匹配一次
                        packageInfoDTOList.add(BeanUtil.copyProperties(packageInfoVO, PackageInfoDTO.class));
                    }
                }
            }
            // 移除套餐内已处理的药品
            if (!medicationCodesToRemove.isEmpty()) {
                otherMedicationList = otherMedicationList.stream()
                        .filter(c -> !medicationCodesToRemove.contains(c.getMedicationCode()))
                        .collect(Collectors.toList());
            }
            // 计算没有套餐的药品价格
            for (CombinationMedicationVO combinationMedicationVO : otherMedicationList) {
                List<MedicineDetailInfoVO> skuInfoVOS = skuInfoVOMap.get(combinationMedicationVO.getMedicationCode());
                if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                    MedicineDetailInfoVO matchedSku = skuInfoVOS.get(0);
                    if (matchedSku != null) {
                        BigDecimal tempPrice = BigDecimal.valueOf(matchedSku.getPrice()).multiply(BigDecimal.valueOf(combinationMedicationVO.getMedicationNum()));
                        totalPrice = totalPrice.add(tempPrice);
                    }
                }
            }
            // 设置总价和套餐信息
            calculateCombinationTotalPriceVO.setTotalPrice(totalPrice);
            if (!packageInfoDTOList.isEmpty()) {
                calculateCombinationTotalPriceVO.setActivityPackageFlag(Boolean.TRUE);
                calculateCombinationTotalPriceVO.setPackageInfoDTOList(packageInfoDTOList);
            }
            // 保存结果
            map.put(request.getCombinationId(), calculateCombinationTotalPriceVO);
        }
        return map;
    }

    /**
     * 校验库存和上架状态
     */
    private void validateStockAndStatus(List<PrescriptionRecommendedVO> resultList, Boolean checkCombinationFlag) {
        log.info("推荐方校验库存/上下架/使用状态, resultList.size:{}, checkCombinationFlag:{}", resultList.size(), checkCombinationFlag);
        if (CollectionUtil.isEmpty(resultList)) {
            return;
        }
        resultList.forEach(result -> {
            List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOList = result.getRecommendedDetailVOList();
            List<PrescriptionRecommendedVO.RecommendedDetailVO> tempRecommendedDetailVO = Lists.newArrayList();
            if (CollectionUtil.isNotEmpty(recommendedDetailVOList)) {
                tempRecommendedDetailVO = recommendedDetailVOList.stream()
                        // 等于上架状态 && 有库存 && 库存够
                        .filter(r -> ObjectUtil.equals(r.getSkuStatus(), SkuStatusEnum.SKU_UP.getCode())
                                && ObjectUtil.isNotEmpty(r.getSkuCanStockDTOList())
                                && r.getSkuCanStockDTOList().stream().anyMatch(s -> s.getAvailableQuantity() > r.getQuantity()))
                        .collect(Collectors.toList());
            }

            List<PrescriptionVO> prescriptionVOList = result.getPrescriptionVOList();
            List<PrescriptionVO> tempPrescriptionVO = Lists.newArrayList();
            if (CollectionUtil.isNotEmpty(prescriptionVOList)) {
                tempPrescriptionVO = prescriptionVOList.stream()
                        .filter(p -> ObjectUtil.equals(p.getEfficientStatus(), PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                                && (ObjectUtil.equals(p.getUseState(), PrescriptionUseStateEnum.USED.getCode())
                                || ObjectUtil.equals(p.getUseState(), PrescriptionUseStateEnum.USED_AUTOMATIC.getCode())))
                        .collect(Collectors.toList());
            }
            if (!tempRecommendedDetailVO.isEmpty() || !tempPrescriptionVO.isEmpty()) {
                // 展示过滤后的
                result.setRecommendedDetailVOList(tempRecommendedDetailVO);
                result.setPrescriptionVOList(tempPrescriptionVO);
            }
            // 说明全部都是下架 / 无库存(全展示)
            if (checkCombinationFlag) {
                // 校验，如果都是，那就是无库存/下架，照样返回，不展示
                result.setRecommendedDetailVOList(tempRecommendedDetailVO);
                result.setPrescriptionVOList(tempPrescriptionVO);
            }
        });
    }

    /**
     * 排序和limit限制
     */
    private List<PrescriptionRecommendedVO> applyDynamicSortingAndLimit(List<PrescriptionRecommendedVO> resultList, Boolean limitFlag) {
        List<SortRuleDTO> list = JSONUtil.toList(sortRuleList, SortRuleDTO.class);
        Comparator<PrescriptionRecommendedVO> sortConfig = SortRuleUtils.getComparatorFromConfig(list, PrescriptionRecommendedVO.class);
        // 动态排序规则 + 主诊断优先（当 sortType 和 suggestWeight 相同时）
        resultList = resultList.stream()
                .filter(Objects::nonNull)
                .sorted(sortConfig)
                .collect(Collectors.toList());
        // 如果启用 limit，则限制结果数量
        if (limitFlag) {
            resultList = resultList.stream().limit(combinationPrescriptionLimitCount).collect(Collectors.toList());
        }
        return resultList;
    }

    /**
     * 去重规则：
     * 1、由于心身临观两组推荐方中的“减压宁神方”重复，所以根据诊断推荐推荐方时，首先在项目推荐方中需要去重药品sku和数量完全一致的推荐方，优先取主诊断下的推荐方；
     * 2、此外如果项目推荐方和其他推荐方重复，优先取项目中的推荐方；
     * 3、特殊方一号方处理，如果被包含了，则删除，不然保留
     */
    public List<PrescriptionRecommendedVO> deduplicateRecommendations(List<PrescriptionRecommendedVO> originalList, Long ucDoctorId) {
        ObjectMapper mapper = new ObjectMapper();
        Map<Long, Long> deduplicateProjectSortMap = new HashMap<>();
        try {
            deduplicateProjectSortMap = mapper.readValue(deduplicateProjectSort, new TypeReference<Map<Long, Long>>() {});
        } catch (IOException e) {
            log.error("获取项目间排序配置失败:{}",deduplicateProjectSort,e);
        }
        // 项目拆分处理
        Map<Long, Long> finalDeduplicateProjectSortMap = deduplicateProjectSortMap;
        List<PrescriptionRecommendedVO> explodedList = originalList.stream()
                .flatMap(vo -> {
                    if (CollectionUtil.isEmpty(vo.getProjectIds())) {
                        vo.setProjectSort(0L);
                        return Stream.of(vo); // 无项目的推荐方(老推荐方)直接保留
                    } else {
                        return vo.getProjectIds().stream().map(projectId -> {
                            // 创建各个项目的推荐方副本，每个项目是不同的推荐方
                            PrescriptionRecommendedVO cloned = BeanUtil.copyProperties(vo, PrescriptionRecommendedVO.class);
                            cloned.setProjectIds(Collections.singletonList(projectId));
                            if (!finalDeduplicateProjectSortMap.isEmpty()&&Objects.nonNull(finalDeduplicateProjectSortMap.get(projectId))){
                                cloned.setProjectSort(finalDeduplicateProjectSortMap.get(projectId));
                            }else {
                                cloned.setProjectSort(0L);
                            }
                            return cloned;
                        });
                    }
                })
                .collect(Collectors.toList());

        // 分离有项目和无项目数据
        Map<Boolean, List<PrescriptionRecommendedVO>> partitioned = explodedList.stream().collect(Collectors.partitioningBy(vo -> CollectionUtil.isNotEmpty(vo.getProjectIds())));

        // 老推荐方数据
        List<PrescriptionRecommendedVO> finalList = new ArrayList<>(partitioned.get(false));
        // 每个项目下的项目推荐方+专科医生项目推荐方数据
        Map<Long, List<PrescriptionRecommendedVO>> projectGroupMap = partitioned.get(true).stream().collect(Collectors.groupingBy(vo -> vo.getProjectIds().get(0)));
        // 查询当前医生所在的项目ID
        List<ActivityJoinResponse> activityJoinResponses = ucUserFacadePlus.joinProjectDoctorAndPatient(AccountTypeEnum.DOCTOR.getValue(), ucDoctorId);
        List<Long> doctorProjectIdList = activityJoinResponses.stream().filter(a -> ObjectUtil.equals(ActivityProjectStatusEnum.IN_PROGRESS.getValue(), a.getProjectStatus())).map(ActivityJoinResponse::getProjectId).distinct().collect(Collectors.toList());
        // ===================== 核心去重逻辑 =====================
        // 存储需要排除的关联项目推荐方
        Set<String> excludedBusinessCodes = new HashSet<>();
        for (Map.Entry<Long, List<PrescriptionRecommendedVO>> entry : projectGroupMap.entrySet()) {
            List<PrescriptionRecommendedVO> projectGroup = entry.getValue();

            // 0. 再次过滤当前医生的所处项目情况
            List<PrescriptionRecommendedVO> filteredGroup = projectGroup.stream()
                    .filter(vo -> doctorProjectIdList.contains(vo.getProjectIds().get(0)))
                    .collect(Collectors.toList());
            // 如果过滤后的列表为空，可以跳过后续处理
            if (filteredGroup.isEmpty()) {
                continue;
            }

            // 1. 数据预处理（总项目推荐方所有的唯一数据）
            Map<PrescriptionRecommendedVO, CombinationMedicineSetDTO> medicineCache = buildMedicineCache(projectGroup);

            // 2. 分离项目推荐方和专科医生项目推荐方数据
            Map<Integer, List<PrescriptionRecommendedVO>> classifiedMap = projectGroup.stream().collect(Collectors.groupingBy(PrescriptionRecommendedVO::getPrescriptionSortType));

            List<PrescriptionRecommendedVO> projectList = classifiedMap.getOrDefault(RecommendPrescriptionSortTypeEnum.PROJECT_COMBINATION_PRESCRIPTION.getType(), Lists.newArrayList());
            List<PrescriptionRecommendedVO> ucDoctorProjectList = classifiedMap.getOrDefault(RecommendPrescriptionSortTypeEnum.SPECIALIST_PROJECT_COMBINATION_PRESCRIPTION.getType(), Lists.newArrayList());

            // 3. 项目推荐方内部去重（主诊断优先）
            List<PrescriptionRecommendedVO> deduplicateProjectList = processProjectRecommendationsByDiagnosis(projectList, medicineCache);

            // 4. 专科医生项目推荐方处理（新增两步操作）
            // 4.1 内部去重（主诊断优先）
            List<PrescriptionRecommendedVO> deduplicateUcDoctorProjectList = processProjectRecommendationsByDiagnosis(ucDoctorProjectList, medicineCache);

            // 4.2 关联去重（排除关联的项目推荐方）
            deduplicateUcDoctorProjectList = deduplicateUcDoctorProjectList.stream().filter(uc -> CollectionUtil.isNotEmpty(uc.getRelationCombinationSnList())).collect(Collectors.toList());

            // 4.3 收集需要排除的关联项目推荐方（新增）
            deduplicateUcDoctorProjectList.forEach(uc ->
                    excludedBusinessCodes.addAll(uc.getRelationCombinationSnList())
            );

            // 5. 特殊方处理（暂存最后处理）
            finalList.addAll(deduplicateProjectList);
            finalList.addAll(deduplicateUcDoctorProjectList);
        }

        // ===================== 特殊方处理 =====================
        // 排除被关联的普通推荐方（新增）
        finalList.removeIf(vo -> excludedBusinessCodes.contains(vo.getBusinessCode()));

        // 特殊方处理
        processSpecialRecommendations(finalList);

        // 不同项目间，配置了不同id的推荐方去重
        deduplicateBetweenDifferentProjects(finalList);

        return finalList;
    }

    private void deduplicateBetweenDifferentProjects(List<PrescriptionRecommendedVO> finalList) {
        if (CollectionUtils.isEmpty(finalList)) {
            return;
        }

        // 获取 projectIds 不为空的数据（已拆项目）
        List<PrescriptionRecommendedVO> validList = finalList.stream()
                .filter(vo -> CollectionUtils.isNotEmpty(vo.getProjectIds()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(validList)) {
            return;
        }

        try {
            // 构建每个 PrescriptionRecommendedVO 对应的药品组合 key 映射
            Map<PrescriptionRecommendedVO, CombinationMedicineSetDTO> setDTOMap = buildMedicineCache(validList);

            // 按 CombinationMedicineSetDTO 分组
            Map<CombinationMedicineSetDTO, List<PrescriptionRecommendedVO>> groupByCombination = setDTOMap.entrySet().stream()
                    .collect(Collectors.groupingBy(
                            Map.Entry::getValue,
                            Collectors.mapping(Map.Entry::getKey, Collectors.toList())
                    ));

            // 记录需要保留的 VO
            Set<PrescriptionRecommendedVO> toKeep = new HashSet<>();

            for (Map.Entry<CombinationMedicineSetDTO, List<PrescriptionRecommendedVO>> entry : groupByCombination.entrySet()) {
                List<PrescriptionRecommendedVO> group = entry.getValue();
                if (CollectionUtils.isEmpty(group)) {
                    continue;
                }

                // 按 projectSort 降序排序，保留排序值最大的一个（值相同只保留一个）
                group.sort(Comparator.comparing((PrescriptionRecommendedVO vo) -> Optional.ofNullable(vo.getProjectSort()).orElse(0L)).reversed());
                toKeep.add(group.get(0));
            }

            // 从 finalList 中移除未保留的数据
            finalList.removeIf(vo -> CollectionUtils.isNotEmpty(vo.getProjectIds()) && !toKeep.contains(vo));

        } catch (Exception e) {
            // 打印日志但不中断主流程
            log.warn("项目间去重失败，跳过去重逻辑", e);
        }
    }



    /**
     * 构建去重类（药品和协定方分开处理，用于包含处理）生成药品和协定方编码和数量一致的唯一标识
     */
    private Map<PrescriptionRecommendedVO, CombinationMedicineSetDTO> buildMedicineCache(List<PrescriptionRecommendedVO> list) {
        return list.stream().collect(Collectors.toMap(
                Function.identity(),
                vo -> new CombinationMedicineSetDTO(
                        // 药品集合（排序后生成）
                        Optional.ofNullable(vo.getRecommendedDetailVOList())
                                .orElse(Lists.newArrayList())
                                .stream()
                                .sorted(Comparator.comparing(PrescriptionRecommendedVO.RecommendedDetailVO::getSkuCode))
                                .map(d -> d.getSkuCode() + ":" + d.getQuantity())
                                .collect(Collectors.toSet()),
                        // 协定方集合（排序后生成）
                        Optional.ofNullable(vo.getPrescriptionVOList())
                                .orElse(Lists.newArrayList()).stream()
                                .sorted(Comparator.comparing(PrescriptionVO::getPrescriptionSn))
                                .map(p -> p.getPrescriptionSn() + ":" + p.getQuantity())
                                .collect(Collectors.toSet())
                )
        ));
    }

    /**
     * 项目推荐方 / 专科医生项目推荐方 内部去重（药品一致的情况下，主诊断优先）
     */
    private List<PrescriptionRecommendedVO> processProjectRecommendationsByDiagnosis(List<PrescriptionRecommendedVO> list, Map<PrescriptionRecommendedVO, CombinationMedicineSetDTO> cache) {
        return list.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                cache::get,
                                Function.identity(),
                                (v1, v2) -> v1.getFromMainDiagnosis() ? v1 : v2
                        ),
                        m -> new ArrayList<>(m.values())
                ));
    }

    /**
     * 一号方的特殊处理
     */
    private void processSpecialRecommendations(List<PrescriptionRecommendedVO> finalList) {
        Set<String> specialCodes = Arrays.stream(combinationPrescriptionPartOneList.split(",")).collect(Collectors.toSet());
        // 1. 获取所有特殊方（目前只有一个）
        List<PrescriptionRecommendedVO> specialList = finalList.stream()
                .filter(vo -> specialCodes.contains(vo.getBusinessCode()))
                .collect(Collectors.toList());

        if (specialList.isEmpty()) {
            return;
        }

        // 2. 构建药品集合缓存（包含所有非特殊方的药品信息）
        Map<PrescriptionRecommendedVO, CombinationMedicineSetDTO> allMedicineCache = buildMedicineCache(finalList.stream()
                .filter(vo -> !specialCodes.contains(vo.getBusinessCode()))
                .collect(Collectors.toList()));

        // 3. 构建特殊方药品缓存
        Map<PrescriptionRecommendedVO, CombinationMedicineSetDTO> specialMedicineCache = buildMedicineCache(specialList);

        // 4. 收集需要剔除的特殊方SN
        List<String> removedSnList = new ArrayList<>();

        // 5. 遍历所有特殊方
        for (PrescriptionRecommendedVO specialVo : specialList) {
            CombinationMedicineSetDTO specialSet = specialMedicineCache.get(specialVo);

            // 6. 检查是否存在非特殊方包含相同药品
            boolean existsDuplicate = allMedicineCache.values().stream()
                    .anyMatch(normalSet ->
                            normalSet.getMedicineUniqueSet().equals(specialSet.getMedicineUniqueSet()) &&
                                    normalSet.getPrescriptionUniqueSet().equals(specialSet.getPrescriptionUniqueSet())
                    );

            // 7. 存在重复则标记剔除
            if (existsDuplicate) {
                removedSnList.add(specialVo.getBusinessCode());
            }
        }

        // 8. 从finalList中移除需要剔除的特殊方
        finalList.removeIf(vo -> removedSnList.contains(vo.getBusinessCode()));
    }

    /**
     * 有效率治愈率的查询
     */
    private void convertEffectiveRateVO(List<PrescriptionRecommendedVO> resultList, List<DiagnosisVO> diagnosisVOList) {
        Map<String, EffectiveRateVO> effectiveRateVOMap = new HashMap<>();
        List<Long> combinationIds = resultList.stream().map(PrescriptionRecommendedVO::getId).collect(Collectors.toList());
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationIdsV2(combinationIds);
        try {
            Map<String, List<String>> prescriptionSkuMap = new HashMap<>();
            convertPrescriptionSkuMap(resultList, detailMap, prescriptionSkuMap);
            effectiveRateVOMap = adsHuihuiEffectResultStatService.selectBatchDiagnosisToRecommendEffectiveRate(prescriptionSkuMap, diagnosisVOList);
        } catch (Exception e) {
            log.error("查询推荐方有效率失败", e);
        }
        //有效率治愈率
        Map<String, EffectiveRateVO> finalEffectiveRateVOMap = effectiveRateVOMap;
        resultList.forEach(vo -> {
            if (ObjectUtil.notEqual(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType(), vo.getPrescriptionBusinessType())) {
                // 推荐处方单独计算
                vo.setEffectiveRateVO(finalEffectiveRateVOMap.getOrDefault(vo.getBusinessCode(), new EffectiveRateVO()));
            }
        });
    }

    @Override
    public Map<Long, CombinationPrescriptionDetailVO> getAllCombinationPrescription() {
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = this.list();
        if (CollectionUtil.isEmpty(combinationPrescriptionEntityList)) {
            log.info("批量查询组合方详情为空");
            return Maps.newHashMap();
        }
        List<Long> combinationIdList = combinationPrescriptionEntityList.stream().map(CombinationPrescriptionEntity::getId).collect(Collectors.toList());
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationIds(combinationIdList);
        Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = combinationPrescriptionDiagnosisService.selectDetailToMapByCombinationIds(combinationIdList);
        // 批量查询所有的药品信息(拿出所有组合方下的药品编码code)
        Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap = detailMap.values().stream()
                .flatMap(List::stream) // 展开每个组合方下的药品列表
                .collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineType));
        // 除协定方的skuInfo信息(该组合方下的所有药品信息)
        Set<String> codes = medicationDetailMap.values().stream().flatMap(List::stream).map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toSet());
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).build());
        Map<String, List<MedicineDetailInfoVO>> medicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
        // 协定方信息
        List<String> prescriptionSns = medicationDetailMap.getOrDefault(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(),
                Lists.newArrayList()).stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toList());
        List<PrescriptionEntity> prescriptionEntities = prescriptionService.selectBySnList(prescriptionSns);
        Map<String, PrescriptionEntity> prescriptionEntityMap = prescriptionEntities.stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, p -> p, (v1, v2) -> v1));
        List<CombinationPrescriptionDetailVO> vos = new ArrayList<>();
        for (CombinationPrescriptionEntity combinationPrescriptionEntity : combinationPrescriptionEntityList) {
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = new CombinationPrescriptionDetailVO();
            combinationPrescriptionDetailVO.setAgencyId(combinationPrescriptionEntity.getAgencyId());
            combinationPrescriptionDetailVO.setCombinationSn(combinationPrescriptionEntity.getCombinationSn());
            combinationPrescriptionDetailVO.setEfficientStatus(combinationPrescriptionEntity.getEfficientStatus());
            combinationPrescriptionDetailVO.setUseState(combinationPrescriptionEntity.getUseState());
            List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList = diagnosisMap.get(combinationPrescriptionEntity.getId());
            List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDiagnosisList)) {
                for (CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosis : combinationPrescriptionDiagnosisList) {
                    DiagnosisVO diagnosisVO = new DiagnosisVO();
                    diagnosisVO.setId(combinationPrescriptionDiagnosis.getDiagnosisId());
                    diagnosisVO.setName(combinationPrescriptionDiagnosis.getDiagnosisName());
                    diagnosisVO.setDiagnosisType(combinationPrescriptionDiagnosis.getDiagnosisType());
                    diagnosisVOList.add(diagnosisVO);
                }
            }
            combinationPrescriptionDetailVO.setDiagnosisList(diagnosisVOList);
            combinationPrescriptionDetailVO.setCombinationId(combinationPrescriptionEntity.getId());
            combinationPrescriptionDetailVO.setCombinationPrescriptionName(combinationPrescriptionEntity.getCombinationPrescriptionName());
            combinationPrescriptionDetailVO.setSort(combinationPrescriptionEntity.getSuggestWeight());
            combinationPrescriptionDetailVO.setBuildStatus(combinationPrescriptionEntity.getBuildStatus());
            List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(combinationPrescriptionEntity.getId());
            List<CombinationMedicationVO> combinationMedicationVOList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDetailList)) {
                for (CombinationPrescriptionDetailEntity combinationPrescriptionDetail : combinationPrescriptionDetailList) {
                    CombinationMedicationVO combinationMedicationVO = new CombinationMedicationVO();
                    if (ObjectUtil.isNotEmpty(prescriptionEntityMap) && Objects.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), combinationPrescriptionDetail.getMedicineType())) {
                        // 协定方
                        PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (Objects.nonNull(prescriptionEntity)) {
                            combinationMedicationVO.setMedicationName(prescriptionEntity.getPrescriptionName());
                            combinationMedicationVO.setSourceType(prescriptionEntity.getSourceType());
                        }
                    } else if (ObjectUtil.isNotEmpty(medicineDetailInfoVOMap)) {
                        List<MedicineDetailInfoVO> skuInfoVOS = medicineDetailInfoVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                            MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0); // 信息都一致，数量不同
                            combinationMedicationVO.setMedicationName(skuInfoVO.getSkuName());
                        }
                    }
                    combinationMedicationVO.setMedicationType(combinationPrescriptionDetail.getMedicineType());
                    combinationMedicationVO.setMedicationCode(combinationPrescriptionDetail.getMedicineCode());
                    combinationMedicationVO.setMedicationNum(combinationPrescriptionDetail.getMedicineNum());
                    CombinationUsageDosageVO usageDosage = combinationPrescriptionDetail.getUsageDosage();
                    if (Objects.nonNull(usageDosage)) {
                        combinationMedicationVO.setUsageDosage(usageDosage.getUsageDosage());
                        combinationMedicationVO.setMedicineUsageDetail(usageDosage.getMedicineUsageDetail());
                        combinationMedicationVO.setUsageInfo(usageDosage.getUsageInfo());
                    }
                    combinationMedicationVOList.add(combinationMedicationVO);
                }
            }
            combinationPrescriptionDetailVO.setCombinationMedicationList(combinationMedicationVOList);
            combinationPrescriptionDetailVO.setSingleTreatmentDays(combinationPrescriptionEntity.getSingleTreatmentDays());
            combinationPrescriptionDetailVO.setRecommendedMinTreatments(combinationPrescriptionEntity.getRecommendedMinTreatments());
            combinationPrescriptionDetailVO.setRecommendedMaxTreatments(combinationPrescriptionEntity.getRecommendedMaxTreatments());
            vos.add(combinationPrescriptionDetailVO);
        }
        return vos.stream().collect(Collectors.toMap(CombinationPrescriptionDetailVO::getCombinationId, c -> c, (v1, v2) -> v1));
    }

    @Override
    public Map<String, CombinationPrescriptionDetailVO> getCombinationDetailByName(List<String> nameList) {
        if (CollectionUtil.isEmpty(nameList)) {
            return Maps.newHashMap();
        }
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = this.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .in(CombinationPrescriptionEntity::getCombinationPrescriptionName, nameList)
                .eq(CombinationPrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(combinationPrescriptionEntityList)) {
            log.info("批量查询组合方详情为空");
            return Maps.newHashMap();
        }
        List<Long> combinationIdList = combinationPrescriptionEntityList.stream().map(CombinationPrescriptionEntity::getId).collect(Collectors.toList());
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationIds(combinationIdList);
        Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = combinationPrescriptionDiagnosisService.selectDetailToMapByCombinationIds(combinationIdList);
        // 批量查询SKU的药品信息(拿出所有组合方下的药品编码code)
        List<CombinationPrescriptionDetailEntity> allDetails = detailMap.values().stream().flatMap(List::stream).collect(Collectors.toList());
        Set<String> codes = allDetails.stream().filter(d -> ObjectUtil.notEqual(d, ProductTypeEnum.AGREEMENT_COMBINATION.getCode())).map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toSet());
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).build());
        Map<String, List<MedicineDetailInfoVO>> medicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
        // 协定方信息
        List<String> prescriptionSns = allDetails.stream().filter(d -> ObjectUtil.equals(d, ProductTypeEnum.AGREEMENT_COMBINATION.getCode())).map(CombinationPrescriptionDetailEntity::getMedicineCode).distinct().collect(Collectors.toList());
        List<PrescriptionEntity> prescriptionEntities = prescriptionService.selectBySnList(prescriptionSns);
        Map<String, PrescriptionEntity> prescriptionEntityMap = prescriptionEntities.stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, p -> p, (v1, v2) -> v1));
        List<CombinationPrescriptionDetailVO> vos = new ArrayList<>();
        for (CombinationPrescriptionEntity combinationPrescriptionEntity : combinationPrescriptionEntityList) {
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = new CombinationPrescriptionDetailVO();
            combinationPrescriptionDetailVO.setAgencyId(combinationPrescriptionEntity.getAgencyId());
            combinationPrescriptionDetailVO.setCombinationSn(combinationPrescriptionEntity.getCombinationSn());
            combinationPrescriptionDetailVO.setEfficientStatus(combinationPrescriptionEntity.getEfficientStatus());
            combinationPrescriptionDetailVO.setUseState(combinationPrescriptionEntity.getUseState());
            List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList = diagnosisMap.get(combinationPrescriptionEntity.getId());
            List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDiagnosisList)) {
                for (CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosis : combinationPrescriptionDiagnosisList) {
                    DiagnosisVO diagnosisVO = new DiagnosisVO();
                    diagnosisVO.setId(combinationPrescriptionDiagnosis.getDiagnosisId());
                    diagnosisVO.setName(combinationPrescriptionDiagnosis.getDiagnosisName());
                    diagnosisVO.setDiagnosisType(combinationPrescriptionDiagnosis.getDiagnosisType());
                    diagnosisVOList.add(diagnosisVO);
                }
            }
            combinationPrescriptionDetailVO.setDiagnosisList(diagnosisVOList);
            combinationPrescriptionDetailVO.setCombinationId(combinationPrescriptionEntity.getId());
            combinationPrescriptionDetailVO.setCombinationPrescriptionName(combinationPrescriptionEntity.getCombinationPrescriptionName());
            combinationPrescriptionDetailVO.setSort(combinationPrescriptionEntity.getSuggestWeight());
            combinationPrescriptionDetailVO.setBuildStatus(combinationPrescriptionEntity.getBuildStatus());
            List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(combinationPrescriptionEntity.getId());
            List<CombinationMedicationVO> combinationMedicationVOList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDetailList)) {
                for (CombinationPrescriptionDetailEntity combinationPrescriptionDetail : combinationPrescriptionDetailList) {
                    CombinationMedicationVO combinationMedicationVO = new CombinationMedicationVO();
                    if (ObjectUtil.isNotEmpty(prescriptionEntityMap) && Objects.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), combinationPrescriptionDetail.getMedicineType())) {
                        // 协定方
                        PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (Objects.nonNull(prescriptionEntity)) {
                            combinationMedicationVO.setMedicationName(prescriptionEntity.getPrescriptionName());
                            combinationMedicationVO.setSourceType(prescriptionEntity.getSourceType());
                        }
                    } else if (ObjectUtil.isNotEmpty(medicineDetailInfoVOMap)) {
                        List<MedicineDetailInfoVO> skuInfoVOS = medicineDetailInfoVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                            MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0); // 信息都一致，数量不同
                            combinationMedicationVO.setMedicationName(skuInfoVO.getSkuName());
                        }
                    }
                    combinationMedicationVO.setMedicationType(combinationPrescriptionDetail.getMedicineType());
                    combinationMedicationVO.setMedicationCode(combinationPrescriptionDetail.getMedicineCode());
                    combinationMedicationVO.setMedicationNum(combinationPrescriptionDetail.getMedicineNum());
                    CombinationUsageDosageVO usageDosage = combinationPrescriptionDetail.getUsageDosage();
                    if (Objects.nonNull(usageDosage)) {
                        combinationMedicationVO.setUsageDosage(usageDosage.getUsageDosage());
                        combinationMedicationVO.setMedicineUsageDetail(usageDosage.getMedicineUsageDetail());
                        combinationMedicationVO.setUsageInfo(usageDosage.getUsageInfo());
                    }
                    combinationMedicationVOList.add(combinationMedicationVO);
                }
            }
            combinationPrescriptionDetailVO.setCombinationMedicationList(combinationMedicationVOList);
            combinationPrescriptionDetailVO.setSingleTreatmentDays(combinationPrescriptionEntity.getSingleTreatmentDays());
            combinationPrescriptionDetailVO.setRecommendedMinTreatments(combinationPrescriptionEntity.getRecommendedMinTreatments());
            combinationPrescriptionDetailVO.setRecommendedMaxTreatments(combinationPrescriptionEntity.getRecommendedMaxTreatments());
            vos.add(combinationPrescriptionDetailVO);
        }
        return vos.stream().collect(Collectors.toMap(CombinationPrescriptionDetailVO::getCombinationPrescriptionName, c -> c, (v1, v2) -> v1));
    }

    @Override
    public Map<String, List<DiagnosisVO>> getAllDiagnosisByStr(List<String> keyList) {
        // 西医 dr_standard_diagnosis，中医 chinese_diagnosis
        List<com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO> diagnosisList = drDiagnosisService.selectAllList(keyList);
        List<DiagnosisVO> diagnosisVOList = BeanUtil.copyToList(diagnosisList, DiagnosisVO.class);
        if (CollectionUtil.isNotEmpty(diagnosisVOList)) {
            return diagnosisVOList.stream().collect(Collectors.groupingBy(DiagnosisVO::getName));
        }
        return Maps.newHashMap();
    }

    @Override
    public Map<String, CheckPrescriptionOrSkuInfoVO> getMapToPrescriptionOrSkuInfoVO(List<String> codeList) {
        if (CollectionUtil.isEmpty(codeList)) {
            log.info("查询code对应的sku信息或者协定方信息入参为空");
            return Maps.newHashMap();
        }
        Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryPrescriptionInfoMap(codeList);
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(
                MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(codeList)).needQueryStock(Boolean.TRUE)
                        .allowQueryLabelInfo(Boolean.TRUE).needQueryPackage(Boolean.TRUE).needQueryUsage(Boolean.TRUE).build());
        Map<String, CheckPrescriptionOrSkuInfoVO> map = new HashMap<>();
        if (ObjectUtil.isNotEmpty(prescriptionVOMap)) {
//            log.info("查询code对应的协定方信息, prescriptionVOMap.values:{}", prescriptionVOMap.values());
            for (PrescriptionVO prescriptionVO : prescriptionVOMap.values()) {
                CheckPrescriptionOrSkuInfoVO vo = new CheckPrescriptionOrSkuInfoVO();
                vo.setSkuType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
                vo.setPrescriptionVO(prescriptionVO);
                map.put(prescriptionVO.getPrescriptionSn(), vo);
            }
        }
        if (CollectionUtil.isNotEmpty(medicineDetailInfoVOS)) {
//            log.info("查询code对应的SKU信息, medicineDetailInfoVOS:{}", medicineDetailInfoVOS);
            for (MedicineDetailInfoVO medicineDetailInfoVO : medicineDetailInfoVOS) {
                CheckPrescriptionOrSkuInfoVO vo = new CheckPrescriptionOrSkuInfoVO();
                vo.setSkuType(medicineDetailInfoVO.getSkuType());
                MedicineDetailInfoDTO skuInfoVO = BeanUtil.copyProperties(medicineDetailInfoVO, MedicineDetailInfoDTO.class);
                vo.setSkuInfoVO(skuInfoVO);
                map.put(medicineDetailInfoVO.getSkuCode(), vo);
            }
        }
        return map;
    }

    @Override
    public Map<String, CheckPrescriptionOrSkuInfoVO> getPrescriptionInfoOrSkuInfoMap(List<String> codeList) {
        if (CollectionUtil.isEmpty(codeList)) {
            log.info("查询code对应的sku信息或者协定方信息入参为空");
            return Maps.newHashMap();
        }
        Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryAgreementPrescriptionVOMap(codeList);
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(
                MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(codeList)).needQueryStock(Boolean.TRUE)
                        .allowQueryLabelInfo(Boolean.TRUE).needQueryPackage(Boolean.TRUE).needQueryUsage(Boolean.TRUE).build());
        Map<String, CheckPrescriptionOrSkuInfoVO> map = new HashMap<>();
        if (ObjectUtil.isNotEmpty(prescriptionVOMap)) {
            for (PrescriptionVO prescriptionVO : prescriptionVOMap.values()) {
                CheckPrescriptionOrSkuInfoVO vo = new CheckPrescriptionOrSkuInfoVO();
                vo.setSkuType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
                vo.setPrescriptionVO(prescriptionVO);
                map.put(prescriptionVO.getPrescriptionSn(), vo);
            }
        }
        if (CollectionUtil.isNotEmpty(medicineDetailInfoVOS)) {
            for (MedicineDetailInfoVO medicineDetailInfoVO : medicineDetailInfoVOS) {
                CheckPrescriptionOrSkuInfoVO vo = new CheckPrescriptionOrSkuInfoVO();
                vo.setSkuType(medicineDetailInfoVO.getSkuType());
                MedicineDetailInfoDTO skuInfoVO = BeanUtil.copyProperties(medicineDetailInfoVO, MedicineDetailInfoDTO.class);
                vo.setSkuInfoVO(skuInfoVO);
                map.put(medicineDetailInfoVO.getSkuCode(), vo);
            }
        }
        return map;
    }

    @Override
    public List<PrescriptionRecommendedVO> recommendedListToCMS(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【CMS】排序预览 CombinationPrescriptionServiceImpl recommendedListV2 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        List<DiagnosisVO> diagnosisVOList = prescriptionRecommendedReq.getDiagnosisVOList();
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || CollectionUtil.isEmpty(diagnosisVOList)) {
            return Lists.newArrayList();
        }
        Long doctorId = prescriptionRecommendedReq.getDoctorId();
        Long ucDoctorId = 0L;
        if (ObjectUtil.isNotEmpty(doctorId) && ObjectUtil.notEqual(0L, doctorId)) {
            DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
            ucDoctorId = doctorVO.getUcUserId();
        }
        Integer agencyId = doctorFeignClient.getDoctorAgencyId(doctorId);
        List<Long> diagnosisIdList = getDiagnosisIds(prescriptionRecommendedReq);
        if (CollectionUtil.isEmpty(diagnosisIdList)) {
            return Lists.newArrayList();
        }
        ServletRequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        if (attributes != null) {
            attributes.setAttribute("CMS-COMBINATION", true, RequestAttributes.SCOPE_REQUEST);
        }
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(doctorId)
                .ucDoctorId(ucDoctorId)
                .diagnosisIdList(diagnosisIdList)
                .diagnosisVOList(diagnosisVOList)
                .agencyId(agencyId)
                .efficientStatusFlag(Boolean.TRUE)
                .efficientStatusValue(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                .useStateFlag(Boolean.TRUE)
                .useStateCode(PrescriptionUseStateEnum.USED.getCode())
                .currentRoleId(prescriptionRecommendedReq.getCurrentRoleId())
                .build();
        List<PrescriptionRecommendedVO> resultList = syncQueryCombinationInfoList(queryrPrescriptionListReq, Boolean.TRUE);
        // 去重规则
        resultList = deduplicateRecommendations(resultList, ucDoctorId);
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSortingAndLimit(resultList, Boolean.FALSE);
        resultList = resultList.stream().limit(combinationPrescriptionCMSLimitCount).collect(Collectors.toList());
        //有效率治愈率
        convertEffectiveRateVO(resultList, diagnosisVOList);
        // 进行校验(判断是否有库存，上架1)
        validateStockAndStatus(resultList, Boolean.FALSE);
        return resultList;
    }

    @Override
    public CombinationPrescriptionDetailVO recommendedDetail(Long combinationId) {
        CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = selectCombinationPrescriptionDetail(combinationId);
        if (ObjectUtil.isNotEmpty(combinationPrescriptionDetailVO)) {
            Integer modifyFrequency = prescriptionRecommendationRelationMapper.selectCount(Wrappers.<PrescriptionRecommendationRelation>lambdaQuery()
                    .eq(PrescriptionRecommendationRelation::getRecommendationSn, combinationPrescriptionDetailVO.getCombinationSn())
                    .eq(PrescriptionRecommendationRelation::getRecommendationModified, 1)
                    .eq(PrescriptionRecommendationRelation::getDelFlag, DelFlagEnum.NO.getValue()));
            combinationPrescriptionDetailVO.setModifyFrequency(modifyFrequency);
            return combinationPrescriptionDetailVO;
        }
        return null;
    }

    @Override
    public CombinationRecommendDetailVO recommendedPrescriptionDetailV2(Integer businessType, String combinationSn, Boolean checkCombinationFlag, Long ucDoctorId) {
        RecommendPrescriptionBussinessTypeEnum businessTypeEnum = RecommendPrescriptionBussinessTypeEnum.getByType(businessType);
        if (Objects.isNull(businessTypeEnum)) {
            log.warn("暂不支持该类型的推荐药品详情查询");
            return null;
        }
        CombinationRecommendDetailVO combinationRecommendDetailVO = null;
        if (businessTypeEnum.getType().equals(PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue()) ||
                businessTypeEnum.getType().equals(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()) ||
                businessTypeEnum.getType().equals(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()) ||
                businessTypeEnum.getType().equals(PrescriptionRelationBusinessTypeEnum.UNION_USE_DRUG.getValue())) {
            combinationRecommendDetailVO = recommendedPrescriptionDetail(combinationSn, ucDoctorId, checkCombinationFlag);
        }
        if (Objects.isNull(combinationRecommendDetailVO)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐药品不存在或已下架");
        }
        return combinationRecommendDetailVO;
    }

    /**
     * 获取组合方详情
     *
     * @param combinationSn        组合方SN
     * @param ucDoctorId
     * @param checkCombinationFlag 是否要校验组合方
     * @return
     */
    private CombinationRecommendDetailVO recommendedPrescriptionDetail(String combinationSn, Long ucDoctorId, Boolean checkCombinationFlag) {
        DoctorVO doctorVO;
        if (ObjectUtil.isNull(ucDoctorId)) {
            ucDoctorId = UserUtil.getUserId();
        }
        doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        // 查询组合方详情
        CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = queryCombinationPrescriptionDetail(combinationSn);
        if (ObjectUtil.isNull(combinationPrescriptionDetailVO)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方不存在");
        }
        if (ObjectUtil.notEqual(combinationPrescriptionDetailVO.getEfficientStatus(), PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                || (ObjectUtil.notEqual(combinationPrescriptionDetailVO.getUseState(), PrescriptionUseStateEnum.USED.getCode())
                && ObjectUtil.notEqual(combinationPrescriptionDetailVO.getUseState(), PrescriptionUseStateEnum.USED_AUTOMATIC.getCode()))) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方已下架");
        }
        Integer agencyId = doctorFeignClient.getDoctorAgencyIdByUcDoctorId(ucDoctorId);
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(Objects.nonNull(doctorVO) ? doctorVO.getId() : null)
                .ucDoctorId(ucDoctorId)
                .prescriptionSnList(Collections.singletonList(combinationSn))
                .agencyId(ObjectUtil.isNotEmpty(agencyId) ? agencyId : AgencyEnum.ALL.getCode())
                .efficientStatusFlag(Boolean.TRUE)
                .efficientStatusValue(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                .useStateFlag(Boolean.TRUE)
                .useStateCode(PrescriptionUseStateEnum.USED.getCode())
                .build();
        List<PrescriptionRecommendedVO> prescriptionRecommendedVOS = queryCombinationRecommendedList(queryrPrescriptionListReq, Boolean.FALSE, Boolean.TRUE, Boolean.TRUE);
        if (CollectionUtil.isEmpty(prescriptionRecommendedVOS)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方药品不存在");
        }
        validateStockAndStatus(prescriptionRecommendedVOS, checkCombinationFlag);
        PrescriptionRecommendedVO prescriptionRecommendedVO = prescriptionRecommendedVOS.get(0);
        if (checkCombinationFlag) {
            if (CollectionUtil.isEmpty(prescriptionRecommendedVO.getRecommendedDetailVOList()) && CollectionUtil.isEmpty(prescriptionRecommendedVO.getPrescriptionVOList())) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方已失效");
            }
        }
        CombinationRecommendDetailVO combinationRecommendDetailVO = new CombinationRecommendDetailVO();
        combinationRecommendDetailVO.setCombinationId(combinationPrescriptionDetailVO.getCombinationId());
        combinationRecommendDetailVO.setBusinessName(combinationPrescriptionDetailVO.getCombinationPrescriptionName());
        combinationRecommendDetailVO.setBusinessCode(combinationPrescriptionDetailVO.getCombinationSn());
        combinationRecommendDetailVO.setCombinationBusinessType(prescriptionRecommendedVO.getPrescriptionBusinessType());
        combinationRecommendDetailVO.setCombinationBusinessSubType(prescriptionRecommendedVO.getPrescriptionBusinessSubType());
        combinationRecommendDetailVO.setTotalPrice(prescriptionRecommendedVO.getTotalPrice());
        combinationRecommendDetailVO.setAgencyId(combinationPrescriptionDetailVO.getAgencyId());
        combinationRecommendDetailVO.setWesternDiagnoses(combinationPrescriptionDetailVO.getDiagnosisList().stream().filter(diagnosisVO -> ObjectUtil.equals(DiagnosisConstant.DIAGNOSIS, diagnosisVO.getDiagnosisType())).collect(Collectors.toList()));
        combinationRecommendDetailVO.setChineseDiagnoses(combinationPrescriptionDetailVO.getDiagnosisList().stream().filter(diagnosisVO -> ObjectUtil.equals(DiagnosisConstant.CHINESE_DIAGNOSIS, diagnosisVO.getDiagnosisType())).collect(Collectors.toList()));
        List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOList = prescriptionRecommendedVO.getRecommendedDetailVOList();
        List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOS = new ArrayList<>();
        for (PrescriptionRecommendedVO.RecommendedDetailVO r : recommendedDetailVOList) {
            if (ObjectUtil.isNotEmpty(r)) {
                PrescriptionRecommendedDetailVO.RecommendedDetailVO vo = PrescriptionRecommendedDetailVO.RecommendedDetailVO.builder()
                        .skuId(r.getSkuId())
                        .skuCode(r.getSkuCode())
                        .skuName(r.getSkuName())
                        .productType(r.getProductType())
                        .quantity(r.getQuantity())
                        .price(r.getPrice())
                        .imageUrl(r.getImageUrl())
                        .skuLabelInfoVOList(r.getSkuLabelInfoVOList())
                        .usageDetailVO(convertUsageDetail(r.getMedicationDefaultUsageVO()))
                        .usageInfo(r.getUsageInfo())
                        .effectiveRateVO(r.getEffectiveRateVO())
                        .activityPackageFlag(r.getActivityPackageFlag())
                        .activityPackageCode(r.getActivityPackageCode())
                        .activityPackageName(r.getActivityPackageName())
                        .build();
                recommendedDetailVOS.add(vo);
            }
        }
        combinationRecommendDetailVO.setRecommendedDetailVOList(recommendedDetailVOS);
        List<PrescriptionVO> prescriptionVOList = prescriptionRecommendedVO.getPrescriptionVOList();
        List<ProtocolPrescriptionVO> list = new ArrayList<>();
        for (PrescriptionVO prescriptionVO : prescriptionVOList) {
            ProtocolPrescriptionVO protocolPrescriptionVO = new ProtocolPrescriptionVO();
            protocolPrescriptionVO.setId(prescriptionVO.getId());
            protocolPrescriptionVO.setPrescriptionSn(prescriptionVO.getPrescriptionSn());
            protocolPrescriptionVO.setPrescriptionNumber(prescriptionVO.getPrescriptionNumber());
            protocolPrescriptionVO.setPrescriptionName(prescriptionVO.getPrescriptionName());
            protocolPrescriptionVO.setSourceType(prescriptionVO.getSourceType());
            UsageDosageVO usageDosageVO = prescriptionVO.getUsageDosage();
            ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosageVO, ChineseUsageDosageVO.class);
            chineseUsageDosageVO.setMode(usageDosageVO.getUsageMethod());
            chineseUsageDosageVO.setTakeTime(usageDosageVO.getUsageTime());
            chineseUsageDosageVO.setPostsNum(prescriptionVO.getQuantity());
            protocolPrescriptionVO.setUsageDosage(chineseUsageDosageVO);
            protocolPrescriptionVO.setVisibleMyself(ObjectUtil.isNotEmpty(prescriptionVO.getOneselfVisibleFlag()) && prescriptionVO.getOneselfVisibleFlag() == 1 && ucDoctorId.equals(prescriptionVO.getSourceUcId()));
            protocolPrescriptionVO.setIngredientInfo(prescriptionVO.getIngredientInfo());
//            protocolPrescriptionVO.setAdvice("");
            protocolPrescriptionVO.setDiagnosisSpecialType((protocolDiagnosisSpecialList.contains(prescriptionVO.getPrescriptionSn())) ? 1 : 0);
            protocolPrescriptionVO.setSyndromeSpecialType((protocolSyndromeSpecialList.contains(prescriptionVO.getPrescriptionSn())) ? 1 : 0);
            protocolPrescriptionVO.setFrequency(prescriptionVO.getFrequency());
            protocolPrescriptionVO.setSourceSubType(prescriptionVO.getSourceSubType());
            ChinesePrescriptionInfoVO chinesePrescriptionInfo = prescriptionVO.getChinesePrescriptionInfo();
            if (ObjectUtil.isNotEmpty(chinesePrescriptionInfo)) {
                protocolPrescriptionVO.setDosageTypeStr(DosageTypeEnum.getNameByType(chinesePrescriptionInfo.getDosageType()));
                protocolPrescriptionVO.setTaboo(chinesePrescriptionInfo.getPrescriptionTabooInfo());
                protocolPrescriptionVO.setDoctorUseNum(chinesePrescriptionInfo.getDoctorUseNum());
                protocolPrescriptionVO.setRecomReason(chinesePrescriptionInfo.getRecomReason());
                protocolPrescriptionVO.setSourceRemark(chinesePrescriptionInfo.getSourceRemark());
                protocolPrescriptionVO.setEfficacy(chinesePrescriptionInfo.getEfficacy());
                protocolPrescriptionVO.setBibliography(CollectionUtils.isNotEmpty(chinesePrescriptionInfo.getBibliography()) ? BeanUtil.copyToList(chinesePrescriptionInfo.getBibliography(), BibliographyVO.class) : Lists.newArrayList());
                protocolPrescriptionVO.setIndications(chinesePrescriptionInfo.getIndications());
                protocolPrescriptionVO.setPrice(BigDecimalUtil.F2Y(chinesePrescriptionInfo.getPrice().longValue()));
                protocolPrescriptionVO.setIconInfo(prescriptionVO.getIconInfo());
            }
            protocolPrescriptionVO.setDeliveryPromptMessage(prescriptionVO.getDeliveryPromptMessage());
            list.add(protocolPrescriptionVO);
        }
        combinationRecommendDetailVO.setProtocolPrescriptionVOList(list);
        combinationRecommendDetailVO.setFrequency(combinationPrescriptionDetailVO.getFrequency());
        combinationRecommendDetailVO.setSingleTreatmentDays(combinationPrescriptionDetailVO.getSingleTreatmentDays());
        combinationRecommendDetailVO.setRecommendedMinTreatments(combinationPrescriptionDetailVO.getRecommendedMinTreatments());
        combinationRecommendDetailVO.setRecommendedMaxTreatments(combinationPrescriptionDetailVO.getRecommendedMaxTreatments());
        combinationRecommendDetailVO.setEffectiveRateVO(prescriptionRecommendedVO.getEffectiveRateVO());
        combinationRecommendDetailVO.setHospitalName(doctorVO.getHospitalName());
        combinationRecommendDetailVO.setTitle(doctorVO.getAcademicTitle());
        combinationRecommendDetailVO.setDoctorName(doctorVO.getName());
        // 一号方的限制
        if (combinationRecommendDisplayPartOne) {
            if (!prescriptionVOList.isEmpty()) {
                combinationRecommendDetailVO.setDiagnosisSpecialType((protocolDiagnosisSpecialList.contains(prescriptionVOList.get(0).getPrescriptionSn())) ? 1 : 0);
                combinationRecommendDetailVO.setSyndromeSpecialType((protocolSyndromeSpecialList.contains(prescriptionVOList.get(0).getPrescriptionSn())) ? 1 : 0);
            }
        }
        //有效率
        EffectiveRateVO effectiveRateVO = null;
        try {
            effectiveRateVO = adsHuihuiEffectResultStatService.selectMedicineEffectiveRate(Lists.newArrayList(combinationSn)).stream().findFirst().orElse(null);
        } catch (Exception e) {
            log.error("获取协定方有效率失败", e);
        }
        combinationRecommendDetailVO.setEffectiveRateVO(effectiveRateVO);
        return combinationRecommendDetailVO;
    }

    private MedicineUsageDetailVO convertUsageDetail(UsageDetailDTO usageDetailDTO) {
        MedicineUsageDetailVO vo = new MedicineUsageDetailVO();
        if (ObjectUtil.isEmpty(usageDetailDTO)) {
            return vo;
        }
        vo.setEachDosageCount(usageDetailDTO.getEachDosageCount());
        vo.setEachDoseUnit(usageDetailDTO.getEachDoseUnit());
        vo.setUsageTime(usageDetailDTO.getUsageTime());
        vo.setUsageMethod(usageDetailDTO.getUsageMethod());
        vo.setDosageCycle(ObjectUtil.isNotEmpty(usageDetailDTO.getDosageCycle()) ? usageDetailDTO.getDosageCycle() : 0);
        vo.setDosageCycleUnit(usageDetailDTO.getDosageCycleUnit());
        vo.setDosageCount(usageDetailDTO.getDosageCount());
        vo.setMedicationCycle(usageDetailDTO.getMedicationCycle());
        vo.setMedicationCycleUnit(usageDetailDTO.getMedicationCycleUnit());
        vo.setPackingSpec(usageDetailDTO.getPackingSpec());
        vo.setPackingUnit(usageDetailDTO.getPackingUnit());
        vo.setPackingUnitLimit(usageDetailDTO.getPackingUnitLimit());
        vo.setPackingUnitNumber(usageDetailDTO.getPackingUnitNumber());
        vo.setSpecUnit(usageDetailDTO.getSpecUnit());
        vo.setSpecValue(usageDetailDTO.getSpecValue());
        vo.setSpecification(usageDetailDTO.getSpecification());
        return vo;
    }

    @Override
    public PrescriptionRecommendedDetailVO recommendedPrescriptionDetailV3(String prescriptionSn) {
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(UserUtil.getUserId());
        // 查询组合方详情
        CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = queryCombinationPrescriptionDetail(prescriptionSn);
        if (ObjectUtil.isNull(combinationPrescriptionDetailVO)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方不存在");
        }
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(Objects.nonNull(doctorVO) ? doctorVO.getId() : null)
                .ucDoctorId(Objects.nonNull(doctorVO) ? doctorVO.getUcUserId() : null)
                .prescriptionSnList(Collections.singletonList(prescriptionSn))
                .agencyId(doctorFeignClient.getDoctorAgencyIdByUcDoctorId(UserUtil.getUserId()))
                .efficientStatusFlag(Boolean.FALSE)
                .useStateFlag(Boolean.FALSE)
                .build();
        List<PrescriptionRecommendedVO> prescriptionRecommendedVOS = queryCombinationRecommendedList(queryrPrescriptionListReq, Boolean.TRUE, Boolean.TRUE, Boolean.TRUE);
        if (CollectionUtil.isEmpty(prescriptionRecommendedVOS)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方药品不存在");
        }
        //查询修改次数
        Integer modifyFrequency = prescriptionRecommendationRelationService.getCombinationPrescriptionModifiedCount(combinationPrescriptionDetailVO.getCombinationSn());
        //查询未修改次数（选用数）
        Integer noModifyFrequency = prescriptionRecommendationRelationService.getCombinationPrescriptionNotModifiedCount(combinationPrescriptionDetailVO.getCombinationSn());
        PrescriptionRecommendedVO prescriptionRecommendedVO = prescriptionRecommendedVOS.get(0);
        List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOS = BeanUtil.copyToList(prescriptionRecommendedVO.getRecommendedDetailVOList(), PrescriptionRecommendedDetailVO.RecommendedDetailVO.class);
        EffectiveRateVO effectiveRateVO = null;
        try {
            effectiveRateVO = adsHuihuiEffectResultStatService.selectRecommendEffectiveRate(prescriptionSn, recommendedDetailVOS, prescriptionRecommendedVO.getPrescriptionVOList());
        } catch (Exception e) {
            log.error("获取药品有效率失败", e);
        }
        PrescriptionRecommendedDetailVO prescriptionRecommendedDetailVO = new PrescriptionRecommendedDetailVO();
        prescriptionRecommendedDetailVO.setCombinationId(combinationPrescriptionDetailVO.getCombinationId());
        prescriptionRecommendedDetailVO.setBusinessName(prescriptionRecommendedVO.getBusinessName());
        prescriptionRecommendedDetailVO.setBusinessCode(prescriptionRecommendedVO.getBusinessCode());
        prescriptionRecommendedDetailVO.setPrescriptionBusinessType(prescriptionRecommendedVO.getPrescriptionBusinessType());
        prescriptionRecommendedDetailVO.setPrescriptionBusinessSubType(prescriptionRecommendedVO.getPrescriptionBusinessSubType());
        prescriptionRecommendedDetailVO.setRecommendedAmount(prescriptionRecommendedVO.getRecommendedAmount());
        prescriptionRecommendedDetailVO.setTotalPrice(prescriptionRecommendedVO.getTotalPrice());
        prescriptionRecommendedDetailVO.setPrice(prescriptionRecommendedVO.getPrice());
        prescriptionRecommendedDetailVO.setAgencyId(combinationPrescriptionDetailVO.getAgencyId());
        prescriptionRecommendedDetailVO.setWesternDiagnoses(combinationPrescriptionDetailVO.getDiagnosisList().stream().filter(diagnosisVO -> ObjectUtil.equals(DiagnosisConstant.DIAGNOSIS, diagnosisVO.getDiagnosisType())).collect(Collectors.toList()));
        prescriptionRecommendedDetailVO.setChineseDiagnoses(combinationPrescriptionDetailVO.getDiagnosisList().stream().filter(diagnosisVO -> ObjectUtil.equals(DiagnosisConstant.CHINESE_DIAGNOSIS, diagnosisVO.getDiagnosisType())).collect(Collectors.toList()));
        prescriptionRecommendedDetailVO.setMedicalCycle(prescriptionRecommendedVO.getMedicalCycle());
        prescriptionRecommendedDetailVO.setRecommendedDetailVOList(recommendedDetailVOS);
        prescriptionRecommendedDetailVO.setPrescriptionVOList(prescriptionRecommendedVO.getPrescriptionVOList());
        prescriptionRecommendedDetailVO.setFrequency(noModifyFrequency);
        prescriptionRecommendedDetailVO.setSingleTreatmentDays(combinationPrescriptionDetailVO.getSingleTreatmentDays());
        prescriptionRecommendedDetailVO.setHospitalName(Objects.nonNull(doctorVO) ? doctorVO.getHospitalName() : null);
        prescriptionRecommendedDetailVO.setTitle(Objects.nonNull(doctorVO) ? doctorVO.getAcademicTitle() : null);
        prescriptionRecommendedDetailVO.setDoctorName(Objects.nonNull(doctorVO) ? doctorVO.getName() : null);
        prescriptionRecommendedDetailVO.setModifyFrequency(Objects.nonNull(modifyFrequency) ? modifyFrequency : 0);
        prescriptionRecommendedDetailVO.setEffectiveRateVO(effectiveRateVO);
        return prescriptionRecommendedDetailVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchOperationPrescriptionResponse importCombinationPrescriptionExcel(List<ImportCombinationVO> list) {
        // 解析一下传入的字段
        if (CollectionUtil.isEmpty(list)) {
            log.warn("推荐方库—批量导入入参为空");
            return new BatchOperationPrescriptionResponse(0, 0);
        }
        BatchOperationPrescriptionResponse response = new BatchOperationPrescriptionResponse(list.size(), 0);
        Map<String, List<ImportCombinationVO>> groupedData = new HashMap<>();
        // 分组：根据 agencyId 和诊断信息（diagnosisStr）合并数据
        for (ImportCombinationVO vo : list) {
            // 获取互联网医院
            Integer agencyId = AgencyTypeEnum.getCodeByName(vo.getAgencyName());
            // 组装诊断信息
            List<String> diagnosisStr = new ArrayList<>();
            List<String> chineseDiagnosisStr = new ArrayList<>();
            if (StrUtil.isNotEmpty(vo.getWesternDiagnosisList())) {
                diagnosisStr.addAll(Arrays.stream(vo.getWesternDiagnosisList().split("//")).collect(Collectors.toList()));
            }
            if (StrUtil.isNotEmpty(vo.getChineseDiagnosisList())) {
                chineseDiagnosisStr.addAll(Arrays.stream(vo.getChineseDiagnosisList().split("//")).collect(Collectors.toList()));
            }
            diagnosisStr = diagnosisStr.stream().distinct().sorted().collect(Collectors.toList());
            chineseDiagnosisStr = chineseDiagnosisStr.stream().distinct().sorted().collect(Collectors.toList());
            // 将数据按 agencyId 和诊断信息分组
            String groupKey = agencyId + ":" + String.join("//", diagnosisStr) + ":" + String.join("//", chineseDiagnosisStr);
            groupedData.computeIfAbsent(groupKey, k -> new ArrayList<>()).add(vo);
        }
        // 遍历每个分组进行处理
        List<SaveOrUpdateCombinationRequest> requests = new ArrayList<>();
        for (Map.Entry<String, List<ImportCombinationVO>> entry : groupedData.entrySet()) {
            SaveOrUpdateCombinationRequest request = new SaveOrUpdateCombinationRequest();
            List<ImportCombinationVO> groupList = entry.getValue();
            // 解析组内数据
            Integer agencyId = AgencyTypeEnum.getCodeByName(groupList.get(0).getAgencyName());
            List<DiagnosisVO> diagnosisList = getDiagnosisList(groupList);
            // 处理组合方数据
            List<CombinationPrescriptionVO> combinationPrescriptionVOList = new ArrayList<>();
            for (ImportCombinationVO vo : groupList) {
                CombinationPrescriptionVO combinationPrescriptionVO = new CombinationPrescriptionVO();
                combinationPrescriptionVO.setUseState(PrescriptionUseStateEnum.USED.getCode()); // 改成使用
                if (ObjectUtil.isNotEmpty(vo.getId())) {
                    combinationPrescriptionVO.setCombinationId(vo.getId());
                }
                combinationPrescriptionVO.setCombinationPrescriptionName(vo.getCombinationPrescriptionName());
                combinationPrescriptionVO.setSort(vo.getSort());
                combinationPrescriptionVO.setCombinationMedicationList(vo.getCombinationMedicationVOList());
                // 单疗程天数
                combinationPrescriptionVO.setSingleTreatmentDays(Integer.valueOf(vo.getSingleTreatmentDays().replaceAll("[^0-9]", "")));
                // 推荐疗程数
                if (StrUtil.isNotEmpty(vo.getRecommendedTreatments())) {
                    String[] recommendedTreatment = vo.getRecommendedTreatments().split("~");
                    combinationPrescriptionVO.setRecommendedMinTreatments(Integer.valueOf(recommendedTreatment[0].replaceAll("[^0-9]", "")));
                    if (recommendedTreatment.length > 1) {
                        combinationPrescriptionVO.setRecommendedMaxTreatments(Integer.valueOf(recommendedTreatment[1].replaceAll("[^0-9]", "")));
                    }
                } else {
                    // 默认的推荐疗程数
                    combinationPrescriptionVO.setRecommendedMinTreatments(1);
                    combinationPrescriptionVO.setRecommendedMaxTreatments(3);
                }
                if (StrUtil.isNotEmpty(vo.getProjectIds())) {
                    combinationPrescriptionVO.setProjectIds(Arrays.stream(vo.getProjectIds().split(",")).map(Long::valueOf).collect(Collectors.toList()));
                }
                if (StrUtil.isNotEmpty(vo.getUcDoctorIds())) {
                    combinationPrescriptionVO.setUcDoctorIds(Arrays.stream(vo.getUcDoctorIds().split(",")).map(Long::valueOf).collect(Collectors.toList()));
                }
                if (StrUtil.isNotEmpty(vo.getRelationCombinationSnList())) {
                    combinationPrescriptionVO.setRelationCombinationSnList(Arrays.stream(vo.getRelationCombinationSnList().split(",")).collect(Collectors.toList()));
                }
                combinationPrescriptionVOList.add(combinationPrescriptionVO);
            }
            request.setAgencyId(agencyId);
            request.setDiagnosisList(diagnosisList);
            request.setCombinationPrescriptionList(combinationPrescriptionVOList);
            request.setOperatorUcId(list.get(0).getOperationId());
            request.setOperatorUcName(list.get(0).getOperatorUcName());
            requests.add(request);
        }
        response.setSuccessCnt(saveOrUpdateBatchCombinationPrescriptions(requests));
        return response;
    }

    private List<DiagnosisVO> getDiagnosisList(List<ImportCombinationVO> groupList) {
        List<String> diagnosisStr = new ArrayList<>();
        List<String> chineseDiagnosisStr = new ArrayList<>();
        groupList.forEach(vo -> {
            if (StrUtil.isNotEmpty(vo.getWesternDiagnosisList())) {
                diagnosisStr.addAll(Arrays.asList(vo.getWesternDiagnosisList().split("//")));
            }
            if (StrUtil.isNotEmpty(vo.getChineseDiagnosisList())) {
                chineseDiagnosisStr.addAll(Arrays.asList(vo.getChineseDiagnosisList().split("//")));
            }
        });
        // 获取诊断信息
        List<DrStandardDiagnosis> drStandardDiagnoses = drDiagnosisService.queryLatestDiagnosisByName(new HashSet<>(diagnosisStr));
        // 获取证型信息
        List<ChineseDiagnosis> chineseDiagnosisGb21List = chineseDiagnosisDao.findByGb21DiagnosisNames(chineseDiagnosisStr);
        List<ChineseDiagnosis> chineseDiagnosisList = chineseDiagnosisDao.findByNames(chineseDiagnosisStr);
        Map<String, Map<String, DiagnosisVO>> diagnosisVOMap = new HashMap<>(); // 新的Map，外层Map用于key为name，内层Map用于key为diagnosisType
        drStandardDiagnoses.forEach(dr -> {
            DiagnosisVO vo = new DiagnosisVO();
            vo.setId(dr.getId());
            vo.setName(dr.getName());
            vo.setDiagnosisType(DiagnosisConstant.DIAGNOSIS);
            diagnosisVOMap
                    .computeIfAbsent(vo.getName(), k -> new HashMap<>())
                    .put(String.valueOf(vo.getDiagnosisType()), vo); // 使用诊断类型作为内层Map的key，确保每个name和type组合只有一条记录
        });
        chineseDiagnosisGb21List.forEach(ch -> {
            DiagnosisVO vo = new DiagnosisVO();
            vo.setId(ch.getId());
            vo.setName(ch.getName());
            vo.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
            vo.setGb21DiagnosisName(ch.getGb21Name());
            diagnosisVOMap
                    .computeIfAbsent(vo.getGb21DiagnosisName(), k -> new HashMap<>())
                    .put(String.valueOf(vo.getDiagnosisType()), vo);
        });
        chineseDiagnosisList.forEach(ch -> {
            DiagnosisVO vo = new DiagnosisVO();
            vo.setId(ch.getId());
            vo.setName(ch.getName());
            vo.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
            vo.setGb21DiagnosisName(ch.getGb21Name());
            diagnosisVOMap
                    .computeIfAbsent(vo.getName(), k -> new HashMap<>())
                    .put(String.valueOf(vo.getDiagnosisType()), vo);
        });
        // 返回结果，去除重复的name + type组合
        return diagnosisVOMap.values().stream()
                .flatMap(map -> map.values().stream())
                .distinct()
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer saveOrUpdateBatchCombinationPrescriptions(List<SaveOrUpdateCombinationRequest> requests) {
        // 用于批量插入的数据集合
        List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntities = new ArrayList<>();
        List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisEntities = new ArrayList<>();
        List<String> operationLogs = new ArrayList<>();
        List<Long> removeCombinationIdList = new ArrayList<>();
        Set<Long> addCombinationIdList = new HashSet<>();

        List<String> prescriptionSnList = requests.stream()
                .flatMap(request -> request.getCombinationPrescriptionList().stream())
                .flatMap(combinationPrescription -> combinationPrescription.getCombinationMedicationList().stream())
                .filter(v -> Objects.equals(v.getMedicationType(), ProductTypeEnum.AGREEMENT_COMBINATION.getCode()))
                .map(CombinationMedicationVO::getMedicationCode)
                .collect(Collectors.toList());
        List<String> otherMedicationCodeList = requests.stream()
                .flatMap(request -> request.getCombinationPrescriptionList().stream())
                .flatMap(combinationPrescription -> combinationPrescription.getCombinationMedicationList().stream())
                .filter(v -> ObjectUtil.notEqual(v.getMedicationType(), ProductTypeEnum.AGREEMENT_COMBINATION.getCode()))
                .map(CombinationMedicationVO::getMedicationCode)
                .collect(Collectors.toList());

        Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap = combinationPrescriptionDetailService.selectDetailToMapByMedicationType(otherMedicationCodeList);
        // 除协定方的skuInfo信息(该组合方下的所有药品信息)
        Set<String> codes = medicationDetailMap.values().stream().flatMap(List::stream).map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toSet());
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder()
                .recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).needQueryStock(Boolean.TRUE).allowQueryLabelInfo(Boolean.TRUE).needQueryUsage(Boolean.TRUE).build());
        Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
        // 获取 prescriptionVOMap
        Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryPrescriptionInfoMap(prescriptionSnList);
        List<Long> combinationIdList = requests.stream()
                .map(SaveOrUpdateCombinationRequest::getCombinationPrescriptionList)
                .filter(Objects::nonNull)  // 防止getCombinationPrescriptionList返回null
                .flatMap(List::stream).map(CombinationPrescriptionVO::getCombinationId).distinct().collect(Collectors.toList());
        Map<Long, CombinationPrescriptionEntity> combinationPrescriptionEntityMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(combinationIdList)) {
            List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = this.listByIds(combinationIdList);
            combinationPrescriptionEntityMap = combinationPrescriptionEntityList.stream().collect(Collectors.toMap(CombinationPrescriptionEntity::getId, dto -> dto, (v1, v2) -> v1));
        }
        // 遍历每个请求
        for (SaveOrUpdateCombinationRequest request : requests) {
            Integer agencyId = request.getAgencyId();
            List<DiagnosisVO> diagnosisList = request.getDiagnosisList();
            List<CombinationPrescriptionVO> combinationPrescriptionList = request.getCombinationPrescriptionList();

            // 处理每个组合方
            for (CombinationPrescriptionVO combinationPrescription : combinationPrescriptionList) {
                List<CombinationPrescriptionDetailEntity> detailEntityList = new ArrayList<>();
                List<CombinationPrescriptionDiagnosisEntity> diagnosisEntityList = new ArrayList<>();
                Boolean saveOrUpdateFlag = Boolean.FALSE;
                CombinationPrescriptionEntity combinationPrescriptionEntity = new CombinationPrescriptionEntity();
                combinationPrescriptionEntity.setAgencyId(agencyId);
                if (ObjectUtil.isNotEmpty(combinationPrescription.getUseState())) {
                    combinationPrescriptionEntity.setUseState(combinationPrescription.getUseState());
                }

                // 如果存在 combinationId，则为更新操作，删除原有的 detail 和 diagnosis 数据
                if (ObjectUtil.isNotEmpty(combinationPrescription.getCombinationId())) {
                    CombinationPrescriptionEntity entity = combinationPrescriptionEntityMap.get(combinationPrescription.getCombinationId());
                    if (ObjectUtil.isNotEmpty(entity)) {
                        BeanUtils.copyProperties(entity, combinationPrescriptionEntity);
                    } else {
                        combinationPrescriptionEntity.setId(combinationPrescription.getCombinationId());
                    }
                    combinationPrescriptionEntity.setChangedBy(request.getOperatorUcId());

                    // 删除原有的 detail 和 diagnosis（批量删除）
                    removeCombinationIdList.add(combinationPrescription.getCombinationId());
                } else {
                    // 新增操作
                    GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder()
                            .code(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getCode())
                            .date(DateUtil.getCurrentDate())
                            .build();
                    List<GenerateCombinedProductCodeDTO> productCodeDTOS = productFeignPlus.generateCombinedProductCode(Collections.singletonList(codeDTO));
                    String combinationSn = productCodeDTOS.stream().findFirst().get().getSn();
                    combinationPrescriptionEntity.setCreatedBy(request.getOperatorUcId());
                    combinationPrescriptionEntity.setCombinationSn(combinationSn);
                    if (ObjectUtil.notEqual(BuildStatusEnum.AUTOMATIC_OPERATION.getValue(), combinationPrescriptionEntity.getBuildStatus())) {
                        combinationPrescriptionEntity.setBuildStatus(BuildStatusEnum.MANUAL_OPERATION.getValue());
                    }
                    saveOrUpdateFlag = Boolean.TRUE;
                }

                combinationPrescriptionEntity.setCombinationPrescriptionName(combinationPrescription.getCombinationPrescriptionName());
                combinationPrescriptionEntity.setSuggestWeight(combinationPrescription.getSort());
                combinationPrescriptionEntity.setSingleTreatmentDays(combinationPrescription.getSingleTreatmentDays());
                combinationPrescriptionEntity.setRecommendedMinTreatments(combinationPrescription.getRecommendedMinTreatments());
                combinationPrescriptionEntity.setRecommendedMaxTreatments(combinationPrescription.getRecommendedMaxTreatments());
                combinationPrescriptionEntity.setProjectIds(CollectionUtil.isNotEmpty(combinationPrescription.getProjectIds()) ? combinationPrescription.getProjectIds() : Lists.newArrayList());
                combinationPrescriptionEntity.setUcDoctorIds(CollectionUtil.isNotEmpty(combinationPrescription.getUcDoctorIds()) ? combinationPrescription.getUcDoctorIds() : Lists.newArrayList());
                combinationPrescriptionEntity.setRelationCombinationSn(CollectionUtil.isNotEmpty(combinationPrescription.getRelationCombinationSnList()) ? combinationPrescription.getRelationCombinationSnList() : Lists.newArrayList());

                // 组合方类型处理
                List<CombinationMedicationVO> combinationMedicationList = combinationPrescription.getCombinationMedicationList();
                Map<Integer, List<CombinationMedicationVO>> map = combinationMedicationList.stream()
                        .collect(Collectors.groupingBy(CombinationMedicationVO::getMedicationType));
                List<Integer> medicationTypes = new ArrayList<>(map.keySet());
                List<Integer> newMedicationTypes = medicationTypes.stream()
                        .map(medicationType -> CombinationPrescriptionTypeEnum.convertToCombinationPrescriptionTypeEnum(medicationType).getCode())
                        .distinct().collect(Collectors.toList());
                combinationPrescriptionEntity.setCombinationType(newMedicationTypes);

                // 得优先插入（获取关联ID）
                this.saveOrUpdateBatch(Collections.singletonList(combinationPrescriptionEntity));
                addCombinationIdList.add(combinationPrescriptionEntity.getId());

                // 明细信息处理
                combinationMedicationList.forEach(combinationMedicationVO -> {
                    CombinationPrescriptionDetailEntity combinationPrescriptionDetailEntity = new CombinationPrescriptionDetailEntity();
                    combinationPrescriptionDetailEntity.setCreatedBy(request.getOperatorUcId());
                    combinationPrescriptionDetailEntity.setCombinationId(combinationPrescriptionEntity.getId());
                    combinationPrescriptionDetailEntity.setAgencyId(agencyId);
                    combinationPrescriptionDetailEntity.setMedicineType(combinationMedicationVO.getMedicationType());
                    combinationPrescriptionDetailEntity.setMedicineCode(combinationMedicationVO.getMedicationCode());
                    combinationPrescriptionDetailEntity.setMedicineNum(combinationMedicationVO.getMedicationNum());

                    // 协定方
                    CombinationUsageDosageVO combinationUsageDosageVO = new CombinationUsageDosageVO();
                    combinationUsageDosageVO.setUsageDosage(ObjectUtil.isEmpty(combinationMedicationVO.getUsageDosage()) ? null : combinationMedicationVO.getUsageDosage());
                    combinationUsageDosageVO.setMedicineUsageDetail(ObjectUtil.isEmpty(combinationMedicationVO.getMedicineUsageDetail()) ? null : combinationMedicationVO.getMedicineUsageDetail());
                    combinationUsageDosageVO.setUsageInfo(StrUtil.isEmpty(combinationMedicationVO.getUsageInfo()) ? null : combinationMedicationVO.getUsageInfo());

                    if (ObjectUtil.isEmpty(combinationUsageDosageVO.getUsageDosage())) {
                        PrescriptionVO prescriptionVO = prescriptionVOMap.get(combinationMedicationVO.getMedicationCode());
                        if (ObjectUtil.isNotEmpty(prescriptionVO)) {
                            combinationUsageDosageVO.setUsageDosage(prescriptionVO.getUsageDosage());
                        }
                    }

                    if (ObjectUtil.isEmpty(combinationUsageDosageVO.getMedicineUsageDetail()) || StrUtil.isEmpty(combinationUsageDosageVO.getUsageInfo())) {
                        List<MedicineDetailInfoVO> skuInfoVOS = skuInfoVOMap.get(combinationMedicationVO.getMedicationCode());
                        if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                            MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0);
                            combinationUsageDosageVO.setMedicineUsageDetail(BeanUtil.copyProperties(skuInfoVO.getUsageDetailVO(), UsageDetailDTO.class));
                            combinationUsageDosageVO.setUsageInfo(skuInfoVO.getUsageInfo());
                        }
                    }

                    combinationPrescriptionDetailEntity.setUsageDosage(combinationUsageDosageVO);
                    combinationPrescriptionDetailEntities.add(combinationPrescriptionDetailEntity);
                    detailEntityList.add(combinationPrescriptionDetailEntity);
                });
                // 老详情明细(没有就是null)
                List<CombinationPrescriptionDetailEntity> beforeDetailList = combinationPrescriptionDetailService.list(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery().eq(CombinationPrescriptionDetailEntity::getCombinationId, combinationPrescriptionEntity.getId()));

                // 诊断信息处理
                diagnosisList.forEach(diagnosisVO -> {
                    CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosisEntity = new CombinationPrescriptionDiagnosisEntity();
                    combinationPrescriptionDiagnosisEntity.setCombinationId(combinationPrescriptionEntity.getId());
                    combinationPrescriptionDiagnosisEntity.setDiagnosisType(diagnosisVO.getDiagnosisType());
                    combinationPrescriptionDiagnosisEntity.setDiagnosisId(diagnosisVO.getId());
                    if (diagnosisVO.getDiagnosisType().equals(CombinationPrescriptionConstant.CHINESE_DIAGNOSIS)) {
                        combinationPrescriptionDiagnosisEntity.setDiagnosisName(diagnosisVO.getGb21DiagnosisName());
                    } else {
                        combinationPrescriptionDiagnosisEntity.setDiagnosisName(diagnosisVO.getName());
                    }
                    combinationPrescriptionDiagnosisEntity.setCreatedBy(request.getOperatorUcId());
                    combinationPrescriptionDiagnosisEntities.add(combinationPrescriptionDiagnosisEntity);
                    diagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
                });

                saveSnapshot(combinationPrescriptionEntity, beforeDetailList, detailEntityList, diagnosisEntityList);

                // 操作日志
                operationLogs.add(saveOrUpdateFlag ?
                        OperateLogTypeEnum.INSERT_IMPORT.getCode() + "~" + combinationPrescriptionEntity.getId() :
                        OperateLogTypeEnum.UPDATE_IMPORT.getCode() + "~" + combinationPrescriptionEntity.getId());
            }
        }

        // 批量操作数据库
        if (CollectionUtil.isNotEmpty(removeCombinationIdList)) {
            combinationPrescriptionDetailService.remove(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery().in(CombinationPrescriptionDetailEntity::getCombinationId, removeCombinationIdList));
            combinationPrescriptionDiagnosisService.remove(Wrappers.<CombinationPrescriptionDiagnosisEntity>lambdaQuery().in(CombinationPrescriptionDiagnosisEntity::getCombinationId, removeCombinationIdList));
        }
        combinationPrescriptionDetailService.saveBatch(combinationPrescriptionDetailEntities);
        combinationPrescriptionDiagnosisService.saveBatch(combinationPrescriptionDiagnosisEntities);

        // 批量保存操作日志
        addCombinationOperationLogList(operationLogs, requests.get(0).getOperatorUcName());
        return addCombinationIdList.size();
    }

    private void addCombinationOperationLogList(List<String> logList, String operatorUcName) {
        List<PrescriptionOperationLogEntity> list = new ArrayList<>();
        Map<Long, Integer> operationLogMap = logList.stream()
                .map(log -> log.split("~")) // 按 "~" 分割每条记录
                .collect(Collectors.toMap(
                        parts -> Long.valueOf(parts[1]),
                        parts -> Integer.valueOf(parts[0]),
                        (existing, replacement) -> existing
                ));
        if (ObjectUtil.isEmpty(operationLogMap)) {
            return;
        }
        Set<Long> combinationIdSet = operationLogMap.keySet();
        // 查询所有的推荐方Map
        Map<Long, CombinationPrescriptionDetailVO> combinationDetailMap = getAllCombinationPrescriptionByIds(new ArrayList<>(combinationIdSet));
        if (ObjectUtil.isEmpty(combinationIdSet)) {
            return;
        }
        combinationIdSet.forEach(combinationId -> {
            Integer operateType = operationLogMap.get(combinationId);
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = combinationDetailMap.get(combinationId);
            list.add(PrescriptionOperationLogEntity.builder()
                    .businessId(String.valueOf(combinationId))
                    .businessType(3)
                    .operateType(operateType)
                    .operateContent(OperateLogTypeEnum.DELETE.getCode() == operateType
                            || OperateLogTypeEnum.USE.getCode() == operateType
                            || OperateLogTypeEnum.UN_USE.getCode() == operateType ? StrUtil.EMPTY : ObjectUtil.isNotEmpty(combinationPrescriptionDetailVO) ? JSONUtil.toJsonStr(combinationPrescriptionDetailVO) : "")
                    .createdBy(operatorUcName)
                    .build());
        });
        // 批量保存日志
        prescriptionOperationLogService.saveBatch(list);
    }

    public Map<Long, CombinationPrescriptionDetailVO> getAllCombinationPrescriptionByIds(List<Long> combinationIdSet) {
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = this.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(combinationIdSet), CombinationPrescriptionEntity::getId, combinationIdSet)
                .eq(CombinationPrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(combinationPrescriptionEntityList)) {
            log.info("批量查询组合方详情为空");
            return Maps.newHashMap();
        }
        List<Long> combinationIdList = combinationPrescriptionEntityList.stream().map(CombinationPrescriptionEntity::getId).collect(Collectors.toList());
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationIds(combinationIdList);
        Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = combinationPrescriptionDiagnosisService.selectDetailToMapByCombinationIds(combinationIdList);
        // 批量查询所有的药品信息(拿出所有组合方下的药品编码code)
        Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap = detailMap.values().stream()
                .flatMap(List::stream) // 展开每个组合方下的药品列表
                .collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineType));
        // 除协定方的skuInfo信息(该组合方下的所有药品信息)
        Set<String> codes = medicationDetailMap.values().stream().flatMap(List::stream).map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toSet());
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).build());
        Map<String, List<MedicineDetailInfoVO>> medicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
        // 协定方信息
        List<String> prescriptionSns = medicationDetailMap.getOrDefault(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(),
                Lists.newArrayList()).stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toList());
        List<PrescriptionEntity> prescriptionEntities = prescriptionService.selectBySnList(prescriptionSns);
        Map<String, PrescriptionEntity> prescriptionEntityMap = prescriptionEntities.stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, p -> p, (v1, v2) -> v1));
        List<CombinationPrescriptionDetailVO> vos = new ArrayList<>();
        List<CalculateCombinationTotalPriceRequest> calculatePriceRequestList = new ArrayList<>();
        for (CombinationPrescriptionEntity combinationPrescriptionEntity : combinationPrescriptionEntityList) {
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = new CombinationPrescriptionDetailVO();
            combinationPrescriptionDetailVO.setAgencyId(combinationPrescriptionEntity.getAgencyId());
            combinationPrescriptionDetailVO.setCombinationSn(combinationPrescriptionEntity.getCombinationSn());
            combinationPrescriptionDetailVO.setEfficientStatus(combinationPrescriptionEntity.getEfficientStatus());
            combinationPrescriptionDetailVO.setUseState(combinationPrescriptionEntity.getUseState());
            List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList = diagnosisMap.get(combinationPrescriptionEntity.getId());
            List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDiagnosisList)) {
                for (CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosis : combinationPrescriptionDiagnosisList) {
                    DiagnosisVO diagnosisVO = new DiagnosisVO();
                    diagnosisVO.setId(combinationPrescriptionDiagnosis.getDiagnosisId());
                    diagnosisVO.setName(combinationPrescriptionDiagnosis.getDiagnosisName());
                    diagnosisVO.setDiagnosisType(combinationPrescriptionDiagnosis.getDiagnosisType());
                    diagnosisVOList.add(diagnosisVO);
                }
            }
            combinationPrescriptionDetailVO.setDiagnosisList(diagnosisVOList);
            combinationPrescriptionDetailVO.setCombinationId(combinationPrescriptionEntity.getId());
            combinationPrescriptionDetailVO.setCombinationPrescriptionName(combinationPrescriptionEntity.getCombinationPrescriptionName());
            combinationPrescriptionDetailVO.setSort(combinationPrescriptionEntity.getSuggestWeight());
            combinationPrescriptionDetailVO.setBuildStatus(combinationPrescriptionEntity.getBuildStatus());
            List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(combinationPrescriptionEntity.getId());
            List<CombinationMedicationVO> combinationMedicationVOList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDetailList)) {
                for (CombinationPrescriptionDetailEntity combinationPrescriptionDetail : combinationPrescriptionDetailList) {
                    CombinationMedicationVO combinationMedicationVO = new CombinationMedicationVO();
                    if (ObjectUtil.isNotEmpty(prescriptionEntityMap) && Objects.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), combinationPrescriptionDetail.getMedicineType())) {
                        // 协定方
                        PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (Objects.nonNull(prescriptionEntity)) {
                            combinationMedicationVO.setMedicationName(prescriptionEntity.getPrescriptionName());
                            combinationMedicationVO.setSourceType(prescriptionEntity.getSourceType());
                        }
                    } else if (ObjectUtil.isNotEmpty(medicineDetailInfoVOMap)) {
                        List<MedicineDetailInfoVO> skuInfoVOS = medicineDetailInfoVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                            MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0); // 信息都一致，数量不同
                            combinationMedicationVO.setMedicationName(skuInfoVO.getSkuName());
                        }
                    }
                    combinationMedicationVO.setMedicationType(combinationPrescriptionDetail.getMedicineType());
                    combinationMedicationVO.setMedicationCode(combinationPrescriptionDetail.getMedicineCode());
                    combinationMedicationVO.setMedicationNum(combinationPrescriptionDetail.getMedicineNum());
                    CombinationUsageDosageVO usageDosage = combinationPrescriptionDetail.getUsageDosage();
                    if (Objects.nonNull(usageDosage)) {
                        combinationMedicationVO.setUsageDosage(usageDosage.getUsageDosage());
                        combinationMedicationVO.setMedicineUsageDetail(usageDosage.getMedicineUsageDetail());
                        combinationMedicationVO.setUsageInfo(usageDosage.getUsageInfo());
                    }
                    combinationMedicationVOList.add(combinationMedicationVO);
                }
            }
            combinationPrescriptionDetailVO.setCombinationMedicationList(combinationMedicationVOList);
            combinationPrescriptionDetailVO.setSingleTreatmentDays(combinationPrescriptionEntity.getSingleTreatmentDays());
            combinationPrescriptionDetailVO.setRecommendedMinTreatments(combinationPrescriptionEntity.getRecommendedMinTreatments());
            combinationPrescriptionDetailVO.setRecommendedMaxTreatments(combinationPrescriptionEntity.getRecommendedMaxTreatments());
            CalculateCombinationTotalPriceRequest calculateCombinationTotalPriceRequest = new CalculateCombinationTotalPriceRequest();
            calculateCombinationTotalPriceRequest.setCombinationMedicationList(combinationMedicationVOList);
            calculateCombinationTotalPriceRequest.setCombinationId(combinationPrescriptionEntity.getId());
            calculatePriceRequestList.add(calculateCombinationTotalPriceRequest);
            vos.add(combinationPrescriptionDetailVO);
        }
        Map<Long, CalculateCombinationTotalPriceVO> map = calculateCombinationPrescriptionTotalPrices(calculatePriceRequestList);
        for (CombinationPrescriptionDetailVO v : vos) {
            if (ObjectUtil.isNotEmpty(map)) {
                CalculateCombinationTotalPriceVO calculateCombinationTotalPriceVO = map.get(v.getCombinationId());
                if (Objects.nonNull(calculateCombinationTotalPriceVO)) {
                    BigDecimal totalPrice = calculateCombinationTotalPriceVO.getTotalPrice();
                    v.setTotalPrice(BigDecimalUtil.F2Y(totalPrice.longValue()) + "元");
                }
            }
        }
        return vos.stream().collect(Collectors.toMap(CombinationPrescriptionDetailVO::getCombinationId, c -> c, (v1, v2) -> v1));
    }

    @Override
    public PageResult<CombinationPrescriptionInfoVO> saleCombinationList(CombinationPrescriptionListReq request) {
        log.info("saleCombinationList 组合方分页搜索 request:{}", JSONObject.toJSONString(request));
        //根据组合方名称、诊断、中医证型分页搜索组合方
        Page<CombinationPrescriptionEntity> pageParam = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<CombinationPrescriptionEntity> combinationPrescriptionEntityIPage = this.baseMapper.saleCombinationList(pageParam, request);
        List<CombinationPrescriptionEntity> records = combinationPrescriptionEntityIPage.getRecords();
        List<CombinationPrescriptionInfoVO> combinationPrescriptionInfoList = new ArrayList<>();
        log.info("saleCombinationList 组合方分页搜索 结果:{}", JSONObject.toJSONString(combinationPrescriptionEntityIPage));
        if (CollUtil.isNotEmpty(records)) {
            // 批量查明细和诊断
            List<Long> ids = records.stream().map(CombinationPrescriptionEntity::getId).collect(Collectors.toList());
            Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationIds(ids);
            Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = combinationPrescriptionDiagnosisService.selectDetailToMapByCombinationIds(ids);
            // 批量查询所有的药品信息(拿出所有组合方下的药品编码code)
            Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap = detailMap.values().stream()
                    .flatMap(List::stream) // 展开每个组合方下的药品列表
                    .collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineType));
            // 除协定方的skuInfo信息(该组合方下的所有药品信息)
            Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap = getSkuInfoEntityMap(medicationDetailMap);
            // 协定方信息
            List<String> prescriptionSns = medicationDetailMap.getOrDefault(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(),
                    Lists.newArrayList()).stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toList());
            Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryPrescriptionInfoMap(prescriptionSns);
            //批量计算价格
            List<CalculateCombinationTotalPriceRequest> calculatePriceRequestList = new ArrayList<>();
            for (CombinationPrescriptionEntity combinationPrescriptionEntity : records) {
                CombinationPrescriptionInfoVO combinationPrescriptionInfoVO = new CombinationPrescriptionInfoVO();
                combinationPrescriptionInfoVO.setId(combinationPrescriptionEntity.getId());
                combinationPrescriptionInfoVO.setCombinationSn(combinationPrescriptionEntity.getCombinationSn());
                combinationPrescriptionInfoVO.setSort(combinationPrescriptionEntity.getSuggestWeight());
                combinationPrescriptionInfoVO.setCombinationPrescriptionName(combinationPrescriptionEntity.getCombinationPrescriptionName());
                combinationPrescriptionInfoVO.setAgencyId(combinationPrescriptionEntity.getAgencyId());
                combinationPrescriptionInfoVO.setEfficientStatus(combinationPrescriptionEntity.getEfficientStatus());
                combinationPrescriptionInfoVO.setUseState(combinationPrescriptionEntity.getUseState());
                combinationPrescriptionInfoVO.setCreateAt(combinationPrescriptionEntity.getCreatedAt());
                combinationPrescriptionInfoVO.setContainsPrescription(Boolean.FALSE);
                combinationPrescriptionInfoVO.setSingleTreatmentDays(combinationPrescriptionEntity.getSingleTreatmentDays());
                combinationPrescriptionInfoVO.setRecommendedMinTreatments(combinationPrescriptionEntity.getRecommendedMinTreatments());
                combinationPrescriptionInfoVO.setRecommendedMaxTreatments(combinationPrescriptionEntity.getRecommendedMaxTreatments());
                //用药周期
                combinationPrescriptionInfoVO.setMedicalCycle(combinationPrescriptionEntity.getSingleTreatmentDays() + "天");

                List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(combinationPrescriptionEntity.getId());
                List<CombinationMedicationVO> combinationMedicationVOList = new ArrayList<>();
                List<Integer> sourceTypeList = new ArrayList<>();
                if (CollectionUtil.isNotEmpty(combinationPrescriptionDetailList)) {
                    for (CombinationPrescriptionDetailEntity combinationPrescriptionDetail : combinationPrescriptionDetailList) {
                        CombinationMedicationVO combinationMedicationVO = new CombinationMedicationVO();
                        if (Objects.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), combinationPrescriptionDetail.getMedicineType())) {
                            // 协定方
                            combinationPrescriptionInfoVO.setContainsPrescription(Boolean.TRUE);
                            PrescriptionVO prescriptionVO = prescriptionVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                            if (Objects.nonNull(prescriptionVO)) {
                                combinationMedicationVO.setMedicationName(prescriptionVO.getPrescriptionName());
                                //如果协定方来源是医生或者合作都展示合作
                                if (Objects.equals(2, prescriptionVO.getSourceType())) {
                                    combinationMedicationVO.setSourceType(3);
                                } else {
                                    combinationMedicationVO.setSourceType(prescriptionVO.getSourceType());
                                }
                                sourceTypeList.add(combinationMedicationVO.getSourceType());
                            }
                        } else {
                            List<MedicineDetailInfoVO> skuInfoVOS = skuInfoVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                            if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                                MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0); // 信息都一致，数量不同
                                combinationMedicationVO.setMedicationName(skuInfoVO.getSkuName());
                            }
                        }
                        combinationMedicationVO.setMedicationType(combinationPrescriptionDetail.getMedicineType());
                        combinationMedicationVO.setMedicationCode(combinationPrescriptionDetail.getMedicineCode());
                        combinationMedicationVO.setMedicationNum(combinationPrescriptionDetail.getMedicineNum());
                        CombinationUsageDosageVO usageDosage = combinationPrescriptionDetail.getUsageDosage();
                        if (Objects.nonNull(usageDosage)) {
                            combinationMedicationVO.setUsageDosage(usageDosage.getUsageDosage());
                            combinationMedicationVO.setMedicineUsageDetail(usageDosage.getMedicineUsageDetail());
                            combinationMedicationVO.setUsageInfo(usageDosage.getUsageInfo());
                        }
                        combinationMedicationVOList.add(combinationMedicationVO);
                    }
                }
                if (CollectionUtil.isNotEmpty(sourceTypeList) && sourceTypeList.size() == 1) {
                    combinationPrescriptionInfoVO.setSourceType(sourceTypeList.get(0));
                }
                combinationPrescriptionInfoVO.setCombinationMedicationList(combinationMedicationVOList);
                List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
                List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList = diagnosisMap.get(combinationPrescriptionEntity.getId());
                if (CollectionUtil.isNotEmpty(combinationPrescriptionDiagnosisList)) {
                    combinationPrescriptionDiagnosisList.forEach(combinationPrescriptionDiagnosis -> {
                        DiagnosisVO diagnosisVO = new DiagnosisVO();
                        diagnosisVO.setId(combinationPrescriptionDiagnosis.getDiagnosisId());
                        diagnosisVO.setName(combinationPrescriptionDiagnosis.getDiagnosisName());
                        diagnosisVO.setDiagnosisType(combinationPrescriptionDiagnosis.getDiagnosisType());
                        diagnosisVOList.add(diagnosisVO);
                    });
                }
                combinationPrescriptionInfoVO.setDiagnosisList(diagnosisVOList);
                //组合方价格
                CalculateCombinationTotalPriceRequest priceRequest = new CalculateCombinationTotalPriceRequest();
                priceRequest.setCombinationId(combinationPrescriptionEntity.getId());
                priceRequest.setCombinationMedicationList(combinationMedicationVOList);
                calculatePriceRequestList.add(priceRequest);
                //下架时间
                combinationPrescriptionInfoVO.setOfflineTime(combinationPrescriptionEntity.getUseState() == 0 ? combinationPrescriptionEntity.getOfflineTime() : null);
                combinationPrescriptionInfoList.add(combinationPrescriptionInfoVO);
            }
            Map<Long, CalculateCombinationTotalPriceVO> totalPriceVOMap = calculateCombinationPrescriptionTotalPrices(calculatePriceRequestList);
            combinationPrescriptionInfoList.forEach(c -> {
                CalculateCombinationTotalPriceVO calculateCombinationTotalPriceVO = totalPriceVOMap.get(c.getId());
                if (Objects.nonNull(calculateCombinationTotalPriceVO)) {
                    BigDecimal totalPrice = calculateCombinationTotalPriceVO.getTotalPrice();
                    c.setPrice(BigDecimalUtil.F2Y(totalPrice.longValue()));
                }
            });
            return new PageResult<>(combinationPrescriptionInfoList, (int) combinationPrescriptionEntityIPage.getTotal(), request.getPageSize(), request.getPageNo());
        }

        return new PageResult<>(combinationPrescriptionInfoList, 0, request.getPageSize(), request.getPageNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUseStateAndEfficiencyStatus(List<CombinationPrescriptionInfoVO> modifyStateList) {
        List<CombinationPrescriptionEntity> entityList = new ArrayList<>();
        // 修改类型
        modifyStateList.forEach(item -> {
            CombinationPrescriptionEntity combinationPrescriptionEntity = new CombinationPrescriptionEntity();
            combinationPrescriptionEntity.setId(item.getId());
            combinationPrescriptionEntity.setUseState(item.getUseState());
            combinationPrescriptionEntity.setEfficientStatus(item.getEfficientStatus());
            entityList.add(combinationPrescriptionEntity);
        });
        this.updateBatchById(entityList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertCombinationFromProtocolPrescriptionList(List<String> prescriptionSnList, Long operatorUcId, String operatorName) {
        log.info("使用协定方自动生成推荐方, prescriptionSnList:{}", prescriptionSnList);
        if (CollectionUtil.isEmpty(prescriptionSnList)) {
            log.warn("使用协定方自动生成推荐方入参为空");
            return;
        }
        List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntityList = new ArrayList<>();
        List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisEntityList = new ArrayList<>();
        // 查询协定方数据
        Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryPrescriptionInfoMap(prescriptionSnList);
        // 新增
        List<String> operationLogs = new ArrayList<>();
        for (PrescriptionVO prescriptionVO : prescriptionVOMap.values()) {
            CombinationPrescriptionEntity combinationPrescriptionEntity = new CombinationPrescriptionEntity();
            List<CombinationPrescriptionDetailEntity> detailEntityList = new ArrayList<>();
            List<CombinationPrescriptionDiagnosisEntity> diagnosisEntityList = new ArrayList<>();
            combinationPrescriptionEntity.setCombinationPrescriptionName(prescriptionVO.getPrescriptionName());
            GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder()
                    .code(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getCode()).date(DateUtil.getCurrentDate()).build();
            List<GenerateCombinedProductCodeDTO> productCodeDTOS = productFeignPlus.generateCombinedProductCode(Collections.singletonList(codeDTO));
            String combinationSn = productCodeDTOS.stream().findFirst().get().getSn();
            combinationPrescriptionEntity.setCombinationSn(combinationSn);
            combinationPrescriptionEntity.setAgencyId(prescriptionVO.getAgencyId());
            combinationPrescriptionEntity.setSuggestWeight(prescriptionVO.getSuggestWeight());
            combinationPrescriptionEntity.setEfficientStatus(prescriptionVO.getEfficientStatus());
            combinationPrescriptionEntity.setUseState(prescriptionVO.getUseState());
            combinationPrescriptionEntity.setCombinationType(Collections.singletonList(CombinationPrescriptionTypeEnum.PROTOCOL_PRESCRIPTION.getCode()));
            if (ObjectUtil.isNotEmpty(prescriptionVO.getUsageDosage())) {
                combinationPrescriptionEntity.setSingleTreatmentDays(ObjectUtil.isNotEmpty(prescriptionVO.getUsageDosage().getCycle()) ? prescriptionVO.getUsageDosage().getCycle().intValue() : 0);
            }
            // 给个默认值
            combinationPrescriptionEntity.setRecommendedMinTreatments(1);
            combinationPrescriptionEntity.setRecommendedMaxTreatments(3);
            combinationPrescriptionEntity.setBuildStatus(BuildStatusEnum.AUTOMATIC_OPERATION.getValue());
            combinationPrescriptionEntity.setCreatedBy(operatorUcId);

            this.save(combinationPrescriptionEntity);

            CombinationPrescriptionDetailEntity combinationPrescriptionDetailEntity = new CombinationPrescriptionDetailEntity();
            combinationPrescriptionDetailEntity.setCombinationId(combinationPrescriptionEntity.getId());
            combinationPrescriptionDetailEntity.setAgencyId(prescriptionVO.getAgencyId());
            combinationPrescriptionDetailEntity.setMedicineType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
            combinationPrescriptionDetailEntity.setMedicineCode(prescriptionVO.getPrescriptionSn());
            combinationPrescriptionDetailEntity.setMedicineNum(1);
            CombinationUsageDosageVO combinationUsageDosageVO = new CombinationUsageDosageVO();
            combinationUsageDosageVO.setUsageDosage(prescriptionVO.getUsageDosage());
            combinationPrescriptionDetailEntity.setUsageDosage(combinationUsageDosageVO);
            combinationPrescriptionDetailEntity.setCreatedBy(operatorUcId);
            combinationPrescriptionDetailEntityList.add(combinationPrescriptionDetailEntity);
            detailEntityList.add(combinationPrescriptionDetailEntity);

            List<PrescriptionDiagnosisVO> prescriptionDiagnosisList = prescriptionVO.getPrescriptionDiagnosisList();
            for (PrescriptionDiagnosisVO prescriptionDiagnosisVO : prescriptionDiagnosisList) {
                CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosisEntity = new CombinationPrescriptionDiagnosisEntity();
                combinationPrescriptionDiagnosisEntity.setCombinationId(combinationPrescriptionEntity.getId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisType(prescriptionDiagnosisVO.getDiagnosisType());
                combinationPrescriptionDiagnosisEntity.setDiagnosisId(prescriptionDiagnosisVO.getDiagnosisId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisName(prescriptionDiagnosisVO.getDiagnosisName());
                combinationPrescriptionDiagnosisEntity.setCreatedBy(operatorUcId);
                combinationPrescriptionDiagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
                diagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
            }

            // 这里只有新增
            saveSnapshot(combinationPrescriptionEntity, Lists.newArrayList(), detailEntityList, diagnosisEntityList);

            // 操作日志
            operationLogs.add(OperateLogTypeEnum.SYSTEM.getCode() + "~" + combinationPrescriptionEntity.getId());
        }
        combinationPrescriptionDetailService.saveBatch(combinationPrescriptionDetailEntityList);
        combinationPrescriptionDiagnosisService.saveBatch(combinationPrescriptionDiagnosisEntityList);

        // 批量保存操作日志
        addCombinationOperationLogList(operationLogs, operatorName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchOperationPrescriptionResponse repairCombinationPrescription(RepairCombinationDataDTO repairCombinationDataDTO) {
        BatchOperationPrescriptionResponse batchOperationPrescriptionResponse = new BatchOperationPrescriptionResponse(0, 0);
        List<OperationPrescriptionFailResponse> failInfoList = new ArrayList<>();
        List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntityList = new ArrayList<>();
        List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisEntityList = new ArrayList<>();
        List<String> operationLogs = new ArrayList<>();
        List<Long> removeCombinationIdList = new ArrayList<>();

        Map<Long, CombinationPrescriptionDetailVO> allCombinationPrescription = getAllCombinationPrescription();
        Map<String, CombinationPrescriptionDetailVO> detailNameMap = allCombinationPrescription.values().stream().collect(Collectors.toMap(CombinationPrescriptionDetailVO::getCombinationPrescriptionName, c -> c, (v1, v2) -> v1));

        fetchProtocolPrescription(batchOperationPrescriptionResponse, failInfoList, combinationPrescriptionDetailEntityList, combinationPrescriptionDiagnosisEntityList, detailNameMap, operationLogs, removeCombinationIdList, repairCombinationDataDTO);

        // 批量操作数据库
        if (CollectionUtil.isNotEmpty(removeCombinationIdList)) {
            combinationPrescriptionDetailService.remove(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery().in(CombinationPrescriptionDetailEntity::getCombinationId, removeCombinationIdList));
            combinationPrescriptionDiagnosisService.remove(Wrappers.<CombinationPrescriptionDiagnosisEntity>lambdaQuery().in(CombinationPrescriptionDiagnosisEntity::getCombinationId, removeCombinationIdList));
        }
        // 最后统一添加
        combinationPrescriptionDetailService.saveBatch(combinationPrescriptionDetailEntityList);
        combinationPrescriptionDiagnosisService.saveBatch(combinationPrescriptionDiagnosisEntityList);
        // 批量保存操作日志
        addCombinationOperationLogList(operationLogs, "系统");

        batchOperationPrescriptionResponse.setFailInfoList(failInfoList);
        log.info("批量修复协定方数据, batchOperationPrescriptionResponse:{}", batchOperationPrescriptionResponse);
        return batchOperationPrescriptionResponse;
    }

    public void fetchProtocolPrescription(BatchOperationPrescriptionResponse batchOperationPrescriptionResponse,
                                          List<OperationPrescriptionFailResponse> failInfoList,
                                          List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntityList,
                                          List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisEntityList,
                                          Map<String, CombinationPrescriptionDetailVO> detailNameMap, List<String> operationLogs, List<Long> removeCombinationIdList, RepairCombinationDataDTO repairCombinationDataDTO) {
        // 协定方数据处理
        QueryPrescriptionRequest request = new QueryPrescriptionRequest();
        List<String> prescriptionList = repairCombinationDataDTO.getPrescriptionList();
        Integer agencyId = repairCombinationDataDTO.getAgencyId();
        request.setPageSize(-1);
        if (CollectionUtil.isNotEmpty(prescriptionList)) {
            request.setPrescriptionSnList(prescriptionList);
        }
        request.setEfficientStatus(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue());
        request.setUseState(PrescriptionUseStateEnum.USED.getCode());
        request.setAgencyId(Integer.valueOf(agencyId.toString()));
        request.setAuditStatus(3);
        PageResult<PrescriptionVO> result = prescriptionService.queryPage(request);
        List<PrescriptionVO> list = result.getList();
        List<GenerateCombinedProductCodeDTO> codeDTOList = new ArrayList<>();
        list.forEach(item -> {
            GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder().code(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getCode()).date(DateUtil.getCurrentDate()).build();
            codeDTOList.add(codeDTO);
        });
        Integer successCount = 0;
        List<GenerateCombinedProductCodeDTO> productCodeDTOS = productFeignPlus.generateCombinedProductCode(codeDTOList);
        for (int i = 0; i < list.size(); i++) {
            PrescriptionVO prescriptionVO = list.get(i);
            String combinationSn = productCodeDTOS.get(i).getSn();
            if (StrUtil.isEmpty(combinationSn)) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setId(prescriptionVO.getId());
                failResponse.setPresentationSn(prescriptionVO.getPrescriptionSn());
                failResponse.setName(prescriptionVO.getPrescriptionName());
                failResponse.setFailReason("生成的推荐方SN为空");
                failInfoList.add(failResponse);
                continue;
            }
            List<CombinationPrescriptionDetailEntity> detailEntityList = new ArrayList<>();
            List<CombinationPrescriptionDiagnosisEntity> diagnosisEntityList = new ArrayList<>();
            CombinationPrescriptionEntity combinationPrescriptionEntity = new CombinationPrescriptionEntity();
            Boolean saveOrUpdateFlag = Boolean.FALSE;
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = detailNameMap.get(prescriptionVO.getPrescriptionName());
            if (ObjectUtil.isNotEmpty(combinationPrescriptionDetailVO)) {
                // 说明是要进行修改
                BeanUtils.copyProperties(combinationPrescriptionDetailVO, combinationPrescriptionEntity);
                combinationPrescriptionEntity.setId(combinationPrescriptionDetailVO.getCombinationId());
                combinationPrescriptionEntity.setSuggestWeight(combinationPrescriptionDetailVO.getSort());
                List<CombinationMedicationVO> combinationMedicationList = combinationPrescriptionDetailVO.getCombinationMedicationList();
                Map<Integer, List<CombinationMedicationVO>> map = combinationMedicationList.stream()
                        .collect(Collectors.groupingBy(CombinationMedicationVO::getMedicationType));
                List<Integer> medicationTypes = new ArrayList<>(map.keySet());
                List<Integer> newMedicationTypes = medicationTypes.stream()
                        .map(medicationType -> CombinationPrescriptionTypeEnum.convertToCombinationPrescriptionTypeEnum(medicationType).getCode())
                        .distinct().collect(Collectors.toList());
                combinationPrescriptionEntity.setCombinationType(newMedicationTypes);

                // 删除原有的 detail 和 diagnosis（批量删除）
                removeCombinationIdList.add(combinationPrescriptionDetailVO.getCombinationId());
            } else {
                // 新增操作
                combinationPrescriptionEntity.setCombinationSn(combinationSn);
                combinationPrescriptionEntity.setCombinationType(Collections.singletonList(CombinationPrescriptionTypeEnum.PROTOCOL_PRESCRIPTION.getCode()));
                if (ObjectUtil.notEqual(BuildStatusEnum.MANUAL_OPERATION.getValue(), combinationPrescriptionEntity.getBuildStatus())) {
                    combinationPrescriptionEntity.setBuildStatus(BuildStatusEnum.AUTOMATIC_OPERATION.getValue());
                }
                saveOrUpdateFlag = Boolean.TRUE;
            }
            combinationPrescriptionEntity.setCombinationPrescriptionName(prescriptionVO.getPrescriptionName());
            combinationPrescriptionEntity.setAgencyId(prescriptionVO.getAgencyId());
            combinationPrescriptionEntity.setSuggestWeight(prescriptionVO.getSuggestWeight());
            combinationPrescriptionEntity.setEfficientStatus(prescriptionVO.getEfficientStatus());
            combinationPrescriptionEntity.setUseState(prescriptionVO.getUseState());
            if (ObjectUtil.isNotEmpty(prescriptionVO.getUsageDosage())) {
                combinationPrescriptionEntity.setSingleTreatmentDays(ObjectUtil.isNotEmpty(prescriptionVO.getUsageDosage().getCycle()) ? prescriptionVO.getUsageDosage().getCycle().intValue() : 0);
            }
            if ((ObjectUtil.isEmpty(combinationPrescriptionEntity.getRecommendedMinTreatments())
                    || ObjectUtil.equals(0, combinationPrescriptionEntity.getRecommendedMinTreatments()))
                    && (ObjectUtil.isEmpty(combinationPrescriptionEntity.getRecommendedMaxTreatments())
                    || ObjectUtil.equals(0, combinationPrescriptionEntity.getRecommendedMaxTreatments()))) {
                // 给个默认值
                combinationPrescriptionEntity.setRecommendedMinTreatments(1);
                combinationPrescriptionEntity.setRecommendedMaxTreatments(3);
            }

            this.saveOrUpdate(combinationPrescriptionEntity);
            successCount++;

            CombinationPrescriptionDetailEntity combinationPrescriptionDetailEntity = new CombinationPrescriptionDetailEntity();
            combinationPrescriptionDetailEntity.setCombinationId(combinationPrescriptionEntity.getId());
            combinationPrescriptionDetailEntity.setAgencyId(prescriptionVO.getAgencyId());
            combinationPrescriptionDetailEntity.setMedicineType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
            combinationPrescriptionDetailEntity.setMedicineCode(prescriptionVO.getPrescriptionSn());
            combinationPrescriptionDetailEntity.setMedicineNum(1);
            CombinationUsageDosageVO combinationUsageDosageVO = new CombinationUsageDosageVO();
            combinationUsageDosageVO.setUsageDosage(prescriptionVO.getUsageDosage());
            combinationPrescriptionDetailEntity.setUsageDosage(combinationUsageDosageVO);
            combinationPrescriptionDetailEntityList.add(combinationPrescriptionDetailEntity);
            detailEntityList.add(combinationPrescriptionDetailEntity);

            // 老详情明细(没有就是null)
            List<CombinationPrescriptionDetailEntity> beforeDetailList = combinationPrescriptionDetailService.list(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery().eq(CombinationPrescriptionDetailEntity::getCombinationId, combinationPrescriptionEntity.getId()));

            List<PrescriptionDiagnosisVO> prescriptionDiagnosisList = prescriptionVO.getPrescriptionDiagnosisList();
            for (PrescriptionDiagnosisVO prescriptionDiagnosisVO : prescriptionDiagnosisList) {
                CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosisEntity = new CombinationPrescriptionDiagnosisEntity();
                combinationPrescriptionDiagnosisEntity.setCombinationId(combinationPrescriptionEntity.getId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisType(prescriptionDiagnosisVO.getDiagnosisType());
                combinationPrescriptionDiagnosisEntity.setDiagnosisId(prescriptionDiagnosisVO.getDiagnosisId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisName(prescriptionDiagnosisVO.getDiagnosisName());
                combinationPrescriptionDiagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
                diagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
            }

            saveSnapshot(combinationPrescriptionEntity, beforeDetailList, detailEntityList, diagnosisEntityList);

            // 操作日志
            String log = saveOrUpdateFlag ? OperateLogTypeEnum.SYSTEM.getCode() + "~" + combinationPrescriptionEntity.getId()
                    : OperateLogTypeEnum.SYSTEM_UPDATE.getCode() + "~" + combinationPrescriptionEntity.getId();
            operationLogs.add(log);
        }
        batchOperationPrescriptionResponse.setTotal(batchOperationPrescriptionResponse.getTotal() + list.size());
        batchOperationPrescriptionResponse.setSuccessCnt(batchOperationPrescriptionResponse.getSuccessCnt() + successCount);
    }

    @Override
    public BatchOperationPrescriptionResponse repairCombinationPrescriptionPackageOrHealth(RepairCombinationDataDTO repairCombinationDataDTO) {
        BatchOperationPrescriptionResponse batchOperationPrescriptionResponse = new BatchOperationPrescriptionResponse(0, 0);
        List<OperationPrescriptionFailResponse> failInfoList = new ArrayList<>();
        List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntityList = new ArrayList<>();
        List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisEntityList = new ArrayList<>();
        List<String> operationLogs = new ArrayList<>();

        Map<Long, CombinationPrescriptionDetailVO> allCombinationPrescription = getAllCombinationPrescription();
        Map<String, CombinationPrescriptionDetailVO> detailNameMap = allCombinationPrescription.values().stream().collect(Collectors.toMap(CombinationPrescriptionDetailVO::getCombinationPrescriptionName, c -> c, (v1, v2) -> v1));

        fetchMedicineDetails(batchOperationPrescriptionResponse, failInfoList, combinationPrescriptionDetailEntityList, combinationPrescriptionDiagnosisEntityList, detailNameMap, operationLogs, repairCombinationDataDTO);

        // 最后统一添加
        combinationPrescriptionDetailService.saveBatch(combinationPrescriptionDetailEntityList);
        combinationPrescriptionDiagnosisService.saveBatch(combinationPrescriptionDiagnosisEntityList);
        // 批量保存操作日志
        addCombinationOperationLogList(operationLogs, "系统");

        batchOperationPrescriptionResponse.setFailInfoList(failInfoList);
        return batchOperationPrescriptionResponse;
    }

    public void fetchMedicineDetails(BatchOperationPrescriptionResponse batchOperationPrescriptionResponse,
                                     List<OperationPrescriptionFailResponse> failInfoList,
                                     List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntityList,
                                     List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisEntityList,
                                     Map<String, CombinationPrescriptionDetailVO> detailNameMap, List<String> operationLogs, RepairCombinationDataDTO repairCombinationDataDTO) {
        // 健康用品+套餐数据处理（去查诊断那张表对应的数据）
        // 套餐里面存的是套餐外层的code
        List<PmsStoreSkuDiagnosis> pmsStoreSkuDiagnosisList = productFeignPlus.getSkuDiagnosisList();
        Map<String, List<PmsStoreSkuDiagnosis>> skuDiagnosisMap = pmsStoreSkuDiagnosisList.stream().collect(Collectors.groupingBy(PmsStoreSkuDiagnosis::getSkuCode));
        Set<Long> diagnosisIdList = pmsStoreSkuDiagnosisList.stream().map(diagnosis -> Long.valueOf(diagnosis.getDiagnosisId())).collect(Collectors.toSet());
        List<DrStandardDiagnosis> drStandardDiagnosisList = drDiagnosisService.findStandardByIds(diagnosisIdList);
        Map<Long, DrStandardDiagnosis> drStandardDiagnosisMap = drStandardDiagnosisList.stream().collect(Collectors.toMap(DrStandardDiagnosis::getId, dto -> dto, (v1, v2) -> v1));

        // 健康用品skuCode
        List<String> healthSkuCodeList = pmsStoreSkuDiagnosisList.stream().filter(p -> ObjectUtil.equals(p.getProductType(), ProductDiagnosisTypeEnum.HEALTH.getCode())).map(PmsStoreSkuDiagnosis::getSkuCode).distinct().collect(Collectors.toList());
        // 健康用品药品信息
        Integer agencyId = repairCombinationDataDTO.getAgencyId();
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(healthSkuCodeList))
                .needQueryUsage(Boolean.TRUE)
                .enableCompatibleOld(Boolean.TRUE)
                .agencyId(Long.valueOf(agencyId))
                .build());
        // 老skuCode的Map
        Map<String, MedicineDetailInfoVO> oldMedicineDetailInfoVOMap = Maps.newHashMap();
        // 新skuCode的Map
        Map<String, MedicineDetailInfoVO> newMedicineDetailInfoVOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(medicineDetailInfoVOS)) {
            oldMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuCode, m -> m, (v1, v2) -> v1));
            newMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getOldSkuCode, m -> m, (v1, v2) -> v1));
        }

        // 套餐Code
        List<String> packageSkuCodeList = pmsStoreSkuDiagnosisList.stream().filter(p -> ObjectUtil.equals(p.getProductType(), ProductDiagnosisTypeEnum.PACKAGE.getCode())).map(PmsStoreSkuDiagnosis::getSkuCode).distinct().collect(Collectors.toList());
        // 套餐信息
        List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().packageCodeList(packageSkuCodeList).needQueryUsage(Boolean.TRUE).agencyId(Integer.valueOf(agencyId.toString())).build());
        packageDetailInfoList = packageDetailInfoList.stream().filter(p -> p.getStatus().equals(1)).collect(Collectors.toList()); // 使用中的套餐
        Map<String, PackageDetailResponse> packageDetailResponseMap = packageDetailInfoList.stream().collect(Collectors.toMap(PackageDetailResponse::getPackageCode, p -> p, (v1, v2) -> v1));

        // 生成推荐方SN
        List<GenerateCombinedProductCodeDTO> productCodeDTOS = new ArrayList<>();
        List<GenerateCombinedProductCodeDTO> packageCodeDTOS = new ArrayList<>();
        healthSkuCodeList.forEach(item -> {
            GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder().code(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getCode()).date(DateUtil.getCurrentDate()).build();
            productCodeDTOS.add(codeDTO);
        });
        packageSkuCodeList.forEach(item -> {
            GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder().code(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getCode()).date(DateUtil.getCurrentDate()).build();
            packageCodeDTOS.add(codeDTO);
        });
        List<GenerateCombinedProductCodeDTO> productCodeResult = Lists.newArrayList();
        List<GenerateCombinedProductCodeDTO> packageCodeResult = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(productCodeDTOS)) {
            productCodeResult = productFeignPlus.generateCombinedProductCode(productCodeDTOS);
        }
        if (CollectionUtil.isNotEmpty(packageCodeDTOS)) {
            packageCodeResult = productFeignPlus.generateCombinedProductCode(packageCodeDTOS);
        }

        Integer successCount = 0;
        log.info("处理健康用品数据: healthSkuCodeList:{}", healthSkuCodeList);
        for (int i = 0; i < healthSkuCodeList.size(); i++) {
            String healthSkuCode = healthSkuCodeList.get(i);
            MedicineDetailInfoVO nowMedicineDetailInfoVO = newMedicineDetailInfoVOMap.get(healthSkuCode);
            if (ObjectUtil.isEmpty(nowMedicineDetailInfoVO)) {
                nowMedicineDetailInfoVO = oldMedicineDetailInfoVOMap.get(healthSkuCode);
            }
            if (ObjectUtil.isEmpty(nowMedicineDetailInfoVO)) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setPresentationSn(healthSkuCode);
                failResponse.setFailReason("健康用品Code查找不到数据");
                failInfoList.add(failResponse);
                continue;
            }
            // 有数据
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = detailNameMap.get(nowMedicineDetailInfoVO.getSkuName());
            if (ObjectUtil.isNotEmpty(combinationPrescriptionDetailVO)) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setId(nowMedicineDetailInfoVO.getSkuId());
                failResponse.setPresentationSn(nowMedicineDetailInfoVO.getSkuCode());
                failResponse.setName(nowMedicineDetailInfoVO.getSkuName());
                failResponse.setFailReason("已生成同名推荐方");
                failInfoList.add(failResponse);
                continue;
            }
            String combinationSn = productCodeResult.get(i).getSn();
            if (StrUtil.isEmpty(combinationSn)) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setId(nowMedicineDetailInfoVO.getSkuId());
                failResponse.setPresentationSn(nowMedicineDetailInfoVO.getSkuCode());
                failResponse.setName(nowMedicineDetailInfoVO.getSkuName());
                failResponse.setFailReason("生成的推荐方SN为空");
                failInfoList.add(failResponse);
                continue;
            }
            // 填充数据
            CombinationPrescriptionEntity combinationPrescriptionEntity = new CombinationPrescriptionEntity();
            combinationPrescriptionEntity.setCombinationPrescriptionName(nowMedicineDetailInfoVO.getSkuName());
            combinationPrescriptionEntity.setCombinationSn(combinationSn);
            combinationPrescriptionEntity.setAgencyId(Integer.parseInt(nowMedicineDetailInfoVO.getAgencyId().toString()));
            combinationPrescriptionEntity.setUseState(nowMedicineDetailInfoVO.getSkuStatus());

            CombinationPrescriptionTypeEnum combinationPrescriptionTypeEnum = CombinationPrescriptionTypeEnum.convertToCombinationPrescriptionTypeEnum(ProductTypeEnum.getCodeByMark(nowMedicineDetailInfoVO.getSkuCode()));
            combinationPrescriptionEntity.setCombinationType(Collections.singletonList(combinationPrescriptionTypeEnum.getCode())); // [1, 4, 5] json格式
            if (ObjectUtil.notEqual(BuildStatusEnum.MANUAL_OPERATION.getValue(), combinationPrescriptionEntity.getBuildStatus())) {
                combinationPrescriptionEntity.setBuildStatus(BuildStatusEnum.AUTOMATIC_OPERATION.getValue());
            }

            this.save(combinationPrescriptionEntity);
            successCount++;

            CombinationPrescriptionDetailEntity combinationPrescriptionDetailEntity = new CombinationPrescriptionDetailEntity();
            combinationPrescriptionDetailEntity.setCombinationId(combinationPrescriptionEntity.getId());
            combinationPrescriptionDetailEntity.setAgencyId(Integer.parseInt(nowMedicineDetailInfoVO.getAgencyId().toString()));
            combinationPrescriptionDetailEntity.setMedicineType(nowMedicineDetailInfoVO.getSkuType());
            combinationPrescriptionDetailEntity.setMedicineCode(nowMedicineDetailInfoVO.getSkuCode());
            combinationPrescriptionDetailEntity.setMedicineNum(1);
            CombinationUsageDosageVO combinationUsageDosageVO = new CombinationUsageDosageVO();
            combinationUsageDosageVO.setMedicineUsageDetail(BeanUtil.copyProperties(nowMedicineDetailInfoVO.getUsageDetailVO(), UsageDetailDTO.class));
            combinationUsageDosageVO.setUsageInfo(nowMedicineDetailInfoVO.getUsageInfo());
            combinationPrescriptionDetailEntity.setUsageDosage(combinationUsageDosageVO);
            combinationPrescriptionDetailEntityList.add(combinationPrescriptionDetailEntity);

            List<PmsStoreSkuDiagnosis> pmsStoreSkuDiagnosisListTemp = skuDiagnosisMap.getOrDefault(nowMedicineDetailInfoVO.getSkuCode(), Lists.newArrayList());
            for (PmsStoreSkuDiagnosis pmsStoreSkuDiagnosis : pmsStoreSkuDiagnosisListTemp) {
                DrStandardDiagnosis drStandardDiagnosis = drStandardDiagnosisMap.get(Long.parseLong(String.valueOf(pmsStoreSkuDiagnosis.getDiagnosisId())));
                CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosisEntity = new CombinationPrescriptionDiagnosisEntity();
                combinationPrescriptionDiagnosisEntity.setCombinationId(combinationPrescriptionEntity.getId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisType(DiagnosisVO.DIAGNOSIS);
                combinationPrescriptionDiagnosisEntity.setDiagnosisId(drStandardDiagnosis.getId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisName(drStandardDiagnosis.getName());
                combinationPrescriptionDiagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
            }
            // 操作日志
            operationLogs.add(OperateLogTypeEnum.SYSTEM.getCode() + "~" + combinationPrescriptionEntity.getId());
        }

        log.info("处理套餐数据: packageSkuCodeList:{}", packageSkuCodeList);
        for (int i = 0; i < packageSkuCodeList.size(); i++) {
            String packageSkuCode = packageSkuCodeList.get(i);
            PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(packageSkuCode);
            if (ObjectUtil.isEmpty(packageDetailResponse)) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setPresentationSn(packageSkuCode);
                failResponse.setFailReason("套餐Code查找不到数据");
                failInfoList.add(failResponse);
                continue;
            }
            // 有数据
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = detailNameMap.get(packageDetailResponse.getPackageName());
            if (ObjectUtil.isNotEmpty(combinationPrescriptionDetailVO)) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setId(packageDetailResponse.getId());
                failResponse.setPresentationSn(packageDetailResponse.getPackageCode());
                failResponse.setName(packageDetailResponse.getPackageName());
                failResponse.setFailReason("已生成同名推荐方");
                failInfoList.add(failResponse);
                continue;
            }
            String combinationSn = packageCodeResult.get(i).getSn();
            if (StrUtil.isEmpty(combinationSn)) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setId(packageDetailResponse.getId());
                failResponse.setPresentationSn(packageDetailResponse.getPackageCode());
                failResponse.setName(packageDetailResponse.getPackageName());
                failResponse.setFailReason("生成的推荐方SN为空");
                failInfoList.add(failResponse);
                continue;
            }
            // 填充数据
            PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
            CombinationPrescriptionEntity combinationPrescriptionEntity = new CombinationPrescriptionEntity();
            combinationPrescriptionEntity.setCombinationPrescriptionName(packageDetailResponse.getPackageName());
            combinationPrescriptionEntity.setCombinationSn(combinationSn);
            combinationPrescriptionEntity.setAgencyId(Integer.parseInt(agencyId.toString()));
            combinationPrescriptionEntity.setUseState(packageDetailResponse.getStatus());
            CombinationPrescriptionTypeEnum combinationPrescriptionTypeEnum = CombinationPrescriptionTypeEnum.convertToCombinationPrescriptionTypeEnum(ProductTypeEnum.getCodeByMark(packageSkuInfo.getSkuCode()));
            combinationPrescriptionEntity.setCombinationType(Collections.singletonList(combinationPrescriptionTypeEnum.getCode())); // [1, 4, 5] json格式
            if (ObjectUtil.notEqual(BuildStatusEnum.MANUAL_OPERATION.getValue(), combinationPrescriptionEntity.getBuildStatus())) {
                combinationPrescriptionEntity.setBuildStatus(BuildStatusEnum.AUTOMATIC_OPERATION.getValue());
            }

            this.save(combinationPrescriptionEntity);
            successCount++;
            CombinationPrescriptionDetailEntity combinationPrescriptionDetailEntity = new CombinationPrescriptionDetailEntity();
            combinationPrescriptionDetailEntity.setCombinationId(combinationPrescriptionEntity.getId());
            combinationPrescriptionDetailEntity.setAgencyId(Integer.parseInt(agencyId.toString()));
            combinationPrescriptionDetailEntity.setMedicineType(packageSkuInfo.getSkuType());
            combinationPrescriptionDetailEntity.setMedicineCode(packageSkuInfo.getSkuCode());
            combinationPrescriptionDetailEntity.setMedicineNum(packageSkuInfo.getAmount());
            CombinationUsageDosageVO combinationUsageDosageVO = new CombinationUsageDosageVO();
            combinationUsageDosageVO.setMedicineUsageDetail(BeanUtil.copyProperties(packageSkuInfo.getUsageDetailVO(), UsageDetailDTO.class));
            combinationUsageDosageVO.setUsageInfo(packageSkuInfo.getUsageInfo());
            combinationPrescriptionDetailEntity.setUsageDosage(combinationUsageDosageVO);
            combinationPrescriptionDetailEntityList.add(combinationPrescriptionDetailEntity);

            List<PmsStoreSkuDiagnosis> pmsStoreSkuDiagnosisListTemp = skuDiagnosisMap.getOrDefault(packageDetailResponse.getPackageCode(), Lists.newArrayList());
            for (PmsStoreSkuDiagnosis pmsStoreSkuDiagnosis : pmsStoreSkuDiagnosisListTemp) {
                DrStandardDiagnosis drStandardDiagnosis = drStandardDiagnosisMap.get(Long.parseLong(String.valueOf(pmsStoreSkuDiagnosis.getDiagnosisId())));
                CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosisEntity = new CombinationPrescriptionDiagnosisEntity();
                combinationPrescriptionDiagnosisEntity.setCombinationId(combinationPrescriptionEntity.getId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisType(DiagnosisVO.DIAGNOSIS);
                combinationPrescriptionDiagnosisEntity.setDiagnosisId(drStandardDiagnosis.getId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisName(drStandardDiagnosis.getName());
                combinationPrescriptionDiagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
            }
            // 操作日志
            operationLogs.add(OperateLogTypeEnum.SYSTEM.getCode() + "~" + combinationPrescriptionEntity.getId());
        }
        batchOperationPrescriptionResponse.setTotal(batchOperationPrescriptionResponse.getTotal() + healthSkuCodeList.size());
        batchOperationPrescriptionResponse.setTotal(batchOperationPrescriptionResponse.getTotal() + packageSkuCodeList.size());
        batchOperationPrescriptionResponse.setSuccessCnt(batchOperationPrescriptionResponse.getSuccessCnt() + successCount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchOperationPrescriptionResponse repairCombinationPrescriptionRecommend(RepairCombinationDataDTO repairCombinationDataDTO) {
        BatchOperationPrescriptionResponse batchOperationPrescriptionResponse = new BatchOperationPrescriptionResponse(0, 0);
        List<OperationPrescriptionFailResponse> failInfoList = new ArrayList<>();
        List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntityList = new ArrayList<>();
        List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisEntityList = new ArrayList<>();
        List<String> operationLogs = new ArrayList<>();
        List<Long> removeCombinationIdList = new ArrayList<>();
        List<Long> removeMainCombinationIdList = new ArrayList<>();

        Map<Long, CombinationPrescriptionDetailVO> allCombinationPrescription = getAllCombinationPrescription();
        Map<String, CombinationPrescriptionDetailVO> detailNameMap = allCombinationPrescription.values().stream().collect(Collectors.toMap(CombinationPrescriptionDetailVO::getCombinationPrescriptionName, c -> c, (v1, v2) -> v1));

        fetchPrescriptionRecom(batchOperationPrescriptionResponse, failInfoList, combinationPrescriptionDetailEntityList, combinationPrescriptionDiagnosisEntityList, detailNameMap, operationLogs, removeCombinationIdList, removeMainCombinationIdList, repairCombinationDataDTO);

        // 批量操作数据库
        if (CollectionUtil.isNotEmpty(removeMainCombinationIdList)) {
            // 没有药品 / 诊断的数据
            this.removeByIds(removeMainCombinationIdList);
        }
        if (CollectionUtil.isNotEmpty(removeCombinationIdList)) {
            combinationPrescriptionDetailService.remove(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery().in(CombinationPrescriptionDetailEntity::getCombinationId, removeCombinationIdList));
            combinationPrescriptionDiagnosisService.remove(Wrappers.<CombinationPrescriptionDiagnosisEntity>lambdaQuery().in(CombinationPrescriptionDiagnosisEntity::getCombinationId, removeCombinationIdList));
        }
        // 最后统一添加
        combinationPrescriptionDetailService.saveBatch(combinationPrescriptionDetailEntityList);
        combinationPrescriptionDiagnosisService.saveBatch(combinationPrescriptionDiagnosisEntityList);
        // 批量保存操作日志
        addCombinationOperationLogList(operationLogs, "系统");

        batchOperationPrescriptionResponse.setFailInfoList(failInfoList);
        log.info("批量修复推荐处方数据, batchOperationPrescriptionResponse:{}", batchOperationPrescriptionResponse);
        return batchOperationPrescriptionResponse;
    }

    /**
     * 推荐处方(中西药品) -> 推荐方
     */
    public void fetchPrescriptionRecom(BatchOperationPrescriptionResponse batchOperationPrescriptionResponse,
                                       List<OperationPrescriptionFailResponse> failInfoList,
                                       List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailEntityList,
                                       List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisEntityList,
                                       Map<String, CombinationPrescriptionDetailVO> detailNameMap, List<String> operationLogs, List<Long> removeCombinationIdList, List<Long> removeMainCombinationIdList, RepairCombinationDataDTO repairCombinationDataDTO) {
        // 查询所有的推荐处方(有效+正常)
        Integer agencyId = repairCombinationDataDTO.getAgencyId();
        List<PrescriptionRecomEntity> list = prescriptionRecommendService.list(
                Wrappers.<PrescriptionRecomEntity>lambdaQuery().eq(PrescriptionRecomEntity::getDelFlag, DelFlagEnum.NO.getValue())
                        .eq(PrescriptionRecomEntity::getInvalid, 0)
                        .eq(PrescriptionRecomEntity::getEffective, PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                        .eq(PrescriptionRecomEntity::getAgencyId, agencyId)
                        .eq(PrescriptionRecomEntity::getAuditStatus, 1)
                        .in(CollectionUtil.isNotEmpty(repairCombinationDataDTO.getPrescriptionRecomIdList()), PrescriptionRecomEntity::getId, repairCombinationDataDTO.getPrescriptionRecomIdList()));
        if (CollectionUtil.isEmpty(list)) {
            log.info("查不到推荐处方数据, idList:{}", repairCombinationDataDTO.getPrescriptionRecomIdList());
            return;
        }
        List<Long> prescriptionRecomIds = list.stream().map(PrescriptionRecomEntity::getId).collect(Collectors.toList());
        // 查询推荐处方详情信息
        List<PrescriptionRecomDetailEntity> recomDetailEntityList = prescriptionRecomDetailService.getByPrescriptionRecomIds(prescriptionRecomIds);
        Map<Long, List<PrescriptionRecomDetailEntity>> detailMap = recomDetailEntityList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getPrescriptionRecomId));
        // 查询推荐处方关联诊断/证型信息
        List<PrescriptionRecomDiagnosisEntity> recomDiagnosisEntities = prescriptionRecomDiagnosisService.getByPrescriptionRecomIds(prescriptionRecomIds);
        Map<Long, List<PrescriptionRecomDiagnosisEntity>> diagnosisMap = recomDiagnosisEntities.stream().collect(Collectors.groupingBy(PrescriptionRecomDiagnosisEntity::getPrescriptionRecomId));
        // 要兼容新老skuCode
        Set<String> skuCodeList = detailMap.values().stream().flatMap(List::stream).map(PrescriptionRecomDetailEntity::getMedicineCode).collect(Collectors.toSet());
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(
                MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(skuCodeList)))
                        .needQueryUsage(Boolean.TRUE)
                        .enableCompatibleOld(Boolean.TRUE)
                        .agencyId(Long.valueOf(agencyId)) // 兼容老的,必传
                        .build());
        // 老skuCode的Map
        Map<String, MedicineDetailInfoVO> oldMedicineDetailInfoVOMap = Maps.newHashMap();
        // 新skuCode的Map
        Map<String, MedicineDetailInfoVO> newMedicineDetailInfoVOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(medicineDetailInfoVOS)) {
            oldMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuCode, m -> m, (v1, v2) -> v1));
            newMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getOldSkuCode, m -> m, (v1, v2) -> v1));
        }
        // 生成推荐方SN
        List<GenerateCombinedProductCodeDTO> codeDTOList = new ArrayList<>();
        list.forEach(item -> {
            GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder().code(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getCode()).date(DateUtil.getCurrentDate()).build();
            codeDTOList.add(codeDTO);
        });
        Integer successCount = 0;
        List<GenerateCombinedProductCodeDTO> productCodeDTOS = productFeignPlus.generateCombinedProductCode(codeDTOList);
        for (int i = 0; i < list.size(); i++) {
            PrescriptionRecomEntity prescriptionRecomEntity = list.get(i);
            // 推荐方SN生成为空(会有概率为空,由于是批量的)
            String combinationSn = productCodeDTOS.get(i).getSn();
            if (StrUtil.isEmpty(combinationSn)) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setId(prescriptionRecomEntity.getId());
                failResponse.setPresentationSn(prescriptionRecomEntity.getPrescriptionSn());
                failResponse.setName(prescriptionRecomEntity.getName());
                failResponse.setFailReason("生成的推荐方SN为空");
                failInfoList.add(failResponse);
                continue;
            }
            List<CombinationPrescriptionDetailEntity> detailEntityList = new ArrayList<>();
            List<CombinationPrescriptionDiagnosisEntity> diagnosisEntityList = new ArrayList<>();
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = detailNameMap.get(prescriptionRecomEntity.getName());
            Boolean saveOrUpdateFlag = Boolean.FALSE;
            CombinationPrescriptionEntity combinationPrescriptionEntity = new CombinationPrescriptionEntity();
            // 有同名
            if (ObjectUtil.isNotEmpty(combinationPrescriptionDetailVO)) {
                // 说明是要进行修改
                BeanUtils.copyProperties(combinationPrescriptionDetailVO, combinationPrescriptionEntity);
                combinationPrescriptionEntity.setId(combinationPrescriptionDetailVO.getCombinationId());
                combinationPrescriptionEntity.setSuggestWeight(combinationPrescriptionDetailVO.getSort());
                List<CombinationMedicationVO> combinationMedicationList = combinationPrescriptionDetailVO.getCombinationMedicationList();
                Map<Integer, List<CombinationMedicationVO>> map = combinationMedicationList.stream()
                        .collect(Collectors.groupingBy(CombinationMedicationVO::getMedicationType));
                List<Integer> medicationTypes = new ArrayList<>(map.keySet());
                List<Integer> newMedicationTypes = medicationTypes.stream()
                        .map(medicationType -> CombinationPrescriptionTypeEnum.convertToCombinationPrescriptionTypeEnum(medicationType).getCode())
                        .distinct().collect(Collectors.toList());
                combinationPrescriptionEntity.setCombinationType(newMedicationTypes);

                // 删除原有的 detail 和 diagnosis（批量删除）
                removeCombinationIdList.add(combinationPrescriptionDetailVO.getCombinationId());
            } else {
                // 新增操作
                combinationPrescriptionEntity.setCombinationSn(combinationSn);
                combinationPrescriptionEntity.setCombinationType(Collections.singletonList(CombinationPrescriptionTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getCode()));
                if (ObjectUtil.notEqual(BuildStatusEnum.MANUAL_OPERATION.getValue(), combinationPrescriptionEntity.getBuildStatus())) {
                    combinationPrescriptionEntity.setBuildStatus(BuildStatusEnum.AUTOMATIC_OPERATION.getValue());
                }
                saveOrUpdateFlag = Boolean.TRUE;
            }
            combinationPrescriptionEntity.setCombinationPrescriptionName(prescriptionRecomEntity.getName());
            combinationPrescriptionEntity.setAgencyId(prescriptionRecomEntity.getAgencyId());
            combinationPrescriptionEntity.setSuggestWeight(prescriptionRecomEntity.getSuggestWeight());
            combinationPrescriptionEntity.setEfficientStatus(prescriptionRecomEntity.getEffective());
            // 推荐处方中是作废状态：0 正常 1 作废，推荐方中是有效状态:0-无效,1-有效
            if (ObjectUtil.equals(prescriptionRecomEntity.getInvalid(), 0)) { // 现在都是查询正常的,要变成使用中
                combinationPrescriptionEntity.setUseState(PrescriptionUseStateEnum.USED.getCode());
            } else if (ObjectUtil.equals(prescriptionRecomEntity.getInvalid(), 1)) {
                combinationPrescriptionEntity.setUseState(PrescriptionUseStateEnum.NOT_USED.getCode());
            } else {
                combinationPrescriptionEntity.setUseState(PrescriptionUseStateEnum.NOT_USED.getCode());
            }
            combinationPrescriptionEntity.setSingleTreatmentDays(prescriptionRecomEntity.getSingleTreatmentDays());
            combinationPrescriptionEntity.setRecommendedMinTreatments(prescriptionRecomEntity.getSuggestionCycleBegin());
            combinationPrescriptionEntity.setRecommendedMaxTreatments(prescriptionRecomEntity.getSuggestionCycleEnd());
            if ((ObjectUtil.isEmpty(combinationPrescriptionEntity.getRecommendedMinTreatments())
                    || ObjectUtil.equals(0, combinationPrescriptionEntity.getRecommendedMinTreatments()))
                    && (ObjectUtil.isEmpty(combinationPrescriptionEntity.getRecommendedMaxTreatments())
                    || ObjectUtil.equals(0, combinationPrescriptionEntity.getRecommendedMaxTreatments()))) {
                // 给个默认值
                combinationPrescriptionEntity.setRecommendedMinTreatments(1);
                combinationPrescriptionEntity.setRecommendedMaxTreatments(3);
            }

            this.saveOrUpdate(combinationPrescriptionEntity);
            successCount++;

            List<PrescriptionRecomDiagnosisEntity> recomDiagnosisEntityList = diagnosisMap.getOrDefault(prescriptionRecomEntity.getId(), Lists.newArrayList());
            if (CollectionUtil.isEmpty(recomDiagnosisEntityList)) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setId(prescriptionRecomEntity.getId());
                failResponse.setPresentationSn(prescriptionRecomEntity.getPrescriptionSn());
                failResponse.setName(prescriptionRecomEntity.getName());
                failResponse.setFailReason("推荐处方没有诊断数据");
                failInfoList.add(failResponse);
                successCount--;
                // 删除对应的主表数据
                removeMainCombinationIdList.add(combinationPrescriptionEntity.getId());
                continue;
            }
            List<PrescriptionRecomDetailEntity> prescriptionRecomDetailEntities = detailMap.getOrDefault(prescriptionRecomEntity.getId(), Lists.newArrayList());
            // 判断药品是否存在(不存在即不在新供应链,也不在老供应链)
            boolean combinationDetailExistFlag = Boolean.TRUE;
            for (PrescriptionRecomDetailEntity prescriptionRecomDetailEntity : prescriptionRecomDetailEntities) {
                MedicineDetailInfoVO nowMedicineDetailInfoVO = newMedicineDetailInfoVOMap.get(prescriptionRecomDetailEntity.getMedicineCode());
                if (ObjectUtil.isEmpty(nowMedicineDetailInfoVO)) {
                    nowMedicineDetailInfoVO = oldMedicineDetailInfoVOMap.get(prescriptionRecomDetailEntity.getMedicineCode());
                }
                if (ObjectUtil.isEmpty(nowMedicineDetailInfoVO)) {
                    combinationDetailExistFlag = Boolean.FALSE;
                    continue;
                }
                CombinationPrescriptionDetailEntity combinationPrescriptionDetailEntity = new CombinationPrescriptionDetailEntity();
                combinationPrescriptionDetailEntity.setCombinationId(combinationPrescriptionEntity.getId());
                combinationPrescriptionDetailEntity.setAgencyId(Integer.valueOf(nowMedicineDetailInfoVO.getAgencyId().toString()));
                combinationPrescriptionDetailEntity.setMedicineType(ProductTypeEnum.getCodeByMark(nowMedicineDetailInfoVO.getSkuCode()));
                combinationPrescriptionDetailEntity.setMedicineCode(nowMedicineDetailInfoVO.getSkuCode());
                combinationPrescriptionDetailEntity.setMedicineNum(prescriptionRecomDetailEntity.getMedicineNum());
                CombinationUsageDosageVO combinationUsageDosageVO = new CombinationUsageDosageVO();
                UsageDetailDTO medicineUsageDetail = BeanUtil.copyProperties(nowMedicineDetailInfoVO.getUsageDetailVO(), UsageDetailDTO.class);
                combinationUsageDosageVO.setMedicineUsageDetail(medicineUsageDetail);
                combinationUsageDosageVO.setUsageInfo(nowMedicineDetailInfoVO.getUsageInfo());
                combinationPrescriptionDetailEntity.setUsageDosage(combinationUsageDosageVO);
                combinationPrescriptionDetailEntityList.add(combinationPrescriptionDetailEntity);
                detailEntityList.add(combinationPrescriptionDetailEntity);
            }

            // 老详情明细(没有就是null)
            List<CombinationPrescriptionDetailEntity> beforeDetailList = combinationPrescriptionDetailService.list(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery().eq(CombinationPrescriptionDetailEntity::getCombinationId, combinationPrescriptionEntity.getId()));

            // 有个药品为空
            if (!combinationDetailExistFlag) {
                OperationPrescriptionFailResponse failResponse = new OperationPrescriptionFailResponse();
                failResponse.setId(prescriptionRecomEntity.getId());
                failResponse.setPresentationSn(prescriptionRecomEntity.getPrescriptionSn());
                failResponse.setName(prescriptionRecomEntity.getName());
                failResponse.setFailReason("推荐处方有药品已不存在");
                failInfoList.add(failResponse);
                successCount--;
                // 删除对应的主表数据
                removeMainCombinationIdList.add(combinationPrescriptionEntity.getId());
                continue;
            }
            for (PrescriptionRecomDiagnosisEntity prescriptionRecomDiagnosisEntity : recomDiagnosisEntityList) {
                CombinationPrescriptionDiagnosisEntity combinationPrescriptionDiagnosisEntity = new CombinationPrescriptionDiagnosisEntity();
                combinationPrescriptionDiagnosisEntity.setCombinationId(combinationPrescriptionEntity.getId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisType(prescriptionRecomDiagnosisEntity.getRecomType());
                combinationPrescriptionDiagnosisEntity.setDiagnosisId(prescriptionRecomDiagnosisEntity.getDiagnosisId());
                combinationPrescriptionDiagnosisEntity.setDiagnosisName(prescriptionRecomDiagnosisEntity.getDiagnosisName());
                combinationPrescriptionDiagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
                diagnosisEntityList.add(combinationPrescriptionDiagnosisEntity);
            }

            saveSnapshot(combinationPrescriptionEntity, beforeDetailList, detailEntityList, diagnosisEntityList);

            // 操作日志
            String log = saveOrUpdateFlag ? OperateLogTypeEnum.SYSTEM.getCode() + "~" + combinationPrescriptionEntity.getId()
                    : OperateLogTypeEnum.SYSTEM_UPDATE.getCode() + "~" + combinationPrescriptionEntity.getId();
            operationLogs.add(log);
        }
        batchOperationPrescriptionResponse.setTotal(batchOperationPrescriptionResponse.getTotal() + list.size());
        batchOperationPrescriptionResponse.setSuccessCnt(batchOperationPrescriptionResponse.getSuccessCnt() + successCount);
    }

    @Override
    public IPage<PrescriptionRecommendedVO> queryCombinationPageForAirPharmacy(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【医生端】空中药房—推荐方列表 CombinationPrescriptionServiceImpl queryCombinationPageForAirPharmacy 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || ObjectUtil.isNull(prescriptionRecommendedReq.getDepartmentId())) {
            return PageUtil.newPage(Lists.newArrayList(), prescriptionRecommendedReq);
        }
        Long ucDoctorId = prescriptionRecommendedReq.getUcDoctorId();
        Integer agencyId = doctorFeignClient.getDoctorAgencyIdByUcDoctorId(ucDoctorId);
        List<DiagnosisVO> commonDiagnosisVOList = new ArrayList<>();
        List<DiagnosisVO> diagnosisVOList = prescriptionRecommendedReq.getDiagnosisVOList();
        if (CollectionUtil.isEmpty(diagnosisVOList)) {
            Long departmentId = prescriptionRecommendedReq.getDepartmentId();
            // 查询科室ID对应的所有常用诊断，获取对应的诊断信息，填入其中
            List<DiagnosisVO> categoryDiagnosisVOList = combinationPrescriptionCategoryService.queryCommonDiagnosisListByDeptIdList(Collections.singletonList(departmentId));
            commonDiagnosisVOList = categoryDiagnosisVOList;
            log.info("根据科室ID查询到的常用诊断信息 categoryDiagnosisVOList:{}", categoryDiagnosisVOList);
            prescriptionRecommendedReq.setDiagnosisVOList(categoryDiagnosisVOList);
        }
        List<Long> diagnosisIdList = getDiagnosisIds(prescriptionRecommendedReq);
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(doctorVO.getId())
                .ucDoctorId(ucDoctorId)
                .diagnosisIdList(diagnosisIdList)
                .diagnosisVOList(prescriptionRecommendedReq.getDiagnosisVOList())
                .agencyId(ObjectUtil.isNotEmpty(agencyId) ? agencyId : AgencyEnum.ALL.getCode())
                .efficientStatusFlag(Boolean.TRUE)
                .efficientStatusValue(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                .useStateFlag(Boolean.TRUE)
                .useStateCode(PrescriptionUseStateEnum.USED.getCode())
                .currentRoleId(prescriptionRecommendedReq.getCurrentRoleId())
                .build();
        List<PrescriptionRecommendedVO> resultList = syncQueryCombinationInfoList(queryrPrescriptionListReq, Boolean.FALSE);
        // 去重规则
        resultList = deduplicateRecommendations(resultList, ucDoctorId);
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSortingAndLimit(resultList, Boolean.FALSE);
        // 新增的排序规则，如果常用诊断有多个，前面的优先展示
        if (CollectionUtil.isNotEmpty(commonDiagnosisVOList) && commonDiagnosisVOList.size() > 1) {
            resultList = commonDiagnosisSort(resultList, commonDiagnosisVOList);
        }
        // 有效率治愈率
        convertEffectiveRateVO(resultList, diagnosisVOList);
        // 进行校验(判断是否有库存，上架1)
        validateStockAndStatus(resultList, Boolean.FALSE);
        return PageUtil.newPage(resultList, prescriptionRecommendedReq);
    }

    /**
     * 在排序方法外预先计算诊断优先级映射
     */
    private Map<Long, Integer> buildDiagnosisPriorityMap(List<DiagnosisVO> commonDiagnosisVOList) {
        Map<Long, Integer> map = new HashMap<>(commonDiagnosisVOList.size());
        for (int i = 0; i < commonDiagnosisVOList.size(); i++) {
            map.put(commonDiagnosisVOList.get(i).getId(), i);
        }
        return map;
    }

    /**
     * 根据常用诊断进行排序
     * @param resultList
     * @param commonDiagnosisVOList
     * @return
     */
    private List<PrescriptionRecommendedVO> commonDiagnosisSort(List<PrescriptionRecommendedVO> resultList, List<DiagnosisVO> commonDiagnosisVOList) {
        // 构建诊断优先级映射
        Map<Long, Integer> priorityMap = buildDiagnosisPriorityMap(commonDiagnosisVOList);
        // 预计算每个推荐方的最高优先级（并行处理）
        Map<PrescriptionRecommendedVO, Integer> voPriorityMap = resultList.parallelStream()
                .collect(Collectors.toMap(
                        vo -> vo,
                        vo -> vo.getDiagnosesVOList().stream()
                                .map(DiagnosisVO::getId)
                                .map(id -> priorityMap.getOrDefault(id, Integer.MAX_VALUE))
                                .min(Integer::compare)
                                .orElse(Integer.MAX_VALUE)
                ));
        // 记录原始顺序（空间换时间）
        Map<PrescriptionRecommendedVO, Integer> originalOrderMap = new IdentityHashMap<>();
        for (int i = 0; i < resultList.size(); i++) {
            originalOrderMap.put(resultList.get(i), i);
        }
        // 优化后的排序逻辑（减少重复计算）
        return resultList.stream()
                .sorted(Comparator.<PrescriptionRecommendedVO>comparingInt(voPriorityMap::get)
                        .thenComparing(originalOrderMap::get))
                .collect(Collectors.toList());
    }

    @Override
    public IPage<PrescriptionRecommendedVO> searchCombinationPrescriptionPageByAirPharmacy(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【医生端】空中药房—搜索查询推荐方 CombinationPrescriptionServiceImpl queryCombinationPageForAirPharmacy 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || StrUtil.isEmpty(prescriptionRecommendedReq.getSearchKey())) {
            return PageUtil.newPage(Lists.newArrayList(), prescriptionRecommendedReq);
        }
        Long ucDoctorId = prescriptionRecommendedReq.getUcDoctorId();
        Integer agencyId = doctorFeignClient.getDoctorAgencyIdByUcDoctorId(ucDoctorId);
        List<Long> diagnosisIdList = getDiagnosisIds(prescriptionRecommendedReq);
        // 初始化查询参数
        List<DiagnosisVO> diagnosisVOList = prescriptionRecommendedReq.getDiagnosisVOList();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(doctorVO.getId())
                .ucDoctorId(ucDoctorId)
                .agencyId(ObjectUtil.isNotEmpty(agencyId) ? agencyId : AgencyEnum.ALL.getCode())
                .diagnosisIdList(diagnosisIdList)
                .diagnosisVOList(diagnosisVOList)
                .efficientStatusFlag(Boolean.TRUE)
                .efficientStatusValue(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                .useStateFlag(Boolean.TRUE)
                .useStateCode(PrescriptionUseStateEnum.USED.getCode())
                .currentRoleId(prescriptionRecommendedReq.getCurrentRoleId())
                .build();
        // 判断searchKey是诊断 / 证型 / 药品 / 其他
        String searchKey = prescriptionRecommendedReq.getSearchKey();
        // 关键字搜索
        if (CollectionUtil.isEmpty(prescriptionRecommendedReq.getDiagnosisVOList())) {
            queryrPrescriptionListReq.setCombinationPrescriptionNameKey(searchKey);
        }
        List<PrescriptionRecommendedVO> resultList = syncQueryCombinationInfoList(queryrPrescriptionListReq, Boolean.FALSE);
        if (prescriptionRecommendedReq.getOnlyQueryRecommendedPrescription()) {
            resultList = resultList.stream().filter(s -> RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType().equals(s.getPrescriptionBusinessType())).collect(Collectors.toList());
        }
        // 去重规则
        resultList = deduplicateRecommendations(resultList, ucDoctorId);
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSortingAndLimit(resultList, Boolean.FALSE);
        // 有效率治愈率
        convertEffectiveRateVO(resultList, diagnosisVOList);
        // 进行校验(判断是否有库存，上架1)
        validateStockAndStatus(resultList, Boolean.FALSE);
        return PageUtil.newPage(resultList, prescriptionRecommendedReq);
    }

    /**
     * 找不到走药品，诊断和药品都匹配也走药品
     * @param searchKey
     * @return
     */
    @Override
    public Integer getSearchTypeByKeyAndAirPharmacy(String searchKey) {
        // 判断searchKey是诊断 / 证型 / 药品
        if (StrUtil.isEmpty(searchKey)) {
            return AirPharmacySearchEnum.OTHER.getValue();
        }
        // 诊断
        List<DiagnosisVO> diagnosisVOList = diagnosisService.selectDiagnosisVOList(searchKey);
        // 中西药品 / 健康用品
        List<ProductListInfoVO> productListInfoVOList = productFeignPlus.simplePharmacyMedicineSearch(SimpleSearchProductListRequest.builder()
                .agencyId(AgencyIdEnum.TONG_LU.getCode()).key(searchKey).build());
        // 协定方
        List<PrescriptionEntity> prescriptionEntityList = prescriptionService.vagueQueryPrescriptionByKeyStr(searchKey);
        // 推荐方
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = this.queryCombinationListByName(searchKey);
        if (CollectionUtil.isNotEmpty(diagnosisVOList) && (CollectionUtil.isNotEmpty(productListInfoVOList)
                || CollectionUtil.isNotEmpty(prescriptionEntityList)) || CollectionUtil.isNotEmpty(combinationPrescriptionEntityList)) {
            return AirPharmacySearchEnum.OTHER.getValue();
        } else if (CollectionUtil.isNotEmpty(diagnosisVOList)) {
            return AirPharmacySearchEnum.DIAGNOSIS_OR_CHINESE_DIAGNOSIS.getValue();
        } else if (CollectionUtil.isNotEmpty(productListInfoVOList) || CollectionUtil.isNotEmpty(prescriptionEntityList) || CollectionUtil.isNotEmpty(combinationPrescriptionEntityList)) {
            return AirPharmacySearchEnum.MEDICINE_OR_PRESCRIPTION.getValue();
        } else {
            return AirPharmacySearchEnum.OTHER.getValue();
        }
    }

    private List<CombinationPrescriptionEntity> queryCombinationListByName(String searchKey) {
        if (StrUtil.isEmpty(searchKey)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<CombinationPrescriptionEntity> wrapper = Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .like(CombinationPrescriptionEntity::getCombinationPrescriptionName, searchKey)
                .in(CombinationPrescriptionEntity::getUseState, Arrays.asList(PrescriptionUseStateEnum.USED.getCode(), PrescriptionUseStateEnum.getAutoCodeByManualCode(PrescriptionUseStateEnum.USED.getCode())))
                .eq(CombinationPrescriptionEntity::getEfficientStatus, PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                .eq(CombinationPrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return list(wrapper);
    }

    private List<PrescriptionRecommendedVO> deduplicateBetweenProjects(List<PrescriptionRecommendedVO> inputList) {
        if (CollectionUtils.isEmpty(inputList)){
            return inputList;
        }
        // 按 businessCode 分组
        Map<String, List<PrescriptionRecommendedVO>> groupedByBusinessCode = inputList.stream()
                .collect(Collectors.groupingBy(PrescriptionRecommendedVO::getBusinessCode));

        List<PrescriptionRecommendedVO> result = new ArrayList<>();

        for (Map.Entry<String, List<PrescriptionRecommendedVO>> entry : groupedByBusinessCode.entrySet()) {
            List<PrescriptionRecommendedVO> group = entry.getValue();

            // 仅一条数据，不做处理
            if (group.size() == 1) {
                result.add(group.get(0));
                continue;
            }

            // 尝试找出专科医生项目推荐方（prescriptionSortType == -1）
            Optional<PrescriptionRecommendedVO> specialistOpt = group.stream()
                    .filter(vo -> Objects.equals(vo.getPrescriptionSortType(), RecommendPrescriptionSortTypeEnum.SPECIALIST_PROJECT_COMBINATION_PRESCRIPTION.getType()))
                    .findFirst();

            if (specialistOpt.isPresent()) {
                result.add(specialistOpt.get());
            } else {
                // 如果没有专科医生推荐，保留 projectSort 最大的那一个
                PrescriptionRecommendedVO selected = group.stream()
                        .max(Comparator.comparing(vo -> Optional.ofNullable(vo.getProjectSort()).orElse(0L)))
                        .orElse(group.get(0));
                result.add(selected);
            }
        }
        return result;
    }

    @Override
    public Map<String, List<CombinationMedicationVO>> getCombinationMedicationMap(List<String> combinationSnList) {
        if (CollectionUtil.isEmpty(combinationSnList)) {
            log.info("查询组合方药品详情入参为空");
            return null;
        }
        List<CombinationPrescriptionEntity> combinationPrescriptionEntityList = this.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery().in(CombinationPrescriptionEntity::getCombinationSn, combinationSnList));
        if (CollectionUtil.isEmpty(combinationPrescriptionEntityList)) {
            log.info("查询组合方药品详情为空, combinationSnList:{}", combinationSnList);
            return null;
        }
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = combinationPrescriptionDetailService.selectDetailToMapByCombinationSnList(combinationSnList);
        // 批量查询所有的药品信息(拿出所有组合方下的药品编码code)
        Map<Integer, List<CombinationPrescriptionDetailEntity>> medicationDetailMap = detailMap.values().stream()
                .flatMap(List::stream) // 展开每个组合方下的药品列表
                .collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineType));
        // 除协定方的skuInfo信息(该组合方下的所有药品信息)
        Map<String, List<MedicineDetailInfoVO>> skuInfoVOMap = getSkuInfoEntityMap(medicationDetailMap);
        // 协定方信息
        List<String> prescriptionSns = medicationDetailMap.getOrDefault(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(),
                Lists.newArrayList()).stream().map(CombinationPrescriptionDetailEntity::getMedicineCode).collect(Collectors.toList());
        Map<String, PrescriptionVO> prescriptionVOMap = prescriptionService.queryAgreementPrescriptionVOMap(prescriptionSns);

        Map<String, List<CombinationMedicationVO>> map = new HashMap<>();

        for (CombinationPrescriptionEntity combinationPrescriptionEntity : combinationPrescriptionEntityList) {
            List<CombinationPrescriptionDetailEntity> combinationPrescriptionDetailList = detailMap.get(combinationPrescriptionEntity.getId());
            List<CombinationMedicationVO> combinationMedicationVOList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(combinationPrescriptionDetailList)) {
                for (CombinationPrescriptionDetailEntity combinationPrescriptionDetail : combinationPrescriptionDetailList) {
                    CombinationMedicationVO combinationMedicationVO = new CombinationMedicationVO();
                    if (Objects.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), combinationPrescriptionDetail.getMedicineType())) {
                        // 协定方
                        PrescriptionVO prescriptionVO = prescriptionVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (Objects.nonNull(prescriptionVO)) {
                            combinationMedicationVO.setMedicationName(prescriptionVO.getPrescriptionName());
                            combinationMedicationVO.setSourceType(prescriptionVO.getSourceType());
                        }
                    } else {
                        List<MedicineDetailInfoVO> skuInfoVOS = skuInfoVOMap.get(combinationPrescriptionDetail.getMedicineCode());
                        if (CollectionUtil.isNotEmpty(skuInfoVOS)) {
                            MedicineDetailInfoVO skuInfoVO = skuInfoVOS.get(0); // 信息都一致，数量不同
                            combinationMedicationVO.setMedicationName(skuInfoVO.getSkuName());
                        }
                    }
                    combinationMedicationVO.setMedicationType(combinationPrescriptionDetail.getMedicineType());
                    combinationMedicationVO.setMedicationCode(combinationPrescriptionDetail.getMedicineCode());
                    combinationMedicationVO.setMedicationNum(combinationPrescriptionDetail.getMedicineNum());
                    CombinationUsageDosageVO usageDosage = combinationPrescriptionDetail.getUsageDosage();
                    if (Objects.nonNull(usageDosage)) {
                        combinationMedicationVO.setUsageDosage(usageDosage.getUsageDosage());
                        combinationMedicationVO.setMedicineUsageDetail(usageDosage.getMedicineUsageDetail());
                        combinationMedicationVO.setUsageInfo(usageDosage.getUsageInfo());
                    }
                    combinationMedicationVOList.add(combinationMedicationVO);
                }
            }
            map.put(combinationPrescriptionEntity.getCombinationSn(), combinationMedicationVOList);
        }
        return map;
    }

    @Override
    public Boolean checkCombinationStatus(List<Long> combinationIdList) {
        if (CollectionUtil.isEmpty(combinationIdList)) {
            log.error("查询推荐方状态入参为空");
            return Boolean.FALSE;
        }
        // 查询推荐方详情
        Map<Long, CombinationPrescriptionDetailVO> combinationDetailMap = this.getAllCombinationPrescriptionByIds(combinationIdList);
        if (MapUtil.isEmpty(combinationDetailMap)) {
            log.error("查询推荐方详情为空，combinationIdList:{}", combinationIdList);
            return Boolean.FALSE;
        }
        // 判断推荐方状态
        boolean combinationStatusFlag = combinationDetailMap.values().stream().anyMatch(c ->
                // 等于失效状态
                ObjectUtil.equals(PrescriptionEfficientStatusEnum.INVALID.getValue(), c.getEfficientStatus())
                        // 等于未使用 or 未使用(自动) 状态
                        || ObjectUtil.equals(PrescriptionUseStateEnum.NOT_USED.getCode(), c.getUseState())
                        || ObjectUtil.equals(PrescriptionUseStateEnum.NOT_USED_AUTOMATIC.getCode(), c.getUseState()));
        if (combinationStatusFlag) {
            // 说明推荐方下架 or 失效
            return Boolean.FALSE;
        }
        // 判断推荐方药品情况
        List<CombinationMedicationVO> combinationMedicationList = combinationDetailMap.values().stream()
                .flatMap(combination -> combination.getCombinationMedicationList().stream())
                .collect(Collectors.toList());
        CheckCombinationMedicationInfoVO checkResult = checkCombinationMedication(combinationMedicationList);
        // 返回对应药品情况
        return checkResult.getCheckFlag();
    }
}
