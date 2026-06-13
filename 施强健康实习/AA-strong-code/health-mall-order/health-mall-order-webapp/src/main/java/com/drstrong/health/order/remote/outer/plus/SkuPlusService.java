package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.old.prescription.RecommendDetailVO;
import com.drstrong.health.product.model.dto.medicine.MedicineUsageDTO;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.SkuBusinessRemoteApi;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.b2c.mall.HealthPrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 调用 mall_product 的 sku 相关的远程接口封装
 *
 * @author liuqiuyi
 * @date 2023/8/28 15:09
 */
@Service
@Slf4j
public class SkuPlusService {
    @Resource
    SkuBusinessRemoteApi skuBusinessRemoteApi;


    /**
     * 根据处方详情，查询商品详细信息
     *
     * @author liuqiuyi
     * @date 2023/8/28 15:11
     */
    public List<ProductDetailInfoDTO> queryProductDetailsByRecommendDetail(RecommendDetailVO recommendDetailVO) {
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = buildQueryAgencyRequestList(recommendDetailVO);
        if (Objects.isNull(queryAgencySkuRequestList)) {
            log.info("invoke skuBusinessRemoteApi.queryProductDetailsByAgencySku param is null");
            return Lists.newArrayList();
        }
        return queryProductDetailsByAgencySku(queryAgencySkuRequestList);
    }

    private List<ProductDetailInfoDTO> queryProductDetailsByAgencySku(List<QueryAgencySkuRequest> queryAgencySkuRequestList){
        try {
            log.info("invoke skuBusinessRemoteApi.queryProductDetailsByAgencySku() param:{}", queryAgencySkuRequestList);
            ResultVO<List<ProductDetailInfoDTO>> listResultVO = skuBusinessRemoteApi.queryProductDetailsByAgencySku(queryAgencySkuRequestList);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.info("invoke skuBusinessRemoteApi.queryProductDetailsByAgencySku() result is error! result:{}", listResultVO);
                return Lists.newArrayList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke skuBusinessRemoteApi.queryProductDetailsByAgencySku() an error occurred!", e);
            throw new BusinessException("查询商品信息失败");
        }
    }

    public Map<String, ProductDetailInfoDTO> queryProductDetailsByRecommendDetailToSkuCodeMap(List<QueryAgencySkuRequest> queryAgencySkuRequestList) {
        return queryProductDetailsByAgencySku(queryAgencySkuRequestList).stream().collect(Collectors.toMap(ProductDetailInfoDTO::getSkuCode, dto -> dto, (v1, v2) -> v1));
    }

    /**
     * 组装查询商品信息的参数
     */
    private List<QueryAgencySkuRequest> buildQueryAgencyRequestList(RecommendDetailVO recommendDetailVO) {
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = Lists.newArrayList();
        // 获取中西药处方的查询参数
        if (CollectionUtil.isNotEmpty(recommendDetailVO.getPrescriptionVOList())) {
            queryAgencySkuRequestList = recommendDetailVO.getPrescriptionVOList().stream()
                    .filter(mallPrescriptionCartVO -> CollectionUtil.isNotEmpty(mallPrescriptionCartVO.getMallPrescriptionVOs()))
                    .flatMap(mallPrescriptionCartVO -> mallPrescriptionCartVO.getMallPrescriptionVOs().stream())
                    .flatMap(mallPrescriptionVO -> mallPrescriptionVO.getPrescriptionDetailList().stream())
                    .map(mallPrescriptionDetailVO -> QueryAgencySkuRequest.builder()
                            .agencyId(Long.valueOf(mallPrescriptionDetailVO.getAgencyId()))
                            .skuId(mallPrescriptionDetailVO.getSkuId())
                            .recommendType(mallPrescriptionDetailVO.getRecomType())
                            .build()).collect(Collectors.toList());
        }
        // 获取健康辅助方的查询参数
        if (CollectionUtil.isNotEmpty(recommendDetailVO.getHealthPrescriptionVOList())) {
            List<QueryAgencySkuRequest> healthQueryAgencySkuRequestList = Lists.newArrayListWithCapacity(recommendDetailVO.getHealthPrescriptionVOList().size());
            for (HealthPrescriptionVO healthPrescriptionVO : recommendDetailVO.getHealthPrescriptionVOList()) {
                healthPrescriptionVO.getDetailVOS().forEach(healthRecomDetailVO -> {
                    QueryAgencySkuRequest queryAgencySkuRequest = QueryAgencySkuRequest.builder()
                            .agencyId(Long.valueOf(healthPrescriptionVO.getAgencyId()))
                            .skuId(healthRecomDetailVO.getSkuId())
                            .recommendType(PrescriptionTypeEnum.HEALTH_TYPE.getCode())
                            .build();
                    healthQueryAgencySkuRequestList.add(queryAgencySkuRequest);
                });
            }
            queryAgencySkuRequestList.addAll(healthQueryAgencySkuRequestList);
        }
        return queryAgencySkuRequestList;
    }

	/**
	 * 根据 skuCode 查询药品的用法用量,并返回 map 结果
	 *
	 * @author liuqiuyi
	 * @date 2023/12/29 15:34
	 */
	public Map<String,MedicineUsageDTO> queryMedicineUsageBySkuCodeToMap(Set<String> skuCodes) {
		return queryMedicineUsageBySkuCode(skuCodes).stream().collect(Collectors.toMap(MedicineUsageDTO::getSkuCode, dto -> dto, (v1, v2) -> v1));
	}

	/**
	 * 根据 skuCode 查询药品的用法用量
	 *
	 * @author liuqiuyi
	 * @date 2023/12/29 15:34
	 */
	public List<MedicineUsageDTO> queryMedicineUsageBySkuCode(Set<String> skuCodes) {
		if (CollectionUtil.isEmpty(skuCodes)) {
			log.warn("invoke skuBusinessRemoteApi.queryMedicineUsageBySkuCode() param is null");
			return Lists.newArrayList();
		}
		try {
			log.info("invoke skuBusinessRemoteApi.queryMedicineUsageBySkuCode() param:{}", skuCodes);
			ResultVO<List<MedicineUsageDTO>> listResultVO = skuBusinessRemoteApi.queryMedicineUsageBySkuCode(skuCodes);
			if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
				log.info("invoke skuBusinessRemoteApi.queryMedicineUsageBySkuCode() result is error! result:{}", listResultVO);
				return Lists.newArrayList();
			}
			return listResultVO.getData();
		} catch (Exception e) {
			log.error("invoke skuBusinessRemoteApi.queryMedicineUsageBySkuCode() an error occurred!", e);
		}
		return Lists.newArrayList();
	}
}
