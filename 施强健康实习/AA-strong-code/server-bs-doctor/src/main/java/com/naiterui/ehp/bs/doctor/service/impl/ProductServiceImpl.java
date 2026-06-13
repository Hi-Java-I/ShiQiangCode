package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.org.base.util.RequestContextHolderUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.request.DiagnosticDrugQueryReq;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.product.model.dto.product.CallWordVO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.ProductDetailInfoVO;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.drstrong.health.product.model.dto.sku.RecommendSkuInfoVO;
import com.drstrong.health.product.model.entity.sku.StoreSkuInfoEntity;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.request.product.SearchProductListRequest;
import com.drstrong.health.product.model.response.category.v4.FrontCategoryVO;
import com.drstrong.health.product.model.response.store.StoreSkuInfoVOResponse;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.b2c.ProductBoxBO;
import com.naiterui.ehp.bp.bo.b2c.ProductInventoryBO;
import com.naiterui.ehp.bp.bo.b2c.SkuStatusBO;
import com.naiterui.ehp.bp.bo.b2c.param.InventoryParamBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorCityInfo;
import com.naiterui.ehp.bp.bo.doctor.product.ProductDetailBO;
import com.naiterui.ehp.bp.bo.doctor.product.ProductSearchParamBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.MedicationBox;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.emoji.EmojiUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IDoctorRecordRelationDao;
import com.naiterui.ehp.bs.doctor.dao.IMedicationBoxDao;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.IB2cFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.ICmsFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.RecomFeignPlus;
import com.naiterui.ehp.bs.doctor.remote.pro.DoctorFacadePlus;
import com.naiterui.ehp.bs.doctor.remote.pro.ProductRemoteService;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.SimilarOrOtherMedicineResponse;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IMedicationBoxService;
import com.naiterui.ehp.bs.doctor.service.IProductService;
import com.naiterui.ehp.bs.doctor.service.product.ProductBusinessService;
import com.naiterui.ehp.bs.doctor.service.search.AggregateSearchService;
import com.naiterui.ehp.bs.doctor.utils.VersionUtil;
import com.naiterui.ehp.bs.doctor.vo.medication.MedicatioInventorySaleVO;
import com.naiterui.ehp.bs.doctor.vo.param.MedicineInventoryParam;
import com.naiterui.ehp.bs.doctor.vo.param.ProductSearchParam;
import com.naiterui.ehp.bs.doctor.vo.product.CategoryVO;
import com.naiterui.ehp.bs.doctor.vo.product.CueWordVO;
import com.naiterui.ehp.bs.doctor.vo.product.ProductDetailVO;
import com.naiterui.ehp.bs.doctor.vo.product.ProductInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author fwd
 */
@Service
@Slf4j
public class ProductServiceImpl implements IProductService {

    /**
     * 商品类型：药品
     */
    private static final Integer PRODUCT_TYPE_MEDICINE = 1;

    /**
     * 商品类型：健康商品（保健品等）
     */
    private static final Integer PRODUCT_TYPE_HEALTH = 2;

    @Autowired
    private IDoctorRecordRelationDao doctorRecordRelationDao;

    @Autowired
    private IMedicationBoxDao medicationBoxDao;

    @Autowired
    private IB2cFeignClient b2cFeignClient;

    @Autowired
    private ICmsFeignClient cmsFeignClient;

    @Resource
    private ProductBusinessService productBusinessService;

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private ProductRemoteService productRemoteService;

    @Resource
    private IMedicationBoxService medicationBoxService;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Value("${doctor.category.old.version:4.6.6}")
    private String oldVersion;

    @Resource
    private AggregateSearchService aggregateSearchService;

    @Value("${doctor.category.type.priority:1,7,8,4}")
    private String categoryTypePriority;

    @Value("${efficient.care.enable:false}")
    private Boolean efficientCare;

    @Value("${doctor.category.old.version:4.7.3}")
    private String oldVersionStr;

    @Value("#{${doctor.category.source.map}}")
    private Map<String, List<String>> categorySourceMap;

    /**
     * 返回商品类型
     */
    private static Integer getProductType(Integer productType) {
        //默认是药品
        return productType != null ? productType : PRODUCT_TYPE_MEDICINE;
    }

    /**
     * 获取顶级分类ID
     *
     * @param productType  商品类型：1或不传-中西药品，2-健康商品（保健品等）
     * @param isNewVersion 是否为新版本
     */
    private static Long getTopCategoryId(Integer productType, boolean isNewVersion) {
        if (isNewVersion) {
            return PRODUCT_TYPE_HEALTH.equals(getProductType(productType)) ? -2L : 0L;
        }
        return -1L;
    }

    @Override
    public List<CategoryVO> getCategoryInfo(Integer productType, boolean isNewVersion) {
        Long topCategoryId = getTopCategoryId(productType, isNewVersion);
        List<CategoryVO> categoryList = b2cFeignClient.getCategoryList(topCategoryId);
        if (categoryList != null) {
            return categoryList;
        }
        return new ArrayList<>();
    }

    @Override
    public List<FrontCategoryVO> getCategoryList(Long frontCategoryId, Integer productType, Long doctorId, Long patientId) {
        Integer agencyId = getAgencyId(doctorId, patientId);
        if (Objects.isNull(agencyId)) {
            log.warn("该医生未备案未查询到agencyId信息,默认归桐庐,doctorId:{}", doctorId);
            agencyId = AgencyContant.TONGLU_AGENCY.intValue();
        }
        List<FrontCategoryVO> frontCategoryVOList = productRemoteService.getCategoryList(frontCategoryId, agencyId.longValue(), productType);
        return sortCategories(frontCategoryVOList);
    }

    @Override
    public List<FrontCategoryVO> getCategoryListV2(Long frontCategoryId, Integer productType, Long doctorId, Long patientId, Integer source) {
        Integer agencyId = getAgencyId(doctorId, patientId);
        if (Objects.isNull(agencyId)) {
            log.warn("getCategoryListV2 该医生未备案未查询到agencyId信息,默认归桐庐,doctorId:{}", doctorId);
            agencyId = AgencyContant.TONGLU_AGENCY.intValue();
        }
        List<FrontCategoryVO> frontCategoryVOList = productRemoteService.getCategoryListV2(frontCategoryId, agencyId.longValue(), productType);
        //AirPharmacyMedicineTypeEnum中常用方不存在前台配置中，需要构建FrontCategoryVO
        if (CollUtil.isNotEmpty(frontCategoryVOList) && Objects.isNull(frontCategoryId)) {
            List<String> sortOrder = categorySourceMap.get(String.valueOf(source));
            if (CollUtil.isEmpty(sortOrder)) {
                log.warn("未找到 source 对应的排序规则，使用默认顺序, source:{}", source);
                return frontCategoryVOList;
            }
            List<Integer> sortOrderInt = Arrays.stream(sortOrder.get(0).split(",")).map(Integer::parseInt).collect(Collectors.toList());
            //构建常用方
            FrontCategoryVO categoryVO = FrontCategoryVO.builder()
                    .categoryType(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue())
                    .name(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getDescription())
                    .level(0)
                    .build();
            frontCategoryVOList.add(categoryVO);
            List<FrontCategoryVO> filteredList = frontCategoryVOList.stream()
                    .filter(vo -> sortOrderInt.contains(vo.getCategoryType()))
                    .collect(Collectors.toList());
            sortCategoriesV2(sortOrderInt, filteredList);
            return filteredList;
        }
        return frontCategoryVOList;
    }

    private void sortCategoriesV2(List<Integer> sortOrder, List<FrontCategoryVO> frontCategoryVOList) {
        Map<Integer, Integer> orderMap = new HashMap<>();
        for (int i = 0; i < sortOrder.size(); i++) {
            orderMap.put(sortOrder.get(i), i);
        }

        //记录原始顺序（用于处理未出现在排序规则中的元素）
        Map<FrontCategoryVO, Integer> originalIndexMap = new HashMap<>();
        for (int i = 0; i < frontCategoryVOList.size(); i++) {
            originalIndexMap.put(frontCategoryVOList.get(i), i);
        }

        //自定义排序逻辑
        frontCategoryVOList.sort((vo1, vo2) -> {
            Integer type1 = vo1.getCategoryType();
            Integer type2 = vo2.getCategoryType();

            // 获取排序索引（若未定义则排在最后）
            int order1 = orderMap.getOrDefault(type1, sortOrder.size());
            int order2 = orderMap.getOrDefault(type2, sortOrder.size());

            // 优先级：先按排序规则，再按原始顺序
            if (order1 != order2) {
                return Integer.compare(order1, order2);
            } else {
                return originalIndexMap.get(vo1) - originalIndexMap.get(vo2);
            }
        });
    }

    /**
     * 根据配置字符串进行排序
     *
     * @param frontCategoryVOList
     * @return
     */
    public List<FrontCategoryVO> sortCategories(List<FrontCategoryVO> frontCategoryVOList) {
        // 将配置字符串转为一个列表
        List<Integer> priorityList = Arrays.stream(categoryTypePriority.split(","))
                .map(Integer::parseInt)
                .collect(Collectors.toList());

        // 排序：根据配置中的优先级来排序
        frontCategoryVOList.sort((c1, c2) -> {
            int priority1 = priorityList.indexOf(c1.getCategoryType());
            int priority2 = priorityList.indexOf(c2.getCategoryType());

            // 如果没有找到，默认排到最后
            if (priority1 == -1) priority1 = Integer.MAX_VALUE;
            if (priority2 == -1) priority2 = Integer.MAX_VALUE;

            return Integer.compare(priority1, priority2);
        });

        return frontCategoryVOList;
    }

    @Override
    public List<CueWordVO> getCueWord(Long doctorId, Long patientId, String key, Integer productType) throws BusinessException {
        List<CueWordVO> cueWords = new ArrayList<>();
        if (StringUtils.isBlank(key) || EmojiUtil.containsEmoji(key)) {
            return cueWords;
        }
        String transferedKey = EmojiUtil.transferredMeaning(key);
        Integer agencyId = getAgencyId(doctorId, patientId);
        Integer productTypeValue = getProductType(productType);
        // 先从内部药品中查询是否有提示词
        List<CueWordVO> productCueWord = b2cFeignClient.getCueWordNewByAgencyId(transferedKey.toLowerCase(),
                agencyId, productTypeValue);
        if (CollectionUtils.isEmpty(productCueWord) && PRODUCT_TYPE_MEDICINE.equals(productTypeValue)) {
            // 没有则查找关联药品提示词
            productCueWord = b2cFeignClient.getRelatedCueWord(transferedKey, agencyId);
        }
        return CollectionUtils.isEmpty(productCueWord) ? cueWords : productCueWord;
    }

    /**
     * 获取商品提示词
     *
     * @param productSearch
     * @return
     * @throws BusinessException
     */
    @Override
    public List<CallWordVO> getCallWordList(ProductSearchParam productSearch) throws BusinessException {
        List<CallWordVO> cueWords = Lists.newArrayList();
        if (Objects.isNull(productSearch) || StringUtils.isBlank(productSearch.getKey()) || EmojiUtil.containsEmoji(productSearch.getKey())) {
            return cueWords;
        }
        Integer agencyId = getAgencyId(productSearch.getDoctorId(), productSearch.getPatientId());
        if (Objects.isNull(agencyId)) {
            log.warn("该医生未备案未查询到agencyId信息,默认归桐庐,doctorId:{}", productSearch.getDoctorId());
            agencyId = AgencyContant.TONGLU_AGENCY.intValue();
        }
        String transferedKey = EmojiUtil.transferredMeaning(productSearch.getKey());
        DoctorCityInfo doctorCityInfo = doctorService.queryDoctorCityInfoById(productSearch.getDoctorId(), null);
        SearchProductListRequest searchProductListRequest = SearchProductListRequest.builder()
                .agencyId(agencyId)
                .frontCategoryId(productSearch.getCategoryId())
                .key(transferedKey)
                .cityId(Objects.nonNull(doctorCityInfo) && Objects.nonNull(doctorCityInfo.getCityId()) ? doctorCityInfo.getCityId().intValue() : null)
                .doctorId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getDoctorId() : null)
                .hospitalId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getHospitalId() : null)
                .build();
        if (Objects.nonNull(productSearch.getProductType()) && ProductTypeEnum.MEDICINE.getCode().equals(productSearch.getProductType())) {
            searchProductListRequest.setProductTypeList(Lists.newArrayList(ProductTypeEnum.MEDICINE.getCode(), ProductTypeEnum.CHINESE_PATENT.getCode()));
        } else if (Objects.nonNull(productSearch.getProductType()) && ProductTypeEnum.HEALTH.getCode().equals(productSearch.getProductType())) {
            searchProductListRequest.setProductTypeList(Lists.newArrayList(ProductTypeEnum.HEALTH.getCode()));
        }
        return productRemoteService.getCallWordList(searchProductListRequest);
    }

    private Integer getAgencyId(Long doctorId, Long patientId) throws BusinessException {
        // 2022.5.30后，按医生所在的互联网医院筛选药品相关的数据
        if (doctorId != null) {
            //取医生互联网医院
            DrRecordRelation recordRelationByDoctorId = doctorRecordRelationDao.getRecordRelationByDoctorId(doctorId);
            if (recordRelationByDoctorId != null) {
                return recordRelationByDoctorId.getAgencyId();
            }
        }
        //默认互联网医院
        return AgencyContant.TONGLU_AGENCY;
    }

    @Override
    public PageVO<ProductInfoVO> searchProduct(ProductSearchParam param) throws BusinessException {
        ProductSearchParamBO searchParam = ProductSearchParamBO.builder()
                .key(param.getKey()).commonName(param.getCommonName())
                .categoryId(param.getCategoryId())
                .diagnoses(param.getDiagnoses())
                .isDiagnosticDrugs(param.getIsDiagnosticDrugs())
                .page(param.getPage()).num(param.getNum()).build();

        Integer agencyId = getAgencyId(param.getDoctorId(), param.getPatientId());
        Integer productType = getProductType(param.getProductType());
        searchParam.setAgencyId(agencyId);
        searchParam.setProductType(productType);

        PageVO<ProductInfoVO> pageVO = b2cFeignClient.searchProductNew(searchParam);
        if (PRODUCT_TYPE_MEDICINE.equals(productType)) {
            // 用户常用药列表
            Map<String, Boolean> map = this.medicationBoxDao.getMedicationAddedBoolNew(param.getDoctorId());
            pageVO.getResult().forEach(vo -> {
                //处理客户端模型转换问题
                vo.setBoxTag((null != map.get(vo.getSkuId()) && map.get(vo.getSkuId())) ?
                        ProductInfoVO.MEDICATION_BOX_TAG_YEAH : ProductInfoVO.MEDICATION_BOX_TAG_NO);
            });
        }
        // 供应链二期，增加sku销售区域限制
        removeProhibitAreaSku(pageVO.getResult(), param.getDoctorId());
        return pageVO;
    }

    /**
     * 对症药品列表搜索(西/中成药)
     *
     * @param diagnosticDrugQueryReq
     * @return
     */
    @Override
    public PageVO<ProductListInfoVO> diagnosticDrugList(DiagnosticDrugQueryReq diagnosticDrugQueryReq) {
        Integer agencyId = getAgencyId(diagnosticDrugQueryReq.getDoctorId(), null);
        diagnosticDrugQueryReq.setAgencyId(agencyId);
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        DoctorCityInfo doctorCityInfo = doctorService.queryDoctorCityInfoById(doctor.getId(), null);
        if (Objects.nonNull(doctorCityInfo)) {
            diagnosticDrugQueryReq.setCityId(Objects.nonNull(doctorCityInfo.getCityId()) ? doctorCityInfo.getCityId().intValue() : null);
            diagnosticDrugQueryReq.setHospitalId(doctorCityInfo.getHospitalId());
        }
        List<ProductListInfoVO> productListInfoVOList = productRemoteService.diagnosticDrugList(diagnosticDrugQueryReq);
        Map<String, Boolean> map = this.medicationBoxDao.getMedicationAddedBoolNew(diagnosticDrugQueryReq.getDoctorId());
        productListInfoVOList.forEach(vo -> {
            //常用药打标
            vo.setBoxTag((null != map.get(vo.getSkuCode()) && map.get(vo.getSkuCode())) ? ProductInfoVO.MEDICATION_BOX_TAG_YEAH : ProductInfoVO.MEDICATION_BOX_TAG_NO);
        });
        //组装分页信息
        int page = diagnosticDrugQueryReq.getPageNo();
        int num = diagnosticDrugQueryReq.getPageSize();
        int start = (page - 1) * num > productListInfoVOList.size() ? productListInfoVOList.size() : (page - 1) * num;
        int end = page * num > productListInfoVOList.size() ? productListInfoVOList.size() : page * num;
        List<ProductListInfoVO> result = productListInfoVOList.subList(start, end);
        PageVO<ProductListInfoVO> pageVO = PageVO.newBuilder()
                .result(result)
                .totalCount(CollectionUtils.isEmpty(productListInfoVOList) ? 0 : (int) productListInfoVOList.size())
                .pageNo(page)
                .pageSize(num)
                .build();
        return pageVO;
    }

    /**
     * 搜索药品列表(空中药房+对症药品)
     * productType为空默认搜索中西药品，categoryId表示不区分分类检索
     *
     * @param productSearch 请求参数
     */
    @Override
    public PageVO<ProductListInfoVO> searchProductList(ProductSearchParam productSearch) {
        Integer agencyId = getAgencyId(productSearch.getDoctorId(), productSearch.getPatientId());
        if (Objects.isNull(agencyId)) {
            log.warn("该医生未备案未查询到agencyId信息,默认归桐庐,doctorId:{}", productSearch.getDoctorId());
            agencyId = AgencyContant.TONGLU_AGENCY.intValue();
        }
        DoctorCityInfo doctorCityInfo = doctorService.queryDoctorCityInfoById(productSearch.getDoctorId(), null);
        SearchProductListRequest searchProductListRequest = SearchProductListRequest.builder()
                .frontCategoryId(productSearch.getCategoryId())
                .agencyId(agencyId)
                .cityId(Objects.nonNull(doctorCityInfo) && Objects.nonNull(doctorCityInfo.getCityId()) ? doctorCityInfo.getCityId().intValue() : null)
                .doctorId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getDoctorId() : null)
                .hospitalId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getHospitalId() : null)
                .key(productSearch.getKey())
                .diagnoses(productSearch.getDiagnoses())
                .isDiagnosticDrugs(productSearch.getIsDiagnosticDrugs())
                .build();
        if (Objects.nonNull(productSearch.getProductType()) && ProductTypeEnum.MEDICINE.getCode().equals(productSearch.getProductType())) {
            searchProductListRequest.setProductTypeList(Lists.newArrayList(ProductTypeEnum.MEDICINE.getCode(), ProductTypeEnum.CHINESE_PATENT.getCode()));
        } else if (Objects.nonNull(productSearch.getProductType()) && ProductTypeEnum.HEALTH.getCode().equals(productSearch.getProductType())) {
            searchProductListRequest.setProductTypeList(Lists.newArrayList(ProductTypeEnum.HEALTH.getCode()));
        }
        List<ProductListInfoVO> productListInfoVOList = productRemoteService.searchProductList(searchProductListRequest);
        if (CollectionUtil.isEmpty(productListInfoVOList)) {
            return PageVO.newBuilder()
                    .result(Lists.newArrayList())
                    .totalCount(0)
                    .pageNo(productSearch.getPage())
                    .pageSize(productSearch.getNum())
                    .build();
        }
        //获取医生常用药箱信息
        if (compareVersion()) {
            //获取医生常用药箱信息
            Map<String, Boolean> map = this.medicationBoxDao.getMedicationAddedBoolNew(productSearch.getDoctorId());
            productListInfoVOList.forEach(vo -> {
                //常用药打标
                vo.setBoxTag((null != map.get(vo.getSkuCode()) && map.get(vo.getSkuCode())) ? ProductInfoVO.MEDICATION_BOX_TAG_YEAH : ProductInfoVO.MEDICATION_BOX_TAG_NO);
            });
        } else {
            Map<Long, Boolean> map = this.medicationBoxDao.getMedicationAddedBool(productSearch.getDoctorId());
            productListInfoVOList.forEach(vo -> {
                //常用药打标
                vo.setBoxTag((null != map.get(vo.getSkuId()) && map.get(vo.getSkuId())) ? ProductInfoVO.MEDICATION_BOX_TAG_YEAH : ProductInfoVO.MEDICATION_BOX_TAG_NO);
            });
        }
        //组装分页信息
        int page = productSearch.getPage();
        int num = productSearch.getNum();
        int start = (page - 1) * num > productListInfoVOList.size() ? productListInfoVOList.size() : (page - 1) * num;
        int end = page * num > productListInfoVOList.size() ? productListInfoVOList.size() : page * num;
        List<ProductListInfoVO> result = productListInfoVOList.subList(start, end);

        // 处理是否展示套餐信息
        if (!productSearch.getIncludePackageInfo()) {
            result.forEach(i -> i.setPackageInfoVOList(null));
        }
        PageVO<ProductListInfoVO> pageVO = PageVO.newBuilder()
                .result(result)
                .totalCount(ObjectUtil.isNull(productListInfoVOList) ? 0 : (int) productListInfoVOList.size())
                .pageNo(page)
                .pageSize(num)
                .build();
        return pageVO;
    }

    /**
     * 区分西药和相似药品列表
     *
     * @param productSearch
     * @return
     */
    @Override
    public SimilarOrOtherMedicineResponse searchProductListV2(ProductSearchParam productSearch) {
        Integer agencyId = getAgencyId(productSearch.getDoctorId(), productSearch.getPatientId());
        if (Objects.isNull(agencyId)) {
            log.warn("该医生未备案未查询到agencyId信息,默认归桐庐,doctorId:{}", productSearch.getDoctorId());
            agencyId = AgencyContant.TONGLU_AGENCY.intValue();
        }
        DoctorCityInfo doctorCityInfo = doctorService.queryDoctorCityInfoById(productSearch.getDoctorId(), null);
        SearchProductListRequest searchProductListRequest = SearchProductListRequest.builder()
                .frontCategoryId(productSearch.getCategoryId())
                .agencyId(agencyId)
                .cityId(Objects.nonNull(doctorCityInfo) && Objects.nonNull(doctorCityInfo.getCityId()) ? doctorCityInfo.getCityId().intValue() : null)
                .doctorId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getDoctorId() : null)
                .hospitalId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getHospitalId() : null)
                .key(productSearch.getKey())
                .diagnoses(productSearch.getDiagnoses())
                .isDiagnosticDrugs(productSearch.getIsDiagnosticDrugs())
                .build();
        if (Objects.nonNull(productSearch.getProductType()) && ProductTypeEnum.MEDICINE.getCode().equals(productSearch.getProductType())) {
            searchProductListRequest.setProductTypeList(Lists.newArrayList(ProductTypeEnum.MEDICINE.getCode(), ProductTypeEnum.CHINESE_PATENT.getCode()));
        } else if (Objects.nonNull(productSearch.getProductType()) && ProductTypeEnum.HEALTH.getCode().equals(productSearch.getProductType())) {
            searchProductListRequest.setProductTypeList(Lists.newArrayList(ProductTypeEnum.HEALTH.getCode()));
        }
        SimilarOrOtherMedicineResponse similarOrOtherMedicineResponse = new SimilarOrOtherMedicineResponse();
        List<ProductListInfoVO> productListInfoVOList = productRemoteService.searchProductList(searchProductListRequest);
        if (CollectionUtil.isEmpty(productListInfoVOList)) {
            similarOrOtherMedicineResponse.setOtherMedicine(PageVO.newBuilder()
                    .result(Lists.newArrayList())
                    .totalCount(0)
                    .pageNo(productSearch.getPage())
                    .pageSize(productSearch.getNum())
                    .build());
            similarOrOtherMedicineResponse.setSimilarMedicine(PageVO.newBuilder()
                    .result(Lists.newArrayList())
                    .totalCount(0)
                    .pageNo(productSearch.getPage())
                    .pageSize(productSearch.getNum())
                    .build());
            return similarOrOtherMedicineResponse;
        }
        //获取医生常用药箱信息
        Map<String, Boolean> map = this.medicationBoxDao.getMedicationAddedBoolNew(productSearch.getDoctorId());
        productListInfoVOList.forEach(vo -> {
            //常用药打标
            vo.setBoxTag((null != map.get(vo.getSkuCode()) && map.get(vo.getSkuCode())) ? ProductInfoVO.MEDICATION_BOX_TAG_YEAH : ProductInfoVO.MEDICATION_BOX_TAG_NO);
        });
        // 处理是否展示套餐信息
        if (!productSearch.getIncludePackageInfo()) {
            productListInfoVOList.forEach(i -> i.setPackageInfoVOList(null));
        }
        //相似药品列表
        List<ProductListInfoVO> recommendProductList = productListInfoVOList.stream().filter(p -> p.getRecommendTag() == 1).collect(Collectors.toList());
        //药品列表
        List<ProductListInfoVO> commonProductList = productListInfoVOList.stream().filter(p -> p.getRecommendTag() == 0).collect(Collectors.toList());
        int page = productSearch.getPage();
        int num = productSearch.getNum();
        int start = Math.min((page - 1) * num, recommendProductList.size());
        int end = Math.min(page * num, recommendProductList.size());
        List<ProductListInfoVO> recommendList = recommendProductList.subList(start, end);
        int start1 = Math.min((page - 1) * num, commonProductList.size());
        int end1 = Math.min(page * num, commonProductList.size());
        List<ProductListInfoVO> commonList = commonProductList.subList(start1, end1);
        similarOrOtherMedicineResponse.setSimilarMedicine(PageVO.newBuilder()
                .result(recommendList)
                .totalCount(ObjectUtil.isNull(recommendProductList) ? 0 : (int) recommendProductList.size())
                .pageNo(productSearch.getPage())
                .pageSize(productSearch.getNum())
                .build());
        similarOrOtherMedicineResponse.setOtherMedicine(PageVO.newBuilder()
                .result(commonList)
                .totalCount(ObjectUtil.isNull(commonProductList) ? 0 : (int) commonProductList.size())
                .pageNo(productSearch.getPage())
                .pageSize(productSearch.getNum())
                .build());

        return similarOrOtherMedicineResponse;
    }

    /**
     * 搜索商品列表-不分页
     *
     * @param productSearch
     * @return
     */
    @Override
    public List<ProductListInfoVO> searchProductListV3(ProductSearchParam productSearch) {
        Integer agencyId = getAgencyId(productSearch.getDoctorId(), productSearch.getPatientId());
        if (Objects.isNull(agencyId)) {
            log.warn("该医生未备案未查询到agencyId信息,默认归桐庐,doctorId:{}", productSearch.getDoctorId());
            agencyId = AgencyContant.TONGLU_AGENCY.intValue();
        }
        DoctorCityInfo doctorCityInfo = doctorService.queryDoctorCityInfoById(productSearch.getDoctorId(), null);
        SearchProductListRequest searchProductListRequest = SearchProductListRequest.builder()
                .frontCategoryId(productSearch.getCategoryId())
                .agencyId(agencyId)
                .cityId(Objects.nonNull(doctorCityInfo) && Objects.nonNull(doctorCityInfo.getCityId()) ? doctorCityInfo.getCityId().intValue() : null)
                .doctorId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getDoctorId() : null)
                .hospitalId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getHospitalId() : null)
                .key(productSearch.getKey())
                .diagnoses(productSearch.getDiagnoses())
                .isDiagnosticDrugs(productSearch.getIsDiagnosticDrugs())
                .build();
        if (Objects.nonNull(productSearch.getProductType()) && ProductTypeEnum.MEDICINE.getCode().equals(productSearch.getProductType())) {
            searchProductListRequest.setProductTypeList(Lists.newArrayList(ProductTypeEnum.MEDICINE.getCode(), ProductTypeEnum.CHINESE_PATENT.getCode()));
        } else if (Objects.nonNull(productSearch.getProductType()) && ProductTypeEnum.HEALTH.getCode().equals(productSearch.getProductType())) {
            searchProductListRequest.setProductTypeList(Lists.newArrayList(ProductTypeEnum.HEALTH.getCode()));
        }
        List<ProductListInfoVO> productListInfoVOList = productRemoteService.searchProductList(searchProductListRequest);
        //获取医生常用药箱信息
        Map<String, Boolean> map = this.medicationBoxDao.getMedicationAddedBoolNew(productSearch.getDoctorId());
        productListInfoVOList.forEach(vo -> {
            //常用药打标
            vo.setBoxTag((null != map.get(vo.getSkuCode()) && map.get(vo.getSkuCode())) ? ProductInfoVO.MEDICATION_BOX_TAG_YEAH : ProductInfoVO.MEDICATION_BOX_TAG_NO);
        });
        // 处理是否展示套餐信息
        if (!productSearch.getIncludePackageInfo()) {
            productListInfoVOList.forEach(i -> i.setPackageInfoVOList(null));
        }
        return productListInfoVOList;
    }

    /**
     * 药品详情查询
     *
     * @param skuCode
     * @return
     */
    @Override
    public ProductDetailInfoVO getProductdetailInfo(String skuCode, Long skuId, Long doctorId) {
        if (Objects.nonNull(doctorId)) {
            Integer agencyId = getAgencyId(doctorId, null);
            if (Objects.isNull(agencyId)) {
                log.warn("该医生未备案未查询到agencyId信息,默认归桐庐,doctorId:{}", doctorId);
                agencyId = AgencyContant.TONGLU_AGENCY.intValue();
            }
            return productRemoteService.queryProductDetail(skuCode, skuId, agencyId);
        } else {
            return productRemoteService.queryProductDetail(skuCode, null, null);
        }
    }

    private void removeProhibitAreaSku(List<ProductInfoVO> result, Long doctorId) {
        if (CollectionUtil.isEmpty(result)) {
            return;
        }
        Set<Long> skuIds = result.stream().map(ProductInfoVO::getSkuId).collect(Collectors.toSet());
        Set<Long> hasSkuProhibitAreaSkuIds = productBusinessService.checkSkuProhibitAreaByDoctorId(doctorId, null, skuIds);
        if (CollectionUtil.isNotEmpty(hasSkuProhibitAreaSkuIds)) {
            log.info("当前医生所属区域存在禁售的sku，禁售的sku列表如下：{}", JSONUtil.toJsonStr(hasSkuProhibitAreaSkuIds));
            result.removeIf(productInfoVO -> hasSkuProhibitAreaSkuIds.contains(productInfoVO.getSkuId()));
        }
    }

    @Override
    public List<RecommendSkuInfoVO> getMedicineInventory(MedicineInventoryParam medicineInventoryParam) {
        List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
        for (MedicineInventoryParam.MedicineInfo medicineInfo : medicineInventoryParam.getMedicineInfoList()) {
            RecommendSkuInfo recommendSkuInfo = RecommendSkuInfo.builder()
                    .skuId(medicineInfo.getSkuId())
                    .quantity(medicineInfo.getQuantity()).build();
            recommendSkuInfoList.add(recommendSkuInfo);
        }
        Integer agencyId = getAgencyId(medicineInventoryParam.getDoctorId(), medicineInventoryParam.getPatientId());
        if (Objects.isNull(agencyId)) {
            log.warn("该医生未备案未查询到agencyId信息,默认归桐庐,doctorId:{}", medicineInventoryParam.getDoctorId());
            agencyId = AgencyContant.TONGLU_AGENCY.intValue();
        }
        DoctorCityInfo doctorCityInfo = doctorService.queryDoctorCityInfoById(medicineInventoryParam.getDoctorId(), null);
        RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                .agencyId(agencyId)
                .doctorId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getDoctorId() : null)
                .hospitalId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getHospitalId().intValue() : null)
                .cityId(Objects.nonNull(doctorCityInfo) ? doctorCityInfo.getCityId().intValue() : null)
                .recommendSkuInfoList(recommendSkuInfoList)
                .build();
        return productRemoteService.checkProductStatus(recommendSkuRequest);
    }

    @Override
    public List<MedicatioInventorySaleVO> getInventoryInfo(Long doctorId, Long patientId,
                                                           List<Long> skuIds, List<Integer> nums) throws BusinessException {
        if (skuIds.size() != nums.size()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "skuIds 和 nums 大小不一致");
        }
        Set<Long> set = new HashSet<>(skuIds);
        if (set.size() != skuIds.size()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "skuIds 不能重复");
        }
        List<InventoryParamBO> params = new ArrayList<>();
        List<SkuStatusBO> skuStatusParams = new ArrayList<>();
        Integer agencyId = getAgencyId(doctorId, patientId);
        for (int i = 0; i < skuIds.size(); i++) {
            InventoryParamBO param = new InventoryParamBO();
            param.setSkuId(skuIds.get(i));
            param.setNum(nums.get(i));
            param.setAgencyId(agencyId);
            params.add(param);

            // 准备参数
            SkuStatusBO bo = new SkuStatusBO().setSkuId(skuIds.get(i));
            skuStatusParams.add(bo);
        }

        List<MedicatioInventorySaleVO> result = new ArrayList<>();
        List<ProductInventoryBO> inventoryInfos = b2cFeignClient.getInventoryInfo(JSON.toJSONString(params));


        //提示患者药品黑名单
        List<Long> skuIdDrugBlacklistList = new ArrayList<>();
        try {
            if (Objects.nonNull(patientId)) {
                skuIdDrugBlacklistList = Optional.ofNullable(cmsFeignClient.getInDrugBlacklistByPatientIdAndSkuIds(patientId, skuIds))
                        .orElse(new ArrayList<>());
            }
        } catch (Exception e) {
            log.error("调用cms服务获取开方中的黑名单药品失败：", e);
        }

        if (!CollectionUtils.isEmpty(inventoryInfos)) {
            List<Long> finalSkuIdDrugBlacklistList = skuIdDrugBlacklistList;
            inventoryInfos.forEach(info -> {
                MedicatioInventorySaleVO infoVo = new MedicatioInventorySaleVO();
                infoVo.setSkuId(info.getSkuId());
                infoVo.setIsShort(info.getShorted());
                infoVo.setStockNum(info.getStockNum());
                infoVo.setIsPresell(info.getPresell());
                infoVo.setPresellInfo(info.getPresellInfo());
                infoVo.setIslimit(info.getLimitSale());
                infoVo.setSkuLimitInfo(info.getSkuLimitInfo());
                infoVo.setPatientLimitInfo(info.getPatientLimitInfo());
                infoVo.setSale(info.isSale());
                infoVo.setDosageWeek(info.getDosageWeek());
                infoVo.setDosageMonth(info.getDosageMonth());
                infoVo.setSixtyDosage(info.getSixtyDosage());
                infoVo.setMedicineAttributeId(info.getMedicineAttributeId());
                // 2.2.0新增校验上下架及屏蔽状态
                infoVo.setSkuStatus(info.getSkuStatus() == null ? SkuStatusBO.STATUS_NORMAL : info.getSkuStatus());
                // 66三期新增患者黑名单药品提示
                infoVo.setDrugBlacklistSign(finalSkuIdDrugBlacklistList.contains(info.getSkuId()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
                result.add(infoVo);
            });
        }
        sortResultBySkuIds(skuIds, result);
        // 供应链二期需求，如果医生所处地区存在禁售sku，将sku状态设置为已下架
        setProhibitAreaSku(result, doctorId);
        return result;
    }

    private void setProhibitAreaSku(List<MedicatioInventorySaleVO> result, Long doctorId) {
        Set<Long> skuIds = result.stream().map(MedicatioInventorySaleVO::getSkuId).collect(Collectors.toSet());
        Set<Long> hasSkuProhibitAreaSkuIds = productBusinessService.checkSkuProhibitAreaByDoctorId(doctorId, null, skuIds);
        if (CollectionUtil.isNotEmpty(hasSkuProhibitAreaSkuIds)) {
            log.info("当前医生所属区域存在禁售的sku，禁售的sku列表如下：{}", JSONUtil.toJsonStr(hasSkuProhibitAreaSkuIds));
            result.forEach(medicatioInventorySaleVO -> {
                if (hasSkuProhibitAreaSkuIds.contains(medicatioInventorySaleVO.getSkuId())) {
                    medicatioInventorySaleVO.setSkuStatus(SkuStatusBO.STATUS_DOWN);
                }
            });
        }
    }

    private void sortResultBySkuIds(List<Long> skuIds, List<MedicatioInventorySaleVO> result) {
        Map<Long, Integer> indexSortMap = Maps.newHashMap();
        for (int i = 0; i < skuIds.size(); i++) {
            indexSortMap.put(skuIds.get(i), i);
        }
        result.sort(Comparator.comparing(m -> indexSortMap.get(m.getSkuId())));
    }

    @Override
    public ProductDetailVO getProductDetailInfo(Long doctorId, Long skuId) {
        // 远程调用商品详情
        ProductDetailBO productDetailInfo = b2cFeignClient.getProductDetail(skuId);
        // VO组装
        ProductDetailVO productDetail = new ProductDetailVO();
        if (productDetailInfo != null) {
            BeanUtils.copyProperties(productDetailInfo, productDetail);
        }
        return productDetail;
    }

    @Override
    public PageVO<ProductInfoVO> getBox(Long doctorId, PageParamVO pageVO) throws BusinessException {
        Page<MedicationBox> boxs = medicationBoxDao.getMeidcationByPageOffSet(doctorId, pageVO);
        List<Long> skuIds = new ArrayList<>();
        if (!CollectionUtils.isEmpty(boxs.getResult())) {
            skuIds = boxs.getResult().stream().map(box -> box.getSkuId()).collect(Collectors.toList());
        } else {
            return new PageVO<>();
        }
        // 根据商品ID列表查询商品信息
        List<ProductBoxBO> resultBo = b2cFeignClient.getProductList(skuIds);
        List<ProductInfoVO> resultList = new ArrayList<>();
        resultBo.forEach(bo -> {
            resultList.add(ProductInfoVO.builder().productId(bo.getId())
                    .skuId(bo.getSkuId())
                    .name(bo.getName())
                    .icon(bo.getImage())
                    .rx(bo.isPrescribed() ? ProductInfoVO.PRODUCT_TYPE_RX : ProductInfoVO.PRODUCT_TYPE_OTC)
                    .company(bo.getManufacturer())
                    .salePrice(StringUtils.isNotBlank(bo.getSalePrice()) ?
                            StringUtil.formatFen2YuanStr(Integer.parseInt(bo.getSalePrice())) : null)
                    .quantity(bo.getQuantity())
                    .status(bo.isSale() ? ProductInfoVO.PRODUCT_STATUS_UP : ProductInfoVO.PRODUCT_STATUS_DOWN)
                    .spec(bo.getSpec())
                    .usage(bo.getUsage())
                    .medicineAttributeId(bo.getMedicineAttributeId())
                    .boxTag(MedicationBox.MEDICATION_BOX_TAG_YEAH).build());
        });
        return PageVO.newBuilder()
                .offset(boxs.getOffset())
                .order(boxs.getOrder())
                .orderBy(boxs.getOrderBy())
                .pageNo(boxs.getPageNo())
                .pageSize(boxs.getPageSize())
                .result(resultList)
                .totalCount(Integer.parseInt(boxs.getTotalCount() + ""))
                .build();
    }

    @Override
    public PageVO<ProductListInfoVO> getBoxList(Long doctorId, int page, int num, Boolean includePackageInfo) throws BusinessException {
        Integer agencyId = getAgencyId(doctorId, null);
        Page<MedicationBox> boxs = medicationBoxDao.getMeidcationByPageOffSet(doctorId, new PageParamVO(page, num));
        if (ObjectUtil.isNull(boxs) || CollectionUtil.isEmpty(boxs.getResult())) {
            return new PageVO<>();
        }
        List<ProductListInfoVO> productListInfoVOS;
        if (compareVersion()) {
            // 现在都用skuCode来进行查询
            List<String> skuCodeList = boxs.getResult().stream().map(MedicationBox::getMedicineCode).collect(Collectors.toList());
            // 根据商品ID列表查询商品信息
            productListInfoVOS = productRemoteService.getFrequentlyUsedProductListBySkuCode(skuCodeList, agencyId, null);
            // 目前是只有习惯用药列表会用这个接口，常用药品用的是新开接口
            // 因此需要将健康用品的去掉
            productListInfoVOS.removeIf(i -> Objects.equals(i.getSkuType(), AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue()));
        } else {
            Set<Long> skuIds = boxs.getResult().stream().map(box -> box.getSkuId()).collect(Collectors.toSet());
            // 根据商品ID列表查询商品信息
            productListInfoVOS = productRemoteService.getFrequentlyUsedProductList(skuIds, agencyId);
        }
        if (includePackageInfo != null && !includePackageInfo && CollectionUtil.isNotEmpty(productListInfoVOS)) {
            productListInfoVOS.forEach(i -> i.setPackageInfoVOList(null));
        }
        return PageVO.newBuilder()
                .offset(boxs.getOffset())
                .order(boxs.getOrder())
                .orderBy(boxs.getOrderBy())
                .pageNo(boxs.getPageNo())
                .pageSize(boxs.getPageSize())
                .result(productListInfoVOS)
                .totalCount(productListInfoVOS.size())
                .build();
    }

    /**
     * 添加常用药
     *
     * @param doctorId
     * @param skuId
     */
    @Override
    public void addBox(Long doctorId, Long skuId) throws BusinessException {
        ProductDetailBO product = b2cFeignClient.getProductDetail(skuId);
        if (null == product) {
            throw new BusinessException(ExceptionCodes.MEDICATION_BOX_SKU_NOT_EXIST);
        }
        MedicationBox medicationBox = medicationBoxDao.getMedicationBoxByDrPid(doctorId, skuId);
        if (null != medicationBox) {
            throw new BusinessException(ExceptionCodes.MEDICATION_BOX_SKU_REPEAT_ADD);
        }
        medicationBox = new MedicationBox();
        medicationBox.setDoctorId(doctorId);
        medicationBox.setSkuId(skuId);
        medicationBox.setCreatedAt(new Date());
        medicationBoxDao.save(medicationBox);
    }

    /**
     * 添加常用药_v2
     *
     * @param doctorId
     * @param skuId
     */
    @Override
    public void addBoxV2(Long doctorId, Long skuId) throws BusinessException {
        //获取最新sku信息
        ProductDetailInfoVO productDetailInfoVO = productRemoteService.getSkuInfoById(skuId);
        if (Objects.isNull(productDetailInfoVO)) {
            throw new BusinessException(ExceptionCodes.MEDICATION_BOX_SKU_NOT_EXIST);
        }
        MedicationBox medicationBox = medicationBoxDao.getMedicationBoxByDrPid(doctorId, skuId);
        if (Objects.nonNull(medicationBox)) {
            throw new BusinessException(ExceptionCodes.MEDICATION_BOX_SKU_REPEAT_ADD);
        }
        medicationBox = new MedicationBox();
        medicationBox.setDoctorId(doctorId);
        medicationBox.setSkuId(productDetailInfoVO.getSkuId());
        medicationBox.setCreatedAt(new Date());
        medicationBox.setMedicineType(0);
        medicationBox.setMedicineCode("");
        medicationBox.setDelFlag(com.drstrong.health.common.enums.DelFlagEnum.NO.getValue());
        medicationBoxDao.save(medicationBox);
    }

    /**
     * 删除常用药(不包含套餐)
     *
     * @param doctorId
     * @param skuId
     * @throws BusinessException
     */
    @Override
    public void removeBox(Long doctorId, Long skuId) throws BusinessException {
        MedicationBox medicationBox = medicationBoxDao.getMedicationBoxByDrPid(doctorId, skuId);
        if (null == medicationBox) {
            //过滤调常用套餐
            throw new BusinessException(ExceptionCodes.MEDICATION_BOX_RELATION_NOT_EXIST);
        }
        medicationBoxDao.remove(medicationBox);
    }

    /**
     * 添加常用药_v2
     *
     * @param ucUserId
     * @param medicineCode
     * @param medicineType
     */
    @Override
    public void addBoxNewV2(Long ucUserId, String medicineCode, Integer medicineType) throws BusinessException {
        DoctorVO doctorVO = doctorFacadePlus.selectDoctorByUcUserId(ucUserId);
        Long doctorId = doctorVO.getId();
        // 生成唯一锁标识（解决并发问题）
        String lockKey = String.format("medBox:%d:%s:%d", doctorId, medicineCode, medicineType);
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            transactionTemplate.execute(status -> {
                try {
                    addBoxNewV2ForLock(doctorId, medicineCode, medicineType);
                } catch (Exception e) {
                    status.setRollbackOnly(); // 标记回滚
                    throw e;
                }
                return null;
            });
        } finally {
            lock.unlock();
        }
    }

    public void addBoxNewV2ForLock(Long doctorId, String medicineCode, Integer medicineType) throws BusinessException {
        MedicationBox medicationBox;
        Long skuId = -1L;
        //获取最新sku信息
        if (!Objects.equals(medicineType, AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            // 中西药、健康用品
            StoreSkuInfoEntity skuInfoByCodeAndType = productRemoteService.getSkuInfoByCodeAndType(medicineCode, medicineType);
            if (Objects.isNull(skuInfoByCodeAndType)) {
                throw new BusinessException(ExceptionCodes.MEDICATION_BOX_SKU_NOT_EXIST);
            }
            skuId = skuInfoByCodeAndType.getId();
        } else {
            // 协定方 - 只需要验证这个协定方有没有即可（因此返回boolean，不去新建远程调用接口的类了）
            Boolean existBySn = recomFeignPlus.isExistBySn(medicineCode);
            if (!existBySn) {
                throw new BusinessException(ExceptionCodes.MEDICATION_BOX_SKU_NOT_EXIST);
            }
        }
        // 原先是根据skuId查询, 现在修改为通过 skuCode 判断
        medicationBox = medicationBoxService.getMedicationBoxByDrSkuCode(doctorId, medicineCode);
        if (Objects.nonNull(medicationBox)) {
            // 不为空，说明有该常用药信息，说明已经添加过了，那就不能添加
            throw new BusinessException(ExceptionCodes.MEDICATION_BOX_SKU_REPEAT_ADD);
        }
        medicationBox = new MedicationBox();
        medicationBox.setDoctorId(doctorId);
        // 如果是中西药和健康用品是有skuId的，而协定方没有skuId，那就用默认值，存0即可，查询都用code+type来查询即可
        medicationBox.setSkuId(skuId);
        medicationBox.setCreatedAt(new Date());
        medicationBox.setMedicineType(medicineType);
        medicationBox.setMedicineCode(medicineCode);
        medicationBox.setDelFlag(DelFlagEnum.UN_DELETED.getCode());
        medicationBoxService.save(medicationBox);
    }

    /**
     * 删除常用药(不包含套餐)
     *
     * @param ucUserId
     * @param medicineCode
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeBoxV2(Long ucUserId, String medicineCode) throws BusinessException {
        DoctorVO doctorVO = doctorFacadePlus.selectDoctorByUcUserId(ucUserId);
        MedicationBox medicationBox = medicationBoxService.getMedicationBoxByDrSkuCode(doctorVO.getId(), medicineCode);
        if (null == medicationBox) {
            //过滤调常用套餐
            throw new BusinessException(ExceptionCodes.MEDICATION_BOX_RELATION_NOT_EXIST);
        }
        // 这里需要改成逻辑删除
        medicationBoxService.removeById(medicationBox.getId());
    }

    /**
     * @see com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum
     * @param doctorIdList
     * @return
     */
    @Override
    public Integer repairBoxList(List<Long> doctorIdList) {
        AtomicReference<Integer> repairRows = new AtomicReference<>(0);
        log.info("开始修复常用药历史数据~~~~~");
        // 查询全部常用药数据，获取去重后的skuId list
//        Integer agencyId = getAgencyId(doctorId, null);
        Integer agencyId = AgencyContant.TONGLU_AGENCY;
        // 当医生id不传的时候，使用的是全表扫描，对于所有数据进行修复，医生id传，为了灰度测试用
        List<MedicationBox> boxes = medicationBoxService.getMedicationBoxByDr(doctorIdList);
        if (ObjectUtil.isNull(boxes)) {
            return repairRows.get();
        }
        // 去重
        Set<Long> skuIds = boxes.stream().filter(b -> ObjectUtil.notEqual(AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION, b.getMedicineCode())).map(MedicationBox::getSkuId).collect(Collectors.toSet());
        // 通过skuId获取对应的sku编码信息(skuId、skuCode、agencyId)
        // 查询 sku 信息时,都取桐庐的 agencyId 即可,海南的不考虑，不过为了可适配性，将agencyId传进去获取信息（只不过目前这个id都为2）
        List<StoreSkuInfoVOResponse> skuInfoList = new ArrayList<>();
        List<StoreSkuInfoVOResponse> oldSkuInfoList = productRemoteService.getOldSkuInfoList(skuIds, agencyId); // 老skuId对应的老sku信息
        List<StoreSkuInfoVOResponse> newSkuInfoList = productRemoteService.getNewSkuInfoList(skuIds, agencyId); // 新skuId对应的新sku信息
        skuInfoList.addAll(oldSkuInfoList.stream().filter(old -> ObjectUtil.notEqual(0L, old.getSkuId())).distinct().collect(Collectors.toList()));
        skuInfoList.addAll(newSkuInfoList.stream().filter(old -> ObjectUtil.notEqual(0L, old.getSkuId())).distinct().collect(Collectors.toList()));
        // 根据skuId进行更新
        List<Long> updateIdList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(skuInfoList)) {
            log.info("更新常用药新/老skuId对应的历史数据~~~~");
            // 这里不通过agencyId来进行判断了，直接转换就可以了
            Map<Long, StoreSkuInfoVOResponse> skuInfoEntityMap = skuInfoList.stream().filter(Objects::nonNull).collect(Collectors.toMap(StoreSkuInfoVOResponse::getSkuId, Function.identity()));
            boxes.forEach(box -> {
                StoreSkuInfoVOResponse storeSkuInfoVO = skuInfoEntityMap.get(box.getSkuId());
                if (Objects.nonNull(storeSkuInfoVO)
                        && !Objects.equals(storeSkuInfoVO.getSkuCode(), box.getMedicineCode())
                        && !Objects.equals(storeSkuInfoVO.getSkuType(), box.getMedicineType())) {
                    box.setMedicineCode(storeSkuInfoVO.getSkuCode());
                    box.setMedicineType(storeSkuInfoVO.getSkuType());
                    box.setChangedAt(new Date());
                    repairRows.getAndSet(repairRows.get() + 1);
                    updateIdList.add(box.getId());
                }
            });
        }
        List<String> codes = boxes.stream().map(MedicationBox::getMedicineCode).distinct().collect(Collectors.toList());
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = productRemoteService.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).build());
        Map<String, MedicineDetailInfoVO> medicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuCode, dto -> dto, (v1, v2) -> v1));
        // 查询code对应的药品信息，回传赋值id
        if (MapUtil.isNotEmpty(medicineDetailInfoVOMap)) {
            boxes.forEach(box -> {
                MedicineDetailInfoVO medicineDetailInfoVO = medicineDetailInfoVOMap.get(box.getMedicineCode());
                if (ObjectUtil.isNotEmpty(medicineDetailInfoVO)) {
                    box.setSkuId(medicineDetailInfoVO.getSkuId());
                }
            });
        }
        log.info("新/老skuId对应的历史数据修复条数：{}", repairRows.get());
        // 说明没有变化
        boolean updateFlag = medicationBoxService.updateBatchById(boxes);
        if (updateFlag) {
            log.info("批量修复常用药历史数据成功：{}, updateIdList: {}", repairRows.get(), updateIdList);
        }
        List<Long> deleteIds = new ArrayList<>();
        // 分组逻辑：根据五个字段分组
        boxes.stream()
                // 分组依据：doctorId + skuId + medicineCode + medicineType + delFlag
                .collect(Collectors.groupingBy(box -> Arrays.asList(
                        box.getDoctorId(),
                        box.getSkuId(),
                        box.getMedicineCode(),
                        box.getMedicineType(),
                        box.getDelFlag()
                )))
                // 处理每个分组
                .forEach((groupKey, groupedBoxes) -> {
                    // 每组数量>1时才有重复需处理
                    if (groupedBoxes.size() > 1) {
                        // 按ID倒序排序（假设ID越大越新）
                        groupedBoxes.sort(Comparator.comparing(MedicationBox::getId).reversed());

                        // 保留第一个（即ID最大的），其余记入删除列表
                        for (int i = 1; i < groupedBoxes.size(); i++) {
                            deleteIds.add(groupedBoxes.get(i).getId());
                        }
                    }
                });
        log.info("要删除的常用药数据为：deleteIds:{}", deleteIds);
        if (!deleteIds.isEmpty()) {
            medicationBoxService.removeByIds(deleteIds);
        }
        return repairRows.get();
    }

    private List<RecommendSkuInfo> buildRecommendSkuInfoList(List<String> codes) {
        if (CollectionUtil.isEmpty(codes)) {
            return Lists.newArrayList();
        }
        return codes.stream()
                .map(s -> RecommendSkuInfo.builder().skuCode(s).build())
                .collect(Collectors.toList());
    }

    /**
     * 兼容老版本分类
     *
     * @param categoryList
     * @param version
     * @return
     */
    @Override
    public List<FrontCategoryVO> dealCategoryVersion(List<FrontCategoryVO> categoryList, String version) {
        // TODO 张子彦 版本号
        if (StrUtil.isNotBlank(version) && !VersionUtil.compareGteVersion(version, oldVersion) && CollUtil.isNotEmpty(categoryList)) {
            // 仅过滤 categoryType 不为 null 且大于 4 的项
            return categoryList.stream()
                    .filter(category -> category.getCategoryType() == null || category.getCategoryType() <= 4)
                    .collect(Collectors.toList());
        }
        return categoryList;
    }

    /**
     * 判断该药品是否已经是该医生的习惯用品中
     *
     * @param ucUserId
     * @param medicineCode
     * @param medicineType
     * @return
     */
    @Override
    public Boolean isInHabitualMedication(Long ucUserId, String medicineCode, Integer medicineType) {
        if (StrUtil.isBlank(medicineCode) || Objects.isNull(medicineType)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        DoctorVO doctorVO = doctorFacadePlus.selectDoctorByUcUserId(ucUserId);
        if (Objects.isNull(doctorVO)) {
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        Long doctorId = doctorVO.getId();
        LambdaQueryWrapper<MedicationBox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MedicationBox::getDoctorId, doctorId);
        wrapper.eq(MedicationBox::getMedicineCode, medicineCode);
        wrapper.eq(MedicationBox::getMedicineType, medicineType);
        MedicationBox medicationBox = medicationBoxService.getOne(wrapper);
        return !Objects.isNull(medicationBox);
    }

    /**
     * 联想词搜索
     *
     * @param productSearch
     * @return
     */
    @Override
    public List<CallWordVO> getCallWordListV2(ProductSearchParam productSearch) {
        return aggregateSearchService.getCallWordList(productSearch);
    }

    public Boolean compareVersion() {
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");
        return VersionUtil.compareGteVersion(version, oldVersionStr);
    }
}
