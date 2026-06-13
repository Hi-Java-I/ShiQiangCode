package com.naiterui.ehp.bs.cms.modules.wms.controller;

import javax.validation.Valid;

import com.naiterui.ehp.bs.cms.modules.wms.dto.MedicineDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.wms.feign.IMedicineFeignClient;
import com.naiterui.ehp.bs.cms.modules.wms.service.IMedicineService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.MedicineVO;

import lombok.extern.slf4j.Slf4j;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 商品：药品
 */
@Slf4j
@Validated
@RestController
@Api(tags = "商品：药品相关接口")
@RequestMapping("wms/medicine")
public class MedicineController {

    @Autowired
    private IMedicineFeignClient medicineFeignClient;
    @Autowired
    private IMedicineService medicineService;

    /**
     * 商品信息
     */
    @SysLog("商品详情:药品类")
    @GetMapping("/drug/info/{productId}")
    @ApiOperation(value = "药品详情")
    @PreAuthorize("hasPermission(authenticated,'wms:medicine:info')")
    public ResponseEntity<MedicineVO> info(@PathVariable("productId") Long productId) {
        log.info("商品详情:药品类 请求参数：productId = {}", productId);
        MedicineVO medicineVO = this.medicineService.getMedicineById(productId);
        return ResponseEntity.ok(medicineVO);
    }

    @SysLog("保存修改商品:药品")
    @PostMapping("/drug/update")
    @ApiOperation(value = "修改商品")
    @PreAuthorize("hasPermission(authenticated,'wms:medicine:update')")
    public ResponseEntity<Long> updateDetails(@Valid @RequestBody MedicineDTO medicineVO) throws BusinessException {
        log.info("保存修改商品:药品 请求参数：medicineVO = {}", medicineVO);
        Long productId = this.medicineFeignClient.saveOrUpdate(medicineVO);
        return ResponseEntity.ok(productId);
    }
    
}
