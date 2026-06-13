package com.naiterui.ehp.bs.recommend.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.product.model.response.result.ResultVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ServiceNameConstants.ORDER)
public interface OrderFeignClient {

    @RequestMapping("/inner/order/renovate/repairOrderPolicy")
    ResultVO<Void> repairOrderPolicy(@RequestParam("instanceSn") String instanceSn,
                                     @RequestParam("skuCode") String skuCode,
                                     @RequestParam("saleFeeInfo") String saleFeeInfo);
}
