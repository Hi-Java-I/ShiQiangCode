package com.naiterui.ehp.bs.recommend.service.combination.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.ttl.threadpool.TtlExecutors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.SortRuleDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.request.QueryCombinationPrescriptionReq;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.request.combination.CalculateCombinationTotalPriceRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.utils.SortRuleUtils;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.combination.CalculateCombinationTotalPriceVO;
import com.drstrong.health.common.vo.combination.CombinationMedicationVO;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.prescription.ProtocolPrescriptionVO;
import com.drstrong.health.common.vo.recom.*;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageInfoVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.user.enums.AgencyEnum;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.ware.enums.SkuStatusEnum;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionDetailEntity;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionDiagnosisEntity;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.ChinesePrescriptionInfoEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.config.RecommendCommonConfig;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dto.CombinationMedicineSetDTO;
import com.naiterui.ehp.bs.recommend.dto.CombinationPrescriptionEntityDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.CombinationPrescriptionItemDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.PrescriptionRecommendHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.combination.CombinationPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.UcUserFacadePlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.combination.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IChinesePrescriptionInfoService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author Zan
 * @Create 2025/6/25 11:32
 * @ClassName: CombinationPrescriptionV2ServiceImpl
 * @Description : 推荐方ServiceImpl（专门处理客户端推荐方列表等内容）
 */
@Service
@Slf4j
public class CombinationPrescriptionV2ServiceImpl extends ServiceImpl<CombinationPrescriptionMapper, CombinationPrescriptionEntity> implements ICombinationPrescriptionV2Service {

    @Resource
    private ICombinationPrescriptionDetailService combinationPrescriptionDetailService;

    @Resource
    private ICombinationPrescriptionDiagnosisService combinationPrescriptionDiagnosisService;

    @Resource
    private ICombinationPrescriptionCategoryService combinationPrescriptionCategoryService;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private IChinesePrescriptionInfoService chinesePrescriptionInfoService;

    @Resource
    private IDrDiagnosisService drDiagnosisService;

    @Resource
    private AdsHuihuiEffectResultStatService adsHuihuiEffectResultStatService;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private IPrescriptionRecommendationRelationService prescriptionRecommendationRelationService;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private IDrMedicationRecomDetailService drMedicationRecomDetailService;

    @Resource
    private IDrMedicationRecomDiagnosisService drMedicationRecomDiagnosisService;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private RecommendCommonConfig recommendCommonConfig;

    @Resource
    private PrescriptionRecommendHandler prescriptionRecommendHandler;

    // --------------------------------------------------------------------预处理对象定义--------------------------------------------------------------------

    /**
     * 内部类封装预加载数据（后期所需要的数据在这里先定义）
     */
    private static class CombinationPrefetchData {
        // 推荐方记录Map
        Map<Long, CombinationPrescriptionEntity> combinationIdMap = Maps.newHashMap();
        // 推荐方记录Map
        Map<String, CombinationPrescriptionEntity> combinationSnMap = Maps.newHashMap();
        // 推荐方药品关联Map
        Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap = Maps.newHashMap();
        // 推荐方诊断关联Map
        Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = Maps.newHashMap();
        // 药品Map
        Map<String, List<MedicineDetailInfoVO>> skuInfoMap = Maps.newHashMap();
        // 协定方Map
        Map<String, PrescriptionVO> prescriptionMap = Maps.newHashMap();
        // 协定方发货信息Map
        Map<String, AgreementDeliveryInfoVO> deliveryInfoMap = Maps.newHashMap();
        // 当前医生加入项目（主要是为了项目推荐方）
        List<Long> doctorProjectIds = Lists.newArrayList();
        // 协定方成分信息Map
        Map<String, List<AgreementIngredientInfoVO>> ingredientMap = Maps.newHashMap();
        // 协定方医生使用人数Map
        Map<String, Integer> doctorUseNumMap = Maps.newHashMap();
        // 一号方SNList
        List<String> oneCombinationPrescriptionList = Lists.newArrayList();
        // 治疗方案药品情况（skuCode、type、num）
        List<CombinationPrescriptionItemDTO> treatmentPrescriptionItems = Lists.newArrayList();
        // 治疗方案诊断情况
        List<DiagnosisVO> treatmentDiagnosisVOList = Lists.newArrayList();
        // 判断是否所有都是有效的推荐方（无效 = 推荐方失效/未使用 / 药品任一下架/无库存 ）
        AtomicBoolean allValidFlag = new AtomicBoolean(Boolean.TRUE);
    }

    /**
     * 内部类封装明细处理结果（后期返回的数据在这里先定义）
     */
    private static class CombinationProcessingResult {
        // 协定方VOList
        List<PrescriptionVO> prescriptionList = Lists.newArrayList();
        // 药品VOList
        List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetails = Lists.newArrayList();
        // 协定方过滤字段（该协定方不是这个医生自研的，并且也不是科室合作的，需要进行剔除，剔除是true）
        boolean filterSourceDoctor = false;
    }

    /**
     * 自定义线程池
     */
    private final Executor combinationListTaskExecutor;

    private Executor initializeSearchTaskExecutor() {
        // 压测
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数
        executor.setCorePoolSize(8);
        // 最大线程数
        executor.setMaxPoolSize(16);
        // 队列容量
        executor.setQueueCapacity(0);
        // 等待时间
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("combination-prescription-");
        // 拒绝策略
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return TtlExecutors.getTtlExecutor(executor);
    }

    public CombinationPrescriptionV2ServiceImpl() {
        this.combinationListTaskExecutor = initializeSearchTaskExecutor();
    }

    // --------------------------------------------------------------------Service逻辑--------------------------------------------------------------------

    /**
     * 开方页——推荐方列表
     */
    @Override
    public List<PrescriptionRecommendedVO> combinationRecommendedList(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【医生端】开方推荐药品列表V2 CombinationPrescriptionV2ServiceImpl combinationRecommendedList 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || CollectionUtil.isEmpty(prescriptionRecommendedReq.getDiagnosisVOList())) {
            return Lists.newArrayList();
        }
        QueryCombinationPrescriptionReq combinationPrescriptionListReq = buildQueryCombinationPrescriptionReq(prescriptionRecommendedReq);
        List<PrescriptionRecommendedVO> resultList = commonQueryCombinationInfoList(combinationPrescriptionListReq);
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSorting(resultList);
        // 筛选3个，如果启用 limit，则限制结果数量
        if (recommendCommonConfig.getCombinationPrescriptionEnableLimit()) {
            resultList = resultList.stream().limit(recommendCommonConfig.getCombinationPrescriptionLimitCount()).collect(Collectors.toList());
        }
        // 进行校验(判断是否有库存，上架)
        validateStockAndStatus(resultList, Boolean.FALSE);
        // 有效率治愈率
        convertEffectiveRateVO(resultList, prescriptionRecommendedReq.getDiagnosisVOList());
        // 推荐方价格
        convertTotalPrice(resultList);
        return resultList;
    }

    /**
     * 开方页——更多——推荐方分页列表
     */
    @Override
    public IPage<PrescriptionRecommendedVO> combinationRecommendedPage(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【医生端】导入推荐处方列表V2 CombinationPrescriptionV2ServiceImpl combinationRecommendedPage 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || CollectionUtil.isEmpty(prescriptionRecommendedReq.getDiagnosisVOList())) {
            return PageUtil.newPage(Lists.newArrayList(), prescriptionRecommendedReq);
        }
        QueryCombinationPrescriptionReq combinationPrescriptionListReq = buildQueryCombinationPrescriptionReq(prescriptionRecommendedReq);
        List<PrescriptionRecommendedVO> resultList = commonQueryCombinationInfoList(combinationPrescriptionListReq);
        if (prescriptionRecommendedReq.getOnlyQueryRecommendedPrescription()) {
            resultList = resultList.stream().filter(s -> RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType().equals(s.getPrescriptionBusinessType())).collect(Collectors.toList());
        }
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSorting(resultList);
        // 进行校验(判断是否有库存，上架)
        validateStockAndStatus(resultList, Boolean.FALSE);
        // 先分页，后赋值（提升速率）
        Page<PrescriptionRecommendedVO> page = PageUtil.newPage(resultList, prescriptionRecommendedReq);
        // 有效率治愈率
        convertEffectiveRateVO(page.getRecords(), prescriptionRecommendedReq.getDiagnosisVOList());
        // 推荐方价格
        convertTotalPrice(page.getRecords());
        return page;
    }

    /**
     * 空中药房——推荐方分页列表
     */
    @Override
    public IPage<PrescriptionRecommendedVO> queryCombinationPageForAirPharmacy(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【医生端】空中药房—推荐方列表V2 CombinationPrescriptionV2ServiceImpl queryCombinationPageForAirPharmacy 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || ObjectUtil.isNull(prescriptionRecommendedReq.getDepartmentId())) {
            return PageUtil.newPage(Lists.newArrayList(), prescriptionRecommendedReq);
        }
        List<DiagnosisVO> diagnosisVOList = prescriptionRecommendedReq.getDiagnosisVOList();
        if (CollectionUtil.isEmpty(diagnosisVOList)) {
            Long departmentId = prescriptionRecommendedReq.getDepartmentId();
            // 查询科室ID对应的所有常用诊断，获取对应的诊断信息，填入其中
            diagnosisVOList = combinationPrescriptionCategoryService.queryCommonDiagnosisListByDeptIdList(Collections.singletonList(departmentId));
            log.info("根据科室ID查询到的常用诊断信息 categoryDiagnosisVOList:{}", diagnosisVOList);
            // 组装参数所赋值最新的诊断
            prescriptionRecommendedReq.setDiagnosisVOList(diagnosisVOList);
        }
        QueryCombinationPrescriptionReq combinationPrescriptionListReq = buildQueryCombinationPrescriptionReq(prescriptionRecommendedReq);
        List<PrescriptionRecommendedVO> resultList = commonQueryCombinationInfoList(combinationPrescriptionListReq);
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSorting(resultList);
        // 新增的排序规则，如果常用诊断有多个，前面的优先展示
        if (CollectionUtil.isNotEmpty(diagnosisVOList) && diagnosisVOList.size() > 1) {
            resultList = commonDiagnosisSort(resultList, diagnosisVOList);
        }
        // 进行校验(判断是否有库存，上架)
        validateStockAndStatus(resultList, Boolean.FALSE);
        // 先分页，后赋值（提升速率）
        Page<PrescriptionRecommendedVO> page = PageUtil.newPage(resultList, prescriptionRecommendedReq);
        // 推荐方价格
        convertTotalPrice(page.getRecords());
        return page;
    }

    /**
     * CMS——推荐方——排序预览
     */
    @Override
    public List<PrescriptionRecommendedVO> combinationRecommendedListToCMS(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【CMS】排序预览V2 CombinationPrescriptionV2ServiceImpl combinationRecommendedListToCMS 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || CollectionUtil.isEmpty(prescriptionRecommendedReq.getDiagnosisVOList())) {
            return Lists.newArrayList();
        }
        ServletRequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        if (attributes != null) {
            attributes.setAttribute("CMS-COMBINATION", true, RequestAttributes.SCOPE_REQUEST);
        }
        QueryCombinationPrescriptionReq combinationPrescriptionListReq = buildQueryCombinationPrescriptionReq(prescriptionRecommendedReq);
        List<PrescriptionRecommendedVO> resultList = commonQueryCombinationInfoList(combinationPrescriptionListReq);
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSorting(resultList);
        // 限制个数
        resultList = resultList.stream().limit(recommendCommonConfig.getCombinationPrescriptionCMSLimitCount()).collect(Collectors.toList());
        // 进行校验(判断是否有库存，上架)
        validateStockAndStatus(resultList, Boolean.FALSE);
        // 有效率治愈率
        convertEffectiveRateVO(resultList, prescriptionRecommendedReq.getDiagnosisVOList());
        // 推荐方价格
        convertTotalPrice(resultList);
        return resultList;
    }

    /**
     * 空中药房——推荐方搜索
     */
    @Override
    public IPage<PrescriptionRecommendedVO> searchCombinationPrescriptionPageByAirPharmacy(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        log.info("【医生端】空中药房—搜索查询推荐方V2 CombinationPrescriptionServiceImpl queryCombinationPageForAirPharmacy 入参request:{}", JSON.toJSONString(prescriptionRecommendedReq));
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq) || StrUtil.isEmpty(prescriptionRecommendedReq.getSearchKey())) {
            return PageUtil.newPage(Lists.newArrayList(), prescriptionRecommendedReq);
        }
        Long ucDoctorId = prescriptionRecommendedReq.getUcDoctorId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        List<DiagnosisVO> diagnosisVOList = prescriptionRecommendedReq.getDiagnosisVOList();
        List<Long> diagnosisIdList = buildDiagnosisIds(diagnosisVOList);
        // 初始化查询参数
        QueryCombinationPrescriptionReq combinationPrescriptionListReq = QueryCombinationPrescriptionReq.builder()
                .doctorId(doctorVO.getId())
                .ucDoctorId(ucDoctorId)
                .agencyId(ObjectUtil.isNotNull(doctorVO.getAgencyId()) ? doctorVO.getAgencyId() : AgencyEnum.TONGLU.getCode())
                .diagnosisIdList(diagnosisIdList)
                .diagnosisVOList(diagnosisVOList)
                .currentRoleId(prescriptionRecommendedReq.getCurrentRoleId())
                .queryDetailFlag(Boolean.FALSE)
                .build();
        String searchKey = prescriptionRecommendedReq.getSearchKey();
        // 如果diagnosisVO为空，说明按照关键字搜索，不为空，按照诊断来查
        if (CollectionUtil.isEmpty(diagnosisVOList)) {
            combinationPrescriptionListReq.setCombinationPrescriptionNameKey(searchKey);
        }
        List<PrescriptionRecommendedVO> resultList = commonQueryCombinationInfoList(combinationPrescriptionListReq);
        if (prescriptionRecommendedReq.getOnlyQueryRecommendedPrescription()) {
            resultList = resultList.stream().filter(s -> RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType().equals(s.getPrescriptionBusinessType())).collect(Collectors.toList());
        }
        // 排序(按照prescriptionSortType)
        resultList = applyDynamicSorting(resultList);
        // 进行校验(判断是否有库存，上架1)
        validateStockAndStatus(resultList, Boolean.FALSE);
        // 先分页，后赋值（提升速率）
        Page<PrescriptionRecommendedVO> page = PageUtil.newPage(resultList, prescriptionRecommendedReq);
        // 有效率治愈率
        convertEffectiveRateVO(page.getRecords(), diagnosisVOList);
        // 推荐方价格
        convertTotalPrice(page.getRecords());
        return page;
    }

    /**
     * 推荐方详情
     */
    @Override
    public CombinationRecommendDetailVO combinationRecommendedDetail(Integer businessType, String combinationSn, Boolean checkCombinationFlag, Long ucDoctorId) {
        log.info("查询推荐方详情，businessType:{}, combinationSn:{}, ucDoctorId:{}", businessType, combinationSn, ucDoctorId);
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        CombinationRecommendDetailVO combinationRecommendDetailVO = null;
        PrescriptionRecommendedVO prescriptionRecommendedVO = null;
        if (combinationSn.startsWith(PropertyValueConstants.COMBINATION_PRESCRIPTION_SN_PRE)) {
            // 普通推荐方逻辑（TJ开头）
            CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = this.queryCombinationPrescriptionDetail(combinationSn);
            if (ObjectUtil.isNull(combinationPrescriptionDetailVO)) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方不存在");
            }
            if (shouldFilterCombinationStatus(combinationPrescriptionDetailVO)) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方已下架");
            }
            prescriptionRecommendedVO = processCommonLogic(
                    checkCombinationFlag, doctorVO, req -> req.prescriptionSnList(Lists.newArrayList(combinationSn))
            );
        } else if (combinationSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
            // 联合习惯用药逻辑（虚拟推荐方，L开头）
            prescriptionRecommendedVO = processCommonLogic(
                    checkCombinationFlag, doctorVO, req -> req.parentInstanceSn(combinationSn)
            );
        }
        // 公共处理部分
        if (ObjectUtil.isNotNull(prescriptionRecommendedVO)) {
            combinationRecommendDetailVO = new CombinationRecommendDetailVO();
            // 设置基本信息
            convertBaseInfoToDetail(combinationRecommendDetailVO, prescriptionRecommendedVO);
            // 有效率治愈率
            convertEffectiveRateVOToDetail(combinationRecommendDetailVO);
            // 药品/协定方数据
            convertSkuAndPrescriptionToDetail(combinationRecommendDetailVO, prescriptionRecommendedVO, ucDoctorId);
            // 医生信息
            convertDoctorInfoToDetail(combinationRecommendDetailVO, doctorVO);
            // 一号方特殊判断
            handlePartOneSpecialLogic(combinationRecommendDetailVO, prescriptionRecommendedVO);
        } else {
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐药品不存在或已下架");
        }
        return combinationRecommendDetailVO;
    }

    // --------------------------------------------------------------------通用主查询逻辑--------------------------------------------------------------------

    /**
     * 通用查询推荐方列表逻辑
     */
    public List<PrescriptionRecommendedVO> commonQueryCombinationInfoList(QueryCombinationPrescriptionReq req) {
        if (ObjectUtil.isEmpty(req)) {
            return Lists.newArrayList();
        }

        // 一号方特殊处理（存入SN）
        if (recommendCommonConfig.getCombinationRecommendDisplayPartOne()) {
            List<String> combinationSnList = recommendCommonConfig.getCombinationPrescriptionPartOneList();
            req.setPrescriptionSnList(combinationSnList);
        }

        // 推荐方逻辑
        List<PrescriptionRecommendedVO> result = queryCombinationRecommendedList(req);

        // 推荐处方逻辑
        if (recommendCommonConfig.getCombinationPrescriptionRecommendShow()) {
            if (CollectionUtil.isEmpty(req.getDiagnosisIdList())) {
                // 推荐处方需要该参数
                return result;
            }
            req.setAgencyId(ObjectUtil.defaultIfNull(req.getAgencyId(), AgencyTypeEnum.TONGLU.getCode()));
            // 推荐处方不需要SN，否则查询逻辑有误
            req.setPrescriptionSnList(null);
            // 老推荐处方还是用老的
            QueryrPrescriptionListReq queryrPrescriptionListReq = BeanUtil.copyProperties(req, QueryrPrescriptionListReq.class);
            result.addAll(prescriptionRecommendService.recommendedList(queryrPrescriptionListReq));
        }
        return result;
    }

    /**
     * 推荐方列表主逻辑查询
     */
    private List<PrescriptionRecommendedVO> queryCombinationRecommendedList(QueryCombinationPrescriptionReq req) {
        log.info("查询推荐方数据 req:{}", JSONObject.toJSONString(req));
        // 1. 批量获取推荐方ID
        Set<Long> combinationIds = new HashSet<>();
        // 主诊断推荐方ID
        Set<Long> mainCombinationIdSet = new HashSet<>();
        // 1.1 批量获取推荐方ID
        batchFetchCombinationIds(req, combinationIds, mainCombinationIdSet);

        // 1.2 治疗方案关联的推荐方SN
        Set<String> combinationSnList = new HashSet<>();
        // 查询六个月内，这对医患关系，在当前诊断下开的最近一次的关联推荐方的治疗方案父SN
        String lastParentInstanceSn = batchFetchCombinationSnList(req, combinationSnList);

        if (CollectionUtil.isEmpty(combinationIds) && CollectionUtil.isEmpty(combinationSnList)) {
            return Lists.newArrayList();
        }

        // 2. 批量预加载所有需要的数据
        CombinationPrefetchData prefetchData = prefetchRequiredData(combinationIds, combinationSnList, lastParentInstanceSn, req);

        // 3. 并行处理组合方实体
        List<CombinationPrescriptionEntityDTO> combinationPrescriptionEntityDTOList = new ArrayList<>();

        // 3.1 添加普通推荐方实体
        combinationIds.stream().map(id -> prefetchData.combinationIdMap.get(id)).filter(ObjectUtil::isNotNull).forEach(e -> combinationPrescriptionEntityDTOList.add(new CombinationPrescriptionEntityDTO(e, Boolean.FALSE)));

        // 3.2 添加关联推荐方实体（联合习惯用药推荐方）
        combinationSnList.stream().map(sn -> prefetchData.combinationSnMap.get(sn)).filter(ObjectUtil::isNotNull).forEach(e -> combinationPrescriptionEntityDTOList.add(new CombinationPrescriptionEntityDTO(e, Boolean.TRUE)));

        // 构建推荐方实体（普通推荐方 + 关联推荐方）
        List<PrescriptionRecommendedVO> voList = combinationPrescriptionEntityDTOList.stream()
                .map(dto -> buildCombinationPrescriptionVO(dto, req, prefetchData, mainCombinationIdSet))
                .filter(ObjectUtil::isNotNull)
                .collect(Collectors.toList());

        // 4. 虚拟推荐方：联合习惯用药推荐方
        if (StrUtil.isNotEmpty(lastParentInstanceSn)) {
            // 关联推荐方未失效，拼接上联合习惯用药推荐方
            PrescriptionRecommendedVO vo = convertTreatPlanToHabitualMedicationCombination(lastParentInstanceSn, voList, prefetchData, req.getUcDoctorId());
            if (ObjectUtil.isNotNull(vo)) {
                voList.add(vo);
            }
        }

        // 5. 项目推荐方去重规则
        if (CollectionUtil.isNotEmpty(prefetchData.doctorProjectIds)) {
            voList = deduplicateRecommendations(voList, prefetchData.doctorProjectIds);
        }
        return voList;
    }

    // --------------------------------------------------------------------查询处理逻辑--------------------------------------------------------------------

    /**
     * 获取组合方实体
     */
    private List<CombinationPrescriptionEntity> getCombinationPrescriptionEntities(Set<Long> combinationIdList, Set<String> combinationSnList, Integer agencyId) {
        if ((CollectionUtil.isEmpty(combinationIdList) && CollectionUtil.isEmpty(combinationSnList)) || ObjectUtil.isNull(agencyId)) {
            return Lists.newArrayList();
        }
        return this.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(combinationIdList), CombinationPrescriptionEntity::getId, combinationIdList)
                .in(CollectionUtil.isNotEmpty(combinationSnList), CombinationPrescriptionEntity::getCombinationSn, combinationSnList)
                .eq(CombinationPrescriptionEntity::getAgencyId, agencyId)
                .in(CombinationPrescriptionEntity::getUseState, Arrays.asList(PrescriptionUseStateEnum.USED.getCode(), PrescriptionUseStateEnum.USED_AUTOMATIC.getCode()))
                .eq(CombinationPrescriptionEntity::getEfficientStatus, PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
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
     * 根据名称模糊查询推荐方ID
     */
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

    private CombinationPrescriptionDetailVO queryCombinationPrescriptionDetail(String combinationSn) {
        CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = new CombinationPrescriptionDetailVO();
        if (StrUtil.isEmpty(combinationSn)) {
            log.info("查询组合方详情入参为空");
            return combinationPrescriptionDetailVO;
        }
        CombinationPrescriptionEntity combinationPrescriptionEntity = this.getOne(Wrappers.<CombinationPrescriptionEntity>lambdaQuery().eq(CombinationPrescriptionEntity::getCombinationSn, combinationSn));
        if (ObjectUtil.isNull(combinationPrescriptionEntity)) {
            log.info("查询组合方详情为空, combinationSn:{}", combinationSn);
            return combinationPrescriptionDetailVO;
        }
        Map<Long, List<CombinationPrescriptionDiagnosisEntity>> diagnosisMap = combinationPrescriptionDiagnosisService.selectDetailToMapByCombinationSnList(Collections.singletonList(combinationSn));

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
        combinationPrescriptionDetailVO.setSingleTreatmentDays(combinationPrescriptionEntity.getSingleTreatmentDays());
        combinationPrescriptionDetailVO.setRecommendedMinTreatments(combinationPrescriptionEntity.getRecommendedMinTreatments());
        combinationPrescriptionDetailVO.setRecommendedMaxTreatments(combinationPrescriptionEntity.getRecommendedMaxTreatments());
        return combinationPrescriptionDetailVO;
    }

    // --------------------------------------------------------------------组装参数处理逻辑--------------------------------------------------------------------

    /**
     * 构建查询推荐方列表Req
     */
    private QueryCombinationPrescriptionReq buildQueryCombinationPrescriptionReq(PrescriptionRecommendedReq req) {
        // 查询医生信息
        Long doctorId = req.getDoctorId();
        Long ucDoctorId = req.getUcDoctorId();
        DoctorVO doctorVO = null;
        if (DoctorUtil.checkDoctorIdExist(doctorId)) {
            // doctorId有值且不为0
            doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
        }
        if (ObjectUtil.isNull(doctorVO) && DoctorUtil.checkDoctorIdExist(ucDoctorId)) {
            // doctorVO为空，ucDoctorId有值且不为0
            doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        }
        // 查询患者信息
        Long patientId = req.getPatientId();
        PatientVO patientVO = new PatientVO();
        if (PatientUtils.checkPatientIdExist(patientId)) {
            patientVO = patientFacadePlus.selectById(patientId);
        }
        // 诊断信息
        List<DiagnosisVO> diagnosisVOList = req.getDiagnosisVOList();
        if (ObjectUtil.isNull(doctorVO) || CollectionUtil.isEmpty(diagnosisVOList)) {
            return null;
        }
        List<Long> diagnosisIdList = buildDiagnosisIds(diagnosisVOList);
        if (CollectionUtil.isEmpty(diagnosisIdList)) {
            return null;
        }
        return QueryCombinationPrescriptionReq.builder()
                .patientProfileId(req.getPatientProfileId())
                .doctorId(doctorVO.getId())
                .ucDoctorId(doctorVO.getUcUserId())
                .ucPatientId(patientVO.getUcUserId())
                .agencyId(ObjectUtil.isNotNull(doctorVO.getAgencyId()) ? doctorVO.getAgencyId() : AgencyEnum.TONGLU.getCode())
                .currentRoleId(AccountTypeEnum.DOCTOR.getValue())
                .diagnosisIdList(diagnosisIdList)
                .diagnosisVOList(diagnosisVOList)
                .queryDetailFlag(Boolean.FALSE)
                .build();
    }

    /**
     * 批量查询诊断ID
     */
    private List<Long> buildDiagnosisIds(List<DiagnosisVO> diagnosisVOList) {
        if (CollectionUtil.isEmpty(diagnosisVOList)) {
            return Lists.newArrayList();
        }
        List<Long> diagnosisIdList = Lists.newArrayList();
        Set<String> allDiagnosesList = diagnosisVOList.stream()
                .filter(s -> s.getDiagnosisType().equals(DiagnosisConstant.DIAGNOSIS))
                .map(DiagnosisVO::getName)
                .collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(allDiagnosesList)) {
            List<DrStandardDiagnosis> standardDiagnosisList = drDiagnosisService.queryAllByName(allDiagnosesList);
            diagnosisIdList = standardDiagnosisList.stream().map(DrStandardDiagnosis::getId).collect(Collectors.toList());
        }
        diagnosisIdList.addAll(diagnosisVOList.stream()
                .filter(s -> s.getDiagnosisType().equals(DiagnosisConstant.CHINESE_DIAGNOSIS))
                .map(DiagnosisVO::getId)
                .collect(Collectors.toSet()));
        return diagnosisIdList;
    }

    /**
     * 构建处方VO对象
     */
    private PrescriptionRecommendedVO buildCombinationPrescriptionVO(CombinationPrescriptionEntityDTO dto, QueryCombinationPrescriptionReq req,
                                                                     CombinationPrefetchData prefetchData, Set<Long> mainCombinationIdSet) {
        CombinationPrescriptionEntity entity = dto.getCombinationPrescriptionEntity();
        Boolean isVirtual = dto.getIsVirtual();
        // 是关联推荐方 + 推荐方状态校验
        if (isVirtual && isCombinationInvalidStatus(entity)) {
            log.info("该关联推荐方已失效/未使用, combination:{}", entity.getId());
            prefetchData.allValidFlag.set(Boolean.FALSE);
            return null;
        }
        // 1. 项目推荐方过滤
        PrescriptionRecommendedVO vo = new PrescriptionRecommendedVO();
        Long ucDoctorId = req.getUcDoctorId();
        // 医生有项目，才走项目推荐方逻辑
        if (!checkProjectCombinationPrescription(entity, prefetchData.doctorProjectIds, ucDoctorId, vo)) {
            return null;
        }

        // 2. 设置基础信息
        Long combinationId = entity.getId();
        vo.setFromMainDiagnosis(mainCombinationIdSet.contains(combinationId));
        vo.setBusinessName(entity.getCombinationPrescriptionName());
        vo.setId(combinationId);
        vo.setBusinessCode(entity.getCombinationSn());
        vo.setAgencyId(req.getAgencyId());
        vo.setPrescriptionBusinessType(buildCombinationPrescriptionBusinessType(entity));
        vo.setSuggestWeight(entity.getSuggestWeight());
        vo.setMedicalCycle(entity.getSingleTreatmentDays() + "天");
        vo.setVirtualCombinationFlag(isVirtual);

        // 3. 处理明细信息
        List<CombinationPrescriptionDetailEntity> details = prefetchData.detailMap.getOrDefault(combinationId, Lists.newArrayList());

        if (CollectionUtil.isEmpty(details)) {
            return null;
        }

        List<CombinationPrescriptionItemDTO> dtoList = BeanUtil.copyToList(details, CombinationPrescriptionItemDTO.class);
        CombinationProcessingResult detailResult = processCombinationDetails(dtoList, prefetchData, ucDoctorId, vo);

        if (detailResult.filterSourceDoctor) {
            return null;
        }

        // 4. 设置结果
        vo.setPrescriptionVOList(detailResult.prescriptionList.stream().filter(p -> ObjectUtil.isNotNull(p.getPrescriptionSn())).collect(Collectors.toList()));
        vo.setRecommendedDetailVOList(detailResult.recommendedDetails.stream().filter(r -> ObjectUtil.isNotNull(r.getSkuCode())).collect(Collectors.toList()));
        vo.setDiagnosesVOList(buildDiagnosisVO(prefetchData.diagnosisMap.getOrDefault(combinationId, Lists.newArrayList())));
        vo.setChineseDiagnosisVOList(buildChineseDiagnosisVO(prefetchData.diagnosisMap.getOrDefault(combinationId, Lists.newArrayList())));

        // 是关联推荐方 + 校验推荐方药品
        if (isVirtual && !validateMedicationStatus(vo)) {
            log.info("该关联推荐方药品下架 / 无库存, combination:{}", combinationId);
            prefetchData.allValidFlag.set(Boolean.FALSE);
            return null;
        }

        // 5. 设置排序类型
        convertPrescriptionSortTypeToVO(vo);
        return vo;
    }

    /**
     * 处理协定方类型的药品
     */
    private PrescriptionVO buildAgreementPrescription(CombinationPrescriptionItemDTO dto, CombinationPrefetchData prefetchData, Long ucDoctorId) {

        PrescriptionVO source = prefetchData.prescriptionMap.get(dto.getMedicineCode());
        if (ObjectUtil.isNull(source)) {
            return null;
        }

        PrescriptionVO prescriptionVO = new PrescriptionVO();
        BeanUtils.copyProperties(source, prescriptionVO);

        // 设置配送信息
        AgreementDeliveryInfoVO deliveryInfo = prefetchData.deliveryInfoMap.get(dto.getMedicineCode());
        if (ObjectUtil.isNotNull(deliveryInfo)) {
            prescriptionVO.setDeliveryPromptMessage(deliveryInfo.getDeliveryMsg());
        }

        // 处理中药处方信息
        ChinesePrescriptionInfoVO chineseInfo = prescriptionVO.getChinesePrescriptionInfo();
        if (ObjectUtil.isNotNull(chineseInfo)) {
            chineseInfo.setDosageTypeStr(DosageTypeEnum.getNameByType(chineseInfo.getDosageType()));

            // 设置医生使用人数
            Integer useNum = prefetchData.doctorUseNumMap.get(prescriptionVO.getPrescriptionSn());
            chineseInfo.setDoctorUseNum(prescriptionRecommendHandler.getDoctorUseNumProtocolByMap(useNum, chineseInfo.getDoctorUseNum()));

            // 设置价格和图标
            chineseInfo.setPrice(BigDecimalUtil.F2Y(chineseInfo.getPrice().longValue()));
            prescriptionVO.setFrequency(prescriptionVO.getFrequency() + chineseInfo.getBaseFrequencyNum());

            // 根据剂型设置图标
            if (DosageTypeEnum.DISPENSING_GRANULES.getType().equals(chineseInfo.getDosageType())) {
                prescriptionVO.setIconInfo(recommendCommonConfig.getAggreementDispensingGranulesIcon());
            } else if (DosageTypeEnum.PILLS.getType().equals(chineseInfo.getDosageType())) {
                prescriptionVO.setIconInfo(recommendCommonConfig.getAggreementPillsIcon());
            } else if (DosageTypeEnum.PULVIS.getType().equals(chineseInfo.getDosageType())) {
                prescriptionVO.setIconInfo(recommendCommonConfig.getAggreementPulvisIcon());
            }
        }

        // 设置成分信息
        prescriptionVO.setIngredientInfo(prefetchData.ingredientMap.get(prescriptionVO.getPrescriptionSn()));

        // 设置药品数量
        prescriptionVO.setQuantity(dto.getMedicineNum());

        // 设置来源子类型
        convertPrescriptionSourceSubType(prescriptionVO, ucDoctorId);

        return prescriptionVO;
    }

    /**
     * 处理普通药品
     */
    private PrescriptionRecommendedVO.RecommendedDetailVO buildRegularMedication(CombinationPrescriptionItemDTO dto,
                                                                                 Map<String, List<MedicineDetailInfoVO>> skuInfoMap) {
        PrescriptionRecommendedVO.RecommendedDetailVO detailVO = new PrescriptionRecommendedVO.RecommendedDetailVO();
        List<MedicineDetailInfoVO> skuInfos = skuInfoMap.get(dto.getMedicineCode());
        if (CollectionUtil.isEmpty(skuInfos)) {
            return null;
        }

        MedicineDetailInfoVO skuInfo = skuInfos.get(0);

        detailVO.setSkuId(skuInfo.getSkuId());
        detailVO.setSkuName(skuInfo.getSkuName());
        detailVO.setSkuStatus(skuInfo.getSkuStatus());
        detailVO.setPrice(BigDecimalUtil.F2Y(skuInfo.getPrice()));
        detailVO.setImageUrl(skuInfo.getImageUrl());
        detailVO.setUsageInfo(skuInfo.getUsageInfo());
        detailVO.setProductType(dto.getMedicineType());
        detailVO.setSkuCode(dto.getMedicineCode());
        detailVO.setQuantity(dto.getMedicineNum());

        // 复制标签和库存信息
        if (CollectionUtil.isNotEmpty(skuInfo.getSkuLabelInfoVOList())) {
            detailVO.setSkuLabelInfoVOList(BeanUtil.copyToList(skuInfo.getSkuLabelInfoVOList(), SkuLabelInfoVO.class));
        }

        if (CollectionUtil.isNotEmpty(skuInfo.getSkuCanStockDTOList())) {
            detailVO.setSkuCanStockDTOList(BeanUtil.copyToList(skuInfo.getSkuCanStockDTOList(), SkuCanStockDTO.class));
        }

        // 设置用法用量
/*        if (ObjectUtil.isNotNull(skuInfo.getUsageDetailVO())) {
            detailVO.setMedicationDefaultUsageVO(BeanUtil.copyProperties(skuInfo.getUsageDetailVO(), UsageDetailDTO.class));
        }*/
        if (ObjectUtil.isNotNull(dto.getUsageDosage()) && ObjectUtil.isNotNull(dto.getUsageDosage().getMedicineUsageDetail())) {
            detailVO.setMedicationDefaultUsageVO(BeanUtil.copyProperties(dto.getUsageDosage().getMedicineUsageDetail(), UsageDetailDTO.class));
            detailVO.setUsageInfo(dto.getUsageDosage().getUsageInfo());
        }

        // 如果是推荐处方来源来的推荐套餐药品
        if (ObjectUtil.equals(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue(), dto.getBusinessType()) && StrUtil.isNotEmpty(dto.getBusinessCode())) {
            detailVO.setAssociationRecommendedCode(dto.getBusinessCode());
            if (ObjectUtil.isNotNull(dto.getBusinessNum())) {
                // 赋值对应的贴数
                detailVO.setAssociationRecommendedQuantity(dto.getBusinessNum().intValue());
            }
        }

        return detailVO;
    }

    /**
     * 组装推荐方业务类型
     */
    private Integer buildCombinationPrescriptionBusinessType(CombinationPrescriptionEntity entity) {
        List<Integer> combinationType = entity.getCombinationType();
        if (CollectionUtil.isNotEmpty(combinationType) && combinationType.toString().contains(",")) {
            return CombinationPrescriptionTypeEnum.UNION_USE_DRUG.getCode();
        } else if (CollectionUtil.isNotEmpty(combinationType)) {
            return CombinationPrescriptionTypeEnum.getCodeFromString(combinationType.toString());
        }
        return null;
    }

    /**
     * 组装查询SKU对象
     */
    private List<RecommendSkuInfo> buildRecommendSkuInfoList(List<String> codes) {
        if (CollectionUtil.isEmpty(codes)) {
            return Lists.newArrayList();
        }
        return codes.stream()
                .map(s -> RecommendSkuInfo.builder().skuCode(s).build())
                .collect(Collectors.toList());
    }

    /**
     * 组装诊断VO返参
     */
    private List<DiagnosisVO> buildDiagnosisVO(List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList) {
        return combinationPrescriptionDiagnosisList.stream().filter(c -> ObjectUtil.equals(DiagnosisVO.DIAGNOSIS, c.getDiagnosisType())).map(entity -> {
            DiagnosisVO vo = new DiagnosisVO();
            vo.setId(entity.getDiagnosisId());
            vo.setName(StringUtils.defaultString(entity.getDiagnosisName()));
            vo.setDiagnosisType(DiagnosisVO.DIAGNOSIS);
            return vo;
        }).collect(Collectors.toList());
    }

    private List<DiagnosisVO> buildChineseDiagnosisVO(List<CombinationPrescriptionDiagnosisEntity> combinationPrescriptionDiagnosisList) {
        return combinationPrescriptionDiagnosisList.stream().filter(c -> ObjectUtil.equals(DiagnosisVO.CHINESE_DIAGNOSIS, c.getDiagnosisType())).map(entity -> {
            DiagnosisVO vo = new DiagnosisVO();
            vo.setId(entity.getDiagnosisId());
            vo.setName(StringUtils.defaultString(entity.getDiagnosisName()));
            vo.setDiagnosisType(DiagnosisVO.CHINESE_DIAGNOSIS);
            return vo;
        }).collect(Collectors.toList());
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
     * 组装推荐方—药品VO—药品用法用量
     */
    private MedicineUsageDetailVO buildMedicineUsageDetailVO(UsageDetailDTO usageDetailDTO,Integer quantity) {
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
        vo.setMedicationCycle(Objects.nonNull(usageDetailDTO.getMedicationCycle()) && Objects.nonNull(quantity) ? usageDetailDTO.getMedicationCycle() * quantity : 0);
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

    /**
     * 组装推荐方详情——药品详情
     */
    private PrescriptionRecommendedDetailVO.RecommendedDetailVO buildRecommendedDetailVO(PrescriptionRecommendedVO.RecommendedDetailVO r) {
        if (ObjectUtil.isEmpty(r)) {
            return null;
        }
        if (StrUtil.isNotEmpty(r.getUsageInfo()) && Objects.nonNull(r.getMedicationDefaultUsageVO()) && Objects.nonNull(r.getMedicationDefaultUsageVO().getMedicationCycle())) {
            r.setUsageInfo(r.getUsageInfo().replaceFirst("\\d+天", r.getQuantity() * r.getMedicationDefaultUsageVO().getMedicationCycle() + "天"));
        }
        return PrescriptionRecommendedDetailVO.RecommendedDetailVO.builder()
                .skuId(r.getSkuId())
                .skuCode(r.getSkuCode())
                .skuName(r.getSkuName())
                .productType(r.getProductType())
                .quantity(r.getQuantity())
                .price(r.getPrice())
                .imageUrl(r.getImageUrl())
                .skuLabelInfoVOList(r.getSkuLabelInfoVOList())
                .usageDetailVO(buildMedicineUsageDetailVO(r.getMedicationDefaultUsageVO(), r.getQuantity()))
                .usageInfo(r.getUsageInfo())
                .effectiveRateVO(r.getEffectiveRateVO())
                .activityPackageFlag(r.getActivityPackageFlag())
                .activityPackageCode(r.getActivityPackageCode())
                .activityPackageName(r.getActivityPackageName())
                .associationRecommendedCode(r.getAssociationRecommendedCode())
                .build();
    }

    /**
     * 组装推荐方详情——协定方详情
     */
    private ProtocolPrescriptionVO buildProtocolPrescriptionVO(PrescriptionVO prescriptionVO, Long ucDoctorId) {
        if (ObjectUtil.isEmpty(prescriptionVO)) {
            return null;
        }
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
        protocolPrescriptionVO.setDiagnosisSpecialType((recommendCommonConfig.getProtocolDiagnosisSpecialList().contains(prescriptionVO.getPrescriptionSn())) ? 1 : 0);
        protocolPrescriptionVO.setSyndromeSpecialType((recommendCommonConfig.getProtocolSyndromeSpecialList().contains(prescriptionVO.getPrescriptionSn())) ? 1 : 0);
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
            protocolPrescriptionVO.setPrice(com.drstrong.health.product.util.BigDecimalUtil.F2Y(chinesePrescriptionInfo.getPrice().longValue()));
            protocolPrescriptionVO.setIconInfo(prescriptionVO.getIconInfo());
        }
        protocolPrescriptionVO.setDeliveryPromptMessage(prescriptionVO.getDeliveryPromptMessage());
        return protocolPrescriptionVO;
    }

    // --------------------------------------------------------------------重构通用处理逻辑--------------------------------------------------------------------

    /**
     * 预加载所有需要的数据
     */
    private CombinationPrefetchData prefetchRequiredData(Set<Long> combinationIdList, Set<String> combinationSnList, String lastParentInstanceSn, QueryCombinationPrescriptionReq req) {
        CombinationPrefetchData data = new CombinationPrefetchData();

        // 1. 批量获取推荐方实体
        // 1.1 通过推荐方ID获取推荐方实体
        CompletableFuture<Map<Long, CombinationPrescriptionEntity>> combinationIdFuture = CompletableFuture.supplyAsync(() ->
                        getCombinationPrescriptionEntities(combinationIdList, null, req.getAgencyId())
                                .stream()
                                .collect(Collectors.toMap(CombinationPrescriptionEntity::getId, Function.identity())),
                combinationListTaskExecutor
        );

        // 1.2 通过推荐方SN获取推荐方实体
        CompletableFuture<Map<String, CombinationPrescriptionEntity>> combinationSnFuture = CompletableFuture.supplyAsync(() ->
                        getCombinationPrescriptionEntities(null, combinationSnList, req.getAgencyId())
                                .stream()
                                .collect(Collectors.toMap(CombinationPrescriptionEntity::getCombinationSn, Function.identity())),
                combinationListTaskExecutor
        );

        // 2. 批量获取明细和诊断数据
        CompletableFuture<Map<Long, List<CombinationPrescriptionDetailEntity>>> detailFuture = CompletableFuture.supplyAsync(() -> {
            Map<Long, List<CombinationPrescriptionDetailEntity>> resultMap = new HashMap<>();

            // 通过ID列表查询
            if (CollectionUtil.isNotEmpty(combinationIdList)) {
                Map<Long, List<CombinationPrescriptionDetailEntity>> idResult =
                        combinationPrescriptionDetailService.selectDetailToMapByCombinationIdsV2(new ArrayList<>(combinationIdList));
                resultMap.putAll(idResult);
            }

            // 通过SN列表查询（需要先获取SN对应的ID）
            if (CollectionUtil.isNotEmpty(combinationSnList)) {
                // 获取SN列表对应的组合方ID
                Map<Long, List<CombinationPrescriptionDetailEntity>> snResult =
                        combinationPrescriptionDetailService.selectDetailToMapByCombinationSnList(new ArrayList<>(combinationSnList));
                resultMap.putAll(snResult);
            }

            return resultMap;
        }, combinationListTaskExecutor);

        CompletableFuture<Map<Long, List<CombinationPrescriptionDiagnosisEntity>>> diagnosisFuture = CompletableFuture.supplyAsync(() -> {
            Map<Long, List<CombinationPrescriptionDiagnosisEntity>> resultMap = new HashMap<>();

            // 通过ID列表查询
            if (CollectionUtil.isNotEmpty(combinationIdList)) {
                Map<Long, List<CombinationPrescriptionDiagnosisEntity>> idResult =
                        combinationPrescriptionDiagnosisService.selectDiagnosisToMapByCombinationIdsV2(new ArrayList<>(combinationIdList));
                resultMap.putAll(idResult);
            }

            // 通过SN列表查询
            if (CollectionUtil.isNotEmpty(combinationSnList)) {
                // 获取SN列表对应的组合方ID
                Map<Long, List<CombinationPrescriptionDiagnosisEntity>> snResult =
                        combinationPrescriptionDiagnosisService.selectDetailToMapByCombinationSnList(new ArrayList<>(combinationSnList));
                resultMap.putAll(snResult);
            }

            return resultMap;
        }, combinationListTaskExecutor);

        // 3. 批量获取项目信息
        CompletableFuture<List<Long>> doctorProjectsFuture = CompletableFuture.supplyAsync(() ->
                        batchFetchDoctorProjects(req.getUcDoctorId()),
                combinationListTaskExecutor
        );

        // 4. 异步获取治疗方案药品列表
        CompletableFuture<List<CombinationPrescriptionItemDTO>> extraItemsFuture = CompletableFuture.completedFuture(Lists.newArrayList());
        List<PrescriptionInstanceRelation> relations = Lists.newArrayList();
        if (StrUtil.isNotEmpty(lastParentInstanceSn)) {
            // 查询子处方，获取对应的药品
            relations = prescriptionInstanceRelationService.queryByParentInstanceSn(lastParentInstanceSn);
            List<PrescriptionInstanceRelation> finalRelations = relations;
            extraItemsFuture = CompletableFuture.supplyAsync(() -> buildCombinationPrescriptionItems(finalRelations),
                    combinationListTaskExecutor
            );
        }

        // 5. 获取治疗方案诊断列表
        CompletableFuture<List<DiagnosisVO>> extraDiagnosisFuture = CompletableFuture.completedFuture(Lists.newArrayList());
        if (CollectionUtil.isNotEmpty(relations)) {
            List<Long> instanceIdList = relations.stream().filter(r -> ObjectUtil.equals(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), r.getInstanceType())
                            || (ObjectUtil.equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), r.getInstanceType())
                            && ObjectUtil.equals(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), r.getInstanceBusinessType())))
                    .map(PrescriptionInstanceRelation::getInstanceId)
                    .distinct()
                    .collect(Collectors.toList());
            extraDiagnosisFuture = CompletableFuture.supplyAsync(() ->
                            drMedicationRecomDiagnosisService.queryDiagnosisVOByInstanceIdList(instanceIdList),
                    combinationListTaskExecutor
            );
        }

        // 6. 提取治疗方案中的药品信息
        CompletableFuture<Set<String>> extraSkuCodesFuture = extraItemsFuture.thenApplyAsync(items ->
                        items.stream()
                                .filter(item -> !ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(item.getMedicineType()))
                                .map(CombinationPrescriptionItemDTO::getMedicineCode)
                                .collect(Collectors.toSet()),
                combinationListTaskExecutor
        );

        CompletableFuture<Set<String>> extraPrescriptionSnsFuture = extraItemsFuture.thenApplyAsync(items ->
                        items.stream()
                                .filter(item -> ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(item.getMedicineType()))
                                .map(CombinationPrescriptionItemDTO::getMedicineCode)
                                .collect(Collectors.toSet()),
                combinationListTaskExecutor
        );

        // 7. 批量获取药品信息（依赖detailFuture）
        CompletableFuture<Map<String, List<MedicineDetailInfoVO>>> skuInfoFuture = detailFuture
                .thenCombineAsync(extraSkuCodesFuture, (detailMap, extraSkuCodes) -> {
                    Set<String> skuCodeList = detailMap.values().stream()
                            .flatMap(List::stream)
                            .map(CombinationPrescriptionDetailEntity::getMedicineCode)
                            .collect(Collectors.toSet());

                    skuCodeList.addAll(extraSkuCodes); // 合并额外药品
                    return batchFetchMedicineInfo(new ArrayList<>(skuCodeList));
                }, combinationListTaskExecutor);

        // 8. 提取协定方编码（依赖detailFuture）
        CompletableFuture<List<String>> prescriptionSnList = detailFuture
                .thenCombineAsync(extraPrescriptionSnsFuture, (detailMap, extraPrescriptionSns) -> {
                    Set<String> agreementCodes = detailMap.values().stream()
                            .flatMap(List::stream)
                            .filter(d -> ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(d.getMedicineType()))
                            .map(CombinationPrescriptionDetailEntity::getMedicineCode)
                            .collect(Collectors.toSet());

                    agreementCodes.addAll(extraPrescriptionSns); // 合并额外协定方
                    return new ArrayList<>(agreementCodes);
                }, combinationListTaskExecutor);

        // 9. 并行获取协定方相关数据
        // 9.1 协定方Map
        CompletableFuture<Map<String, PrescriptionVO>> prescriptionFuture = prescriptionSnList.thenApplyAsync(codes ->
                        prescriptionService.queryAgreementPrescriptionVOMap(codes),
                combinationListTaskExecutor
        );

        // 9.2 协定方发货信息Map
        CompletableFuture<Map<String, AgreementDeliveryInfoVO>> deliveryInfoFuture = prescriptionSnList.thenApplyAsync(codes ->
                        prescriptionService.getOnlyDeliveryMsg(new HashSet<>(codes)),
                combinationListTaskExecutor
        );

        // 声明成分和使用人数的Future（默认为空Map）
        CompletableFuture<Map<String, List<AgreementIngredientInfoVO>>> ingredientFuture =
                CompletableFuture.completedFuture(Collections.emptyMap());
        CompletableFuture<Map<String, Integer>> doctorUseNumFuture =
                CompletableFuture.completedFuture(Collections.emptyMap());

        if (BooleanUtil.isTrue(req.getQueryDetailFlag())) {
            // 9.3 协定方成分信息Map
            ingredientFuture = prescriptionSnList.thenApplyAsync(codes ->
                            prescriptionService.getAgreementIngredientInfoByMap(codes, req.getUcDoctorId(), req.getCurrentRoleId()),
                    combinationListTaskExecutor
            );

            // 9.4 协定方使用人数Map
            doctorUseNumFuture = prescriptionSnList.thenApplyAsync(codes ->
                            prescriptionInstanceRelationService.getDoctorUseNumProtocolByPrescriptionSnBatch(codes),
                    combinationListTaskExecutor
            );
        }

        // 动态构建需要等待的Future列表
        List<CompletableFuture<?>> allFutures = new ArrayList<>(Arrays.asList(
                combinationIdFuture, combinationSnFuture, detailFuture, diagnosisFuture,
                doctorProjectsFuture, skuInfoFuture, prescriptionFuture, deliveryInfoFuture,
                extraItemsFuture, extraSkuCodesFuture, extraPrescriptionSnsFuture
        ));

        // 添加条件查询的Future
        if (BooleanUtil.isTrue(req.getQueryDetailFlag())) {
            allFutures.add(ingredientFuture);
            allFutures.add(doctorUseNumFuture);
        }

        // 等待所有必要任务完成
        CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[0])).join();

        // 组装结果
        data.combinationIdMap = combinationIdFuture.join();
        data.combinationSnMap = combinationSnFuture.join();
        data.detailMap = detailFuture.join();
        data.diagnosisMap = diagnosisFuture.join();
        data.doctorProjectIds = doctorProjectsFuture.join();
        data.skuInfoMap = skuInfoFuture.join();
        data.prescriptionMap = prescriptionFuture.join();
        data.deliveryInfoMap = deliveryInfoFuture.join();
        data.oneCombinationPrescriptionList = req.getPrescriptionSnList();
        data.treatmentPrescriptionItems = extraItemsFuture.join();
        data.treatmentDiagnosisVOList = extraDiagnosisFuture.join();
        // 详情需要的参数
        data.ingredientMap = ingredientFuture.join();
        data.doctorUseNumMap = doctorUseNumFuture.join();

        return data;
    }


    /**
     * 处理药品明细的核心方法
     */
    private CombinationProcessingResult processCombinationDetails(List<CombinationPrescriptionItemDTO> dtoList, CombinationPrefetchData prefetchData, Long ucDoctorId, PrescriptionRecommendedVO vo) {
        CombinationProcessingResult result = new CombinationProcessingResult();
        RecommendPrescriptionBussinessTypeEnum recommendPrescriptionBussinessTypeEnum = null;
        for (CombinationPrescriptionItemDTO dto : dtoList) {
            PrescriptionRecommendedVO.RecommendedDetailVO detailVO = new PrescriptionRecommendedVO.RecommendedDetailVO();

            if (ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(dto.getMedicineType())) {
                // 处理协定方类型
                PrescriptionVO prescriptionVO = buildAgreementPrescription(dto, prefetchData, ucDoctorId);

                if (ObjectUtil.isNotNull(prescriptionVO)) {
                    recommendPrescriptionBussinessTypeEnum = convertPrescriptionRecommendType(prescriptionVO, ucDoctorId);
                    result.prescriptionList.add(prescriptionVO);

                    // 检查是否需要过滤来源医生
                    if (CollectionUtil.isNotEmpty(prefetchData.oneCombinationPrescriptionList)
                            && prefetchData.oneCombinationPrescriptionList.contains(vo.getBusinessCode())) {
                        // 防止一号方被该校验限制了导致剔除掉，未展示
                        result.filterSourceDoctor = false;
                    } else if (shouldFilterSourceDoctor(prescriptionVO, ucDoctorId)) {
                        result.filterSourceDoctor = true;
                    }
                }
            } else {
                // 处理普通药品
                detailVO = buildRegularMedication(dto, prefetchData.skuInfoMap);
            }

            result.recommendedDetails.add(detailVO);
        }

        if (ObjectUtil.isNotNull(recommendPrescriptionBussinessTypeEnum)) {
            vo.setPrescriptionBusinessSubType(recommendPrescriptionBussinessTypeEnum.getType());
        }

        return result;
    }

    // --------------------------------------------------------------------正常推荐方处理逻辑--------------------------------------------------------------------

    /**
     * 批量获取组合方ID以及主诊断组合方ID
     */
    private void batchFetchCombinationIds(QueryCombinationPrescriptionReq req, Set<Long> combinationIds, Set<Long> mainCombinationIdSet) {
        // 批量处理诊断ID
        List<DiagnosisVO> diagnosisVOList = req.getDiagnosisVOList();
        if (CollectionUtil.isNotEmpty(diagnosisVOList)) {
            DiagnosisVO mainDiagnosis = diagnosisVOList.get(0);
            List<Long> mainIds = combinationPrescriptionDiagnosisService.selectNewCombinationIdByDiagnosisVOAndAgencyId(req.getAgencyId(), Collections.singletonList(mainDiagnosis));

            mainCombinationIdSet.addAll(mainIds);
            combinationIds.addAll(mainIds);

            if (diagnosisVOList.size() > 1) {
                List<DiagnosisVO> otherDiagnoses = diagnosisVOList.subList(1, diagnosisVOList.size());
                combinationIds.addAll(combinationPrescriptionDiagnosisService.selectNewCombinationIdByDiagnosisVOAndAgencyId(req.getAgencyId(), otherDiagnoses));
            }
        }

        // 批量处理SN列表（一号方逻辑）
        List<String> prescriptionSnList = req.getPrescriptionSnList();
        if (CollectionUtil.isNotEmpty(prescriptionSnList)) {
            combinationIds.addAll(this.selectCombinationIdBySnList(prescriptionSnList));
        }

        // 批量处理名称关键字（空中药房搜索逻辑）
        String combinationPrescriptionNameKey = req.getCombinationPrescriptionNameKey();
        if (StrUtil.isNotEmpty(combinationPrescriptionNameKey)) {
            combinationIds.addAll(this.selectCombinationIdByNameKey(combinationPrescriptionNameKey));
        }
    }

    /**
     * 批量获取组合方SN
     */
    private String batchFetchCombinationSnList(QueryCombinationPrescriptionReq req, Set<String> combinationSnList) {
        Long ucDoctorId = req.getUcDoctorId();
        Long ucPatientId = req.getUcPatientId();
        List<DiagnosisVO> diagnosisVOList = req.getDiagnosisVOList();
        // 校验lastParentInstanceSn为空是为了区分列表（为空）和详情（不为空）的逻辑
        String lastParentInstanceSn = req.getParentInstanceSn();
        if (StrUtil.isEmpty(lastParentInstanceSn) && ObjectUtil.isNotNull(ucDoctorId) && PatientUtils.checkPatientIdExist(ucPatientId) && CollectionUtil.isNotEmpty(diagnosisVOList)) {
            // 查询六个月内，这对医患关系，在当前诊断下开的最近一次的关联推荐方的治疗方案（为了查询联合习惯用药推荐方）
            lastParentInstanceSn = prescriptionInstanceRelationService.queryLastTreatmentPlanAssociatedCombination(ucDoctorId, ucPatientId, diagnosisVOList, req.getPatientProfileId());
        }
        if (StrUtil.isEmpty(lastParentInstanceSn)) {
            return null;
        }
        // 兼容处理：老包新服务不能有包含推荐处方的虚拟推荐方存在
        if (checkVirtualCombinationContainRecom() && checkPrescriptionRecomExist(lastParentInstanceSn)) {
            return null;
        }
        List<PrescriptionRecommendationRelation> relations = prescriptionRecommendationRelationService.findRecommendationByParentSn(lastParentInstanceSn);
        if (CollectionUtil.isEmpty(relations)) {
            log.error("治疗方案未查询到关联的推荐方, lastParentInstanceSn:{}", lastParentInstanceSn);
            return null;
        }
        // 关联推荐方SN List
        combinationSnList.addAll(relations.stream()
                .map(PrescriptionRecommendationRelation::getRecommendationSn)
                .collect(Collectors.toSet()));
        return lastParentInstanceSn;
    }

    /**
     * 批量获取药品信息
     */
    private Map<String, List<MedicineDetailInfoVO>> batchFetchMedicineInfo(List<String> codes) {
        if (CollectionUtil.isEmpty(codes)) {
            return Maps.newHashMap();
        }

        MedicineDetailReq request = MedicineDetailReq.builder()
                .recommendSkuInfoList(buildRecommendSkuInfoList(codes))
                .needQueryStock(Boolean.TRUE)
                .allowQueryLabelInfo(Boolean.TRUE)
                .needQueryUsage(Boolean.TRUE)
                .build();

        List<MedicineDetailInfoVO> medicineDetails = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(request);

        return medicineDetails.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
    }

    /**
     * 判断是否需要过滤来源医生（协定方不是这个医生自研的，并且也不是科室合作）
     */
    private boolean shouldFilterSourceDoctor(PrescriptionVO prescriptionVO, Long ucDoctorId) {
        return prescriptionVO.getSourceUcId() != null && !prescriptionVO.getSourceUcId().equals(0L) && !prescriptionVO.getSourceUcId().equals(ucDoctorId)
                && (CollectionUtil.isEmpty(prescriptionVO.getSelfRecommendDoctorIds()) || !prescriptionVO.getSelfRecommendDoctorIds().contains(ucDoctorId));
    }

    /**
     * 判断协定方类型
     */
    private RecommendPrescriptionBussinessTypeEnum convertPrescriptionRecommendType(PrescriptionVO prescriptionVO, Long ucDoctorId) {
        RecommendPrescriptionBussinessTypeEnum recommendPrescriptionBussinessTypeEnum = null;
        if (ObjectUtil.isNotEmpty(prescriptionVO)) {
            // 首先得是合作（下面有自研和科室）
            if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), prescriptionVO.getSourceType())) {
                // 判断自研和科室
                if (ObjectUtil.notEqual(prescriptionVO.getSourceUcId(), 0L) && ObjectUtil.equals(prescriptionVO.getSourceUcId(), ucDoctorId)) {
                    // 自研
                    recommendPrescriptionBussinessTypeEnum = RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION;
                } else if (CollectionUtil.isNotEmpty(prescriptionVO.getSelfRecommendDoctorIds())
                        && prescriptionVO.getSelfRecommendDoctorIds().contains(ucDoctorId)
                        && ObjectUtil.notEqual(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION, recommendPrescriptionBussinessTypeEnum)) {
                    // 科室
                    recommendPrescriptionBussinessTypeEnum = RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION;
                }
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.PLATFORM.getValue(), prescriptionVO.getSourceType())
                    && ObjectUtil.notEqual(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION, recommendPrescriptionBussinessTypeEnum)
                    && ObjectUtil.notEqual(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION, recommendPrescriptionBussinessTypeEnum)) {
                // 平台
                recommendPrescriptionBussinessTypeEnum = RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM;
            }
        }
        return recommendPrescriptionBussinessTypeEnum;
    }

    /**
     * 判断协定方来源子类型
     */
    private void convertPrescriptionSourceSubType(PrescriptionVO prescriptionVO, Long ucDoctorId) {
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
    }

    /**
     * 给返回的vo类设置对应的排序Sort值（供排序所用）
     * 处方来源类型 1:平台 2:医生 3:合作
     * 合作下面有医生自研合作和科室合作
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
        if (recommendCommonConfig.getCombinationRecommendDisplayPartOne()) {
            List<String> combinationSnList = recommendCommonConfig.getCombinationPrescriptionPartOneList();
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
    private void convertTotalPrice(List<PrescriptionRecommendedVO> resultList) {
        // 使用流处理转换数据
        List<CalculateCombinationTotalPriceRequest> calculatePriceRequestList = resultList.stream()
                .filter(r -> ObjectUtil.notEqual(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType(), r.getPrescriptionBusinessType()))
                .map(r -> {
                    List<CombinationMedicationVO> medicationList = new ArrayList<>();
                    // 创建药品VO列表（封装转换逻辑）
                    medicationList.addAll(convertRecommendedDetailVODetailToVO(r.getRecommendedDetailVOList()));
                    medicationList.addAll(convertPrescriptionVOToVO(r.getPrescriptionVOList()));
                    // 构建价格请求对象
                    return CalculateCombinationTotalPriceRequest.builder().businessCode(r.getVirtualCombinationFlag() ? r.getAssociationInstanceSn() : r.getBusinessCode()).combinationMedicationList(medicationList).build();
                }).collect(Collectors.toList());

        // 获取各个计算结果
        Map<String, CalculateCombinationTotalPriceVO> map = calculateCombinationPrescriptionTotalPrices(calculatePriceRequestList);

        Map<String, PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOMap;

        // 计算价格
        for (PrescriptionRecommendedVO r : resultList) {
            if (ObjectUtil.equals(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType(), r.getPrescriptionBusinessType())) {
                continue;
            }
            Map<String, PackageInfoDTO> packageInfoDTOMap = new HashMap<>();
            CalculateCombinationTotalPriceVO calculateCombinationTotalPriceVO = map.get(r.getVirtualCombinationFlag() ? r.getAssociationInstanceSn() : r.getBusinessCode());
            if (ObjectUtil.isNull(calculateCombinationTotalPriceVO)) {
                continue;
            }
            // 计算总价格并设置
            BigDecimal totalPrice = calculateCombinationTotalPriceVO.getTotalPrice();
            r.setTotalPrice(com.drstrong.health.product.util.BigDecimalUtil.F2Y(totalPrice.longValue()));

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
                if (ObjectUtil.isNotNull(packageInfoDTO)) {
                    recommendedDetailVO.setActivityPackageFlag(Boolean.TRUE);
                    recommendedDetailVO.setActivityPackageName(packageInfoDTO.getActivityPackageName());
                    recommendedDetailVO.setActivityPackageCode(packageInfoDTO.getActivityPackageCode());
                }
            });
        }
    }

    /**
     * 推荐方药品记录转换成详情数据
     */
    private List<CombinationMedicationVO> convertRecommendedDetailVODetailToVO(List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOList) {
        return Optional.ofNullable(recommendedDetailVOList)
                .orElseGet(Lists::newArrayList)
                .stream()
                .map(detail -> CombinationMedicationVO.builder()
                        .medicationCode(detail.getSkuCode())
                        .medicationType(detail.getProductType())
                        .medicationNum(detail.getQuantity())
                        .build()
                )
                .collect(Collectors.toList());
    }

    private List<CombinationMedicationVO> convertPrescriptionVOToVO(List<PrescriptionVO> prescriptionVOList) {
        return Optional.ofNullable(prescriptionVOList)
                .orElseGet(Lists::newArrayList)
                .stream()
                .map(detail -> CombinationMedicationVO.builder()
                        .medicationCode(detail.getPrescriptionSn())
                        .medicationType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode())
                        .medicationNum(detail.getQuantity())
                        .build()
                )
                .collect(Collectors.toList());
    }

    /**
     * 批量计算价格
     * 最小精度误差的方案，例如：你这里有个18盒的套餐，当你推荐方中有18盒的这个商品，那就直接用这个套餐的总价，也就是2500。如果是19盒，那么就是18盒的套餐总价+1盒的套餐单价（2500+138.89）
     */
    private Map<String, CalculateCombinationTotalPriceVO> calculateCombinationPrescriptionTotalPrices(List<CalculateCombinationTotalPriceRequest> requests) {
        Map<String, CalculateCombinationTotalPriceVO> map = new HashMap<>();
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
                    if (ObjectUtil.isNotNull(packageInfoVO) && packageInfoVO.getAmount() <= combinationMedicationVO.getMedicationNum()) {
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
            map.put(request.getBusinessCode(), calculateCombinationTotalPriceVO);
        }
        return map;
    }

    /**
     * 药品Map按照type分组
     */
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
                List<MedicineDetailInfoVO> medicineDetailInfoVOList = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(
                        MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).needQueryStock(Boolean.TRUE).allowQueryLabelInfo(Boolean.TRUE).build());
                if (CollUtil.isEmpty(medicineDetailInfoVOList)) {
                    return;
                }
                // 直接在获取到的 medicineDetailInfoVOS 中处理并 put 到 result 中
                medicineDetailInfoVOList.forEach(detailInfoVO -> {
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
     * 判断是否为有效的产品类型
     */
    private boolean isValidProductType(Integer productTypeCode) {
        return ObjectUtil.equal(productTypeCode, ProductTypeEnum.MEDICINE.getCode()) ||
                ObjectUtil.equal(productTypeCode, ProductTypeEnum.CHINESE_PATENT.getCode()) ||
                ObjectUtil.equal(productTypeCode, ProductTypeEnum.HEALTH.getCode());
    }

    /**
     * 用于构建 MedicineDetailInfoVO 的方法
     */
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

    /**
     * 进行排序，主诊断 -> 排序类型 -> 排序值
     */
    private List<PrescriptionRecommendedVO> applyDynamicSorting(List<PrescriptionRecommendedVO> resultList) {
        List<SortRuleDTO> list = JSONUtil.toList(recommendCommonConfig.getSortRuleList(), SortRuleDTO.class);
        Comparator<PrescriptionRecommendedVO> sortConfig = SortRuleUtils.getComparatorFromConfig(list, PrescriptionRecommendedVO.class);
        // 动态排序规则 + 主诊断优先（当 sortType 和 suggestWeight 相同时）
        resultList = resultList.stream()
                .filter(ObjectUtil::isNotNull)
                .sorted(sortConfig)
                .collect(Collectors.toList());
        return resultList;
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

    /**
     * 为了有效率治愈率构建参数
     */
    private void convertPrescriptionSkuMap(List<PrescriptionRecommendedVO> prescriptionRecommendedVOList, Map<Long, List<CombinationPrescriptionDetailEntity>> detailMap, Map<String, List<String>> prescriptionSkuMap) {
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

    /**
     * 校验库存和上架状态
     */
    private void validateStockAndStatus(List<PrescriptionRecommendedVO> resultList, Boolean checkCombinationFlag) {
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
     * 根据常用诊断进行排序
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

    /**
     * 判断该推荐方的状态，必须是有效+使用中
     */
    private boolean shouldFilterCombinationStatus(CombinationPrescriptionDetailVO combinationPrescriptionDetailVO) {
        return ObjectUtil.notEqual(combinationPrescriptionDetailVO.getEfficientStatus(), PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())
                || (ObjectUtil.notEqual(combinationPrescriptionDetailVO.getUseState(), PrescriptionUseStateEnum.USED.getCode())
                && ObjectUtil.notEqual(combinationPrescriptionDetailVO.getUseState(), PrescriptionUseStateEnum.USED_AUTOMATIC.getCode()));
    }

    /**
     * 推荐方详情——赋值基本信息
     */
    private void convertBaseInfoToDetail(CombinationRecommendDetailVO combinationRecommendDetailVO, PrescriptionRecommendedVO prescriptionRecommendedVO) {
        combinationRecommendDetailVO.setCombinationId(prescriptionRecommendedVO.getId());
        combinationRecommendDetailVO.setBusinessName(prescriptionRecommendedVO.getBusinessName());
        combinationRecommendDetailVO.setBusinessCode(prescriptionRecommendedVO.getBusinessCode());
        combinationRecommendDetailVO.setAgencyId(prescriptionRecommendedVO.getAgencyId());
        combinationRecommendDetailVO.setWesternDiagnoses(prescriptionRecommendedVO.getDiagnosesVOList());
        combinationRecommendDetailVO.setChineseDiagnoses(prescriptionRecommendedVO.getChineseDiagnosisVOList());
        // 虚拟推荐方相关内容
        combinationRecommendDetailVO.setVirtualCombinationFlag(prescriptionRecommendedVO.getVirtualCombinationFlag());
        combinationRecommendDetailVO.setAssociationInstanceSn(prescriptionRecommendedVO.getAssociationInstanceSn());
    }

    /**
     * 推荐方详情——赋值有效率治愈率
     */
    private void convertEffectiveRateVOToDetail(CombinationRecommendDetailVO combinationRecommendDetailVO) {
        EffectiveRateVO effectiveRateVO = null;
        try {
            effectiveRateVO = adsHuihuiEffectResultStatService.selectMedicineEffectiveRate(
                    Lists.newArrayList(combinationRecommendDetailVO.getBusinessCode())).stream().findFirst().orElse(null);
        } catch (Exception e) {
            log.error("获取协定方有效率失败", e);
        }
        combinationRecommendDetailVO.setEffectiveRateVO(effectiveRateVO);
    }

    /**
     * 推荐方详情——赋值药品 + 协定方
     */
    private void convertSkuAndPrescriptionToDetail(CombinationRecommendDetailVO combinationRecommendDetailVO, PrescriptionRecommendedVO prescriptionRecommendedVO, Long ucDoctorId) {
        combinationRecommendDetailVO.setCombinationBusinessType(prescriptionRecommendedVO.getPrescriptionBusinessType());
        combinationRecommendDetailVO.setCombinationBusinessSubType(prescriptionRecommendedVO.getPrescriptionBusinessSubType());
        combinationRecommendDetailVO.setTotalPrice(prescriptionRecommendedVO.getTotalPrice());

        // 赋值推荐方的药品
        List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> combinationDetailVOList = new ArrayList<>();
        List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedVOList = prescriptionRecommendedVO.getRecommendedDetailVOList();
        List<PrescriptionRecommendedVO.RecommendedDetailVO> combinationRecommendList = recommendedVOList.stream().filter(r -> StrUtil.isEmpty(r.getAssociationRecommendedCode())).collect(Collectors.toList());
        for (PrescriptionRecommendedVO.RecommendedDetailVO r : combinationRecommendList) {
            combinationDetailVOList.add(buildRecommendedDetailVO(r));
        }
        combinationRecommendDetailVO.setRecommendedDetailVOList(combinationDetailVOList);

        // 赋值推荐方的协定方
        List<PrescriptionVO> prescriptionVOList = prescriptionRecommendedVO.getPrescriptionVOList();
        List<ProtocolPrescriptionVO> list = new ArrayList<>();
        for (PrescriptionVO prescriptionVO : prescriptionVOList) {
            list.add(buildProtocolPrescriptionVO(prescriptionVO, ucDoctorId));
        }
        combinationRecommendDetailVO.setProtocolPrescriptionVOList(list);

        // 赋值推荐处方的药品
        List<String> recommendPrescriptionCodeList = recommendedVOList.stream()
                .map(PrescriptionRecommendedVO.RecommendedDetailVO::getAssociationRecommendedCode)
                .filter(StrUtil::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(recommendPrescriptionCodeList)) {
            log.info("联合习惯用药推荐方包含推荐处方，查询推荐处方，recommendPrescriptionCodeList:{}", recommendPrescriptionCodeList);
            List<PrescriptionRecommendedDetailVO> prescriptionRecomDetailVOList = prescriptionRecommendService.recommendedPrescriptionDetailList(recommendPrescriptionCodeList);
            // 获取每个AssociationRecommendedCode对应的最大数量（份数处理）
            Map<String, Integer> codeToMaxQuantityMap = recommendedVOList.stream()
                    .filter(vo -> StrUtil.isNotEmpty(vo.getAssociationRecommendedCode()) && ObjectUtil.isNotNull(vo.getAssociationRecommendedQuantity()))
                    .collect(Collectors.groupingBy(
                            PrescriptionRecommendedVO.RecommendedDetailVO::getAssociationRecommendedCode,
                            Collectors.collectingAndThen(
                                    Collectors.mapping(
                                            PrescriptionRecommendedVO.RecommendedDetailVO::getAssociationRecommendedQuantity,
                                            Collectors.maxBy(Comparator.naturalOrder())
                                    ),
                                    optional -> optional.orElse(null)
                            )
                    ));
            if (ObjectUtil.isNotNull(codeToMaxQuantityMap)) {
                prescriptionRecomDetailVOList.forEach(p -> {
                    Integer quality = codeToMaxQuantityMap.get(p.getBusinessCode());
                    p.setRecommendedAmount(quality);
                });
            }
            combinationRecommendDetailVO.setPrescriptionRecomDetailVOList(prescriptionRecomDetailVOList);
        }
    }

    /**
     * 推荐方详情——赋值医生相关信息
     */
    private void convertDoctorInfoToDetail(CombinationRecommendDetailVO combinationRecommendDetailVO, DoctorVO doctorVO) {
        combinationRecommendDetailVO.setHospitalName(doctorVO.getHospitalName());
        combinationRecommendDetailVO.setTitle(doctorVO.getAcademicTitle());
        combinationRecommendDetailVO.setDoctorName(doctorVO.getName());
    }

    /**
     * 推荐方详情——统一处理方式
     */
    private PrescriptionRecommendedVO processCommonLogic(Boolean checkCombinationFlag, DoctorVO doctorVO,
                                                         Consumer<QueryCombinationPrescriptionReq.QueryCombinationPrescriptionReqBuilder> reqCustomizer) {

        QueryCombinationPrescriptionReq.QueryCombinationPrescriptionReqBuilder reqBuilder = QueryCombinationPrescriptionReq.builder()
                .doctorId(doctorVO.getId())
                .ucDoctorId(doctorVO.getUcUserId())
                .agencyId(ObjectUtil.isNotNull(doctorVO.getAgencyId()) ? doctorVO.getAgencyId() : AgencyEnum.TONGLU.getCode())
                .currentRoleId(AccountTypeEnum.DOCTOR.getValue())
                .queryDetailFlag(Boolean.TRUE);

        // 应用自定义参数
        reqCustomizer.accept(reqBuilder);
        QueryCombinationPrescriptionReq req = reqBuilder.build();

        List<PrescriptionRecommendedVO> prescriptionRecommendedVOList = queryCombinationRecommendedList(req);
        if (CollectionUtil.isEmpty(prescriptionRecommendedVOList)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方药品不存在");
        }

        // 校验上下架、库存
        validateStockAndStatus(prescriptionRecommendedVOList, checkCombinationFlag);
        // 赋值价格
        convertTotalPrice(prescriptionRecommendedVOList);

        PrescriptionRecommendedVO prescriptionRecommendedVO = prescriptionRecommendedVOList.get(0);
        List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOList = prescriptionRecommendedVO.getRecommendedDetailVOList();
        List<PrescriptionVO> prescriptionVOList = prescriptionRecommendedVO.getPrescriptionVOList();

        if (checkCombinationFlag && CollectionUtil.isEmpty(recommendedDetailVOList) && CollectionUtil.isEmpty(prescriptionVOList)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐方已失效");
        }

        return prescriptionRecommendedVO;
    }

    /**
     * 推荐方详情——处理特殊协定方逻辑
     */
    private void handlePartOneSpecialLogic(CombinationRecommendDetailVO vo, PrescriptionRecommendedVO data) {
        int diagnosisSpecialType = 0;
        int syndromeSpecialType = 0;
        List<PrescriptionVO> prescriptionVOList = data.getPrescriptionVOList();

        if (CollectionUtil.isNotEmpty(prescriptionVOList)) {
            PrescriptionVO firstPrescription = prescriptionVOList.get(0);
            diagnosisSpecialType = recommendCommonConfig.getProtocolDiagnosisSpecialList().contains(firstPrescription.getPrescriptionSn()) ? 1 : 0;
            syndromeSpecialType = recommendCommonConfig.getProtocolSyndromeSpecialList().contains(firstPrescription.getPrescriptionSn()) ? 1 : 0;
        }

        vo.setDiagnosisSpecialType(diagnosisSpecialType);
        vo.setSyndromeSpecialType(syndromeSpecialType);

        // 特殊配置，不然走老逻辑
        if (!recommendCommonConfig.getRecommendMedicationDiagnosisVisibleSetting()) {
            // 诊断不带入
            vo.setDiagnosisSpecialType(1);
        }
        if (!recommendCommonConfig.getRecommendMedicationChineseDiagnosisVisibleSetting()) {
            // 证型不带入
            vo.setSyndromeSpecialType(1);
        }
    }

    /**
     * 虚拟推荐方——校验推荐方是否失效 / 未使用
     */
    private boolean isCombinationInvalidStatus(CombinationPrescriptionEntity entity) {
        return ObjectUtil.equals(PrescriptionUseStateEnum.NOT_USED.getCode(), entity.getUseState())
                || ObjectUtil.equals(PrescriptionUseStateEnum.NOT_USED_AUTOMATIC.getCode(), entity.getUseState())
                || ObjectUtil.equals(PrescriptionEfficientStatusEnum.INVALID.getValue(), entity.getEfficientStatus());
    }

    /**
     * 虚拟推荐方——药品状态校验（药品 + 协定方，上架 + 有库存）
     */
    private boolean validateMedicationStatus(PrescriptionRecommendedVO vo) {
        if (CollectionUtil.isEmpty(vo.getRecommendedDetailVOList()) && CollectionUtil.isEmpty(vo.getPrescriptionVOList())) {
            log.error("推荐方药品为空，vo:{}", JSONObject.toJSONString(vo));
            return false;
        }
        boolean medicinesValid = validateMedicineDetails(vo.getRecommendedDetailVOList());
        boolean prescriptionsValid = validatePrescriptionDetails(vo.getPrescriptionVOList());
        return medicinesValid && prescriptionsValid;
    }

    /**
     * 虚拟推荐方——药品校验
     */
    private boolean validateMedicineDetails(List<PrescriptionRecommendedVO.RecommendedDetailVO> details) {
        if (CollectionUtil.isEmpty(details)) {
            return true;
        }

        long validCount = details.stream()
                .filter(r -> ObjectUtil.equals(SkuStatusEnum.SKU_UP.getCode(), r.getSkuStatus()))
                .filter(r -> CollectionUtil.isNotEmpty(r.getSkuCanStockDTOList()))
                .filter(r -> r.getSkuCanStockDTOList().stream().anyMatch(s -> s.getAvailableQuantity() > r.getQuantity()))
                .count();

        return validCount == details.size();
    }

    /**
     * 虚拟推荐方——协定方校验
     */
    private boolean validatePrescriptionDetails(List<PrescriptionVO> prescriptions) {
        if (CollectionUtil.isEmpty(prescriptions)) {
            return true;
        }

        long validCount = prescriptions.stream()
                .filter(p -> PrescriptionEfficientStatusEnum.EFFECTIVE.getValue().equals(p.getEfficientStatus()))
                .filter(p -> PrescriptionUseStateEnum.USED.getCode().equals(p.getUseState()) ||
                        PrescriptionUseStateEnum.USED_AUTOMATIC.getCode().equals(p.getUseState()))
                .count();

        return validCount == prescriptions.size();
    }

    // --------------------------------------------------------------------项目推荐方处理逻辑--------------------------------------------------------------------

    /**
     * 批量获取医生项目
     */
    private List<Long> batchFetchDoctorProjects(Long ucDoctorId) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            return Lists.newArrayList();
        }
        return ucUserFacadePlus.getProjectIdByUcDoctorId(ucDoctorId);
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
            if (CollectionUtil.isEmpty(doctorProjectIdList)) {
                // 这是项目推荐方，但是该医生不在项目中
                return Boolean.FALSE;
            }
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

    /**
     * 去重规则：
     * 1、由于心身临观两组推荐方中的“减压宁神方”重复，所以根据诊断推荐推荐方时，首先在项目推荐方中需要去重药品sku和数量完全一致的推荐方，优先取主诊断下的推荐方；
     * 2、此外如果项目推荐方和其他推荐方重复，优先取项目中的推荐方；
     * 3、特殊方一号方处理，如果被包含了，则删除，不然保留
     */
    public List<PrescriptionRecommendedVO> deduplicateRecommendations(List<PrescriptionRecommendedVO> originalList, List<Long> doctorProjectIdList) {
        log.info("项目推荐方去重，doctorProjectIdList:{}", JSONObject.toJSONString(doctorProjectIdList));
        ObjectMapper mapper = new ObjectMapper();
        Map<Long, Long> deduplicateProjectSortMap = new HashMap<>();
        try {
            deduplicateProjectSortMap = mapper.readValue(recommendCommonConfig.getDeduplicateProjectSort(), new TypeReference<Map<Long, Long>>() {
            });
        } catch (IOException e) {
            log.error("获取项目间排序配置失败:{}", recommendCommonConfig.getDeduplicateProjectSort(), e);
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
                            if (!finalDeduplicateProjectSortMap.isEmpty() && ObjectUtil.isNotNull(finalDeduplicateProjectSortMap.get(projectId))) {
                                cloned.setProjectSort(finalDeduplicateProjectSortMap.get(projectId));
                            } else {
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

    /**
     * 不同项目间去重
     */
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
     * 项目推荐方——构建去重类（药品和协定方分开处理，用于包含处理）生成药品和协定方编码和数量一致的唯一标识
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
     * 虚拟推荐方——构建去重类（由于里面包含了推荐处方的特殊处理逻辑，因此拆分开来）
     */
    private Map<PrescriptionRecommendedVO, CombinationMedicineSetDTO> buildVirtualMedicineCache(List<PrescriptionRecommendedVO> list) {
        return list.stream().collect(Collectors.toMap(
                Function.identity(),
                vo -> new CombinationMedicineSetDTO(
                        // 药品集合（排序后生成）
                        Optional.ofNullable(vo.getRecommendedDetailVOList())
                                .orElse(Lists.newArrayList())
                                .stream()
                                .sorted(Comparator.comparing(PrescriptionRecommendedVO.RecommendedDetailVO::getSkuCode))
                                .map(d -> {
                                    // 推荐处方兼容逻辑，推荐处方的药品和单药品不同，需要区分开来
                                    String recommendPrescriptionCode = StrUtil.isNotEmpty(d.getAssociationRecommendedCode()) ? ":" + d.getAssociationRecommendedCode() : "";
                                    return d.getSkuCode() + ":" + d.getQuantity() + recommendPrescriptionCode;
                                })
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
        List<String> specialCodes = recommendCommonConfig.getCombinationPrescriptionPartOneList();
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

    // --------------------------------------------------------------------虚拟推荐方处理逻辑--------------------------------------------------------------------

    /**
     * 治疗方案 -> 联合习惯用药推荐方
     * 关联的推荐方其中一个下架 / 无库存，就不转化
     * 治疗方案里的药品如果下架 / 无库存，也不转化
     */
    private PrescriptionRecommendedVO convertTreatPlanToHabitualMedicationCombination(String lastParentInstanceSn, List<PrescriptionRecommendedVO> voList, CombinationPrefetchData prefetchData, Long ucDoctorId) {
        log.info("治疗方案 -> 联合习惯用药推荐方, lastParentInstance:{}", lastParentInstanceSn);
        // 1. 过滤出关联推荐方
        List<PrescriptionRecommendedVO> associationVOList = voList.stream().filter(v -> ObjectUtil.equals(Boolean.TRUE, v.getVirtualCombinationFlag())).collect(Collectors.toList());
        // 2. 删除掉关联的推荐方
        voList.removeAll(associationVOList);
        if (associationVOList.isEmpty() || !prefetchData.allValidFlag.get()) {
            // 说明关联推荐方都已失效（不用拼凑联合习惯用药推荐方）
            log.info("治疗方案关联的推荐方已失效，不展示联合习惯用药推荐方, lastParentInstanceSn:{}", lastParentInstanceSn);
            return null;
        }
        // 3. 构建治疗方案药品列表
        if (CollectionUtil.isEmpty(prefetchData.treatmentPrescriptionItems)) {
            log.error("处理治疗方案药品失败, lastParentInstanceSn:{}", lastParentInstanceSn);
            return null;
        }

        // 4. 匹配推荐方（找出唯一关联的推荐方）
        PrescriptionRecommendedVO associationVO = matchRecommendation(associationVOList, prefetchData.treatmentPrescriptionItems, lastParentInstanceSn);
        if (ObjectUtil.isNull(associationVO)) {
            log.info("治疗方案匹配关联推荐方药品失败（药品不一致），不展示联合习惯用药推荐方, lastParentInstanceSn:{}", lastParentInstanceSn);
            return null;
        }
        String associationCombinationSn = associationVO.getBusinessCode();
        // 基本赋值（修改businessCode和排序字段）
        associationVO.setAssociationInstanceSn(lastParentInstanceSn);
        associationVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.HABITUAL_MEDICATION_COMBINATION_PRESCRIPTION.getType());
        // （不能走项目推荐方的去重）赋值为空List
        associationVO.setProjectIds(Lists.newArrayList());
        // 根据药品判断对应的type
        associationVO.setPrescriptionBusinessType(buildVirtualCombinationPrescriptionBusinessType(prefetchData.treatmentPrescriptionItems));
        // 构建治疗方案药品详情
        CombinationProcessingResult detailResult = processCombinationDetails(prefetchData.treatmentPrescriptionItems, prefetchData, ucDoctorId, associationVO);

        // 5. 设置结果
        associationVO.setPrescriptionVOList(detailResult.prescriptionList.stream().filter(p -> ObjectUtil.isNotNull(p.getPrescriptionSn())).collect(Collectors.toList()));
        associationVO.setRecommendedDetailVOList(detailResult.recommendedDetails.stream().filter(r -> ObjectUtil.isNotNull(r.getSkuCode())).collect(Collectors.toList()));
        associationVO.setDiagnosesVOList(prefetchData.treatmentDiagnosisVOList.stream().filter(d -> ObjectUtil.equals(DiagnosisVO.DIAGNOSIS, d.getDiagnosisType())).distinct().collect(Collectors.toList()));
        associationVO.setChineseDiagnosisVOList(prefetchData.treatmentDiagnosisVOList.stream().filter(d -> ObjectUtil.equals(DiagnosisVO.CHINESE_DIAGNOSIS, d.getDiagnosisType())).distinct().collect(Collectors.toList()));

        // 进行药品校验，看看是否上架 / 有库存
        if (!validateMedicationStatus(associationVO)) {
            log.info("治疗方案中有药品下架 / 无库存，不展示联合习惯用药推荐方, lastParentInstanceSn:{}", lastParentInstanceSn);
            return null;
        }

        // 存储治疗方案与推荐方的唯一关联到Redis，确保后续开方存入能够找到对应的关联
        saveTreatmentAndCombinationToRedis(lastParentInstanceSn, associationCombinationSn);

        return associationVO;
    }

    /**
     * 存储治疗方案与推荐方的唯一关联到Redis
     */
    private void saveTreatmentAndCombinationToRedis(String lastParentInstanceSn, String associationCombinationSn) {
        // 存储治疗方案与推荐方的唯一关联到Redis，确保后续开方存入能够找到对应的关联
        String treatmentAndCombinationSnRedisKey = RedisKeyGenerator.getSaveTreatmentAndCombinationSn(lastParentInstanceSn);
        try {
            // 检查Key是否存在
            if (RedisUtils.existsKey(treatmentAndCombinationSnRedisKey)) {
                // 存在：续期10分钟
                RedisUtils.opsExpire(treatmentAndCombinationSnRedisKey, recommendCommonConfig.getTreatmentInstanceSnRedisExpireSeconds());
            } else {
                // 不存在：创建新关联
                // 使用带过期时间的set方法
                RedisUtils.set(treatmentAndCombinationSnRedisKey, associationCombinationSn, recommendCommonConfig.getTreatmentInstanceSnRedisExpireSeconds());
            }
        } catch (Exception e) {
            log.error("Redis操作异常, key: {}", treatmentAndCombinationSnRedisKey, e);
        }
    }

    /**
     * 赋值虚拟推荐方类型
     */
    private Integer buildVirtualCombinationPrescriptionBusinessType(List<CombinationPrescriptionItemDTO> combinationPrescriptionItemDTOList) {
        if (CollectionUtil.isEmpty(combinationPrescriptionItemDTOList)) {
            return null;
        }
        List<Integer> combinationType = combinationPrescriptionItemDTOList.stream()
                .map(CombinationPrescriptionItemDTO::getMedicineType)
                .map(type -> CombinationPrescriptionTypeEnum.convertToCombinationPrescriptionTypeEnum(type).getCode())
                .filter(ObjectUtil::isNotNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(combinationType) && combinationType.toString().contains(",")) {
            return CombinationPrescriptionTypeEnum.UNION_USE_DRUG.getCode();
        } else if (CollectionUtil.isNotEmpty(combinationType)) {
            return CombinationPrescriptionTypeEnum.getCodeFromString(combinationType.toString());
        }
        return null;
    }

    /**
     * 治疗方案匹配推荐方规则（治疗方案 = 推荐方 + 其他药品，里面的药品要完全一致，除去其他药品）
     */
    private PrescriptionRecommendedVO matchRecommendation(List<PrescriptionRecommendedVO> recommendationVOList,
                                                          List<CombinationPrescriptionItemDTO> prescriptionItems, String lastParentInstanceSn) {
        // 构建当前药品集合
        Set<String> currentMedicines = new HashSet<>();
        Set<String> currentPrescriptions = new HashSet<>();

        for (CombinationPrescriptionItemDTO item : prescriptionItems) {
            // 推荐处方兼容，获取关联推荐处方SN，用于当作其他药品，以免skuCode和quality都一致被解析成单药品
            String recommendPrescriptionCode = ObjectUtil.equals(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue(), item.getBusinessType()) ? ":" + item.getBusinessCode() : "";
            String key = item.getMedicineCode() + ":" + item.getMedicineNum() + recommendPrescriptionCode;
            if (ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), item.getMedicineType())) {
                currentPrescriptions.add(key);
            } else {
                currentMedicines.add(key);
            }
        }

        // 并行构建推荐方药品缓存
        Map<PrescriptionRecommendedVO, CombinationMedicineSetDTO> medicineCache = buildVirtualMedicineCache(recommendationVOList);

        // 使用并行流匹配推荐方
        Optional<PrescriptionRecommendedVO> matched = recommendationVOList.parallelStream()
                .map(vo -> {
                    CombinationMedicineSetDTO dto = medicineCache.get(vo);
                    if (ObjectUtil.isNull(dto)) {
                        return null;
                    }

                    Set<String> recMedicines = dto.getMedicineUniqueSet();
                    Set<String> recPrescriptions = dto.getPrescriptionUniqueSet();

                    boolean hasExtraMedicine = !CollectionUtils.subtract(currentMedicines, recMedicines).isEmpty();
                    boolean hasExtraPrescription = !CollectionUtils.subtract(currentPrescriptions, recPrescriptions).isEmpty();

                    // 药品一致，协定方一致，且有其他药品，返回对应的联合习惯用药推荐方
                    return currentMedicines.containsAll(recMedicines) &&
                            currentPrescriptions.containsAll(recPrescriptions) &&
                            (hasExtraMedicine || hasExtraPrescription) ? vo : null;
                })
                .filter(ObjectUtil::isNotNull)
                .findFirst();

        return matched.orElseGet(() -> {
            log.info("治疗方案关联的推荐方规则匹配失败，不展示联合习惯用药推荐方, lastParentInstanceSn:{}", lastParentInstanceSn);
            return null;
        });
    }

    // --------------------------------------------------------------------治疗方案转换处理逻辑--------------------------------------------------------------------

    /**
     * 构建治疗方案药品列表（用于匹配规则）
     */
    @Override
    public List<CombinationPrescriptionItemDTO> buildCombinationPrescriptionItems(List<PrescriptionInstanceRelation> relations) {
        if (CollectionUtil.isEmpty(relations)) {
            log.error("通过父处方SN查询不到对应的子处方, relations:{}", relations);
            return null;
        }
        Set<String> instanceSnList = relations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        // 查询政策表看看有没有推荐处方
        List<PrescriptionInstanceMedicationPolicy> policyListByInstanceSnList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList);
        // 政策药品Map
        Map<String, PrescriptionInstanceMedicationPolicy> policyMap = createPolicyMap(policyListByInstanceSnList);
        // 类型子处方Map
        Map<Integer, List<PrescriptionInstanceRelation>> typeGroupMap = relations.stream()
                .collect(Collectors.groupingBy(PrescriptionInstanceRelation::getInstanceType));

        List<CombinationPrescriptionItemDTO> items = new ArrayList<>();

        // 1. 西药处理任务
        handleWesternMedicines(typeGroupMap.get(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue()), policyMap, items);

        // 2. 中药处理任务
        handleChineseMedicines(typeGroupMap.get(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()), policyMap, items);

        // 3. 健康品处理任务
        handleHealthProducts(typeGroupMap.get(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()), policyMap, items);

        return items;
    }

    /**
     * 治疗方案——处理西药（获取药品信息）
     */
    private void handleWesternMedicines(List<PrescriptionInstanceRelation> relations, Map<String, PrescriptionInstanceMedicationPolicy> policyMap, List<CombinationPrescriptionItemDTO> result) {
        if (CollectionUtil.isEmpty(relations)) {
            return;
        }

        Set<Long> instanceIds = relations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());

        // 批量查询处方明细
        List<MedicationRecomDetail> detailList = drMedicationRecomDetailService.batchQueryByInstanceIds(instanceIds);
        if (CollectionUtil.isEmpty(detailList)) {
            log.warn("西药处方无详情数据, instanceIds:{}", instanceIds);
            return;
        }

        batchProcessSkus(detailList,
                MedicationRecomDetail::getSkuId,
                (detail, skuInfo) -> {
                    CombinationPrescriptionItemDTO dto = new CombinationPrescriptionItemDTO(
                            skuInfo.getSkuCode(),
                            skuInfo.getSkuType(),
                            detail.getQuantity(),
                            skuInfo.getSkuName());
                    setBusinessSourceInfo(dto, skuInfo.getSkuCode(), detail.getQuantity(), detail.getRecommendId(), policyMap);
                    return dto;
                },
                result);
    }

    /**
     * 治疗方案——处理中药（获取药品信息）
     */
    private void handleChineseMedicines(List<PrescriptionInstanceRelation> relations, Map<String, PrescriptionInstanceMedicationPolicy> policyMap, List<CombinationPrescriptionItemDTO> result) {
        if (CollectionUtil.isEmpty(relations)) {
            return;
        }

        List<PrescriptionInstanceRelation> filtered = relations.stream()
                .filter(r -> ObjectUtil.equals(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), r.getInstanceBusinessType()))
                .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(filtered)) {
            return;
        }

        Set<String> instanceSns = filtered.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());

        // 批量查询中药处方
        List<MedicationRecom> medicationRecomList = drMedicationRecomService.getBySerialNumbers(instanceSns);
        if (CollectionUtil.isEmpty(medicationRecomList)) {
            log.warn("中药协定方无详情数据, instanceSnList:{}", instanceSns);
            return;
        }

        // 协定方SnList
        List<String> prescriptionSnList = filtered.stream().map(PrescriptionInstanceRelation::getPrescriptionSn).distinct().collect(Collectors.toList());
        Map<String, PrescriptionVO> prescriptionMap = prescriptionService.queryAgreementPrescriptionVOMap(prescriptionSnList);

        Map<String, MedicationRecom> recomMap = medicationRecomList.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, Function.identity()));

        filtered.forEach(relation -> {
            MedicationRecom medicationRecom = recomMap.get(relation.getInstanceSn());
            PrescriptionVO prescriptionVO = prescriptionMap.get(relation.getPrescriptionSn());

            if (ObjectUtil.isNull(medicationRecom)) {
                log.warn("中药处方数据缺失, instanceSn: {}", relation.getInstanceSn());
                return;
            }
            if (ObjectUtil.isNull(prescriptionVO)) {
                log.warn("协定方数据缺失, prescriptionSn: {}", relation.getPrescriptionSn());
                return;
            }

            CombinationPrescriptionItemDTO dto = new CombinationPrescriptionItemDTO(
                    relation.getPrescriptionSn(),
                    ProductTypeEnum.AGREEMENT_COMBINATION.getCode(),
                    medicationRecom.getPostsNum(),
                    prescriptionVO.getPrescriptionName()
            );

            setBusinessSourceInfo(dto, relation.getPrescriptionSn(), medicationRecom.getPostsNum(), relation.getInstanceId(), policyMap);

            result.add(dto);
        });
    }

    /**
     * 治疗方案——处理健康用品（获取药品信息）
     */
    private void handleHealthProducts(List<PrescriptionInstanceRelation> relations, Map<String, PrescriptionInstanceMedicationPolicy> policyMap, List<CombinationPrescriptionItemDTO> result) {
        if (CollectionUtil.isEmpty(relations)) {
            return;
        }

        Set<Long> instanceIds = relations.stream()
                .filter(r -> ObjectUtil.equals(PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue(), r.getInstanceBusinessType()))
                .map(PrescriptionInstanceRelation::getInstanceId)
                .collect(Collectors.toSet());

        // 批量查询健康品明细
        List<DrHealthPrescriptionDetail> detailList = drHealthPrescriptionDetailDao.getHealthPrescriptionDetailList(instanceIds);
        if (CollectionUtil.isEmpty(detailList)) {
            log.warn("健康辅助方无详情数据, instanceIds:{}", instanceIds);
            return;
        }

        batchProcessSkus(detailList,
                DrHealthPrescriptionDetail::getSkuId,
                (detail, skuInfo) -> {
                    CombinationPrescriptionItemDTO dto = new CombinationPrescriptionItemDTO(
                            skuInfo.getSkuCode(),
                            skuInfo.getSkuType(),
                            detail.getQuantity(),
                            skuInfo.getSkuName());
                    setBusinessSourceInfo(dto, skuInfo.getSkuCode(), detail.getQuantity(), detail.getPrescriptionId(), policyMap);
                    return dto;
                },
                result);
    }

    /**
     * 药品处理——通用SKU处理（中西药、健康用品、协定方）
     */
    private <T> void batchProcessSkus(List<T> items, Function<T, Long> skuIdExtractor,
                                      BiFunction<T, MedicineDetailInfoVO, CombinationPrescriptionItemDTO> itemMapper,
                                      List<CombinationPrescriptionItemDTO> result) {

        Set<Long> skuIds = items.stream().map(skuIdExtractor).collect(Collectors.toSet());

        if (CollectionUtil.isEmpty(skuIds)) {
            return;
        }

        // 批量查询SKU信息
        Map<Long, MedicineDetailInfoVO> skuInfoMap = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(
                        MedicineDetailReq.builder()
                                .recommendSkuInfoList(buildRecommendSkuInfoListByIds(skuIds))
                                .build())
                .stream()
                .collect(Collectors.toMap(MedicineDetailInfoVO::getSkuId, Function.identity()));

        for (T item : items) {
            MedicineDetailInfoVO skuInfo = skuInfoMap.get(skuIdExtractor.apply(item));
            if (ObjectUtil.isNotNull(skuInfo)) {
                result.add(itemMapper.apply(item, skuInfo));
            }
        }
    }

    /**
     * 构建RecommendSkuInfo用于查询药品信息
     */
    private List<RecommendSkuInfo> buildRecommendSkuInfoListByIds(Set<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return Lists.newArrayList();
        }
        return ids.stream()
                .map(id -> RecommendSkuInfo.builder().skuId(id).build())
                .collect(Collectors.toList());
    }

    /**
     * 设置业务来源信息（用于区分单药品和推荐套餐）
     */
    private void setBusinessSourceInfo(CombinationPrescriptionItemDTO dto, String code, Integer quantity, Long instanceId,
                                       Map<String, PrescriptionInstanceMedicationPolicy> policyMap) {
        String key = generatePolicyKey(code, quantity, instanceId);
        PrescriptionInstanceMedicationPolicy policy = policyMap.get(key);

        if (ObjectUtil.isNotNull(policy)) {
            dto.setBusinessType(policy.getBusinessType());
            dto.setBusinessCode(policy.getBusinessCode());
            dto.setBusinessNum(policy.getQuantity());
        }
    }

    /**
     * 创建policy映射表，使用skuCode和quantity作为复合键
     */
    private Map<String, PrescriptionInstanceMedicationPolicy> createPolicyMap(List<PrescriptionInstanceMedicationPolicy> policyList) {
        if (CollectionUtil.isEmpty(policyList)) {
            return Maps.newHashMap();
        }

        return policyList.stream()
                .collect(Collectors.toMap(
                        policy -> generatePolicyKey(policy.getSkuCode(), policy.getSkuNum(), policy.getInstanceId()),
                        Function.identity(),
                        // 如果有重复键，保留现有的
                        (existing, replacement) -> existing
                ));
    }

    /**
     * 生成policy映射的key
     * instanceId主要是为了区分当skuCode和skuNum都一致的情况下，该如果区分单药品和推荐处方药品
     */
    private String generatePolicyKey(String skuCode, Integer skuNum, Long instanceId) {
        return skuCode + "|" + skuNum + "|" + instanceId;
    }

    // --------------------------------------------------------------------兼容逻辑--------------------------------------------------------------------

    /**
     * 包含推荐处方的虚拟推荐方新老包版本号兼容
     *
     * @return true 当前版本小于设置版本号，不能展示，false 当前版本大于等于设置版本号，可以展示
     */
    private boolean checkVirtualCombinationContainRecom() {
        // 获取当前版本号
        String version = ObjectUtil.isNotEmpty(RequestContextHolderUtil.getRequest()) ? RequestContextHolderUtil.getRequest().getHeader("_v") : "";
        return VersionUtil.compareVersion(recommendCommonConfig.getVirtualCombinationContainRecomVersion(), version) > 0;
    }

    /**
     * 判断治疗方案下的药品是否包含推荐处方（老包不能展示，新包需要展示）
     * 老包需要该校验，新包不需要
     *
     * @param lastParentInstanceSn 上一次治疗方案父SN
     * @return true 包含推荐处方，false 不包含推荐处方
     */
    private boolean checkPrescriptionRecomExist(String lastParentInstanceSn) {
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = prescriptionInstanceRelationService.queryByParentInstanceSn(lastParentInstanceSn);
        if (CollectionUtil.isEmpty(prescriptionInstanceRelationList)) {
            log.error("治疗方案无药品，错误数据，lastParentInstanceSn:{}", lastParentInstanceSn);
            return true;
        }
        Set<String> instanceSnList = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        // 查询政策表看看有没有推荐处方
        List<PrescriptionInstanceMedicationPolicy> policyListByInstanceSnList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList);
        if (CollectionUtil.isEmpty(policyListByInstanceSnList)) {
            log.error("治疗方案药品无政策，错误数据，lastParentInstanceSn:{}", lastParentInstanceSn);
            return true;
        }
        boolean recommendPrescriptionExistFlag = policyListByInstanceSnList.stream().anyMatch(p ->
                ObjectUtil.equals(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue(), p.getBusinessType()));
        if (recommendPrescriptionExistFlag) {
            // 存在推荐处方，进行过滤，本期不做处理
            log.warn("治疗方案存在推荐处方，不进行联合习惯用药推荐方的生成，lastParentInstanceSn:{}", lastParentInstanceSn);
            return true;
        }
        return false;
    }
}
