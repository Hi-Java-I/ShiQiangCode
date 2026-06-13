package com.drstrong.health.assistant.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.order.model.dto.OrderDeliveryDTO;
import com.drstrong.health.ware.model.result.ResultVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;

@FeignClient(name = ServiceNameConstants.B2C)
public interface IB2cFeignClient {

    @GetMapping("inner/cms/orders/order/selectOrderDeliveryDTOList")
    ResultVO<List<OrderDeliveryDTO>> selectOrderDeliveryDTOList(
            @RequestParam("dateFrom") Long dateFrom,
            @RequestParam("dateTo")Long dateTo);

}
