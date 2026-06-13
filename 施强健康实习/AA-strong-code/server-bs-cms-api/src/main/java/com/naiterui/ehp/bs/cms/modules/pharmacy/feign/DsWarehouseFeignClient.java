package com.naiterui.ehp.bs.cms.modules.pharmacy.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.naiterui.ehp.bs.cms.common.config.DefaultFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.controller.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.WarehouseManageVO;

@RequestMapping("/inner/warehouse")
@FeignClient(name = "health-ds", configuration = DefaultFeignClientsConfiguration.class)
public interface DsWarehouseFeignClient {

    @GetMapping("/userName/{warehouseId}")
    ResponseVO<String> getUserName(@PathVariable(value = "warehouseId") Long warehouseId);

    @PostMapping("/manage/{warehouseId}")
    ResponseVO<String> manage(@PathVariable(value = "warehouseId") Long warehouseId, @RequestBody WarehouseManageVO warehouseManage);

    /**
     * 更新状态
     */
    @PutMapping("/{id}/{status}")
    ResponseVO<String> updateStatus(@PathVariable(value = "id") Long id, @PathVariable(value = "status") Integer status);

}
