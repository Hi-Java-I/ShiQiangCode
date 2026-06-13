package com.naiterui.ehp.bs.cms.modules.pharmacy.controller;

import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyGoodsDicBO;
import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyPurchasePriceBO;
import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyRelatedBO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.feign.PharmacyGoodsFeignClient;
import com.naiterui.ehp.bs.cms.modules.pharmacy.service.IPharmacyGoodsService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyGoodsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.Set;

@Slf4j
@Validated
@Api(tags = "三方药店合作商品")
@RestController
@RequestMapping("pharmacy/pharmacy/goods")
public class PharmacyGoodsController {

    @Autowired
    private IPharmacyGoodsService pharmacyGoodsService;
    @Autowired
    private PharmacyGoodsFeignClient pharmacyGoodsFeignClient;

    /**
     * 根据ID查找三方药店商品字典
     */
    @SysLog("根据ID查找三方药店商品字典")
    @GetMapping("/getDic/{pharmacyId}/{goodsId}")
    @ApiOperation("根据ID查找三方药店商品字典")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:goods:related')")
    public ResponseEntity<PharmacyGoodsDicBO> getDic(@PathVariable("pharmacyId") Long pharmacyId, @PathVariable("goodsId") String goodsId) {
        try {
            return ResponseEntity.ok(pharmacyGoodsFeignClient.getDic(pharmacyId, goodsId));
        } catch (Exception e) {
            log.error("pharmacyGoodsFeignClient.getDic出现异常", e);
            return ResponseEntity.error("三方药店系统维护中");
        }
    }

    /**
     * 商品查询
     */
    @SysLog("商品查询:cms中录入的商品")
    @GetMapping("/list")
    @ApiOperation("商品查询，cms中录入的商品")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:goods:list')")
    public ResponseEntity<PageVO<PharmacyGoodsVO>> list(PageParamsVO pageParamsVO, @Valid PharmacyGoodsVO pharmacyGoodsVO) {
        PageVO<PharmacyGoodsVO> page = this.pharmacyGoodsService.queryPage(pageParamsVO, pharmacyGoodsVO);
        return ResponseEntity.ok(page);
    }

    @ApiOperation("导出合作商品列表")
    @SysLog("导出合作商品列表")
    @GetMapping("/exportList")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:goods:list')")
    public void exportList(PageParamsVO pageParamsVO, @Valid PharmacyGoodsVO pharmacyGoodsVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        pharmacyGoodsService.exportList(pageParamsVO, pharmacyGoodsVO,request,response);
    }

    /**
     * 修改进货单价
     */
    @SysLog("修改进货单价")
    @PostMapping("/updatePurchasePrice")
    @ApiOperation("修改进货单价")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:goods:updatePurchasePrice')")
    public ResponseEntity<Void> updatePurchasePrice(@Valid @RequestBody PharmacyPurchasePriceBO pharmacyPurchasePriceBO) {
        this.pharmacyGoodsFeignClient.updatePurchasePrice(pharmacyPurchasePriceBO);
        return ResponseEntity.ok();
    }

    /**
     * 关联三方药店商品
     */
    @SysLog("关联三方药店商品")
    @PostMapping("/related")
    @ApiOperation("关联三方药店商品")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:goods:related')")
    public ResponseEntity<Void> related(@Valid @RequestBody PharmacyRelatedBO pharmacyRelatedBO) {
        String result = this.pharmacyGoodsFeignClient.related(pharmacyRelatedBO);
        if (StringUtils.isNotBlank(result)){
            return ResponseEntity.error(result);
        }
        return ResponseEntity.ok();
    }

    /**
     * 删除合作商品
     */
    @SysLog("删除合作商品")
    @DeleteMapping("/select/list/{pharmacyId}")
    @ApiOperation("删除合作商品")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuIds", value = "记录ID数组", dataType = "int", paramType = "body", required = true),
    })
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:delete')")
    public ResponseEntity<Void> delSelectList(@RequestBody Set<Long> skuIds, @PathVariable("pharmacyId") Long pharmacyId) throws BusinessException {
        this.pharmacyGoodsFeignClient.delSelectList(pharmacyId, skuIds);
        return ResponseEntity.ok();
    }

    /**
     * 设置合作商品
     */
    @SysLog("设置合作商品")
    @PostMapping("/select/list/{pharmacyId}")
    @ApiOperation("设置合作商品")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:pharmacy:set')")
    public ResponseEntity<Void> setSelectList(@RequestBody Set<Long> skuIds, @PathVariable("pharmacyId") Long pharmacyId) throws BusinessException {
        String result = this.pharmacyGoodsFeignClient.setSelectList(pharmacyId, skuIds);
        log.info("result:",result);
        if (StringUtils.isNotBlank(result)){
            return ResponseEntity.error(result);
        }
        return ResponseEntity.ok();
    }

}
