package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.QueryRecommendPrescriptionSortReq;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.finance.model.request.policy.PlatformPolicyListSkuCodeRequest;
import com.drstrong.health.finance.model.response.policy.PlatformPolicyListResponse;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.doctor.DoctorCityInfo;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.MedicineRecommendedSortConfig;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomDiagnosisEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomEntity;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionMapper;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.util.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author huangpeng
 * @description 推荐药品操作服务实现类
 * @since 2024/8/14
 */
@Slf4j
@Service
public class RecommendedPrescriptionServiceImpl implements RecommendedPrescriptionService {

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private MedicineRecommendedCustomConfigService medicineRecommendedCustomConfigService;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private RecommendedMedicineService recommendedMedicineService;

    @Resource
    private IPrescriptionRecomDiagnosisService prescriptionRecomDiagnosisService;

    @Resource
    private IDrDiagnosisService drDiagnosisService;

    @Resource
    private PrescriptionMapper prescriptionMapper;

    @Resource
    private PrescriptionRecommendMapper prescriptionRecommendMapper;

    @Value("${recommended.prescription.detail.version.check:4.7.2}")
    private String recommendedPrescriptionDetailVersionCheck;

    @Override
    public PrescriptionRecommendedDetailVO recommendedPrescriptionDetail(Integer businessType, String prescriptionSn, Integer quantity, Long patientId, Boolean queryUniteMedicineFlag, Long ucDoctorId, Long associatedId) {
        RecommendPrescriptionBussinessTypeEnum bussinessTypeEnum = RecommendPrescriptionBussinessTypeEnum.getByType(businessType);
        if (Objects.isNull(bussinessTypeEnum)) {
            log.warn("暂不支持该类型的推荐药品详情查询");
            return null;
        }
        PrescriptionRecommendedDetailVO prescriptionRecommendedDetailVO = null;
        if (bussinessTypeEnum.getType().equals(PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            prescriptionRecommendedDetailVO = prescriptionService.recommendedPrescriptionDetail(prescriptionSn, queryUniteMedicineFlag, ucDoctorId, associatedId);
        } else if (bussinessTypeEnum.getType().equals(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
            prescriptionRecommendedDetailVO = prescriptionRecommendService.recommendedPrescriptionDetail(prescriptionSn, patientId, null);
        } else {
            prescriptionRecommendedDetailVO = recommendedMedicineService.recommendedPrescriptionDetail(businessType, prescriptionSn, quantity, null);
        }
        if (Objects.isNull(prescriptionRecommendedDetailVO)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐药品不存在或已下架");
        }
        return prescriptionRecommendedDetailVO;
    }

    /**
     * 推荐药品模版校验
     *
     * @param businessType   @See PrescriptionRelationBusinessTypeEnum
     * @param prescriptionSn 业务编码:协定方编码/推荐处方编码/套餐编码/商品编码
     */
    @Override
    public void checkUsePrescription(Integer businessType, String prescriptionSn) {
        RecommendPrescriptionBussinessTypeEnum bussinessTypeEnum = RecommendPrescriptionBussinessTypeEnum.getByType(businessType);
        if (Objects.isNull(bussinessTypeEnum)) {
            log.warn("暂不支持该类型的推荐药品校验");
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐药品校验失败");
        }
        if (bussinessTypeEnum.getType().equals(PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            prescriptionService.checkUsePrescription(prescriptionSn);
        } else if (bussinessTypeEnum.getType().equals(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
            prescriptionRecommendService.checkUsePrescription(prescriptionSn);
        } else {
            recommendedMedicineService.checkUsePrescription(businessType, prescriptionSn);
        }
    }

    @Override
    public String initPolicyTypeRecommendAndPrescription() {
        handlePrescriptionPolicyTypeInit();
        return "ok";
    }

    @Override
    public PageResult<PlatformPolicyListResponse> prescriptionRecommendSkuCodeInfoList(PlatformPolicyListSkuCodeRequest request) {
        log.info("查询推荐处方或协定方列表搜索 prescriptionRecommendSkuCodeInfoList agencyId:{}", request.getAgencyId());
        Page<PlatformPolicyListResponse> page = new Page<>(request.getPageNo(), request.getPageSize());

        IPage<PlatformPolicyListResponse> iPage = new Page<>();
        if (request.getTableName().equals("prescription_recommend")) {
            if (page.getSize() > 500) {
                // 大于500时不用分页
                List<PlatformPolicyListResponse> responses = prescriptionRecommendMapper.prescriptionRecommendSkuCodeInfoList(request);
                iPage.setRecords(responses).setCurrent(request.getPageNo()).setSize(responses.size()).setTotal(responses.size());
            } else {
                iPage = prescriptionRecommendMapper.prescriptionRecommendSkuCodeInfoList(page, request);
            }
        }
        if (request.getTableName().equals("prescription")) {
            if (page.getSize() > 500) {
                // 大于500时不用分页
                List<PlatformPolicyListResponse> responses = prescriptionMapper.prescriptionRecommendSkuCodeInfoList(request);
                iPage.setRecords(responses).setCurrent(request.getPageNo()).setSize(responses.size()).setTotal(responses.size());
            } else {
                iPage = prescriptionMapper.prescriptionRecommendSkuCodeInfoList(page, request);
            }
        }

        return new PageResult<>(iPage.getRecords(), (int) iPage.getTotal(), request.getPageSize(), request.getPageNo());
    }

    @Override
    public List<PlatformPolicyListResponse> getBaseInfoBySkuCodeList(List<String> skuCodeList) {
        List<PlatformPolicyListResponse> responses = Lists.newArrayList();
        if (CollectionUtil.isEmpty(skuCodeList)) {
            return responses;
        }
        // 判断skuCodeList中是否有 R 开头的元素
        if (skuCodeList.stream().anyMatch(i -> i.startsWith(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getMark()))) {
            List<PlatformPolicyListResponse> recommendResponse = prescriptionRecommendMapper.getBaseInfoBySkuCodeList(skuCodeList);
            if (CollectionUtils.isNotEmpty(recommendResponse)) {
                responses.addAll(recommendResponse);
            }
        }
        if (skuCodeList.stream().anyMatch(i -> i.startsWith(ProductTypeEnum.AGREEMENT_COMBINATION.getMark()))) {
            List<PlatformPolicyListResponse> prescriptionResponse = prescriptionMapper.getBaseInfoBySkuCodeList(skuCodeList);
            if (CollectionUtils.isNotEmpty(prescriptionResponse)) {
                responses.addAll(prescriptionResponse);
            }
        }

        return responses;
    }

    private void handlePrescriptionPolicyTypeInit() {
        log.info("开始初始化协定方政策类型字段");
        List<PrescriptionEntity> prescriptionList = prescriptionService.list(Wrappers.<PrescriptionEntity>lambdaQuery()
                .eq(PrescriptionEntity::getPolicyType, 0));

        if (CollectionUtil.isEmpty(prescriptionList)) {
            log.info("未查询到需要初始化的协定方政策类型，结束");
            return;
        }

        prescriptionService.update(Wrappers.<PrescriptionEntity>lambdaUpdate()
                .eq(PrescriptionEntity::getPolicyType, 0)
                .in(PrescriptionEntity::getSourceType, Arrays.asList(1, 2))
                .set(PrescriptionEntity::getPolicyType, 601));

        prescriptionService.update(Wrappers.<PrescriptionEntity>lambdaUpdate()
                .eq(PrescriptionEntity::getPolicyType, 0)
                .eq(PrescriptionEntity::getSourceType, 3)
                .set(PrescriptionEntity::getPolicyType, 603));

        log.info("初始化协定方政策类型结束");
    }

    /**
     * 开方推荐药品列表
     *
     * @param prescriptionRecommendedListReq
     * @return
     */
    @Override
    public List<PrescriptionRecommendedVO> recommendedList(PrescriptionRecommendedReq prescriptionRecommendedListReq) {
        log.info("invoke RecommendedPrescriptionServiceImpl recommendedList prescriptionRecommendedListReq:{}", JSON.toJSONString(prescriptionRecommendedListReq));
        if (CollectionUtils.isEmpty(prescriptionRecommendedListReq.getDiagnosisVOList())) {
            return Lists.newArrayList();
        }
        Long ucDoctorId = UserUtil.getUserId();
        Pair<List<Integer>, MedicineRecommendedSortConfig> sortConfigPair = medicineRecommendedCustomConfigService.getSortConfig(ucDoctorId, RecommendPrescriptionCustomConfigTypeEnum.RECOMMENDED_PRESCRIPTION_TYPE.getType());
        MedicineRecommendedSortConfig sortConfig = sortConfigPair.getRight();
        List<Long> diagnosisIdList = Lists.newArrayList();
        Set<String> allDiagnosesList = prescriptionRecommendedListReq.getDiagnosisVOList().stream().filter(s -> s.getDiagnosisType().equals(DiagnosisConstant.DIAGNOSIS)).map(DiagnosisVO::getName).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(allDiagnosesList)) {
            List<DrStandardDiagnosis> standardDiagnosisList = drDiagnosisService.queryAllByName(allDiagnosesList);
            diagnosisIdList = standardDiagnosisList.stream().map(DrStandardDiagnosis::getId).collect(Collectors.toList());
        }
        diagnosisIdList.addAll(prescriptionRecommendedListReq.getDiagnosisVOList().stream().filter(s -> s.getDiagnosisType().equals(DiagnosisConstant.CHINESE_DIAGNOSIS)).map(DiagnosisVO::getId).collect(Collectors.toSet()));
        if (CollectionUtils.isEmpty(diagnosisIdList)) {
            return Lists.newArrayList();
        }
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(prescriptionRecommendedListReq.getDoctorId())
                .ucDoctorId(ucDoctorId)
                .diagnosisIdList(diagnosisIdList)
                .agencyId(doctorFeignClient.getDoctorAgencyIdByUcDoctorId(ucDoctorId))
                .build();
        //List<PrescriptionRecommendedVO> recommendedList = syncQueryRecommendedInfoList(sortConfigPair.getLeft(), queryrPrescriptionListReq, sortConfig.getPrescriptionSnList());
        Pair<List<PrescriptionRecommendedVO>, List<PrescriptionRecommendedVO>> recommendedInfoPair = syncQueryRecommendedInfoList(sortConfigPair.getLeft(), queryrPrescriptionListReq, sortConfig.getPrescriptionSnList());
        List<PrescriptionRecommendedVO> recommendedList = recommendedInfoPair.getLeft();
        //统一排序
        return sortPrescriptionRecommendedVOList(diagnosisIdList, sortConfig, recommendedList, recommendedInfoPair.getRight());
    }

    /**
     * 导入推荐处方列表
     *
     * @param prescriptionRecommendedListReq
     * @return
     */
    @Override
    public IPage<PrescriptionRecommendedVO> recommendedPage(PrescriptionRecommendedReq prescriptionRecommendedListReq) {
        log.info("invoke RecommendedPrescriptionServiceImpl recommendedPage prescriptionRecommendedListReq:{}", JSON.toJSONString(prescriptionRecommendedListReq));
        if (CollectionUtils.isEmpty(prescriptionRecommendedListReq.getDiagnosisVOList())) {
            return PageUtil.newPage(Lists.newArrayList(), prescriptionRecommendedListReq);
        }
        Long ucDoctorId = UserUtil.getUserId();
        List<Long> diagnosisIdList = prescriptionRecommendedListReq.getDiagnosisVOList().stream().map(DiagnosisVO::getId).distinct().collect(Collectors.toList());
        Pair<List<Integer>, MedicineRecommendedSortConfig> sortConfigPair = medicineRecommendedCustomConfigService.getSortConfig(ucDoctorId, RecommendPrescriptionCustomConfigTypeEnum.IMPORT_PRESCRIPTION_TYPE.getType());
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(prescriptionRecommendedListReq.getDoctorId())
                .ucDoctorId(ucDoctorId)
                .diagnosisIdList(prescriptionRecommendedListReq.getDiagnosisVOList().stream().map(DiagnosisVO::getId).distinct().collect(Collectors.toList()))
                .agencyId(doctorFeignClient.getDoctorAgencyIdByUcDoctorId(ucDoctorId))
                .showCount(-1)
                .build();
        MedicineRecommendedSortConfig sortConfig = sortConfigPair.getRight();
        //List<PrescriptionRecommendedVO> recommendedInfoList = syncQueryRecommendedInfoList(sortConfigPair.getLeft(), queryrPrescriptionListReq, sortConfig.getPrescriptionSnList());
        Pair<List<PrescriptionRecommendedVO>, List<PrescriptionRecommendedVO>> recommendedInfoPair = syncQueryRecommendedInfoList(sortConfigPair.getLeft(), queryrPrescriptionListReq, sortConfig.getPrescriptionSnList());
        List<PrescriptionRecommendedVO> recommendedInfoList = recommendedInfoPair.getLeft();
        if (prescriptionRecommendedListReq.getOnlyQueryRecommendedPrescription()) {
            recommendedInfoList = recommendedInfoList.stream().filter(s -> PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(s.getPrescriptionBusinessType())).collect(Collectors.toList());
        }
        //统一排序
        List<PrescriptionRecommendedVO> prescriptionRecommendedVOS = sortPrescriptionRecommendedVOList(diagnosisIdList, sortConfig, recommendedInfoList, recommendedInfoPair.getRight());
        return PageUtil.newPage(prescriptionRecommendedVOS, prescriptionRecommendedListReq);
    }

    /**
     * 获取某个推荐处方在开方推荐列表中的排序
     *
     * @param queryRecommendPrescriptionSortReq
     * @return
     */
    @Override
    public Integer getRecommendedPrescriptionSort(QueryRecommendPrescriptionSortReq queryRecommendPrescriptionSortReq) {
        log.info("invoke RecommendedPrescriptionServiceImpl getRecommendedPrescriptionSort queryRecommendPrescriptionSortReq:{}", JSON.toJSONString(queryRecommendPrescriptionSortReq));
        if (StrUtil.isEmpty(queryRecommendPrescriptionSortReq.getPrescriptionSn())) {
            return 0;
        }
        PrescriptionRecomEntity prescriptionRecomEntity = prescriptionRecommendService.getOne(new LambdaQueryWrapper<PrescriptionRecomEntity>()
                .eq(PrescriptionRecomEntity::getPrescriptionSn, queryRecommendPrescriptionSortReq.getPrescriptionSn())
                .eq(PrescriptionRecomEntity::getInvalid, 0)
                .eq(PrescriptionRecomEntity::getEffective, 1));
        if (Objects.isNull(prescriptionRecomEntity)) {
            log.warn("该推荐处方不存在或者已作废或失效,queryRecommendPrescriptionSortReq:{}", JSON.toJSONString(queryRecommendPrescriptionSortReq));
            return 0;
        }
        List<DiagnosisVO> diagnosisVOList = CollectionUtils.isNotEmpty(queryRecommendPrescriptionSortReq.getWesternDiagnosisVOList()) ? queryRecommendPrescriptionSortReq.getWesternDiagnosisVOList() : queryRecommendPrescriptionSortReq.getChineseDiagnosisVOList();
        List<Long> diagnosisIdList = Lists.newArrayList();
        Set<String> allDiagnosesList = diagnosisVOList.stream().map(DiagnosisVO::getName).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(allDiagnosesList)) {
            List<DrStandardDiagnosis> standardDiagnosisList = drDiagnosisService.queryAllByName(allDiagnosesList);
            diagnosisIdList = standardDiagnosisList.stream().map(DrStandardDiagnosis::getId).collect(Collectors.toList());
        }
        List<PrescriptionRecomDiagnosisEntity> prescriptionRecomDiagnosisEntities = prescriptionRecomDiagnosisService.list(new LambdaQueryWrapper<PrescriptionRecomDiagnosisEntity>()
                .eq(PrescriptionRecomDiagnosisEntity::getPrescriptionRecomId, prescriptionRecomEntity.getId())
                .in(PrescriptionRecomDiagnosisEntity::getDiagnosisId, diagnosisIdList));
        if (CollectionUtils.isEmpty(prescriptionRecomDiagnosisEntities)) {
            log.warn("该推荐处方诊断搜索不存在,queryRecommendPrescriptionSortReq:{}", JSON.toJSONString(queryRecommendPrescriptionSortReq));
            return 0;
        }
        Long doctorId = -1L;
        Long ucDoctorId = -1L;
        if (PrescriptionSourceTypeEnum.DOCTOR.getValue().equals(prescriptionRecomEntity.getPrescriptionSource())) {
            doctorId = prescriptionRecomEntity.getDoctorId();
            List<DoctorCityInfo> doctorCityInfos = doctorFeignClient.queryDoctorCityInfoById(doctorId, null).getData();
            if (CollectionUtils.isNotEmpty(doctorCityInfos)) {
                ucDoctorId = doctorCityInfos.iterator().next().getUcDoctorId();
            }
        }
        Pair<List<Integer>, MedicineRecommendedSortConfig> sortConfigPair = medicineRecommendedCustomConfigService.getSortConfig(ucDoctorId, RecommendPrescriptionCustomConfigTypeEnum.RECOMMENDED_PRESCRIPTION_TYPE.getType());
        MedicineRecommendedSortConfig sortConfig = sortConfigPair.getRight();
        QueryrPrescriptionListReq queryrPrescriptionListReq = QueryrPrescriptionListReq.builder()
                .doctorId(doctorId)
                .ucDoctorId(ucDoctorId)
                .diagnosisIdList(diagnosisIdList)
                .agencyId(prescriptionRecomEntity.getAgencyId())
                .build();
        //List<PrescriptionRecommendedVO> recommendedList = syncQueryRecommendedInfoList(sortConfigPair.getLeft(), queryrPrescriptionListReq, sortConfig.getPrescriptionSnList());
        Pair<List<PrescriptionRecommendedVO>, List<PrescriptionRecommendedVO>> recommendedInfoPair = syncQueryRecommendedInfoList(sortConfigPair.getLeft(), queryrPrescriptionListReq, sortConfig.getPrescriptionSnList());
        List<PrescriptionRecommendedVO> recommendedList = recommendedInfoPair.getLeft();
        //统一排序
        List<PrescriptionRecommendedVO> prescriptionRecommendedVOS = sortPrescriptionRecommendedVOList(Lists.newArrayList(), sortConfig, recommendedList, recommendedInfoPair.getRight());
        if (CollectionUtils.isEmpty(prescriptionRecommendedVOS)) {
            return 0;
        }
        OptionalInt optionalInt = IntStream.range(0, prescriptionRecommendedVOS.size()).filter(i -> prescriptionRecommendedVOS.get(i).getBusinessCode().equals(prescriptionRecomEntity.getPrescriptionSn())).findFirst();
        if (optionalInt.isPresent()) {
            return optionalInt.getAsInt() + 1;
        }
        return 0;
    }

    /**
     * 异步根据诊断获取推荐药品信息(协定方/推荐处方/活动套餐/健康药品)
     *
     * @param showBussinessType
     * @param queryrPrescriptionListReq
     * @return
     */
    public Pair<List<PrescriptionRecommendedVO>, List<PrescriptionRecommendedVO>> syncQueryRecommendedInfoList(List<Integer> showBussinessType, QueryrPrescriptionListReq queryrPrescriptionListReq, List<String> prescriptionSnList) {
        if (CollectionUtils.isEmpty(showBussinessType)) {
            return Pair.of(Lists.newArrayList(), Lists.newArrayList());
        }
        List<PrescriptionRecommendedVO> recommendedList = Lists.newArrayList();
        List<PrescriptionRecommendedVO> prescriptionInfo = Lists.newArrayList();
        if (showBussinessType.contains(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION.getType())) {
            //协定方列表
            CompletableFuture<List<PrescriptionRecommendedVO>> suggestWesternListFuture = CompletableFuture.supplyAsync(() -> prescriptionService.recommendedList(queryrPrescriptionListReq, Boolean.TRUE));
            recommendedList.addAll(suggestWesternListFuture.join());
            if (CollectionUtils.isNotEmpty(prescriptionSnList)) {
                queryrPrescriptionListReq.setPrescriptionSnList(prescriptionSnList);
                CompletableFuture<List<PrescriptionRecommendedVO>> prescriptionFuture = CompletableFuture.supplyAsync(() -> prescriptionService.recommendedList(queryrPrescriptionListReq, Boolean.FALSE));
                prescriptionInfo.addAll(prescriptionFuture.join());
                queryrPrescriptionListReq.setPrescriptionSnList(null);
            }
        }
        if (showBussinessType.contains(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType())) {
            //推荐处方列表
            CompletableFuture<List<PrescriptionRecommendedVO>> recommendPrescriptionFuture = CompletableFuture.supplyAsync(() -> prescriptionRecommendService.recommendedList(queryrPrescriptionListReq));
            recommendedList.addAll(recommendPrescriptionFuture.join());
        }
        if (showBussinessType.contains(RecommendPrescriptionBussinessTypeEnum.RECOMMEND_PACKAGE.getType())) {
            //活动套餐列表 + 健康药品
            CompletableFuture<List<PrescriptionRecommendedVO>> recommendMedicineFuture = CompletableFuture.supplyAsync(() -> recommendedMedicineService.getRecommendMedicineList(queryrPrescriptionListReq));
            recommendedList.addAll(recommendMedicineFuture.join());
        }
        return Pair.of(recommendedList, prescriptionInfo);
    }


    private List<PrescriptionRecommendedVO> sortPrescriptionRecommendedVOList(List<Long> diagnosisIdList, MedicineRecommendedSortConfig sortConfig, List<PrescriptionRecommendedVO> recommendedList, List<PrescriptionRecommendedVO> voList) {
        log.info("start invoke RecommendedPrescriptionServiceImpl sortPrescriptionRecommendedVOList sortConfig:{},recommendedList:{}", JSON.toJSONString(sortConfig), JSON.toJSONString(recommendedList));
        if ((CollectionUtils.isEmpty(recommendedList) && CollectionUtils.isEmpty(voList)) || CollectionUtils.isEmpty(sortConfig.getRecommendedSortInfoList())) {
            return Lists.newArrayList();
        }
        List<PrescriptionRecommendedVO> result = Lists.newArrayList();
        if ((CollectionUtils.isNotEmpty(recommendedList))) {
            String version = RequestContextHolderUtil.getRequest().getHeader("_v");
            if (VersionUtil.compareVersion(recommendedPrescriptionDetailVersionCheck, version) >= 0) {
                //版本号小于等于 recommendedPrescriptionDetailVersionCheck
                List<PrescriptionRecommendedVO> uniqueList = recommendedList.stream()
                        .collect(Collectors.toMap(
                                PrescriptionRecommendedVO::getBusinessCode,
                                Function.identity(),
                                (existing, replacement) -> existing
                        ))
                        .values()
                        .stream()
                        .collect(Collectors.toList());
                recommendedList = uniqueList;
            }
            Map<Integer, List<PrescriptionRecommendedVO>> recommendedMap = recommendedList.stream().collect(Collectors.groupingBy(PrescriptionRecommendedVO::getPrescriptionSortType));
            Integer protocolBusinessType = null;
            if (CollectionUtils.isNotEmpty(recommendedMap.get(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_SC_AND_RECOMMENDED_PRESCRIPTION_P.getType()))) {
                protocolBusinessType = RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_SC_AND_RECOMMENDED_PRESCRIPTION_P.getType();
            } else if (CollectionUtils.isNotEmpty(recommendedMap.get(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_DC_AND_RECOMMENDED_PRESCRIPTION_P.getType()))) {
                protocolBusinessType = RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_DC_AND_RECOMMENDED_PRESCRIPTION_P.getType();
            }
            for (MedicineRecommendedSortConfig.RecommendedSortInfo recommendedSortInfo : sortConfig.getRecommendedSortInfoList()) {
                if (recommendedSortInfo.getShowTypeCount() == 0 || CollectionUtils.isEmpty(recommendedSortInfo.getSortInfoList()) || recommendedSortInfo.getSortInfoList().size() < recommendedSortInfo.getShowTypeCount()) {
                    continue;
                }
                Integer showTypeCount = 0;
                for (int i = 0; i < recommendedSortInfo.getSortInfoList().size(); i++) {
                    if (showTypeCount == (Objects.nonNull(recommendedSortInfo.getShowTypeCount()) && recommendedSortInfo.getShowTypeCount() >= 1 ? recommendedSortInfo.getShowTypeCount() : 1)) {
                        break;
                    }
                    MedicineRecommendedSortConfig.RecommendedSortInfo.SortInfo sortInfo = recommendedSortInfo.getSortInfoList().get(i);
                    Integer recommendedType = sortInfo.getRecommendedType();
                    if (Objects.nonNull(recommendedMap.get(recommendedType))) {
                        List<PrescriptionRecommendedVO> recommendedVOS = Lists.newArrayList();
                        // 相同则 <权重+创建时间> 倒序
                        recommendedVOS.addAll(recommendedMap.get(recommendedType).stream().sorted(Comparator.comparingInt(PrescriptionRecommendedVO::getSuggestWeight)
                                .thenComparing(Comparator.comparingLong(PrescriptionRecommendedVO::getId)).reversed()
                                .thenComparing(Comparator.comparingLong(PrescriptionRecommendedVO::getProtocolSortNumber))).collect(Collectors.toList()));
                        if (sortConfig.getStartCount() == -1) {
                            result.addAll(recommendedVOS);
                        } else if (Objects.nonNull(protocolBusinessType) && protocolBusinessType == recommendedType && sortConfig.getStartCount() > -1) {
                            result.addAll(recommendedVOS);
                        } else if (sortConfig.getStartCount() > -1 && sortConfig.getStartCount() > result.size()) {
                            result.addAll(recommendedVOS.stream().limit(sortConfig.getStartCount() - result.size()).collect(Collectors.toList()));
                        }
                        showTypeCount++;
                    }
                }
            }
        }
        if (CollectionUtils.isNotEmpty(voList) && (sortConfig.getStartCount() == -1 || (sortConfig.getStartCount() != -1 && sortConfig.getStartCount() > result.size()))) {
            if ((CollectionUtils.isNotEmpty(diagnosisIdList) && CollectionUtils.isEmpty(sortConfig.getDiagnosisIdList())) ||
                    (CollectionUtils.isNotEmpty(diagnosisIdList) && sortConfig.getDiagnosisIdList().stream().noneMatch(s -> diagnosisIdList.contains(s)))) {
                for (PrescriptionRecommendedVO vo : voList) {
                    if (!recommendedList.stream().map(PrescriptionRecommendedVO::getBusinessCode).collect(Collectors.toList()).contains(vo.getBusinessCode())) {
                        result.add(vo);
                    }
                }
            }
        }
        log.info("end invoke RecommendedPrescriptionServiceImpl sortPrescriptionRecommendedVOList result:{}", JSON.toJSONString(result));
        return result;
    }
}
