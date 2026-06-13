package com.naiterui.ehp.bs.cms.modules.freight.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.freight.service.FreightService;
import com.naiterui.ehp.bs.cms.modules.freight.vo.AreaFreightResultVO;
import com.naiterui.ehp.bs.cms.modules.freight.vo.AreaFreightVO;
import com.naiterui.ehp.bs.cms.modules.freight.vo.FreightListResultVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * @Auther: lw
 * @Date: 2021/1/12
 * @Description:
 */
@RestController
@Validated
@RequestMapping("freight/")
public class FreightController {
    
    @Autowired
    private FreightService freightService;

    @SysLog("进入配送费页面")
    @ApiOperation("配送费页面")
    @GetMapping("getWarehousePharmacyFreightList")
    @PreAuthorize("hasPermission(authenticated,'freight:list')")
    public ResponseEntity<FreightListResultVO> getWarehousePharmacyFreightList() {
        return ResponseEntity.ok(freightService.getWarehousePharmacyFreightList());
    }

    @SysLog("设置订单满多少包邮")
    @ApiOperation("设置订单满多少包邮")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "price", value = "满多少包邮金额（分）", dataType = "Integer", paramType = "form"),
    })
    @GetMapping("saveTotalOrderShippingPrice")
    @PreAuthorize("hasPermission(authenticated,'freight:order:price')")
    public ResponseEntity<Void> saveTotalOrderShippingPrice(@NotNull(message = "订单金额不能为空") Integer price) {
        freightService.saveTotalOrderShippingPrice(price);
        return ResponseEntity.ok();
    }

//    @ApiOperation("删除药店或者药房所有运费设置")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "wpId", value = "药房/药店Id", dataType = "Long", paramType = "form"),
//            @ApiImplicitParam(name = "wpType", value = "药房0，三方药店1", dataType = "Integer", paramType = "form")
//    })
//    @GetMapping("deleteWarehousePharmacyFreight")
//    public ResponseEntity<Void> deleteWarehousePharmacyFreight(Long wpId, Integer wpType) {
//        freightService.deleteWarehousePharmacyFreight(wpId, wpType);
//        return ResponseEntity.ok();
//    }

    @SysLog("获取邮费设置")
    @ApiOperation("获取邮费设置")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "wpId", value = "药房/药店Id", dataType = "Long", paramType = "form"),
            @ApiImplicitParam(name = "wpType", value = "药房0，三方药店1", dataType = "Integer", paramType = "form")
    })
    @GetMapping("getFreight")
    @PreAuthorize("hasPermission(authenticated,'freight:template:list')")
    public ResponseEntity<AreaFreightResultVO> getFreight(Long wpId, Integer wpType) {
        return ResponseEntity.ok(freightService.getFreight(wpId, wpType));
    }

    @SysLog("保存邮费设置")
    @ApiOperation("保存邮费设置")
    @PostMapping("saveFreight")
    @PreAuthorize("hasPermission(authenticated,'freight:template:save')")
    public ResponseEntity<Void> saveFreight(@RequestBody @Valid AreaFreightVO areaFreightVO) throws BusinessException {
        freightService.saveFreight(areaFreightVO);
        return ResponseEntity.ok();
    }

//    /**
//     * 获取区域对应的省份
//     */
//    @GetMapping("getAreaProvince")
//    public ResponseEntity<List<AreaProvinceVO>> getAreaProvince() {
//        return ResponseEntity.ok(freightService.getAreaProvince());
//    }
    
//    /**
//     * 创建区域对应的省份
//     */
//    @GetMapping("createAreaProvince")
//    public void createAreaProvince() {
//        freightService.createAreaProvince();
//    }

    /**
     * 创建区域对应的省份
     */
    @SysLog("initFreight")
    @GetMapping("initFreight")
    @PreAuthorize("hasPermission(authenticated,'freight:init')")
    public ResponseEntity<Void> initFreight() {
        freightService.initFreight();
        return ResponseEntity.ok();
    }
}