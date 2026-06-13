package com.drstrong.health.eventcenter.feign.ware;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.product.mq.model.change.MedicineWarehouseChangeEvent;
import com.drstrong.health.ware.mq.model.OrderUpdateSkuStockMqEvent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(name = ServiceNameConstants.WARE, url = "${feign.url.ware}")
public interface WareFeignClient {

    @PostMapping(value = "/inner/mq/ware/stockChange")
    void updateSkuStock(@RequestBody OrderUpdateSkuStockMqEvent userMessage);

    @PostMapping(value = "/inner/ware/change/medicine")
    Result<Void> medicineWarehouseChange(@RequestBody MedicineWarehouseChangeEvent medicineWarehouseChangeEvent);
}
