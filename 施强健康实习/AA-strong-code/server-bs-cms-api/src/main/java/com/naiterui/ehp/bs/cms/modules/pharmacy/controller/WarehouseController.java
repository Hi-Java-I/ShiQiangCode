package com.naiterui.ehp.bs.cms.modules.pharmacy.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.ResponseVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.common.service.ICityService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.feign.DsWarehouseFeignClient;
import com.naiterui.ehp.bs.cms.modules.pharmacy.feign.WarehouseFeignClient;
import com.naiterui.ehp.bs.cms.modules.pharmacy.service.IWarehouseService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.CityVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.WarehouseManageVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.WarehouseSelectVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.WarehouseVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@Api(tags = "药店管理")
@RestController
@AllArgsConstructor
@RequestMapping("pharmacy/warehouse")
public class WarehouseController {

    private final IWarehouseService warehouseService;

    private final WarehouseFeignClient warehouseFeignClient;

    private final DsWarehouseFeignClient dsWarehouseFeignClient;

    private final ICityService cityService;

    /**
     * 列表
     */
    @SysLog("商家列表")
    @GetMapping("/list")
    @ApiOperation("商家列表")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:list')")
    public ResponseEntity<PageVO<WarehouseVO>> list(PageParamsVO pageParamsVO, WarehouseVO warehouse) {
        PageVO<WarehouseVO> page = this.warehouseService.queryPage(pageParamsVO, warehouse);
        return ResponseEntity.ok(page);
    }

    @SysLog("下拉选择商家")
    @GetMapping("/select")
    @ApiOperation("下拉选择商家")
    public ResponseEntity<List<WarehouseSelectVO>> selectList() {
        return ResponseEntity.ok(this.warehouseService.getSelectList());
    }

    @SysLog("商家信息")
    @GetMapping("/{id}")
    @ApiOperation("商家信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "商家ID", dataType = "int", paramType = "path", required = true),
    })
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:list')")
    public ResponseEntity<WarehouseVO> get(@PathVariable("id") Long id) {
        return ResponseEntity.ok(this.warehouseService.getWareHouseById(id));
    }

    /**
     * 修改商家
     */
    @SysLog("保存商家")
    @PostMapping("/save")
    @ApiOperation("保存商家")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:save')")
    public ResponseEntity<Long> save(@Valid @RequestBody String json) throws BusinessException {
        log.info("保存商家 请求参数：json = {}", json);
        Long id = this.warehouseFeignClient.saveOrUpdate(json);
        return ResponseEntity.ok(id);
    }

    /**
     * 修改商家
     */
    @SysLog("修改商家")
    @PostMapping("/update")
    @ApiOperation("修改商家")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:update')")
    public ResponseEntity update(@Valid @RequestBody String json) throws BusinessException {
        this.warehouseFeignClient.saveOrUpdate(json);
        return ResponseEntity.ok();
    }

    @SysLog("设置修改管理员账户密码")
    @PostMapping("/manage/{id}")
    @ApiOperation("修改商家")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "商家ID", dataType = "int", paramType = "path", required = true),
    })
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:update')")
    public ResponseEntity manage(@PathVariable("id") Long id, @Valid @RequestBody WarehouseManageVO manageVO) {
        ResponseVO<String> responseVO = this.dsWarehouseFeignClient.manage(id, manageVO);
        return ResponseEntity.error(responseVO.getCode(), responseVO.getMsg());
    }

    /**
     * 修改商家状态
     */
    @SysLog("修改商家状态")
    @ApiOperation("修改商家状态")
    @GetMapping("/update/{id}/{status}")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "商家ID", dataType = "int", paramType = "path", required = true),
            @ApiImplicitParam(name = "status", value = "状态:是否停用 0:启用。1:停用", dataType = "int", paramType = "path", required = true)
    })
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:update')")
    public ResponseEntity updateStatus(@PathVariable("id") Long id, @PathVariable("status") Integer status) throws BusinessException {
//        ResponseVO<String> responseVO = this.dsWarehouseFeignClient.updateStatus(id, status);
//        if (responseVO.getCode() != 0) {
//            return ResponseEntity.error(responseVO.getCode(), responseVO.getMsg());
//        }
//        this.warehouseFeignClient.updateStatus(id, status);
        this.warehouseFeignClient.updateSyncStatus(id, status);
        return ResponseEntity.ok();
    }

    /**
     * 城市选择
     *
     * 废弃,新接入的业务请使用 com.naiterui.ehp.bs.cms.modules.city.controller.CityController#list()
     *
     */
    @Deprecated
    @SysLog("城市选择")
    @GetMapping("/city/list")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:city:list')")
    public ResponseEntity<List<CityVO>> list() {
        List<CityVO> list = this.cityService.queryCityList();
        return ResponseEntity.ok(list);
    }

}
