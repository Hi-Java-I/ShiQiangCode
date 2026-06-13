package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.vo.MedicationDetailVO;
import com.drstrong.health.common.vo.combination.CombinationMedicationVO;
import com.drstrong.health.product.enums.DictTypeEnum;
import com.drstrong.health.product.model.dto.DictDTO;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.dto.product.*;
import com.drstrong.health.product.model.entity.incentive.SkuIncentivePolicyEntity;
import com.drstrong.health.product.model.entity.product.PmsStoreSkuDiagnosis;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.QueryMedicinePriceReq;
import com.drstrong.health.product.model.request.product.SimpleSearchProductListRequest;
import com.drstrong.health.product.model.request.sku.QueryPrescriptionRecommendPolicyResponse;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoVO;
import com.drstrong.health.product.model.response.incentive.SkuPolicyDetailVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.activty.PackageManageRemoteApi;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.drstrong.health.product.remote.api.incentive.IncentiveBusinessRemoteApi;
import com.drstrong.health.product.remote.api.incentive.IncentiveManageRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.api.product.SkuBusinessRemoteApi;
import com.drstrong.health.product.remote.model.request.incentive.QueryAgreementSkuPolicyRequest;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/11 11:18
 */
@Component
@Slf4j
public class ProductFeignPlus {
    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private IncentiveBusinessRemoteApi incentiveBusinessRemoteApi;

    @Resource
    private IncentiveManageRemoteApi incentiveManageRemoteApi;

    @Resource
    private ChineseRemoteApi chineseRemoteApi;

    @Resource
    private SkuBusinessRemoteApi skuBusinessRemoteApi;

    @Resource
    private PackageManageRemoteApi packageManageRemoteApi;

    public SkuIncentivePolicyEntity queryPolicyBaseBySkuCode(String skuCode) {
        log.info("ProductFeignPlus queryPolicyBaseBySkuCode param:{}", skuCode);
        if (ObjectUtil.isNull(skuCode)) {
            throw new BusinessException("skuCode不能为空");
        }
        ResultVO<SkuIncentivePolicyEntity> resultVO = incentiveManageRemoteApi.queryPolicyBaseBySkuCode(skuCode);
        if (!resultVO.isSuccess() || resultVO.getData() == null) {
            throw new BusinessException("查询政策失败");
        }
        log.info("ProductFeignPlus queryPolicyBaseBySkuCode param:{}, response={}", skuCode, resultVO);
        return resultVO.getData();
    }

    public List<GenerateCombinedProductCodeDTO> generateCombinedProductCode(List<GenerateCombinedProductCodeDTO> dtos) {
        if (ObjectUtil.isNull(dtos) || ArrayUtil.isEmpty(dtos)) {
            throw new BusinessException("生成组合商品编码code不能为空");
        }
        ResultVO<List<GenerateCombinedProductCodeDTO>> resultVO = productBussinessRemoteApi.generateCombinedProductCode(dtos);
        if (!resultVO.isSuccess() || ArrayUtil.isEmpty(resultVO.getData())) {
            throw new BusinessException("生成组合商品编码失败");
        }
        return resultVO.getData();
    }

    public List<SkuPolicyDetailVO> listAgreementSkuPolicy(List<QueryAgreementSkuPolicyRequest> requests) {
        log.info("ProductFeignPlus listAgreementSkuPolicy param:{}", JSONArray.toJSONString(requests));
        if (ObjectUtil.isNull(requests) || ArrayUtil.isEmpty(requests)) {
            return Collections.emptyList();
        }
        try {
            ResultVO<List<SkuPolicyDetailVO>> listResultVO = incentiveBusinessRemoteApi.listAgreementSkuPolicy(requests);
            if (!listResultVO.isSuccess() || ArrayUtil.isEmpty(listResultVO.getData())) {
                return Collections.emptyList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("调用ProductFeignPlus listAgreementSkuPolicy 接口返回失败,参数为:{}", requests, e.getMessage());
        }
        return Collections.emptyList();
    }

    public Map<String, Boolean> skuHasPolicy(List<QueryAgreementSkuPolicyRequest> requests) {
        log.info("ProductFeignPlus skuHasPolicy param:{}", JSONArray.toJSONString(requests));
        if (ObjectUtil.isNull(requests) || ArrayUtil.isEmpty(requests)) {
            return MapUtil.empty();
        }
        try {
            ResultVO<Map<String, Boolean>> mapResultVO = incentiveBusinessRemoteApi.skuHasPolicy(requests);
            if (!mapResultVO.isSuccess() || ObjectUtil.isNull(mapResultVO.getData())) {
                return MapUtil.empty();
            }
            return mapResultVO.getData();
        } catch (Exception e) {
            log.error("调用ProductFeignPlus listAgreementSkuPolicy 接口返回失败,参数为:{}", requests, e.getMessage());
        }
        return MapUtil.empty();
    }

    public List<ChineseSkuInfoVO> listBySkuCode(Set<String> skuCodeList) {
        log.info("ProductFeignPlus listBySkuCode request:{}", skuCodeList);
        try {
            ResultVO<List<ChineseSkuInfoVO>> result = chineseRemoteApi.listBySkuCode(skuCodeList);
            if (!result.isSuccess() || CollUtil.isEmpty(result.getData())) {
                return Collections.emptyList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("调用ProductFeignPlus listBySkuCode 接口返回失败,参数为:{}", skuCodeList, e);
        }
        return Collections.emptyList();
    }

    /**
     * 根据字典类型获取字典数据
     *
     * @param dictType
     * @return
     */
    public List<DictDTO> getDictByType(String dictType) {
        try {
            if (StrUtil.isBlank(dictType)) {
                return Lists.newArrayList();
            }
            ResultVO<List<DictDTO>> resultVO = productBussinessRemoteApi.getDictByType(dictType);
            if (Objects.isNull(resultVO) || Objects.isNull(resultVO.getData())) {
                return Lists.newArrayList();
            }
            return resultVO.getData();
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.getDictByType an error occurred,param:{}", dictType, e);
            return Lists.newArrayList();
        }
    }

    /**
     * 获取中药默认展示图片
     *
     * @return
     */
    public Map<Integer, String> getChinesefDefaultImage() {
        List<DictDTO> dictDTOList = this.getDictByType(DictTypeEnum.CHINESE_SHOW_IMAGE_DICT.getCode());
        return dictDTOList.stream().collect(Collectors.toMap(s -> Integer.valueOf(s.getDictCode()), DictDTO -> DictDTO.getDictValue()));
    }

    /**
     * 获取中药默认展示图片
     *
     * @param dosageType 协定方剂型
     * @return
     */
    public String getChinesefDefaultImage(Integer dosageType) {
        if (Objects.isNull(dosageType)) {
            return CharSequenceUtil.EMPTY;
        }
        List<DictDTO> dictDTOList = this.getDictByType(DictTypeEnum.CHINESE_SHOW_IMAGE_DICT.getCode());
        Map<Integer, String> map = dictDTOList.stream().collect(Collectors.toMap(s -> Integer.valueOf(s.getDictCode()), DictDTO -> DictDTO.getDictValue()));
        return map.getOrDefault(dosageType, CharSequenceUtil.EMPTY);
    }

    public List<QueryPrescriptionRecommendPolicyResponse> queryPrescriptionRecommendPolicy(Set<String> skuCodes) {
        log.info("ProductFeignPlus queryPrescriptionRecommendPolicy skuCode:{},agencyId:{}", skuCodes);
        if (CollUtil.isEmpty(skuCodes)) {
            return Collections.emptyList();
        }
        try {
            ResultVO<List<QueryPrescriptionRecommendPolicyResponse>> resp = incentiveManageRemoteApi.queryPrescriptionRecommendPolicy(skuCodes);
            if (!resp.isSuccess() || ObjectUtil.isNull(resp) || ObjectUtil.isNull(resp.getData())) {
                return Collections.emptyList();
            }
            return resp.getData();
        } catch (Exception e) {
            log.error("调用ProductFeignPlus queryPrescriptionRecommendPolicy 接口返回失败,参数为:{}", skuCodes);
        }
        return Collections.emptyList();
    }

    public Map<Long, List<SkuLabelInfoVO>> getSkuLabelInfo(Set<Long> skuIdList, Boolean enableCompatibleOld, Long agencyId) {
        log.info("ProductFeignPlus getSkuLabelInfo param:{},{},{}", skuIdList, enableCompatibleOld, agencyId);
        if (CollUtil.isEmpty(skuIdList)) {
            return Maps.newHashMap();
        }
        try {
            ResultVO<Map<Long, List<SkuLabelInfoVO>>> skuLabelInfo = productBussinessRemoteApi.getSkuLabelInfo(skuIdList, enableCompatibleOld, agencyId);
            return Optional.ofNullable(skuLabelInfo).map(ResultVO::getData).orElse(Maps.newHashMap());
        } catch (Exception e) {
            log.error("调用ProductFeignPlus getSkuLabelInfo 接口返回失败,参数为:{},{},{}", skuIdList, enableCompatibleOld, agencyId, e);
        }
        return Maps.newHashMap();
    }

    public List<PackageInfoVO> queryPackageInfoVOList(List<CombinationMedicationVO> combinationMedicationList) {
        if (CollUtil.isEmpty(combinationMedicationList)) {
            return Lists.newArrayList();
        }
        try {
            List<MedicationDetailVO> medicationDetailVOS = BeanUtil.copyToList(combinationMedicationList, MedicationDetailVO.class);
            ResultVO<List<PackageInfoVO>> resp = packageManageRemoteApi.queryPackageInfoVOList(medicationDetailVOS);
            if (ObjectUtil.isNull(resp) || ObjectUtil.isNull(resp.getData()) || !resp.isSuccess()) {
                log.warn("调用ProductFeignPlus queryPackageInfoVOList 接口返回失败, 说明没有套餐, 参数为:{}", JSONObject.toJSONString(combinationMedicationList));
                return Lists.newArrayList();
            }
            return resp.getData();
        } catch (Exception e) {
            log.warn("调用ProductFeignPlus queryPackageInfoVOList 接口返回失败, e", e);
        }
        return Lists.newArrayList();
    }

    /**
     * 西药信息
     *
     * @param medicineDetailReq
     * @return
     */
    public List<MedicineDetailInfoVO> queryMedicineDetailInfoVOList(MedicineDetailReq medicineDetailReq) {
        log.info("ProductFeignPlus queryMedicineDetailInfoVOList medicineDetailReq:{}", JSONObject.toJSONString(medicineDetailReq));
        if (CollUtil.isEmpty(medicineDetailReq.getRecommendSkuInfoList())) {
            return Collections.emptyList();
        }
        try {
            ResultVO<List<MedicineDetailInfoVO>> resp = productBussinessRemoteApi.getMedicineDetailInfoList(medicineDetailReq);
            return Optional.ofNullable(resp).map(ResultVO::getData).orElse(Collections.emptyList());
        } catch (Exception e) {
            log.warn("调用ProductFeignPlus queryMedicineDetailInfoVOList 接口返回失败, sku药品信息, 参数为:{},e:", JSONObject.toJSONString(medicineDetailReq),e);
        }
        return Collections.emptyList();
    }

    /**
     * 获取西药详情兼容老架构
     *
     * @param queryMedicinePriceReq
     * @return
     */
    public List<MedicinePriceInfoVO> queryMedicineDetailInfoVOListV2(QueryMedicinePriceReq queryMedicinePriceReq) {
        log.info("ProductFeignPlus queryMedicineDetailInfoVOListV2 queryMedicinePriceReq:{}", JSONObject.toJSONString(queryMedicinePriceReq));
        if (CollUtil.isEmpty(queryMedicinePriceReq.getRecommendSkuInfoList())) {
            return Collections.emptyList();
        }
        try {
            ResultVO<List<MedicinePriceInfoVO>> resp = productBussinessRemoteApi.getMedicinePriceInfo(queryMedicinePriceReq);
            return Optional.ofNullable(resp).map(ResultVO::getData).orElse(Collections.emptyList());
        } catch (Exception e) {
            log.warn("调用ProductFeignPlus queryMedicineDetailInfoVOListV2 接口返回失败, sku药品信息, 参数为:{},e:", JSONObject.toJSONString(queryMedicinePriceReq), e);
        }
        return Collections.emptyList();
    }

    /**
     * 查询中药
     *
     * @param queryAgencySkuRequestList
     * @return
     */
    public List<ProductDetailInfoDTO> queryProductDetailsByAgencySku(List<QueryAgencySkuRequest> queryAgencySkuRequestList){
        log.info("ProductFeignPlus queryProductDetailsByAgencySku queryAgencySkuRequestList:{}", JSONObject.toJSONString(queryAgencySkuRequestList));
        if (CollUtil.isEmpty(queryAgencySkuRequestList)) {
            return Collections.emptyList();
        }
        try {
            ResultVO<List<ProductDetailInfoDTO>> resp = skuBusinessRemoteApi.queryProductDetailsByAgencySku(queryAgencySkuRequestList);
            return Optional.ofNullable(resp).map(ResultVO::getData).orElse(Collections.emptyList());
        } catch (Exception e) {
            log.warn("调用ProductFeignPlus queryProductDetailsByAgencySku 接口返回失败, sku信息, 参数为:{},e:", JSONObject.toJSONString(queryAgencySkuRequestList),e);
        }
        return Collections.emptyList();
    }

    /**
     * 查询商品sku诊断信息
     * @return
     */
    public List<PmsStoreSkuDiagnosis> getSkuDiagnosisList() {
        try {
            ResultVO<List<PmsStoreSkuDiagnosis>> resp = productBussinessRemoteApi.getSkuDiagnosisInfoAll();
            log.info("调用ProductFeignPlus getSkuDiagnosisList 查询sku诊断信息, result:{}", JSONObject.toJSONString(resp));
            if (ObjectUtil.isNull(resp) || ObjectUtil.isNull(resp.getData()) || !resp.isSuccess()) {
                return Lists.newArrayList();
            }
            return resp.getData();
        } catch (Exception e) {
            log.warn("调用ProductFeignPlus getSkuDiagnosisList 接口返回失败, sku诊断信息, e:", e);
        }
        return Lists.newArrayList();
    }

    /**
     * 查询商品sku标签信息
     *
     * @return
     */
    public Map<String, List<SkuLabelInfoVO>> getLabelInfoBySkuCode(Set<String> skuCodeList) {
        try {
            ResultVO<Map<String, List<SkuLabelInfoVO>>> resp = productBussinessRemoteApi.getLabelInfoBySkuCode(skuCodeList);
            log.info("调用ProductFeignPlus getLabelInfoBySkuCode 查询sku标签信息, result:{}", JSONObject.toJSONString(resp));
            if (ObjectUtil.isNull(resp) || ObjectUtil.isNull(resp.getData()) || !resp.isSuccess()) {
                return Maps.newHashMap();
            }
            return resp.getData();
        } catch (Exception e) {
            log.warn("调用ProductFeignPlus getLabelInfoBySkuCode 接口返回失败", e);
        }
        return Maps.newHashMap();
    }

    public List<ProductListInfoVO> simplePharmacyMedicineSearch(SimpleSearchProductListRequest request) {
        log.info("ProductFeignPlus simplePharmacyMedicineSearch request:{}", JSONObject.toJSONString(request));
        try {
            ResultVO<List<ProductListInfoVO>> resp = productBussinessRemoteApi.simplePharmacyMedicineSearch(request);
            log.info("调用ProductFeignPlus simplePharmacyMedicineSearch 各端搜索商品列表（模糊搜索）, result:{}", JSONObject.toJSONString(resp));
            if (ObjectUtil.isNull(resp) || ObjectUtil.isNull(resp.getData()) || !resp.isSuccess()) {
                return Lists.newArrayList();
            }
            return resp.getData();
        } catch (Exception e) {
            log.warn("调用ProductFeignPlus simplePharmacyMedicineSearch 接口返回失败, sku诊断信息, e:", e);
        }
        return Lists.newArrayList();
    }
}
