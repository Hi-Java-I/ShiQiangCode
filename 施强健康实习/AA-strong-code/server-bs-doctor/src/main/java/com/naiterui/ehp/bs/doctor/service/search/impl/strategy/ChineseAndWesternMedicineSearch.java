package com.naiterui.ehp.bs.doctor.service.search.impl.strategy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.doctor.fegin.plus.RecomFeignPlus;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.AggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.SimilarOrOtherMedicineResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.AggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.service.IProductService;
import com.naiterui.ehp.bs.doctor.service.search.SearchStrategy;
import com.naiterui.ehp.bs.doctor.vo.param.ProductSearchParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 中西药搜索策略类
 */
@Service
@Slf4j
public class ChineseAndWesternMedicineSearch implements SearchStrategy {

    @Resource
    private IProductService productService;

    @Value("#{${doctor.agg.limit.map:{chineseAndWestern:3,health:3,commonly:3,protocol:3,recommend:3}}}")
    private Map<String,Integer> aggLimitMap;


    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Override
    public List<AggregateSearchResponse> search(AggregateSearchRequest request) {
        // 这里执行中西药和健康药品的搜索逻辑
        log.info("中西药/健康药品查询:{}", JSON.toJSONString(request));
        ProductSearchParam productSearchParam = new ProductSearchParam();
        productSearchParam.setDoctorId(request.getDoctorId());
        if (AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue().equals(request.getMedicineType())) {
            productSearchParam.setNum(request.getIsAgg() ? aggLimitMap.get("chineseAndWestern") : request.getNum());
        }
        if (AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue().equals(request.getMedicineType())) {
            productSearchParam.setNum(request.getIsAgg() ? aggLimitMap.get("health") : request.getNum());
        }
        productSearchParam.setPage(request.getPage());
        productSearchParam.setKey(request.getKey());
        productSearchParam.setIncludePackageInfo(true);
        productSearchParam.setCategoryId(request.getCategoryId());
        productSearchParam.setProductType(request.getMedicineType());
        if (StrUtil.isNotBlank(request.getKey())) {
            //查询诊断id列表
            Set<Long> listResult = recomFeignPlus.selectIdByDiagnosisName(request.getKey());
            List<Integer> diagnoses = (listResult != null && CollUtil.isNotEmpty(listResult))
                    ? new ArrayList<>(listResult).stream().map(Long::intValue).collect(Collectors.toList())
                    : null;
            productSearchParam.setDiagnoses(diagnoses);
        }
        SimilarOrOtherMedicineResponse similarOrOtherMedicineResponse = productService.searchProductListV2(productSearchParam);
        List<AggregateSearchResponse> aggregateSearchResponses = new ArrayList<>();
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        aggregateSearchResponse.setSort(request.getSort());
        if (AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue().equals(request.getMedicineType())) {
            aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue());
            aggregateSearchResponse.setWesternMedicine(similarOrOtherMedicineResponse.getOtherMedicine());
        } else if (AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue().equals(request.getMedicineType())) {
            aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue());
            aggregateSearchResponse.setHealthMedicine(similarOrOtherMedicineResponse.getOtherMedicine());
        }
        //如果没有查到对应的中西药或者健康用品，就展示相似药品（若存在），否则不展示
        similarMedicineDeal(aggregateSearchResponses, similarOrOtherMedicineResponse);
        aggregateSearchResponses.add(aggregateSearchResponse);
        return aggregateSearchResponses;
    }

    /**
     * 相似药品
     *
     * @param aggregateSearchResponses
     * @param similarOrOtherMedicineResponse
     */
    private void similarMedicineDeal(List<AggregateSearchResponse> aggregateSearchResponses, SimilarOrOtherMedicineResponse similarOrOtherMedicineResponse) {
        PageVO<ProductListInfoVO> similarMedicine = similarOrOtherMedicineResponse.getSimilarMedicine();
        if (Objects.isNull(similarMedicine) || CollUtil.isEmpty(similarMedicine.getResult())) {
            return;
        }
        PageVO<ProductListInfoVO> otherMedicine = similarOrOtherMedicineResponse.getOtherMedicine();
        if (Objects.isNull(otherMedicine) || CollUtil.isEmpty(otherMedicine.getResult())) {
            AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
            aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.SIMILAR_MEDICINE.getValue());
            aggregateSearchResponse.setSimilarMedicine(similarMedicine);
            aggregateSearchResponses.add(aggregateSearchResponse);
        }
    }
}
