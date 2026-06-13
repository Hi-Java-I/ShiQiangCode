package com.drstrong.health.cure.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.cure.bo.old.RefundRequestBO;
import com.drstrong.health.cure.bo.old.UnifiedOrderRequestBO;
import com.drstrong.health.cure.bo.old.UnifiedOrderResultBO;
import com.drstrong.health.cure.dto.OrderPayInfoDTO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.common.vo.OrderPayInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = ServiceNameConstants.HEALTH_PAYMENT)
public interface PayFeign {

    @GetMapping("/order/getOrderPayInfo")
    ResponseVO<OrderPayInfoDTO> getOrderPayInfo(@RequestParam String orderSn);

    /**
     * 预支付
     *
     * @param unifiedOrderRequestBO
     * @return
     */
    @PostMapping("/order/post-pay")
    ResponseVO<UnifiedOrderResultBO> pay(@RequestBody UnifiedOrderRequestBO unifiedOrderRequestBO);

    /**
     * 生成订单号
     *
     * @param orderTyp
     * @return map "orderSn"=>orderSn
     */
    @GetMapping("/order/sn/{orderTyp}")
    ResponseVO<Map<String, String>> getOrderSn(@PathVariable("orderTyp") Integer orderTyp);

    /**
     * 退款
     * @param refundRequestBO
     * @return
     */
    @PostMapping("/order/post-refund")
    ResponseVO<Void> refund(@RequestBody RefundRequestBO refundRequestBO);

    /**
     * 同步订单
     * @param orderPayInfo
     * @return
     */
    @PostMapping("/payment/sync/add-pay-info")
    String addPayInfo(@RequestBody OrderPayInfo orderPayInfo);

}
