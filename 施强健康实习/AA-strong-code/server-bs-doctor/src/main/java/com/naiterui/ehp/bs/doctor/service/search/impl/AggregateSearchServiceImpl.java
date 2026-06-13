package com.naiterui.ehp.bs.doctor.service.search.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.ttl.threadpool.TtlExecutors;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.recom.CommonPrescriptionVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.product.model.dto.product.CallWordVO;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.constants.AggregateSearchConstants;
import com.naiterui.ehp.bs.doctor.enums.AggSearchSourceEnum;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.RecomFeignPlus;
import com.naiterui.ehp.bs.doctor.handler.AirPharmacySearchSortHandler;
import com.naiterui.ehp.bs.doctor.reponse.SimpleCallWordResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.AggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.IntentionalDrugSearchResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.SimilarOrOtherMedicineResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.SimpleAggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.AggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.request.pharmacy.IntentionalDrugSearchRequest;
import com.naiterui.ehp.bs.doctor.request.pharmacy.SimpleAggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IProductService;
import com.naiterui.ehp.bs.doctor.service.search.AggregateSearchService;
import com.naiterui.ehp.bs.doctor.service.search.SearchStrategy;
import com.naiterui.ehp.bs.doctor.service.search.SimpleSearchStrategy;
import com.naiterui.ehp.bs.doctor.service.search.factory.SearchStrategyFactory;
import com.naiterui.ehp.bs.doctor.service.search.factory.SimpleSearchStrategyFactory;
import com.naiterui.ehp.bs.doctor.vo.param.ProductSearchParam;
import com.naiterui.ehp.bs.doctor.vo.param.SimpleProductSearchParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AggregateSearchServiceImpl implements AggregateSearchService {


    @Resource
    private SearchStrategyFactory searchStrategyFactory;

    @Resource
    private SimpleSearchStrategyFactory simpleSearchStrategyFactory;

    @Value("${doctor.callWord.limit:50}")
    private Integer maxSearchNum;


    private Executor initializeSearchTaskExecutor() {
        //压测
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(8);
        executor.setMaxPoolSize(16);
        executor.setQueueCapacity(0);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("doc-aggSearch-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return TtlExecutors.getTtlExecutor(executor);
    }

    private final Executor searchTaskExecutor;

    public AggregateSearchServiceImpl() {
        this.searchTaskExecutor = initializeSearchTaskExecutor();
    }


    @Resource
    IDoctorService doctorService;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private IProductService productService;

    @Resource
    private AirPharmacySearchSortHandler airPharmacySearchSortHandler;

    @Resource
    private RecomFeginClient recomFeginClient;

    @Override
    public List<AggregateSearchResponse> aggSearch(AggregateSearchRequest aggregateSearchRequest) {
        Doctor doctor = doctorService.getDoctorByUcId(aggregateSearchRequest.getUcDoctorId());
        aggregateSearchRequest.setDoctorId(doctor.getId());
//        aggregateSearchRequest.setUcDoctorId(doctor.getUcUserId());
        //混搜
        if (Objects.isNull(aggregateSearchRequest.getMedicineType())) {
            aggregateSearchRequest.setIsAgg(true);
            return agg(aggregateSearchRequest);
        }
        //按照不同类型搜索走不同策略
        return strategySearch(aggregateSearchRequest);
    }

    @Override
    public List<SimpleAggregateSearchResponse> simpleSearch(SimpleProductSearchParam simpleProductSearchParam) {
        SimpleAggregateSearchRequest simpleAggregateSearchRequest = new SimpleAggregateSearchRequest();
        simpleAggregateSearchRequest.setKey(simpleProductSearchParam.getKey());
        simpleAggregateSearchRequest.setNum(maxSearchNum);
        simpleAggregateSearchRequest.setPage(simpleProductSearchParam.getPage());
        simpleAggregateSearchRequest.setSearchSource(simpleProductSearchParam.getSearchSource());

        // 搜索西药
        CompletableFuture<List<SimpleAggregateSearchResponse>> chineseMedicineFuture = getSimpleWesternMedicineFuture(simpleAggregateSearchRequest);

        // 搜索协定方
        CompletableFuture<List<SimpleAggregateSearchResponse>> agreementFuture = getSimpleAgreementFuture(simpleAggregateSearchRequest);

        // 等待所有任务完成并聚合结果
        List<SimpleAggregateSearchResponse> aggregateSearchResponseList = new ArrayList<>();
        CompletableFuture.allOf(
                        chineseMedicineFuture,
                        agreementFuture
                )
                .thenRun(() -> {
                    try {
                        // 获取各个任务的结果并合并到 aggregateSearchResponse 中
                        aggregateSearchResponseList.addAll(agreementFuture.get());
                        aggregateSearchResponseList.addAll(chineseMedicineFuture.get());
                    } catch (InterruptedException | ExecutionException e) {
                        log.error("聚合搜索任务结果时出错: ", e);
                        Thread.currentThread().interrupt();
                    }
                }).join();
        return aggregateSearchResponseList;
    }


    @Override
    public PageVO<ProductListInfoVO> addDrugSearch(AggregateSearchRequest aggregateSearchRequest) {
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        aggregateSearchRequest.setDoctorId(doctor.getId());
        aggregateSearchRequest.setUcDoctorId(doctor.getUcUserId());
        ProductSearchParam productSearchParam = new ProductSearchParam();
        productSearchParam.setDoctorId(aggregateSearchRequest.getDoctorId());
        productSearchParam.setPage(aggregateSearchRequest.getPage());
        productSearchParam.setNum(aggregateSearchRequest.getNum());
        productSearchParam.setKey(aggregateSearchRequest.getKey());
        productSearchParam.setIncludePackageInfo(true);
        if (Objects.isNull(aggregateSearchRequest.getMedicineType())) {
            //查询中西药和健康用品
            return aggChineseAndWesternAndHealthDrugPageResult(productSearchParam);
        }
        productSearchParam.setCategoryId(aggregateSearchRequest.getCategoryId());
        productSearchParam.setProductType(aggregateSearchRequest.getMedicineType());
        return productListInfoVOPageResult(productSearchParam);
    }

    private PageVO<ProductListInfoVO> aggChineseAndWesternAndHealthDrugPageResult(ProductSearchParam productSearchParam) {
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        CompletableFuture<List<ProductListInfoVO>> chineseAndWesternMedicineFuture = CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            ProductSearchParam chineseAndWesternProductSearchParam = new ProductSearchParam();
            BeanUtils.copyProperties(productSearchParam, chineseAndWesternProductSearchParam);
            chineseAndWesternProductSearchParam.setProductType(AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue());
            return productService.searchProductListV3(chineseAndWesternProductSearchParam);
        }, searchTaskExecutor);
        CompletableFuture<List<ProductListInfoVO>> healthMedicineFuture = CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            ProductSearchParam healthProductSearchParam = new ProductSearchParam();
            BeanUtils.copyProperties(productSearchParam, healthProductSearchParam);
            healthProductSearchParam.setProductType(AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue());
            return productService.searchProductListV3(healthProductSearchParam);
        }, searchTaskExecutor);

        List<ProductListInfoVO> result = new ArrayList<>();
        AtomicInteger totalCount = new AtomicInteger();
        CompletableFuture.allOf(chineseAndWesternMedicineFuture, healthMedicineFuture)
                .thenRun(() -> {
                    try {
                        // 获取各个任务的结果并合并到 result 中
                        result.addAll(chineseAndWesternMedicineFuture.get());
                        result.addAll(healthMedicineFuture.get());
                        totalCount.set(chineseAndWesternMedicineFuture.get().size() + healthMedicineFuture.get().size());
                    } catch (InterruptedException | ExecutionException e) {
                        log.error("添加药品入口聚合搜索任务结果时出错: ", e);
                        Thread.currentThread().interrupt();
                    }
                }).join();
        // 设置新的分页参数
        int pageSize = productSearchParam.getNum();
        int currPage = productSearchParam.getPage();
        int startIndex = (currPage - 1) * pageSize;
        if (startIndex >= totalCount.get()) {
            return PageVO.newBuilder()
                    .result(Collections.emptyList())
                    .totalCount(totalCount.get())
                    .pageNo(currPage)
                    .pageSize(pageSize)
                    .build();
        }
        int endIndex = Math.min(startIndex + pageSize, result.size());
        List<ProductListInfoVO> paginatedList = result.subList(startIndex, endIndex);
        return PageVO.newBuilder()
                .result(paginatedList)
                .totalCount(totalCount.get())
                .pageNo(currPage)
                .pageSize(pageSize)
                .build();
    }

    private PageVO<ProductListInfoVO> productListInfoVOPageResult(ProductSearchParam productSearchParam) {

        if (StrUtil.isNotBlank(productSearchParam.getKey())) {
            //查询诊断id列表
            Set<Long> listResult = recomFeignPlus.selectIdByDiagnosisName(productSearchParam.getKey());
            List<Integer> diagnoses = (listResult != null && CollUtil.isNotEmpty(listResult))
                    ? new ArrayList<>(listResult).stream().map(Long::intValue).collect(Collectors.toList())
                    : null;
            productSearchParam.setDiagnoses(diagnoses);
        }
        SimilarOrOtherMedicineResponse similarOrOtherMedicineResponse = productService.searchProductListV2(productSearchParam);
        if (AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue().equals(productSearchParam.getProductType())) {
            return similarOrOtherMedicineResponse.getOtherMedicine();
        } else if (AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue().equals(productSearchParam.getProductType())) {
            return similarOrOtherMedicineResponse.getOtherMedicine();
        }
        return new PageVO<>();
    }

    private List<AggregateSearchResponse> strategySearch(AggregateSearchRequest aggregateSearchRequest) {
        SearchStrategy strategy = searchStrategyFactory.getStrategy(aggregateSearchRequest.getMedicineType());
        return strategy.search(aggregateSearchRequest);
    }

    private List<SimpleAggregateSearchResponse> strategySimpleSearch(SimpleAggregateSearchRequest simpleAggregateSearchRequest) {
        SimpleSearchStrategy strategy = simpleSearchStrategyFactory.getStrategy(simpleAggregateSearchRequest.getMedicineType());
        return strategy.search(simpleAggregateSearchRequest);
    }

    /**
     * 混搜
     *
     * @param aggregateSearchRequest
     * @return
     */
    private List<AggregateSearchResponse> agg(AggregateSearchRequest aggregateSearchRequest) {
        List<AggregateSearchResponse> aggregateSearchResponseList = new ArrayList<>();
        // 判断排序类型
        Integer searchTypeByKeyAndAirPharmacy = recomFeginClient.getSearchTypeByKeyAndAirPharmacy(aggregateSearchRequest.getKey());
        aggregateSearchRequest.setSearchType(searchTypeByKeyAndAirPharmacy);
        // 定义各个搜索任务
        //中西药
        CompletableFuture<List<AggregateSearchResponse>> chineseMedicineFuture = getChineseMedicineFuture(aggregateSearchRequest);

        //健康药品
        CompletableFuture<List<AggregateSearchResponse>> healthDrugFuture = getHealthDrugFuture(aggregateSearchRequest);

        //协定方
        CompletableFuture<List<AggregateSearchResponse>> agreementFuture = getAgreementFuture(aggregateSearchRequest);

        //推荐处方
        CompletableFuture<List<AggregateSearchResponse>> platformRecommendedPrescriptionFuture = getPlatformRecommendedPrescriptionFuture(aggregateSearchRequest);

        //常用方
        CompletableFuture<List<AggregateSearchResponse>> commonWesternPrescriptionFuture = getWesternOrChinesePrescriptionFuture(aggregateSearchRequest);

        // 推荐方
        CompletableFuture<List<AggregateSearchResponse>> combinationPrescriptionFuture = getCombinationPrescriptionFuture(aggregateSearchRequest);

        // 等待所有任务完成并聚合结果
        CompletableFuture.allOf(
                        chineseMedicineFuture,
                        healthDrugFuture,
                        agreementFuture,
                        platformRecommendedPrescriptionFuture,
                        commonWesternPrescriptionFuture,
                        combinationPrescriptionFuture
                )
                .thenRun(() -> {
                    try {
                        // 获取各个任务的结果并合并到 aggregateSearchResponse 中
                        aggregateSearchResponseList.addAll(chineseMedicineFuture.get());
                        aggregateSearchResponseList.addAll(healthDrugFuture.get());
                        aggregateSearchResponseList.addAll(agreementFuture.get());
                        aggregateSearchResponseList.addAll(platformRecommendedPrescriptionFuture.get());
                        aggregateSearchResponseList.addAll(commonWesternPrescriptionFuture.get());
                        aggregateSearchResponseList.addAll(combinationPrescriptionFuture.get());
                    } catch (InterruptedException | ExecutionException e) {
                        log.error("聚合搜索任务结果时出错: ", e);
                        Thread.currentThread().interrupt();
                    }
                }).join();
        return aggregateSearchResponseList.stream().sorted(Comparator.comparing(AggregateSearchResponse::getSort).reversed()).collect(Collectors.toList());
    }

    private CompletableFuture<List<AggregateSearchResponse>> getCombinationPrescriptionFuture(AggregateSearchRequest aggregateSearchRequest) {
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        return CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            // 调用推荐方搜索服务
            AggregateSearchRequest aggregateSearchStrategy = new AggregateSearchRequest();
            BeanUtil.copyProperties(aggregateSearchRequest, aggregateSearchStrategy);
            aggregateSearchStrategy.setSort(airPharmacySearchSortHandler.getPriority(aggregateSearchRequest.getSearchType(), AirPharmacyMedicineTypeEnum.COMBINATION_PRESCRIPTION.getValue()));
            aggregateSearchStrategy.setMedicineType(AirPharmacyMedicineTypeEnum.COMBINATION_PRESCRIPTION.getValue());
            return strategySearch(aggregateSearchStrategy);
        }, searchTaskExecutor).exceptionally(ex -> {
            log.error("推荐方搜索接口异常: ", ex);
            AggregateSearchResponse emptyAggregateSearchResponse = new AggregateSearchResponse();
            emptyAggregateSearchResponse.setSort(0);
            emptyAggregateSearchResponse.setCombinationPrescription(new PageResult<>());
            emptyAggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.COMBINATION_PRESCRIPTION.getValue());
            List<AggregateSearchResponse> aggregateSearchResponses = new ArrayList<>();
            aggregateSearchResponses.add(emptyAggregateSearchResponse);
            return aggregateSearchResponses;
        });
    }

    private CompletableFuture<List<AggregateSearchResponse>> getWesternOrChinesePrescriptionFuture(AggregateSearchRequest aggregateSearchRequest) {
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        return CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            // 调用常用西药/常用中药合并搜索服务
            AggregateSearchRequest aggregateSearchStrategy = new AggregateSearchRequest();
            BeanUtil.copyProperties(aggregateSearchRequest, aggregateSearchStrategy);
            aggregateSearchStrategy.setSort(airPharmacySearchSortHandler.getPriority(aggregateSearchRequest.getSearchType(), AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue()));
            aggregateSearchStrategy.setMedicineType(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue());
            aggregateSearchStrategy.setCommonPrescriptionType(AggregateSearchConstants.COMMON_PRESCRIPTION_TYPE_COMMON);
            if (AggSearchSourceEnum.ADD_MEDICINE_SEARCH.getCode().equals(aggregateSearchRequest.getSearchSource())) {
                // 添加药品搜索入口进入，不能展示常用中药方
                aggregateSearchStrategy.setCategoryId((long) AggregateSearchConstants.CATEGORY_COMMON_CHINESE_MEDICINE);
            } else {
                aggregateSearchStrategy.setCategoryId((long) AggregateSearchConstants.CATEGORY_COMMON_WESTERN_MEDICINE);
            }
            return strategySearch(aggregateSearchStrategy);
        }, searchTaskExecutor).exceptionally(ex -> {
            log.error("常用西药搜索接口异常: ", ex);
            AggregateSearchResponse emptyAggregateSearchResponse = new AggregateSearchResponse();
            emptyAggregateSearchResponse.setSort(0);
            emptyAggregateSearchResponse.setCommonPrescription(new CommonPrescriptionVO());
            emptyAggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue());
            List<AggregateSearchResponse> aggregateSearchResponses = new ArrayList<>();
            aggregateSearchResponses.add(emptyAggregateSearchResponse);
            return aggregateSearchResponses;
        });
    }

    private CompletableFuture<List<AggregateSearchResponse>> getPlatformRecommendedPrescriptionFuture(AggregateSearchRequest aggregateSearchRequest) {
        // 目前去除推荐处方模块，换成推荐方模块（通过tab页面控制）
        if (AggSearchSourceEnum.ADD_MEDICINE_SEARCH.getCode().equals(aggregateSearchRequest.getSearchSource())) {
            return CompletableFuture.completedFuture(new ArrayList<>());
        }
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        return CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            // 调用平台推荐处方搜索服务
            AggregateSearchRequest aggregateSearchStrategy = new AggregateSearchRequest();
            BeanUtil.copyProperties(aggregateSearchRequest, aggregateSearchStrategy);
            aggregateSearchStrategy.setSort(airPharmacySearchSortHandler.getPriority(aggregateSearchRequest.getSearchType(), AirPharmacyMedicineTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()));
            aggregateSearchStrategy.setMedicineType(AirPharmacyMedicineTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
            aggregateSearchStrategy.setRecommendedPrescriptionType(AggregateSearchConstants.PLATFORM_RECOMMENDED_PRESCRIPTION);
            return strategySearch(aggregateSearchStrategy);
        }, searchTaskExecutor).exceptionally(ex -> {
            log.error("推荐处方搜索接口异常: ", ex);
            AggregateSearchResponse emptyAggregateSearchResponse = new AggregateSearchResponse();
            emptyAggregateSearchResponse.setSort(0);
            emptyAggregateSearchResponse.setRecommendedPrescription(new PageVO<>());
            emptyAggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
            List<AggregateSearchResponse> aggregateSearchResponses = new ArrayList<>();
            aggregateSearchResponses.add(emptyAggregateSearchResponse);
            return aggregateSearchResponses;
        });
    }

    private CompletableFuture<List<SimpleAggregateSearchResponse>> getSimpleAgreementFuture(SimpleAggregateSearchRequest request) {
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        return CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            // 调用协定方搜索服务
            SimpleAggregateSearchRequest simpleAggregateSearchRequest = new SimpleAggregateSearchRequest();
            BeanUtil.copyProperties(request, simpleAggregateSearchRequest);
            simpleAggregateSearchRequest.setMedicineType(AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
            return strategySimpleSearch(simpleAggregateSearchRequest);

        }, searchTaskExecutor).exceptionally(ex -> {
            log.error("simpleCallWord 协定方搜索接口异常: ", ex);
            return buildEmptyResult(AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION);
        });
    }

    private CompletableFuture<List<AggregateSearchResponse>> getAgreementFuture(AggregateSearchRequest aggregateSearchRequest) {
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        return CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            // 调用协定方搜索服务
            AggregateSearchRequest aggregateSearchStrategy = new AggregateSearchRequest();
            BeanUtil.copyProperties(aggregateSearchRequest, aggregateSearchStrategy);
            aggregateSearchStrategy.setSort(airPharmacySearchSortHandler.getPriority(aggregateSearchRequest.getSearchType(), AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue()));
            aggregateSearchStrategy.setMedicineType(AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
            return strategySearch(aggregateSearchStrategy);
        }, searchTaskExecutor).exceptionally(ex -> {
            log.error("协定方搜索接口异常: ", ex);
            AggregateSearchResponse emptyAggregateSearchResponse = new AggregateSearchResponse();
            emptyAggregateSearchResponse.setSort(0);
            emptyAggregateSearchResponse.setProtocolPrescription(new PageVO<>());
            emptyAggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
            List<AggregateSearchResponse> aggregateSearchResponses = new ArrayList<>();
            aggregateSearchResponses.add(emptyAggregateSearchResponse);
            return aggregateSearchResponses;
        });
    }

    private CompletableFuture<List<AggregateSearchResponse>> getHealthDrugFuture(AggregateSearchRequest aggregateSearchRequest) {
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        return CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            // 调用健康药品搜索服务
            AggregateSearchRequest aggregateSearchStrategy = new AggregateSearchRequest();
            BeanUtil.copyProperties(aggregateSearchRequest, aggregateSearchStrategy);
            aggregateSearchStrategy.setSort(airPharmacySearchSortHandler.getPriority(aggregateSearchRequest.getSearchType(), AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue()));
            aggregateSearchStrategy.setMedicineType(AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue());
            return strategySearch(aggregateSearchStrategy);
        }, searchTaskExecutor).exceptionally(ex -> {
            log.error("健康药品搜索接口异常: ", ex);
            AggregateSearchResponse emptyAggregateSearchResponse = new AggregateSearchResponse();
            emptyAggregateSearchResponse.setSort(0);
            emptyAggregateSearchResponse.setHealthMedicine(new PageVO<>());
            emptyAggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue());
            List<AggregateSearchResponse> aggregateSearchResponses = new ArrayList<>();
            aggregateSearchResponses.add(emptyAggregateSearchResponse);
            return aggregateSearchResponses;
        });
    }

    private CompletableFuture<List<SimpleAggregateSearchResponse>> getSimpleWesternMedicineFuture(SimpleAggregateSearchRequest request) {

        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        return CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            // 调用协定方搜索服务
            SimpleAggregateSearchRequest simpleAggregateSearchRequest = new SimpleAggregateSearchRequest();
            BeanUtil.copyProperties(request, simpleAggregateSearchRequest);
            simpleAggregateSearchRequest.setMedicineType(AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue());
            return strategySimpleSearch(simpleAggregateSearchRequest);

        }, searchTaskExecutor).exceptionally(ex -> {
            log.error("simpleCallWord 中西药搜索接口异常: ", ex);
            return buildEmptyResult(AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE);
        });
    }

    private static List<SimpleAggregateSearchResponse> buildEmptyResult(AirPharmacyMedicineTypeEnum chineseAndWesternMedicine) {
        SimpleAggregateSearchResponse emptyAggregateSearchResponse = new SimpleAggregateSearchResponse();
        emptyAggregateSearchResponse.setProtocolPrescription(new PageVO<>());
        emptyAggregateSearchResponse.setMedicineType(chineseAndWesternMedicine.getValue());
        List<SimpleAggregateSearchResponse> aggregateSearchResponses = new ArrayList<>();
        aggregateSearchResponses.add(emptyAggregateSearchResponse);
        return aggregateSearchResponses;
    }

    private CompletableFuture<List<AggregateSearchResponse>> getChineseMedicineFuture(AggregateSearchRequest aggregateSearchRequest) {
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        return CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(attributes);
            // 调用中西药搜索服务
            AggregateSearchRequest aggregateSearchStrategy = new AggregateSearchRequest();
            BeanUtil.copyProperties(aggregateSearchRequest, aggregateSearchStrategy);
            aggregateSearchStrategy.setSort(airPharmacySearchSortHandler.getPriority(aggregateSearchRequest.getSearchType(), AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue()));
            aggregateSearchStrategy.setMedicineType(AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue());
            return strategySearch(aggregateSearchStrategy);
        }, searchTaskExecutor).exceptionally(ex -> {
            log.error("中西药搜索接口异常: ", ex);
            AggregateSearchResponse emptyAggregateSearchResponse = new AggregateSearchResponse();
            emptyAggregateSearchResponse.setSort(0);
            emptyAggregateSearchResponse.setWesternMedicine(new PageVO<>());
            emptyAggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue());
            List<AggregateSearchResponse> aggregateSearchResponses = new ArrayList<>();
            aggregateSearchResponses.add(emptyAggregateSearchResponse);
            return aggregateSearchResponses;
        });
    }

    @Override
    public List<CallWordVO> getCallWordList(ProductSearchParam productSearch) {
        AggregateSearchRequest aggregateSearchRequest = new AggregateSearchRequest();
        aggregateSearchRequest.setKey(productSearch.getKey());
        aggregateSearchRequest.setNum(maxSearchNum);
        aggregateSearchRequest.setPage(productSearch.getPage());
        aggregateSearchRequest.setSearchSource(productSearch.getSearchSource());
        aggregateSearchRequest.setCurrentRoleId(productSearch.getCurrentRoleId());
        List<AggregateSearchResponse> aggregateSearchResponseList;
        if (Objects.isNull(productSearch.getProductType())) {
            Doctor doctor = doctorService.getDoctorByUcId(productSearch.getUcDoctorId());
            aggregateSearchRequest.setDoctorId(doctor.getId());
            aggregateSearchRequest.setUcDoctorId(doctor.getUcUserId());
            //简略搜索推荐处方
            aggregateSearchRequest.setRecommendedPrescriptionSearchType(1);
            aggregateSearchResponseList = agg(aggregateSearchRequest);
        } else {
            aggregateSearchRequest.setMedicineType(productSearch.getProductType());
            //推荐处方和常用方需要额外查询参数
            if (AirPharmacyMedicineTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(productSearch.getProductType())) {
                //简略搜索推荐处方
                aggregateSearchRequest.setRecommendedPrescriptionSearchType(1);
                aggregateSearchRequest.setRecommendedPrescriptionType(AggregateSearchConstants.PLATFORM_RECOMMENDED_PRESCRIPTION);
            }
            if (AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue().equals(productSearch.getProductType())) {
                aggregateSearchRequest.setCommonPrescriptionType(AggregateSearchConstants.COMMON_PRESCRIPTION_TYPE_COMMON);
                aggregateSearchRequest.setCategoryId((long) AggregateSearchConstants.CATEGORY_COMMON_WESTERN_MEDICINE);
            }
            if (Objects.isNull(aggregateSearchRequest.getUcDoctorId()) && Objects.nonNull(productSearch.getUcDoctorId())) {
                aggregateSearchRequest.setUcDoctorId(productSearch.getUcDoctorId());
            }
            aggregateSearchRequest.setRecommendedPrescriptionType(1);
            aggregateSearchResponseList = aggSearch(aggregateSearchRequest);
        }
        List<CallWordVO> callWordVOS = new ArrayList<>();
        aggregateSearchResponseList.forEach(aggregateSearchResponse -> {
            //中西药联想词
            if (Objects.nonNull(aggregateSearchResponse.getWesternMedicine())
                    && CollUtil.isNotEmpty(aggregateSearchResponse.getWesternMedicine().getResult())) {
                aggregateSearchResponse.getWesternMedicine().getResult().forEach(productListInfoVO -> {
                    CallWordVO callWordVO = new CallWordVO();
                    callWordVO.setName(productListInfoVO.getSkuName());
                    callWordVO.setCommonName(productListInfoVO.getSkuName());
                    callWordVOS.add(callWordVO);
                });
            }
            //健康药联想词
            if (Objects.nonNull(aggregateSearchResponse.getHealthMedicine())
                    && CollUtil.isNotEmpty(aggregateSearchResponse.getHealthMedicine().getResult())) {
                aggregateSearchResponse.getHealthMedicine().getResult().forEach(productListInfoVO -> {
                    CallWordVO callWordVO = new CallWordVO();
                    callWordVO.setName(productListInfoVO.getSkuName());
                    callWordVO.setCommonName(productListInfoVO.getSkuName());
                    callWordVOS.add(callWordVO);
                });
            }
            //协定方联想词
            if (Objects.nonNull(aggregateSearchResponse.getProtocolPrescription())
                    && CollUtil.isNotEmpty(aggregateSearchResponse.getProtocolPrescription().getResult())) {
                aggregateSearchResponse.getProtocolPrescription().getResult().forEach(prescriptionVO -> {
                    CallWordVO callWordVO = new CallWordVO();
                    callWordVO.setName(prescriptionVO.getPrescriptionName());
                    callWordVO.setCommonName(prescriptionVO.getPrescriptionName());
                    callWordVOS.add(callWordVO);
                });
            }
            //推荐处方联想词
            if (Objects.nonNull(aggregateSearchResponse.getRecommendedPrescription())
                    && CollUtil.isNotEmpty(aggregateSearchResponse.getRecommendedPrescription().getResult())) {
                aggregateSearchResponse.getRecommendedPrescription().getResult().forEach(recommend -> {
                    CallWordVO callWordVO = new CallWordVO();
                    callWordVO.setName(recommend.getName());
                    callWordVO.setCommonName(recommend.getName());
                    callWordVOS.add(callWordVO);
                });
            }
            //推荐方
            if (Objects.nonNull(aggregateSearchResponse.getCombinationPrescription())
                    && CollUtil.isNotEmpty(aggregateSearchResponse.getCombinationPrescription().getList())) {
                aggregateSearchResponse.getCombinationPrescription().getList().forEach(recommend -> {
                    CallWordVO callWordVO = new CallWordVO();
                    callWordVO.setName(recommend.getBusinessName());
                    callWordVO.setCommonName(recommend.getBusinessName());
                    callWordVOS.add(callWordVO);
                });
            }
            //常用方联想词
            if (Objects.nonNull(aggregateSearchResponse.getCommonPrescription())
                    && (Objects.nonNull(aggregateSearchResponse.getCommonPrescription().getWesternOrChinesePrescription()))
                    && CollUtil.isNotEmpty(aggregateSearchResponse.getCommonPrescription().getWesternOrChinesePrescription().getList())) {
                aggregateSearchResponse.getCommonPrescription().getWesternOrChinesePrescription().getList().forEach(commonWesternOrChinesePrescription -> {
                    CallWordVO callWordVO = new CallWordVO();
                    callWordVO.setName(commonWesternOrChinesePrescription.getName());
                    callWordVO.setCommonName(commonWesternOrChinesePrescription.getName());
                    callWordVOS.add(callWordVO);
                });
            }
        });
        return callWordVOS.stream().limit(maxSearchNum).collect(Collectors.toList());
    }

    @Override
    public List<SimpleCallWordResponse> getSimpleCallWordList(SimpleProductSearchParam simpleProductSearchParam) {
        log.info("获取商品提示词各端通用 getSimpleCallWordList :{}, role={}, userId={}", simpleProductSearchParam, AccountTypeEnum.getDescriptionByValue(UserUtil.getRole()), UserUtil.getUserId());
        if (Objects.isNull(simpleProductSearchParam) || StrUtil.isBlank(simpleProductSearchParam.getKey())) {
            return Lists.newArrayList();
        }

        // 搜索操作
        List<SimpleAggregateSearchResponse> aggregateSearchResponseList = simpleSearch(simpleProductSearchParam);

        // 组装结果
        return buildSimpleSearchResponse(aggregateSearchResponseList);
    }

    private List<SimpleCallWordResponse> buildSimpleSearchResponse(List<SimpleAggregateSearchResponse> aggregateSearchResponseList) {
        List<SimpleCallWordResponse> callWordVOS = new ArrayList<>();
        aggregateSearchResponseList.forEach(aggregateSearchResponse -> {
            //协定方联想词
            if (Objects.nonNull(aggregateSearchResponse.getProtocolPrescription())
                    && CollUtil.isNotEmpty(aggregateSearchResponse.getProtocolPrescription().getResult())) {
                aggregateSearchResponse.getProtocolPrescription().getResult().forEach(prescriptionVO -> {
                    SimpleCallWordResponse callWordVO = new SimpleCallWordResponse();
                    callWordVO.setName(prescriptionVO.getPrescriptionName());
                    callWordVO.setCommonName(prescriptionVO.getPrescriptionName());
                    callWordVO.setSkuId(prescriptionVO.getId());
                    callWordVO.setSkuCode(prescriptionVO.getPrescriptionSn());
                    callWordVOS.add(callWordVO);
                });
            }

            //中西药联想词
            if (Objects.nonNull(aggregateSearchResponse.getWesternMedicine())
                    && CollUtil.isNotEmpty(aggregateSearchResponse.getWesternMedicine().getResult())) {
                aggregateSearchResponse.getWesternMedicine().getResult().forEach(productListInfoVO -> {
                    SimpleCallWordResponse callWordVO = new SimpleCallWordResponse();
                    callWordVO.setName(productListInfoVO.getSkuName());
                    callWordVO.setCommonName(productListInfoVO.getSkuName());
                    callWordVO.setSkuId(productListInfoVO.getSkuId());
                    callWordVO.setSkuCode(productListInfoVO.getSkuCode());
                    callWordVOS.add(callWordVO);
                });
            }
        });
        return callWordVOS.stream().limit(maxSearchNum).collect(Collectors.toList());
    }

    /**
     * 患者端-意向用药搜索
     *
     * @param intentionalDrugSearchRequest
     * @author liuqiuyi
     * @date 2025/12/24 15:09
     */
    @Override
    public List<IntentionalDrugSearchResponse> intentionalDrugSearch(IntentionalDrugSearchRequest intentionalDrugSearchRequest) {
        log.info("根据关键字搜索药品或协定方,参数为:{}", JSONUtil.toJsonStr(intentionalDrugSearchRequest));
        // 1.获取医生 id
        Doctor doctor = doctorService.getDoctorByUcId(intentionalDrugSearchRequest.getUcDoctorId());
        // 2.参照之前的代码,组装查询参数
        AggregateSearchRequest aggregateSearchRequest = new AggregateSearchRequest();
        aggregateSearchRequest.setUcDoctorId(intentionalDrugSearchRequest.getUcDoctorId());
        aggregateSearchRequest.setDoctorId(doctor.getId());
        aggregateSearchRequest.setCurrentRoleId(AccountTypeEnum.DOCTOR.getValue());
        aggregateSearchRequest.setSearchSource(0);
        aggregateSearchRequest.setKey(intentionalDrugSearchRequest.getSearchKey());
        aggregateSearchRequest.setPage(intentionalDrugSearchRequest.getPageNo());
        aggregateSearchRequest.setNum(intentionalDrugSearchRequest.getPageSize());
        aggregateSearchRequest.setIsAgg(true);
        List<AggregateSearchResponse> aggResponseList = agg(aggregateSearchRequest);
        if (CollectionUtil.isEmpty(aggResponseList)) {
            return Lists.newArrayList();
        }
        // 3.组装结果
        List<IntentionalDrugSearchResponse> resultList = new ArrayList<>();
        aggResponseList.forEach(aggregateSearchResponse -> {
            if (Objects.nonNull(aggregateSearchResponse.getWesternMedicine()) && CollectionUtil.isNotEmpty(aggregateSearchResponse.getWesternMedicine().getResult())) {
                aggregateSearchResponse.getWesternMedicine().getResult().forEach(productListInfoVO -> {
                    IntentionalDrugSearchResponse intentionalDrugSearchResponse = IntentionalDrugSearchResponse.builder()
                            .skuCode(productListInfoVO.getSkuCode())
                            .skuName(productListInfoVO.getSkuName())
                            .build();
                    resultList.add(intentionalDrugSearchResponse);
                });
            }
            if (Objects.nonNull(aggregateSearchResponse.getHealthMedicine()) && CollectionUtil.isNotEmpty(aggregateSearchResponse.getHealthMedicine().getResult())) {
                aggregateSearchResponse.getHealthMedicine().getResult().forEach(productListInfoVO -> {
                    IntentionalDrugSearchResponse intentionalDrugSearchResponse = IntentionalDrugSearchResponse.builder()
                            .skuCode(productListInfoVO.getSkuCode())
                            .skuName(productListInfoVO.getSkuName())
                            .build();
                    resultList.add(intentionalDrugSearchResponse);
                });
            }
            if (Objects.nonNull(aggregateSearchResponse.getProtocolPrescription()) && CollectionUtil.isNotEmpty(aggregateSearchResponse.getProtocolPrescription().getResult())) {
                aggregateSearchResponse.getProtocolPrescription().getResult().forEach(protocolPrescriptionVO -> {
                    IntentionalDrugSearchResponse intentionalDrugSearchResponse = IntentionalDrugSearchResponse.builder()
                            .skuCode(protocolPrescriptionVO.getPrescriptionSn())
                            .skuName(protocolPrescriptionVO.getPrescriptionName())
                            .build();
                    resultList.add(intentionalDrugSearchResponse);
                });
            }
        });
        return resultList;
    }
}

