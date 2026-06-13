package com.naiterui.ehp.bs.cms.modules.combination.feign.plus;

import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.request.product.QuerySkuDetailByNameReq;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class ProductBussinessPlus {

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;


    public List<MedicineDetailInfoVO> getMedicineDetailByName(QuerySkuDetailByNameReq querySkuDetailByNameReq) {
        log.info("ProductBussinessPlus getMedicineDetailByName:{}", querySkuDetailByNameReq);
        try {
            ResultVO<List<MedicineDetailInfoVO>> medicineDetailByName = productBussinessRemoteApi.getMedicineDetailByName(querySkuDetailByNameReq);
            return Optional.ofNullable(medicineDetailByName).map(ResultVO::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("ProductBussinessPlus getMedicineDetailByName error:", e);
            return Lists.newArrayList();
        }
    }
}
