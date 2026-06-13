package com.naiterui.ehp.bs.cms.modules.healthmall.ware.controller;

import com.drstrong.health.ware.model.request.SupplierAddOrUpdateRequest;
import com.drstrong.health.ware.model.request.SupplierUpdateStatusRequest;
import com.drstrong.health.ware.model.response.SupplierInfoDTO;
import com.drstrong.health.ware.model.response.SupplierInfoResponse;
import com.drstrong.health.ware.model.response.SupplierTypeResponse;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.SupplierManageRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 中药房一期 - 供应商管理
 *
 * @author lsx
 * @date 2022/8/2 15:15
 */
@RestController
@RequestMapping("/auth/supplier/manage")
@Slf4j
@Api(tags = {"供应商管理"}, description = "供应商管理")
public class SupplierManagerController {
    
    @Resource
    SupplierManageRemoteApi supplierManageRemoteApi;

    /**
     * 待删除
     *
     * @param supplierAddOrUpdateRequest
     * @return
     */
    @ApiOperation("添加/编辑供应商")
    @PostMapping("/saveOrUpdate")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:manage:saveOrUpdate')")
    public ResultVO<Object> saveOrUpdate(@RequestBody @Valid SupplierAddOrUpdateRequest supplierAddOrUpdateRequest) {
        Long userId = UserUtils.getUser().getId();
        return supplierManageRemoteApi.saveOrUpdate(supplierAddOrUpdateRequest, userId);
    }

    @ApiOperation("添加/编辑供应商")
    @PostMapping("/saveOrUpdate_v2")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:manage:saveOrUpdate')")
    public ResultVO<Object> saveOrUpdateSupplier(@RequestBody @Valid SupplierAddOrUpdateRequest supplierAddOrUpdateRequest) {
        Long userId = UserUtils.getUser().getId();
        supplierAddOrUpdateRequest.setUserId(userId);
        return supplierManageRemoteApi.saveOrUpdateSupplier(supplierAddOrUpdateRequest);
    }

    @ApiOperation("启用、禁用供应商")
    @PostMapping("/updateStatus")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:manage:updateStatus')")
    public ResultVO<Object> updateStatus(@RequestBody @Valid SupplierUpdateStatusRequest supplierUpdateStatusRequest){
        Long userId = UserUtils.getUser().getId();
        return supplierManageRemoteApi.updateStatus(supplierUpdateStatusRequest,userId);
    }

    @ApiOperation("获取所有的供应商信息")
    @GetMapping("/queryAll")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:manage:queryAll')")
    public ResultVO<List<SupplierInfoResponse>> queryAll(){
        return supplierManageRemoteApi.queryAll();
    }

    @ApiOperation("获取所有启用状态的供应商")
    @GetMapping("/queryAllEnable")
    public ResultVO<List<SupplierInfoDTO>> queryAllEnable(){
        return supplierManageRemoteApi.queryAllEnable();
    }

    @ApiOperation("批量获取供应商名称")
    @PostMapping("/queryBySupplierIds")
    public ResultVO<List<SupplierInfoDTO>> queryBySupplierIds(@RequestBody List<Long> supplierIds){
        return supplierManageRemoteApi.queryBySupplierIds(supplierIds);
    }
    /**
     * 待删除
     *
     * @param supplierId
     * @return
     */
    @ApiOperation("获取指定供应商信息")
    @GetMapping("/get")
    public ResultVO<SupplierInfoResponse> get(@RequestParam("supplierId") Long supplierId){
        return supplierManageRemoteApi.get(supplierId);
    }

    @ApiOperation("获取指定供应商信息")
    @GetMapping("/detailInfo")
    public ResultVO<SupplierInfoResponse> getSupplierInfo(@RequestParam("supplierId") Long supplierId){
        return supplierManageRemoteApi.getSupplierInfo(supplierId);
    }

    @ApiOperation("获取供应商类型")
    @GetMapping("/types")
    public ResultVO<List<SupplierTypeResponse>> types(){
        return supplierManageRemoteApi.types();
    }

    @ApiOperation("动态获取供应商阈值列表")
    @GetMapping("/thresholdList")
    public ResultVO<Map<Long,String>> getSupplierThresholdList(){
        return supplierManageRemoteApi.getSupplierThresholdList();
    }

}
