package com.naiterui.ehp.bs.cms.modules.pharmacy.controller;

import com.alibaba.fastjson.JSONObject;
import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyBO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.common.service.ICityService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.feign.PharmacyFeignClient;
import com.naiterui.ehp.bs.cms.modules.pharmacy.service.IPharmacyService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@Api(tags = "三方药店管理")
@RestController
@AllArgsConstructor
@RequestMapping("pharmacy/pharmacy")
public class PharmacyController {

    private final IPharmacyService pharmacyService;

    private final PharmacyFeignClient pharmacyFeignClient;

    /**
     * 列表
     */
    @SysLog("三方药店列表")
    @GetMapping("/list")
    @ApiOperation("三方药店列表")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:list')")
    public ResponseEntity<PageVO<PharmacyVO>> list(PageParamsVO pageParamsVO, PharmacyVO pharmacy) {
        PageVO<PharmacyVO> page = this.pharmacyService.queryPage(pageParamsVO, pharmacy);
        return ResponseEntity.ok(page);
    }

    @SysLog("三方药店信息")
    @GetMapping("/{id}")
    @ApiOperation("三方药店信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "三方药店ID", dataType = "int", paramType = "path", required = true),
    })
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:list')")
    public ResponseEntity<PharmacyVO> get(@PathVariable("id") Long id) {
        return ResponseEntity.ok(this.pharmacyService.getPharmacyById(id));
    }

    /**
     * 保存三方药店
     */
    @SysLog("保存三方药店")
    @PostMapping("/save")
    @ApiOperation("保存三方药店")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:save')")
    public ResponseEntity<Long> save(@Valid @RequestBody PharmacyBO pharmacyBO) throws BusinessException {
        log.info("保存三方药店 请求参数：json = {}", JSONObject.toJSONString(pharmacyBO));
        Long id = this.pharmacyFeignClient.saveOrUpdate(pharmacyBO);
        return ResponseEntity.ok(id);
    }

    /**
     * 修改三方药店
     */
    @SysLog("修改三方药店")
    @PostMapping("/update")
    @ApiOperation("修改三方药店")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:update')")
    public ResponseEntity update(@Valid @RequestBody PharmacyBO pharmacyBO) throws BusinessException {
        log.info("修改三方药店 请求参数：json = {}", JSONObject.toJSONString(pharmacyBO));
        this.pharmacyFeignClient.saveOrUpdate(pharmacyBO);
        return ResponseEntity.ok();
    }

    /**
     * 修改三方药店状态
     */
    @SysLog("修改三方药店状态")
    @ApiOperation("修改三方药店状态")
    @GetMapping("/update/{id}/{status}")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "三方药店ID", dataType = "int", paramType = "path", required = true),
            @ApiImplicitParam(name = "status", value = "状态:是否停用 0:启用。1:停用", dataType = "int", paramType = "path", required = true)
    })
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:update')")
    public ResponseEntity updateStatus(@PathVariable("id") Long id, @PathVariable("status") Integer status) throws BusinessException {
        this.pharmacyFeignClient.updateStatus(id, status);
        return ResponseEntity.ok();
    }

}
