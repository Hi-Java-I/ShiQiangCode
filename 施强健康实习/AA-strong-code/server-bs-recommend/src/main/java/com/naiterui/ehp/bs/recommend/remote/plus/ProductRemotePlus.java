package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.product.model.dto.medicine.MedicineUsageDTO;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.dto.product.GenerateCombinedProductCodeDTO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.enums.UpOffEnum;
import com.drstrong.health.product.model.request.chinese.ChineseManagerSkuRequest;
import com.drstrong.health.product.model.request.chinese.QueryChineseSkuRequest;
import com.drstrong.health.product.model.request.product.v3.ProductManageQueryRequest;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.product.model.request.store.QueryStoreRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.chinese.ChineseManagerSkuVO;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoExtendVO;
import com.drstrong.health.product.model.response.product.ProductInfoVO;
import com.drstrong.health.product.model.response.product.v3.AgreementSkuInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.api.chinese.ChineseManagerRemoteApi;
import com.drstrong.health.product.remote.api.chinese.ChineseMedicineRemoteApi;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.api.product.SkuBusinessRemoteApi;
import com.drstrong.health.product.remote.api.servicePackage.ServicePackageRemoteApi;
import com.drstrong.health.product.remote.api.store.StoreBusinessRemoteApi;
import com.drstrong.health.product.remote.model.ChineseMedicineDTO;
import com.drstrong.health.product.remote.model.SkuChineseAgencyDTO;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProductRemotePlus {

    @Resource
    private ChineseManagerRemoteApi chineseManagerRemoteApi;

    @Resource
    private ChineseRemoteApi chineseRemoteApi;

    @Resource
    SkuBusinessRemoteApi skuBusinessRemoteApi;

    @Resource
    StoreBusinessRemoteApi storeBusinessRemoteApi;

    @Resource
    private ChineseMedicineRemoteApi chineseMedicineRemoteApi;

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private ServicePackageRemoteApi servicePackageRemoteApi;

    public PageVO<ChineseManagerSkuVO> pageChineseManagerSku(ChineseManagerSkuRequest request) {
        log.info("invoke pageChineseManagerSku param:{}", request);
        try {
            ResultVO<PageVO<ChineseManagerSkuVO>> resultVO = chineseManagerRemoteApi.pageChineseManagerSku(request);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke pageChineseManagerSku result is error!, result:{}", JSON.toJSONString(resultVO));
                return new PageVO<>();
            }
            return resultVO.getData();
        } catch (Exception e) {
            log.error("invoke pageChineseManagerSku  an error occurred!", e);
            return new PageVO<>();
        }
    }





    /**
     * @see ProductTypeEnum
     * @return 编码
     */
    public List<GenerateCombinedProductCodeDTO> generateCombinedProductCode(List<GenerateCombinedProductCodeDTO> generateCombinedProductCodeDTOS) {
        if (Objects.isNull(generateCombinedProductCodeDTOS)){
            log.info("generateCombinedProductCode code is null");
            return Collections.emptyList();
        }
        try {
            ResultVO<List<GenerateCombinedProductCodeDTO>> result = productBussinessRemoteApi.generateCombinedProductCode(generateCombinedProductCodeDTOS);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("调用product接口出错,返回失败,请求的参数为:{},返回值为:{}", JSONUtil.toJsonStr(generateCombinedProductCodeDTOS), JSONUtil.toJsonStr(result));
                return Collections.emptyList();
            }
            return result.getData();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("调用product接口出错,请求的参数为:{},异常信息为:{}", JSONUtil.toJsonStr(generateCombinedProductCodeDTOS), e);
            throw new BusinessException("调用product接口失败!");
        }
    }



    public List<ChineseMedicineDTO> getChineseMedicineDTOListByIds(Set<Long> ids) {
        log.info("invoke getChineseMedicineDTOListByIds param:{}", ids);
        try {
            ResultVO<List<ChineseMedicineDTO>> resultVO = chineseRemoteApi.getChineseMedicineDTOListByIds(ids);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke getChineseMedicineDTOListByIds result is error!, result:{}", JSON.toJSONString(resultVO));
                return Collections.emptyList();
            }
            return resultVO.getData();
        } catch (Exception e) {
            log.error("invoke getChineseMedicineDTOListByIds  an error occurred!", e);
            return Collections.emptyList();
        }
    }


    public Map<Long,Long> listStoreAgencyIdMap(Set<Long> storeIds){
        if (CollectionUtil.isEmpty(storeIds)) return new HashMap<>();
        return Optional.ofNullable(listStoreByAgencyIds(storeIds)).orElse(new ArrayList<AgencyStoreVO>()).stream().collect(Collectors.toMap(AgencyStoreVO::getAgencyId, AgencyStoreVO::getStoreId));
    }
    public List<AgencyStoreVO> listStoreByAgencyIds(Set<Long> agencyIds) {
        log.info("invoke chineseRemoteApi.listStoreByAgencyIds() param:{}", JSON.toJSONString(agencyIds));
        try {
            ResultVO<List<AgencyStoreVO>> listResultVO = chineseRemoteApi.listStoreByAgencyIds(agencyIds);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke chineseRemoteApi.listStoreByAgencyIds() return result is error!,result:{}", JSON.toJSONString(listResultVO));
                return Lists.newArrayList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke chineseRemoteApi.listStoreByAgencyIds() an error occurred!", e);
            return Lists.newArrayList();
        }
    }

    public List<SkuChineseAgencyDTO> getChineseMedicineDTOListByIds(Set<Long> ids, Integer skuStatus) {
        log.info("invoke listSkuChineseAgencyDTO param:{}", ids);
        try {
            ResultVO<List<SkuChineseAgencyDTO>> resultVO = chineseMedicineRemoteApi.listSkuChineseAgencyDTO( skuStatus,ids);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke listSkuChineseAgencyDTO result is error!, result:{}", JSON.toJSONString(resultVO));
                return Collections.emptyList();
            }
            return resultVO.getData();
        } catch (Exception e) {
            log.error("invoke listSkuChineseAgencyDTO  an error occurred!", e);
            return Collections.emptyList();
        }
    }

    /**
     * 根据skuCode查询用法用量
     *
     * @author liuqiuyi
     * @date 2023/7/14 15:37
     */
    public List<MedicineUsageDTO> queryMedicineUsageBySkuCode(Set<String> skuCodes) {
        log.info("invoke queryMedicineUsageBySkuCode param:{}", skuCodes);
        try {
            ResultVO<List<MedicineUsageDTO>> listResultVO = skuBusinessRemoteApi.queryMedicineUsageBySkuCode(skuCodes);
            log.info("invoke queryMedicineUsageBySkuCode param:{}, listResultVO={}", skuCodes, listResultVO);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke queryMedicineUsageBySkuCode result is error!, result:{}", JSON.toJSONString(listResultVO));
                return Lists.newArrayList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke queryMedicineUsageBySkuCode  an error occurred!", e);
            return Lists.newArrayList();
        }
    }

    public Map<Long, AgencyStoreVO> queryStoreToMap(Set<Long> agencyIds) {
        return queryStoreByParam(agencyIds).stream().collect(Collectors.toMap(AgencyStoreVO::getAgencyId, dto -> dto, (v1, v2) -> v1));
    }

    /**
     * 查询店铺信息
     *
     * @author liuqiuyi
     * @date 2023/7/14 15:37
     */
    public List<AgencyStoreVO> queryStoreByParam(Set<Long> agencyIds) {
        log.info("invoke queryStoreByParam param:{}", agencyIds);
        if (CollectionUtils.isEmpty(agencyIds)) {
            return Lists.newArrayList();
        }
        try {
            QueryStoreRequest queryStoreRequest = QueryStoreRequest.builder().agencyIds(agencyIds).build();
            ResultVO<List<AgencyStoreVO>> listResultVO = storeBusinessRemoteApi.queryStoreByParam(queryStoreRequest);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke queryStoreByParam result is error!, result:{}", JSON.toJSONString(listResultVO));
                return Lists.newArrayList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke queryStoreByParam  an error occurred!", e);
            return Lists.newArrayList();
        }
    }

    /**
     * 分页查询sku信息
     *
     * @author liuqiuyi
     * @date 2023/7/14 15:37
     */
    public PageVO<AgreementSkuInfoVO> pageQuerySkuInfo(String searchKey, Long agencyId, Integer pageNo, Integer pageSize) {
        ProductManageQueryRequest productManageQueryRequest = ProductManageQueryRequest.builder()
                .key(searchKey)
                .skuStatusList(Sets.newHashSet(UpOffEnum.getIsUpCode()))
                .agencyId(agencyId)
                .build();
        productManageQueryRequest.setPageNo(pageNo);
        productManageQueryRequest.setPageSize(pageSize);
        log.info("invoke skuBusinessRemoteApi.pageQuerySkuInfo param:{}", JSONUtil.toJsonStr(productManageQueryRequest));
        try {
            ResultVO<PageVO<AgreementSkuInfoVO>> listResultVO = skuBusinessRemoteApi.pageQuerySkuInfo(productManageQueryRequest);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke skuBusinessRemoteApi.pageQuerySkuInfo result is error!, result:{}", JSON.toJSONString(listResultVO));
                return PageVO.newBuilder().result(Lists.newArrayList()).totalCount(0).pageNo(productManageQueryRequest.getPageNo()).pageSize(productManageQueryRequest.getPageSize()).build();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke skuBusinessRemoteApi.pageQuerySkuInfo an error occurred!", e);
            return PageVO.newBuilder().result(Lists.newArrayList()).totalCount(0).pageNo(productManageQueryRequest.getPageNo()).pageSize(productManageQueryRequest.getPageSize()).build();
        }
    }

    /**
     * 根据skuId和agencyId查询新架构中的sku
     *
     * @author liuqiuyi
     * @date 2024/4/1 17:55
     */
    public List<ProductDetailInfoDTO> queryProductDetailsByAgencySku(List<QueryAgencySkuRequest> queryAgencySkuRequestList){
        try {
            ResultVO<List<ProductDetailInfoDTO>> listResultVO = skuBusinessRemoteApi.queryProductDetailsByAgencySku(queryAgencySkuRequestList);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke skuBusinessRemoteApi.queryProductDetailsByAgencySku result is error!,param:{}, result:{}", JSON.toJSONString(queryAgencySkuRequestList), JSON.toJSONString(listResultVO));
            } else {
                return listResultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke skuBusinessRemoteApi.queryProductDetailsByAgencySku an error occurred!", e);
        }
        return Lists.newArrayList();
    }

    public List<SkuBaseDetailInfoResponse> querySkuBaseDetailInfoBySkuCodes(List<QueryAgencySkuRequest> queryAgencySkuRequestList) {
        try {
            ResultVO<List<SkuBaseDetailInfoResponse>> listResultVO = skuBusinessRemoteApi.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
            log.info("querySkuBaseDetailInfoBySkuCodes param={}, response={}", queryAgencySkuRequestList, listResultVO);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke skuBusinessRemoteApi.querySkuBaseDetailInfoBySkuCodes result is error!,param:{}, result:{}", JSON.toJSONString(queryAgencySkuRequestList), JSON.toJSONString(listResultVO));
            } else {
                return listResultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke skuBusinessRemoteApi.querySkuBaseDetailInfoBySkuCodes an error occurred!", e);
        }
        return Lists.newArrayList();
    }

    public Map<Long, List<SkuBaseDetailInfoResponse>> batchQuerySkuBaseDetailInfoBySkuCodes(Map<Long, List<QueryAgencySkuRequest>> batchQueryAgencySkuRequestListMap) {
        try {
            ResultVO<Map<Long, List<SkuBaseDetailInfoResponse>> > listResultVO = skuBusinessRemoteApi.batchQuerySkuBaseDetailInfoBySkuCodes(batchQueryAgencySkuRequestListMap);
            log.info("batchQuerySkuBaseDetailInfoBySkuCodes param={}, response={}", batchQueryAgencySkuRequestListMap, listResultVO);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke skuBusinessRemoteApi.batchQuerySkuBaseDetailInfoBySkuCodes result is error!,param:{}, result:{}", JSON.toJSONString(batchQueryAgencySkuRequestListMap), JSON.toJSONString(listResultVO));
            } else {
                return listResultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke skuBusinessRemoteApi.querySkuBaseDetailInfoBySkuCodes an error occurred!", e);
        }
        return Maps.newHashMap();
    }

    public List<ChineseSkuInfoExtendVO> queryChineseSku(QueryChineseSkuRequest queryChineseSkuRequest) {
        log.info("invoke chineseRemoteApi.listStoreByAgencyIds() param:{}", JSON.toJSONString(queryChineseSkuRequest));
        try {
            ResultVO<ProductInfoVO> productInfoVOResultVO = chineseRemoteApi.queryStoreSku(queryChineseSkuRequest);
            if (Objects.isNull(productInfoVOResultVO) || !productInfoVOResultVO.isSuccess()) {
                log.error("invoke chineseRemoteApi.queryStoreSku() return result is error!,result:{}", JSON.toJSONString(productInfoVOResultVO));
                return Lists.newArrayList();
            }
            return Optional.ofNullable(productInfoVOResultVO.getData()).map(ProductInfoVO::getChineseSkuInfoExtendVOList).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("invoke chineseRemoteApi.queryStoreSku() an error occurred!", e);
            return Lists.newArrayList();
        }
    }

    public ServicePackageDetailVO queryPackageDetail(String servicePackageCode) {
        log.info("invoke servicePackageRemoteApi.detail() param:{}", servicePackageCode);
        try {
            ResultVO<ServicePackageDetailVO> result = servicePackageRemoteApi.detail(servicePackageCode);
            if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
                log.info("invoke servicePackageRemoteApi.detail() return result is success!,result:{}", JSON.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke servicePackageRemoteApi.detail() an error occurred!", e);
        }
        return null;
    }

    public Map<String, String> getSkuImageInfo(Set<String> skuCodes) {
        log.info("invoke servicePackageRemoteApi.getSkuImageInfo() param:{}", skuCodes);
        try {
            ResultVO<Map<String, String>> result = productBussinessRemoteApi.getSkuImageInfo(skuCodes);
            if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
                log.info("invoke servicePackageRemoteApi.getSkuImageInfo() return result is success!,result:{}", JSON.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke servicePackageRemoteApi.getSkuImageInfo() an error occurred!", e);
        }
        return null;
    }
}
