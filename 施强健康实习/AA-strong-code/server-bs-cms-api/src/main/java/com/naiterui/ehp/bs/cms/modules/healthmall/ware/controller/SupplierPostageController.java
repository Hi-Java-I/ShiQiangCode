package com.naiterui.ehp.bs.cms.modules.healthmall.ware.controller;

import com.drstrong.health.ware.model.SupplierPostage;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.SupplierPostageRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 中药房一期 - 配送费设置
 *
 * @author lsx
 * @date 2022/8/2 15:15
 */
@RestController
@RequestMapping("/auth/supplier/postage")
@Slf4j
@Api(tags = {"配送费设置"}, description = "配送费设置")
public class SupplierPostageController {
    
    @Resource
    SupplierPostageRemoteApi supplierPostageRemoteApi;

    @ApiOperation("查询供应商的配送费")
    @GetMapping("/get")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:postage:get')")
    public ResultVO<SupplierPostage> getPostage(@RequestParam("supplierId") Long supplierId){
        return supplierPostageRemoteApi.getPostage(supplierId);
    }

    @ApiOperation("更新供应商的配送费")
    @PostMapping("/saveOrUpdate")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:postage:saveOrUpdate')")
    public ResultVO<Object> saveOrUpdate(@Validated @RequestBody SupplierPostage storePostage){
        Long userId = UserUtils.getUser().getId();
        return supplierPostageRemoteApi.saveOrUpdate(storePostage,userId);
    }

}
