package com.naiterui.ehp.bs.doctor.controller;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DiagnosticDrugQueryReq;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.product.model.dto.product.CallWordVO;
import com.drstrong.health.product.model.dto.product.ProductDetailInfoVO;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.drstrong.health.product.model.dto.sku.RecommendSkuInfoVO;
import com.drstrong.health.product.model.response.category.v4.FrontCategoryVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.reponse.SimpleCallWordResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.AggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.IntentionalDrugSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.AggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.request.pharmacy.IntentionalDrugSearchRequest;
import com.naiterui.ehp.bs.doctor.service.IMedicationBoxService;
import com.naiterui.ehp.bs.doctor.service.IProductService;
import com.naiterui.ehp.bs.doctor.service.search.AggregateSearchService;
import com.naiterui.ehp.bs.doctor.vo.HabitualMedicationVO;
import com.naiterui.ehp.bs.doctor.vo.medication.MedicatioInventorySaleVO;
import com.naiterui.ehp.bs.doctor.vo.param.MedicineInventoryParam;
import com.naiterui.ehp.bs.doctor.vo.param.SimpleProductSearchParam;
import com.naiterui.ehp.bs.doctor.vo.param.ProductSearchParam;
import com.naiterui.ehp.bs.doctor.vo.product.CategoryVO;
import com.naiterui.ehp.bs.doctor.vo.product.CueWordVO;
import com.naiterui.ehp.bs.doctor.vo.product.ProductDetailVO;
import com.naiterui.ehp.bs.doctor.vo.product.ProductInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fwd
 */
@Api(tags = "商品信息")
@RestController
@RequestMapping("product")
public class ProductController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private IProductService productService;
    @Resource
    private AggregateSearchService aggregateSearchService;

    @Resource
    private IMedicationBoxService medicationBoxService;

    @Value("${doctor.category.type.priority:1,7,8,4}")
    private String categoryTypePriority;

    /**
     * 查询商品分类
     */
    @ApiOperation(value = "查询商品分类", notes = "获取商品分类信息", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "newVersion", value = "是否新版本：0或不传-否，1-是", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "productType", value = "分类类型：1或不传-中西药品，2-健康商品（保健品等）", required = false, dataType = "int", paramType = "query")
    })
    @GetMapping("category")
    public ResponseVO<List<CategoryVO>> getCategoryInfo(Integer newVersion, Integer productType) throws BusinessException {
        LOGGER.info("查询商品分类 newVersion={}, productType={}", newVersion, productType);
        boolean isNewVersion = newVersion != null && 1 == newVersion;
        List<CategoryVO> categoryList = this.productService.getCategoryInfo(productType, isNewVersion);
        return PublicService.returnResponseVO(categoryList);
    }

    @ApiOperation(value = "分类列表查询", notes = "获取商品分类信息", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "frontCategoryId", value = "前台分类ID(不传查询整个分类树)", required = false, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "productType", value = "分类类型", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = false, dataType = "int", paramType = "query")
    })
    @GetMapping("category_v2")
    public ResponseVO<List<FrontCategoryVO>> getCategoryList(@RequestParam(value = "frontCategoryId", required = false) Long frontCategoryId,
                                                             @RequestParam(value = "productType", required = false) Integer productType,
                                                             @RequestParam(value = "doctorId", required = true) Long doctorId,
                                                             @RequestParam(value = "patientId", required = false) Long patientId,
                                                             @RequestHeader(value = "_v", required = false) String version) throws BusinessException {
        LOGGER.info("查询商品分类frontCategoryId={}", frontCategoryId);
        List<FrontCategoryVO> categoryList = productService.getCategoryList(frontCategoryId, productType, doctorId, patientId);
        //兼容老版本
        List<FrontCategoryVO> frontCategoryVOS = productService.dealCategoryVersion(categoryList, version);
        return PublicService.returnResponseVO(frontCategoryVOS);
    }

    @ApiOperation(value = "分类列表查询v2", notes = "获取商品分类信息v2", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "frontCategoryId", value = "前台分类ID(不传查询整个分类树)", required = false, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "productType", value = "分类类型", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = false, dataType = "int", paramType = "query")
    })
    @GetMapping("category_v3")
    public ResponseVO<List<FrontCategoryVO>> getCategoryListV2(@RequestParam(value = "frontCategoryId", required = false) Long frontCategoryId,
                                                             @RequestParam(value = "productType", required = false) Integer productType,
                                                             @RequestParam(value = "doctorId", required = true) Long doctorId,
                                                             @RequestParam(value = "patientId", required = false) Long patientId,
                                                             @RequestParam(value = "source", required = false) Integer source) throws BusinessException {
        LOGGER.info("查询商品分类v2 frontCategoryId={}", frontCategoryId);
        List<FrontCategoryVO> categoryList = productService.getCategoryListV2(frontCategoryId, productType, doctorId, patientId, source);
        return PublicService.returnResponseVO(categoryList);
    }

    /**
     * 药品联想搜索
     *
     * @param key 搜索关键字
     * @return String <返回值描述>
     */
    @ApiOperation(value = "获取商品提示词", notes = "医生搜索商品时，输入关键字时，下拉提示的药品列表", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "key", value = "关键字", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "productType", value = "1或不传-中西药品，2-健康商品（保健品等）", required = false, dataType = "int", paramType = "query")
    })
    @GetMapping("cueWord")
    public ResponseVO<List<CueWordVO>> getCueWord(Long doctorId, Long patientId, String key, Integer productType) throws BusinessException {
        LOGGER.info("获取商品提示词：doctorId={}, patientId={}, key={}, productType={}", doctorId, patientId, key, productType);
        List<CueWordVO> cueWord = this.productService.getCueWord(doctorId, patientId, key, productType);
        return PublicService.returnResponseVO(cueWord);
    }

    /**
     * 获取商品提示词
     *
     * @param productSearch
     * @return
     * @throws BusinessException
     */
    @ApiOperation(value = "获取商品提示词", notes = "医生搜索商品时，输入关键字时，下拉提示的药品列表", httpMethod = "POST")
    @PostMapping("callWord")
    public ResponseVO<List<CallWordVO>> getCallWordList(@RequestBody ProductSearchParam productSearch) throws BusinessException {
        LOGGER.info("获取商品提示词:{}", productSearch);
        List<CallWordVO> cueWord = this.productService.getCallWordList(productSearch);
        return PublicService.returnResponseVO(cueWord);
    }

    /**
     * 搜索药品列表
     *
     * @param productSearch 搜索商品
     */
    @ApiOperation(value = "药品搜索", notes = "根据关键字搜索药品", httpMethod = "POST")
    @ApiImplicitParams({})
    @PostMapping("search")
    public ResponseVO<PageVO<ProductInfoVO>> search(ProductSearchParam productSearch) throws BusinessException {
        LOGGER.info("医生查询商品信息参数:{}", productSearch);
        if (productSearch == null || productSearch.getDoctorId() == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PageVO<ProductInfoVO> productPage = this.productService.searchProduct(productSearch);
        return PublicService.returnResponseVO(productPage);
    }

    /**
     * 获取商品提示词 补充诊疗记录部分
     * 各端通用  不需要携带医生信息  查询西药 协定方
     * @Since 2025-3-14
     *
     * @param productSearch
     * @return
     * @throws BusinessException
     */
    @ApiOperation(value = "获取商品提示词各端通用", notes = "补充诊疗记录时 搜索药品", httpMethod = "POST")
    @PostMapping("simpleCallWord")
    public Result<List<SimpleCallWordResponse>> getSimpleCallWordList(@RequestBody SimpleProductSearchParam productSearch) throws BusinessException {
        List<SimpleCallWordResponse> cueWord = this.aggregateSearchService.getSimpleCallWordList(productSearch);
        return Result.success(cueWord);
    }

    /**
     * 获取商品提示词
     *
     * @param productSearch
     * @return
     * @throws BusinessException
     */
    @ApiOperation(value = "获取商品提示词", notes = "医生搜索商品时，输入关键字时，下拉提示的药品列表", httpMethod = "POST")
    @PostMapping("callWordV2")
    public ResponseVO<List<CallWordVO>> getCallWordListV2(@RequestBody ProductSearchParam productSearch) throws BusinessException {
        LOGGER.info("获取商品提示词V2:{}", productSearch);
        if (Objects.isNull(productSearch) || StrUtil.isBlank(productSearch.getKey())) {
            return PublicService.returnResponseVO(Lists.newArrayList());
        }
        productSearch.setUcDoctorId(UserUtil.getUserId());
        productSearch.setCurrentRoleId(UserUtil.getRole());
        List<CallWordVO> cueWord = this.productService.getCallWordListV2(productSearch);
        return PublicService.returnResponseVO(cueWord);
    }

    @ApiOperation(value = "【BD端】获取商品提示词", notes = "医生搜索商品时，输入关键字时，下拉提示的药品列表", httpMethod = "POST")
    @PostMapping("callWordV2/BD")
    public ResponseVO<List<CallWordVO>> getCallWordListV2ForBd(@RequestBody ProductSearchParam productSearch) throws BusinessException {
        LOGGER.info("获取商品提示词V2:{}", productSearch);
        if (Objects.isNull(productSearch) || StrUtil.isBlank(productSearch.getKey())) {
            return PublicService.returnResponseVO(Lists.newArrayList());
        }
        productSearch.setCurrentRoleId(UserUtil.getRole());
        List<CallWordVO> cueWord = this.productService.getCallWordListV2(productSearch);
        return PublicService.returnResponseVO(cueWord);
    }


    @ApiOperation(value = "对症药品列表搜索(西/中成药)", httpMethod = "POST")
    @PostMapping("/pageQuery/diagnosticDrug")
    public ResponseVO<PageVO<ProductListInfoVO>> diagnosticDrugList(@RequestBody DiagnosticDrugQueryReq diagnosticDrugQueryReq) throws BusinessException {
        LOGGER.info("医生查询对症药品列表参数:{}", diagnosticDrugQueryReq);
        if (diagnosticDrugQueryReq == null || CollectionUtils.isEmpty(diagnosticDrugQueryReq.getDiagnoses())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PageVO<ProductListInfoVO> productPage = this.productService.diagnosticDrugList(diagnosticDrugQueryReq);
        return PublicService.returnResponseVO(productPage);
    }

    /**
     * 搜索药品列表(包含中西药品+健康药品)
     *
     * @param productSearch 搜索商品
     */
    @ApiOperation(value = "药品搜索", notes = "根据关键字搜索药品", httpMethod = "POST")
    @PostMapping("searchProduct")
    public ResponseVO<PageVO<ProductListInfoVO>> searchProductList(@RequestBody ProductSearchParam productSearch) throws BusinessException {
        LOGGER.info("医生查询商品信息参数:{}", productSearch);
        if (productSearch == null || productSearch.getDoctorId() == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PageVO<ProductListInfoVO> productPage = this.productService.searchProductList(productSearch);
        return PublicService.returnResponseVO(productPage);
    }

    /**
     * 获取商品库存信息
     */
    @ApiOperation(value = "获取商品库存信息", notes = "用法用量-根据商品skuids查询商品预售、库存、限购细信息", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "skuIds", value = "药品skuId集合", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "nums", value = "药品数量", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query")
    })
    @GetMapping("/inventoryInfo")
    public ResponseVO<List<MedicatioInventorySaleVO>> getInventoryInfo(@RequestParam Long doctorId, Long patientId,
                                                                       @RequestParam("skuIds") List<Long> skuIds, @RequestParam("nums") List<Integer> nums) throws Exception {
        LOGGER.info("获取商品库存信息: doctorId={},patientId={},skuIds={},nums={}", doctorId, patientId, skuIds, nums);
        List<MedicatioInventorySaleVO> result = productService.getInventoryInfo(doctorId, patientId, skuIds, nums);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, result);
    }

    /**
     * 药品聚合搜索 中西药、健康药品、协定方、推荐处方、常用方
     *
     * @param aggregateSearchRequest
     * @return
     */
    @ApiOperation(value = "药品聚合搜索", notes = "中西药+健康药品、协定方、推荐处方、常用方", httpMethod = "POST")
    @PostMapping("aggregateSearch")
    public ResponseVO<List<AggregateSearchResponse>> aggregateSearch(@RequestBody AggregateSearchRequest aggregateSearchRequest) {
        LOGGER.info("医生端聚合搜索查询参数:{}", aggregateSearchRequest);
        if (aggregateSearchRequest == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        aggregateSearchRequest.setUcDoctorId(UserUtil.getUserId());
        aggregateSearchRequest.setCurrentRoleId(UserUtil.getRole());
        List<AggregateSearchResponse> aggregateSearchResponseList = aggregateSearchService.aggSearch(aggregateSearchRequest);
        return PublicService.returnResponseVO(aggregateSearchResponseList);
    }

    @ApiOperation(value = "患者端-意向用药搜索", notes = "搜索 中西药+健康用品+协定方", httpMethod = "POST")
    @PostMapping("/intentionalDrugSearch")
    public Result<List<IntentionalDrugSearchResponse>> intentionalDrugSearch(@RequestBody @Valid IntentionalDrugSearchRequest intentionalDrugSearchRequest) {
        List<IntentionalDrugSearchResponse> intentionalDrugSearchResponses = aggregateSearchService.intentionalDrugSearch(intentionalDrugSearchRequest);
        return Result.success(intentionalDrugSearchResponses);
    }

    @ApiOperation(value = "【BD端】药品聚合搜索", notes = "中西药+健康药品、协定方、推荐处方、常用方", httpMethod = "POST")
    @PostMapping("aggregateSearch/BD")
    public ResponseVO<List<AggregateSearchResponse>> aggregateSearchForBd(@RequestBody AggregateSearchRequest aggregateSearchRequest) {
        LOGGER.info("医生端聚合搜索查询参数:{}", aggregateSearchRequest);
        if (aggregateSearchRequest == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        aggregateSearchRequest.setCurrentRoleId(UserUtil.getRole());
        List<AggregateSearchResponse> aggregateSearchResponseList = aggregateSearchService.aggSearch(aggregateSearchRequest);
        return PublicService.returnResponseVO(aggregateSearchResponseList);
    }


    @ApiOperation(value = "添加药品入口搜索", notes = "根据关键字搜索药品", httpMethod = "POST")
    @PostMapping("addDrugSearch")
    public Result<PageVO<ProductListInfoVO>> addDrugSearch(@RequestBody AggregateSearchRequest aggregateSearchRequest) {
        LOGGER.info("医生添加药品入口搜索参数:{}", aggregateSearchRequest);
        if (aggregateSearchRequest == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PageVO<ProductListInfoVO> productPage = aggregateSearchService.addDrugSearch(aggregateSearchRequest);
        return Result.success(productPage);
    }

    private List<AggregateSearchResponse> sortAggregateSearchResponse(List<AggregateSearchResponse> aggregateSearchResponseList) {
        // 定义排序顺序
        List<Integer> sortingOrder = Arrays.stream(categoryTypePriority.split(","))
                .map(Integer::parseInt)
                .collect(Collectors.toList());

        // 创建一个映射，将 medicineType 映射到它的顺序
        Map<Integer, Integer> priorityMap = new HashMap<>();
        for (int i = 0; i < sortingOrder.size(); i++) {
            priorityMap.put(sortingOrder.get(i), i);
        }

        // 按照指定顺序对数据进行排序
        return aggregateSearchResponseList.stream()
                .sorted((a, b) -> {
                    Integer typeA = a.getMedicineType();
                    Integer typeB = b.getMedicineType();

                    // 获取两个 medicineType 的排序优先级
                    Integer priorityA = priorityMap.getOrDefault(typeA, Integer.MAX_VALUE);
                    Integer priorityB = priorityMap.getOrDefault(typeB, Integer.MAX_VALUE);

                    // 按照优先级排序
                    return Integer.compare(priorityA, priorityB);
                })
                .collect(Collectors.toList());
    }

    @ApiOperation(value = "获取商品库存信息", httpMethod = "POST")
    @PostMapping("/inventory")
    public ResponseVO<List<RecommendSkuInfoVO>> getMedicineInventory(@RequestBody @Valid MedicineInventoryParam medicineInventoryParam) throws Exception {
        LOGGER.info("获取商品库存信息: medicineInventoryParam={}", JSONUtil.toJsonStr(medicineInventoryParam));
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, productService.getMedicineInventory(medicineInventoryParam));
    }

    /**
     * 查询药品详情
     *
     * @param doctorId
     * @param skuId
     * @return
     * @throws BusinessException
     */
    @ApiOperation(value = "获取商品详情", notes = "根据skuId获取商品详情", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "skuId", value = "skuId", required = true, dataType = "long", paramType = "query")})
    @PostMapping("detail")
    public ResponseVO<ProductDetailVO> detail(Long doctorId, Long skuId) throws BusinessException {
        LOGGER.info("医生ID:{} 获取商品详情skuId{}", doctorId, skuId);
        if (skuId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        return PublicService.returnResponseVO(this.productService.getProductDetailInfo(doctorId, skuId));
    }

    /**
     * 常用药列表
     *
     * @param doctorId
     * @return
     */
    @ApiOperation(value = "常用药列表", notes = "常用药列表", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    @PostMapping("box")
    public ResponseVO<PageVO<ProductInfoVO>> box(Long doctorId, PageParamVO pageVO) throws BusinessException {
        LOGGER.info("获取常用药列表， doctorId {}", doctorId);
        PageVO<ProductInfoVO> result = productService.getBox(doctorId, pageVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, result);
    }

    /**
     * 常用药列表(3.2)
     *
     * @param doctorId
     * @return
     */
    @ApiOperation(value = "常用药列表", notes = "常用药列表", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "page", value = "页码", required = false, dataType = "int", paramType = "query", defaultValue = "1"),
            @ApiImplicitParam(name = "num", value = "每页记录数", required = false, dataType = "int", paramType = "query", defaultValue = "1"),
    })
    @PostMapping("box/list")
    public ResponseVO<PageVO<ProductListInfoVO>> boxList(@RequestParam("doctorId") Long doctorId,
                                                         @RequestParam(value = "page", required = false, defaultValue = "1") int page,
                                                         @RequestParam(value = "includePackageInfo", required = false) Boolean includePackageInfo,
                                                         @RequestParam(value = "num", required = false, defaultValue = "10") int num) throws BusinessException {
        LOGGER.info("获取常用药列表,doctorId {}", doctorId);
        PageVO<ProductListInfoVO> result = productService.getBoxList(doctorId, page, num, includePackageInfo);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, result);
    }

    /**
     * 添加常用药
     *
     * @param doctorId
     * @param skuId
     * @return
     */
    @ApiOperation(value = "添加常用药", notes = "添加常用药", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "skuId", value = "药品skuId", required = true, dataType = "Long", paramType = "query")})
    @PostMapping("box/add")
    public ResponseVO<Void> addBox(Long doctorId, Long skuId) throws BusinessException {
        LOGGER.info("添加常用药,doctorId {},skuId {}", doctorId, skuId);
        productService.addBox(doctorId, skuId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, null);
    }
    /**
     * 常用药列表（如果说常用药品不用聚合搜索那块的接口，就用这个接口）
     */
    @ApiOperation(value = "常用药列表v2", notes = "常用药列表", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuType", value = "搜索类型，1/5中西成药，4健康用品，7协定方", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "key", value = "关键字搜索", required = false, dataType = "String", paramType = "String"),
            @ApiImplicitParam(name = "ucDoctorId", value = "用户ID（医生ID）", required = false, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "currPage", value = "页码", required = false, dataType = "int", paramType = "query", defaultValue = "1"),
            @ApiImplicitParam(name = "pageSize", value = "每页记录数", required = false, dataType = "int", paramType = "query", defaultValue = "10"),
    })
    @PostMapping("/box/list/v2")
    public ResponseVO<HabitualMedicationVO> getMedicationBoxList(@RequestParam("skuType") Integer skuType,
                                                                 @RequestParam(value = "key", required = false) String key,
                                                                 @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                                 @RequestParam(value = "currPage", required = false, defaultValue = "1") int currPage,
                                                                 @RequestParam(value = "pageSize", required = false, defaultValue = "10") int pageSize) throws BusinessException {
        if (ObjectUtil.isNull(ucDoctorId)) {
            ucDoctorId = UserUtil.getUserId();
        }
        LOGGER.info("获取常用药列表,ucUserId:{}, skuType:{}, key:{}", ucDoctorId, skuType, key);
        HabitualMedicationVO habitualMedicationVO = medicationBoxService.getMedicationBoxList(ucDoctorId, skuType, key, currPage, pageSize);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, habitualMedicationVO);
    }

    /**
     * 添加常用药_v2（老版本）
     *
     * @param doctorId
     * @param skuId
     * @return
     */
    @ApiOperation(value = "添加常用药", notes = "添加常用药", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "skuId", value = "药品skuId", required = true, dataType = "Long", paramType = "query")})
    @PostMapping("box/addV2")
    public ResponseVO<Void> addBoxV2(@RequestParam("doctorId") Long doctorId, @RequestParam("skuId") Long skuId) throws BusinessException {
        LOGGER.info("添加常用药,doctorId {},skuId {}", doctorId, skuId);
        productService.addBoxV2(doctorId, skuId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, null);
    }

    /**
     * 添加常用药_v2（新版本）
     *
     * @param medicineCode
     * @param medicineType
     * @return
     */
    @ApiOperation(value = "添加常用药", notes = "添加常用药", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "medicineCode", value = "药品编码(sku编码/协定方编码)", required = true, dataType = "String", paramType = "String"),
            @ApiImplicitParam(name = "medicineType", value = "药品类型(1中药，4健康用品，5中成药(这个跟1一样的)，7协定方)", required = true, dataType = "int", paramType = "query"),
    })
    @PostMapping("box/add/v2")
    public ResponseVO<Void> addBoxV2(@RequestParam("medicineCode") String medicineCode,
                                     @RequestParam("medicineType") Integer medicineType) throws BusinessException {
        Long ucUserId = UserUtil.getUserId();
        LOGGER.info("添加常用药, ucUserId {}, medicineCode {}, medicineType {}", ucUserId, medicineCode, medicineType);
        productService.addBoxNewV2(ucUserId, medicineCode, medicineType);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, null);
    }

    /**
     * 查询药品详情(同时兼容skucode和id进行查询)
     *
     * @param skuCode
     * @param skuId
     * @return
     * @throws BusinessException
     */
    @ApiOperation(value = "查询药品详情", notes = "根据skuCode获取药品详情", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "skuCode", value = "skuCode", required = false, dataType = "String", paramType = "String"),
            @ApiImplicitParam(name = "skuId", value = "skuId", required = false, dataType = "long", paramType = "long"),
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "long")
    })
    @GetMapping("/detailInfo")
    public ResponseVO<ProductDetailInfoVO> getProductdetail(@RequestParam(value = "skuCode", required = false) String skuCode, @RequestParam(value = "skuId", required = false) Long skuId,
                                                            @RequestParam(value = "doctorId", required = false) Long doctorId) throws BusinessException {
        LOGGER.info(" 获取药品详情参数 skuCode{},skuId:{}", skuCode, skuId);
        if (StrUtil.isBlank(skuCode) && Objects.isNull(skuId)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        return PublicService.returnResponseVO(this.productService.getProductdetailInfo(skuCode, skuId, doctorId));
    }

    /**
     * 判断该药品是否已经是该医生的习惯用品中
     *
     * @param medicineCode
     * @param medicineType
     * @return true 说明已经是了，false 说明不是
     */
    @ApiOperation(value = "判断该药品是否已经是该医生的习惯用品中", notes = "判断该药品是否已经是该医生的习惯用品中", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "medicineCode", value = "药品编码(sku编码/协定方编码)", required = true, dataType = "String", paramType = "String"),
            @ApiImplicitParam(name = "medicineType", value = "药品类型(1中药，4健康用品，5中成药(这个跟1一样的)，7协定方)", required = true, dataType = "int", paramType = "query"),
    })
    @GetMapping("/isInHabitualMedication")
    public ResponseVO<Boolean> isInHabitualMedication(@RequestParam("medicineCode") String medicineCode,
                                                      @RequestParam("medicineType") Integer medicineType) {
        Long ucUserId = UserUtil.getUserId();
        LOGGER.info("判断该药品是否已经是该医生的习惯用品中, ucUserId {}, medicineCode {}, medicineType {}", ucUserId, medicineCode, medicineType);
        return PublicService.returnResponseVO(productService.isInHabitualMedication(ucUserId, medicineCode, medicineType));
    }

    /**
     * 删除常用药（老版本）
     *
     * @param doctorId
     * @param skuId
     * @return
     */
    @ApiOperation(value = "删除常用药", notes = "删除常用药", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "skuId", value = "药品skuID", required = true, dataType = "long", paramType = "query")})
    @PostMapping("box/del")
    public ResponseVO<Void> removeBox(Long doctorId, Long skuId) throws BusinessException {
        LOGGER.info("删除常用药,doctorId:{},skuId:{}", doctorId, skuId);
        productService.removeBox(doctorId, skuId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, null);
    }

    /**
     * 删除常用药（新版本）
     *
     * @param medicineCode
     * @return
     */
    @ApiOperation(value = "删除常用药", notes = "删除常用药", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "medicineCode", value = "药品编码(sku编码/协定方编码)", required = true, dataType = "String", paramType = "String"),
    })
    @PostMapping("box/del/v2")
    public ResponseVO<Void> removeBox(@RequestParam("medicineCode") String medicineCode) throws BusinessException {
        Long ucUserId = UserUtil.getUserId();
        LOGGER.info("删除常用药,ucUserId:{},medicineCode:{}", ucUserId, medicineCode);
        productService.removeBoxV2(ucUserId, medicineCode);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 修改常用药历史数据接口
     *
     * @param doctorIdList
     * @return
     * @throws BusinessException
     */
    @ApiOperation(value = "修复常用药历史数据", notes = "修复常用药历史数据", httpMethod = "POST")
    @PostMapping("/repair/box")
    // doctorId 不必传，不传就是对表中的所有医生的习惯用药进行修复
    public ResponseVO<Integer> repairBoxList(@RequestBody List<Long> doctorIdList) throws BusinessException {
        LOGGER.info("修复常用药历史数据,doctorId {}", doctorIdList);
        Integer result = productService.repairBoxList(doctorIdList);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, result);
    }

}
