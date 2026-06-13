package com.drstrong.health.cure.feign;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.bo.old.*;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.dto.OrderPayInfoDTO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <p>
 * </p>
 *
 * @author xialiang
 * @since Created in 15:53 2021/12/23
 */
@FeignClient(name = BusinessConstant.NEW_PAY_SERVICE_NAME)
public interface NewPayFeign {
    @GetMapping("/order/mall/get-payer")
    Result<OrderPayInfoDTO> getOrderPayInfo(@RequestParam String orderSn);
    /**
     * 预支付
     *
     * @param unifiedOrderRequestBO
     * @return
     */
    @PostMapping("/order/mall/pay")
    Result<NewUnifiedOrderResultBO> pay(@RequestBody NewUnifiedOrderRequestBO unifiedOrderRequestBO);


    /**
     * 退款
     * @param refundRequestBO
     * @return
     */
    @Async
    @PostMapping("/order/mall/refund")
    Result<Void> refund(@RequestBody NewRefundRequestBO refundRequestBO);
}
