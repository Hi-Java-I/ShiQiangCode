package com.naiterui.ehp.bs.doctor.service.search.impl.strategy;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.SimpleSearchProductListRequest;
import com.drstrong.health.user.enums.AgencyEnum;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.doctor.remote.pro.ProductRemoteService;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.SimpleAggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.SimpleAggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.service.search.SimpleSearchStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 中西药搜索策略类
 */
@Service
@Slf4j
public class SimpleChineseAndWesternMedicineSearch implements SimpleSearchStrategy {

    @Autowired
    private ProductRemoteService productRemoteService;

    @Override
    public List<SimpleAggregateSearchResponse> search(SimpleAggregateSearchRequest request) {
        log.info("simpleCallWord 中西药查询:{}", JSON.toJSONString(request));
        SimpleSearchProductListRequest simpleSearchProductListRequest = new SimpleSearchProductListRequest();
        simpleSearchProductListRequest.setKey(request.getKey());
        simpleSearchProductListRequest.setAgencyId(AgencyEnum.TONGLU.getCode());
        // 只查询西药  中成药
        simpleSearchProductListRequest.setProductTypeList(Lists.newArrayList(ProductTypeEnum.MEDICINE.getCode(), ProductTypeEnum.CHINESE_PATENT.getCode()));
        List<ProductListInfoVO> productListInfoVOList = productRemoteService.simplePharmacyMedicineSearch(simpleSearchProductListRequest);

        PageVO<ProductListInfoVO> pageVO = PageVO.newBuilder()
                .result(productListInfoVOList)
                .totalCount(ObjectUtil.isNull(productListInfoVOList) ? 0 : (int) productListInfoVOList.size())
                .pageNo(1)
                .pageSize(999)
                .build();
        SimpleAggregateSearchResponse simpleAggregateSearchResponse = new SimpleAggregateSearchResponse();
        simpleAggregateSearchResponse.setWesternMedicine(pageVO);
        simpleAggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue());
        return Lists.newArrayList(simpleAggregateSearchResponse);
    }
}
