package com.naiterui.ehp.bs.doctor.remote.pro;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.DiagnosticDrugQueryReq;
import com.drstrong.health.product.model.dto.DictDTO;
import com.drstrong.health.product.model.dto.product.CallWordVO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.ProductDetailInfoVO;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.drstrong.health.product.model.dto.sku.RecommendSkuInfoVO;
import com.drstrong.health.product.model.entity.sku.StoreSkuInfoEntity;
import com.drstrong.health.product.model.request.chinese.ChineseMedicineBatchSearchRequest;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.request.product.SearchProductListRequest;
import com.drstrong.health.product.model.request.product.SimpleSearchProductListRequest;
import com.drstrong.health.product.model.request.sku.RepairSkuInfoRequest;
import com.drstrong.health.product.model.response.category.v4.FrontCategoryVO;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.store.StoreSkuInfoVOResponse;
import com.drstrong.health.product.remote.api.category.CategoryFacade;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * @author huangpeng
 * @description ProductRemoteService 商品服务远程接口包装类
 * @since 2024/3/5
 */
@Service
@Slf4j
public class ProductRemoteService {

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Autowired
    private CategoryFacade categoryFacade;

    @Resource
    private ChineseRemoteApi chineseRemoteApi;

    /**
     * 空中药房的药品列表检索提示词
     *
     * @param searchProductListRequest
     * @return
     */
    public List<CallWordVO> getCallWordList(SearchProductListRequest searchProductListRequest) {
        try {
            ResultVO<List<CallWordVO>> resultVO = productBussinessRemoteApi.getCallWordList(searchProductListRequest);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.getCallWordList error,searchProductListRequest:{}", JSONObject.toJSONString(searchProductListRequest));
            } else {
                log.info("invoke ProductRemoteService.getCallWordList success,searchProductListRequest:{},resultDate:{}", JSONObject.toJSONString(searchProductListRequest), JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.getCallWordList error,searchProductListRequest:{},e:{}", JSONObject.toJSONString(searchProductListRequest), e.getMessage());
        }
        return Lists.newArrayList();
    }

    /**
     * 获取商品分类
     *
     * @param frontCategoryId
     * @param agencyId
     * @return
     */
    public List<FrontCategoryVO> getCategoryList(Long frontCategoryId, Long agencyId, Integer productType) {
        try {
            ResultVO<List<FrontCategoryVO>> resultVO = categoryFacade.queryFrontCategoryList(frontCategoryId, agencyId, productType);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.getCategoryList error,frontCategoryId:{}", frontCategoryId);
            } else {
                log.info("invoke ProductRemoteService.getCategoryList success,frontCategoryId:{},resultDate:{}", frontCategoryId, JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception exception) {
            log.error("invoke ProductRemoteService.getCategoryList error,frontCategoryId:{}", frontCategoryId);
        }
        return Lists.newArrayList();
    }

    /**
     * 获取商品分类
     *
     * @param frontCategoryId
     * @param agencyId
     * @return
     */
    public List<FrontCategoryVO> getCategoryListV2(Long frontCategoryId, Long agencyId, Integer productType) {
        try {
            ResultVO<List<FrontCategoryVO>> resultVO = categoryFacade.queryFrontCategoryListV2(frontCategoryId, agencyId, productType);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.getCategoryListV2 error,frontCategoryId:{}", frontCategoryId);
            } else {
                log.info("invoke ProductRemoteService.getCategoryListV2 success,frontCategoryId:{},resultDate:{}", frontCategoryId, JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception exception) {
            log.error("invoke ProductRemoteService.getCategoryListV2 error,frontCategoryId:{}", frontCategoryId);
        }
        return Lists.newArrayList();
    }

    /**
     * 空中药房的药品列表搜索
     *
     * @param simpleSearchProductListRequest
     * @return
     */
    public List<ProductListInfoVO> simplePharmacyMedicineSearch(SimpleSearchProductListRequest simpleSearchProductListRequest) {
        try {
            ResultVO<List<ProductListInfoVO>> resultVO = productBussinessRemoteApi.simplePharmacyMedicineSearch(simpleSearchProductListRequest);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.simplePharmacyMedicineSearch error,simpleSearchProductListRequest:{}", JSONObject.toJSONString(simpleSearchProductListRequest));
            } else {
                log.info("invoke ProductRemoteService.simplePharmacyMedicineSearch success,simpleSearchProductListRequest:{},resultDate:{}", JSONObject.toJSONString(simpleSearchProductListRequest), JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.simplePharmacyMedicineSearch error,simpleSearchProductListRequest:{},e:{}", JSONObject.toJSONString(simpleSearchProductListRequest), e.getMessage());
        }
        return Lists.newArrayList();
    }

    /**
     * 空中药房的药品列表搜索
     *
     * @param searchProductListRequest
     * @return
     */
    public List<ProductListInfoVO> searchProductList(SearchProductListRequest searchProductListRequest) {
        try {
            ResultVO<List<ProductListInfoVO>> resultVO = productBussinessRemoteApi.airPharmacyMedicineSearch(searchProductListRequest);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.searchProductList error,searchProductListRequest:{}", JSONObject.toJSONString(searchProductListRequest));
            } else {
                log.info("invoke ProductRemoteService.searchProductList success,searchProductListRequest:{},resultDate:{}", JSONObject.toJSONString(searchProductListRequest), JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.searchProductList error,searchProductListRequest:{},e:{}", JSONObject.toJSONString(searchProductListRequest), e.getMessage());
        }
        return Lists.newArrayList();
    }

    /**
     * 对症药品列表搜索(西/中成药)
     *
     * @param diagnosticDrugQueryReq
     * @return
     */
    public List<ProductListInfoVO> diagnosticDrugList(DiagnosticDrugQueryReq diagnosticDrugQueryReq) {
        try {
            ResultVO<List<ProductListInfoVO>> resultVO = productBussinessRemoteApi.diagnosticDrugList(diagnosticDrugQueryReq);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.diagnosticDrugList error,diagnosticDrugQueryReq:{}", JSONObject.toJSONString(diagnosticDrugQueryReq));
            } else {
                log.info("invoke ProductRemoteService.diagnosticDrugList success,diagnosticDrugQueryReq:{},resultDate:{}", JSONObject.toJSONString(diagnosticDrugQueryReq), JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.diagnosticDrugList error,diagnosticDrugQueryReq:{},e:{}", JSONObject.toJSONString(diagnosticDrugQueryReq), e.getMessage());
        }
        return Lists.newArrayList();
    }

    /**
     * 空中药房的查看药品详情
     *
     * @param skuCode
     * @return
     */
    public ProductDetailInfoVO queryProductDetail(String skuCode, Long skuId, Integer agencyId) {
        try {
            ResultVO<ProductDetailInfoVO> resultVO = productBussinessRemoteApi.queryProductDetail(skuCode, skuId, agencyId, Boolean.FALSE);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess() || Objects.isNull(resultVO.getData())) {
                log.error("invoke ProductRemoteService.queryProductDetail error,skuCode:{},skuId:{},agencyId:{}", skuCode, skuId, agencyId);
            } else {
                log.info("invoke ProductRemoteService.queryProductDetail success,skuCode:{},resultDate:{}", skuCode, JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.queryProductDetail error,skuCode:{},e:{}", skuCode, e.getMessage());
        }
        return null;
    }

    /**
     * sku信息校验
     *
     * @param recommendSkuRequest
     * @return
     */
    public List<RecommendSkuInfoVO> checkProductStatus(RecommendSkuRequest recommendSkuRequest) {
        try {
            ResultVO<List<RecommendSkuInfoVO>> resultVO = productBussinessRemoteApi.checkProductStatus(recommendSkuRequest);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.checkProductStatus error,recommendSkuRequest:{}", JSONObject.toJSONString(recommendSkuRequest));
            } else {
                log.info("invoke ProductRemoteService.checkProductStatus success,recommendSkuRequest:{},resultDate:{}", JSONObject.toJSONString(recommendSkuRequest), JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.checkProductStatus error,recommendSkuRequest:{},e:{}", JSONObject.toJSONString(recommendSkuRequest), e.getMessage());
        }
        return Lists.newArrayList();
    }

    /**
     * 空中药房的常用药列表查询
     *
     * @param skuIds
     * @param agencyId
     * @return
     */
    public List<ProductListInfoVO> getFrequentlyUsedProductList(Set<Long> skuIds, Integer agencyId) {
        try {
            ResultVO<List<ProductListInfoVO>> resultVO = productBussinessRemoteApi.getFrequentlyUsedProductList(skuIds, agencyId);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.getFrequentlyUsedProductList error,skuIds:{},agencyId:{}", skuIds, agencyId);
            } else {
                log.info("invoke ProductRemoteService.getFrequentlyUsedProductList success,skuIds:{},resultDate:{}", skuIds, JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.getFrequentlyUsedProductList error,skuIds:{},agencyId:{},e:{}", skuIds, agencyId, e.getMessage());
        }
        return Lists.newArrayList();
    }

    /**
     * 医生端的常用药添加时的sku查询
     *
     * @param skuId
     * @return
     */
    public ProductDetailInfoVO getSkuInfoById(Long skuId) {
        try {
            ResultVO<ProductDetailInfoVO> resultVO = productBussinessRemoteApi.getSkuInfoById(skuId);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess() || Objects.isNull(resultVO.getData())) {
                log.error("invoke ProductRemoteService.getSkuInfoById error,skuId:{}", skuId);
            } else {
                log.info("invoke ProductRemoteService.getSkuInfoById success,skuId:{},resultDate:{}", skuId, JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.getSkuInfoById error,skuId:{},e:{}", skuId, e.getMessage());
        }
        return null;
    }

    /**
     * 医生端的常用药添加时的sku查询
     *
     * @param type
     * @return
     */
    public List<DictDTO> getMedicineUsageInfo(Integer type) {
        try {
            ResultVO<List<DictDTO>> resultVO = productBussinessRemoteApi.getMedicineUsageInfo(type);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.getMedicineUsageInfo error,type:{}", type);
            } else {
                log.info("invoke ProductRemoteService.getMedicineUsageInfo success,type:{},resultDate:{}", type, JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.getMedicineUsageInfo error,skuIds:{},e:{}", type, e.getMessage());
        }
        return Lists.newArrayList();
    }

    /**
     * 获取所有店铺的老SKU信息
     */
    public List<StoreSkuInfoVOResponse> getOldSkuInfoList(Set<Long> skuIds, Integer agencyId) {
        log.info("invoke ProductRemoteService.getOldSkuInfoList 入参：skuIds:{},agencyId:{}", skuIds, agencyId);
        try {
            ResultVO<List<StoreSkuInfoVOResponse>> allSkuInfoList = productBussinessRemoteApi.getOldSkuInfoList(RepairSkuInfoRequest.builder()
                    .skuIds(skuIds)
                    .agencyId(agencyId)
                    .build());
            if (Objects.isNull(allSkuInfoList) || !allSkuInfoList.isSuccess()) {
                log.error("invoke ProductRemoteService.getOldSkuInfoList error,skuIds:{},agencyId:{}", skuIds, agencyId);
            } else {
                log.info("invoke ProductRemoteService.getOldSkuInfoList success,skuIds:{},agencyId:{},resultDate:{}", skuIds, agencyId, JSONObject.toJSONString(allSkuInfoList.getData()));
                return allSkuInfoList.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.getOldSkuInfoList error,skuIds:{},agencyId:{},e:{}", skuIds, agencyId, e.getMessage());
        }
        return Lists.newArrayList();
    }

    /**
     * 获取所有店铺的新SKU信息
     */
    public List<StoreSkuInfoVOResponse> getNewSkuInfoList(Set<Long> skuIds, Integer agencyId) {
        log.info("invoke ProductRemoteService.getNewSkuInfoList 入参：skuIds:{},agencyId:{}", skuIds, agencyId);
        try {
            ResultVO<List<StoreSkuInfoVOResponse>> allSkuInfoList = productBussinessRemoteApi.getNewSkuInfoList(RepairSkuInfoRequest.builder()
                    .skuIds(skuIds)
                    .agencyId(agencyId)
                    .build());
            if (Objects.isNull(allSkuInfoList) || !allSkuInfoList.isSuccess()) {
                log.error("invoke ProductRemoteService.getNewSkuInfoList error,skuIds:{},agencyId:{}", skuIds, agencyId);
            } else {
                log.info("invoke ProductRemoteService.getNewSkuInfoList success,skuIds:{},agencyId:{},resultDate:{}", skuIds, agencyId, JSONObject.toJSONString(allSkuInfoList.getData()));
                return allSkuInfoList.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.getNewSkuInfoList error,skuIds:{},agencyId:{},e:{}", skuIds, agencyId, e.getMessage());
        }
        return Lists.newArrayList();
    }

    /**
     * 根据skuCode和skuType查询sku数据
     */
    public StoreSkuInfoEntity getSkuInfoByCodeAndType(String medicineCode, Integer medicineType) {
        log.info("invoke ProductRemoteService.getSkuInfoByCodeAndType 入参：medicineCode:{},medicineType:{}", medicineCode, medicineType);
        try {
            ResultVO<StoreSkuInfoEntity> skuInfoByCodeAndType = productBussinessRemoteApi.getSkuInfoByCodeAndType(medicineCode, medicineType);
            if (Objects.isNull(skuInfoByCodeAndType) || !skuInfoByCodeAndType.isSuccess()) {
                log.error("invoke ProductRemoteService.getSkuInfoByCodeAndType error,medicineCode:{},medicineType:{}", medicineCode, medicineType);
            } else {
                log.info("invoke ProductRemoteService.getSkuInfoByCodeAndType success,medicineCode:{},medicineType:{},resultDate:{}", medicineCode, medicineType, JSONObject.toJSONString(skuInfoByCodeAndType.getData()));
                return skuInfoByCodeAndType.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.getSkuInfoByCodeAndType error,medicineCode:{},medicineType:{},e:{}", medicineCode, medicineType, e.getMessage());
        }
        return null;
    }

    /**
     * 空中药房的常用药/健康药品/协定方列表查询（通过skuCode）
     *
     * @param skuCodeList
     * @param agencyId
     * @return
     */
    public List<ProductListInfoVO> getFrequentlyUsedProductListBySkuCode(List<String> skuCodeList, Integer agencyId, String keyStr) {
        log.info("invoke ProductRemoteService.getSkuInfoByCodeAndType 入参：skuCodeList:{},agencyId:{},keyStr:{}", skuCodeList, agencyId, keyStr);
        try {
            // 远程接口的调用日志,最好打印一下,另外还需要考虑下远程接口的返回值是否需要打印,仅查询且返回值内容较大的,又不影响主业务的返回值,可以不用打印
            ResultVO<List<ProductListInfoVO>> resultVO = productBussinessRemoteApi.getFrequentlyUsedProductListBySkuCode(skuCodeList, agencyId, keyStr);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke ProductRemoteService.getFrequentlyUsedProductListBySkuCode error,skuCodeList:{},agencyId:{},keyStr:{}", skuCodeList, agencyId, keyStr);
            } else {
                log.info("invoke ProductRemoteService.getFrequentlyUsedProductListBySkuCode success,skuCodeList:{},agencyId:{},keyStr:{},resultDate:{}", skuCodeList, agencyId, keyStr, JSONObject.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke ProductRemoteService.getFrequentlyUsedProductListBySkuCode error,skuCodeList:{},agencyId:{},keyStr:{},e:{}", skuCodeList, agencyId, keyStr, e.getMessage());
        }
        return Lists.newArrayList();
    }


    public List<MedicineDetailInfoVO> querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq medicineDetailReq) {
        try {
            ResultVO<List<MedicineDetailInfoVO>> medicineDetailInfoResult = productBussinessRemoteApi.getMedicineDetailInfoList(medicineDetailReq);
            if (Objects.isNull(medicineDetailInfoResult) || !medicineDetailInfoResult.isSuccess()) {
                log.error("invoke ProductRemoteService.getMedicineDetailInfoList result is null or error! result:{},param:{}", JSONUtil.toJsonStr(medicineDetailInfoResult), JSONUtil.toJsonStr(medicineDetailReq));
            } else {
                return medicineDetailInfoResult.getData();
            }
        } catch (Exception e) {
            log.error("ProductRemoteService.getMedicineDetailInfoList error!param:{}", JSONUtil.toJsonStr(medicineDetailReq), e);
        }
        return Lists.newArrayList();
    }

    public List<ChineseSkuInfoVO> batchSearchChineseMedicine(ChineseMedicineBatchSearchRequest request) {
        try {
            log.info("ProductRemoteService.batchSearchChineseMedicine param:{}", JSONUtil.toJsonStr(request));
            ResultVO<List<ChineseSkuInfoVO>> listResultVO = chineseRemoteApi.keywordSearchV3(request);
            log.info("ProductRemoteService.batchSearchChineseMedicine result:{}", JSONUtil.toJsonStr(listResultVO));
            return Optional.ofNullable(listResultVO)
                    .map(ResultVO::getData)
                    .orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("ProductRemoteService.batchSearchChineseMedicine error:", e);
        }
        return Lists.newArrayList();
    }
}
