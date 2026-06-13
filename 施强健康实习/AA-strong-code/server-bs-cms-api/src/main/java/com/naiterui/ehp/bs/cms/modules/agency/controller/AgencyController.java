package com.naiterui.ehp.bs.cms.modules.agency.controller;

import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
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
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.agency.param.OffGoodsParam;
import com.naiterui.ehp.bs.cms.modules.agency.param.RelatedPharmacyParam;
import com.naiterui.ehp.bs.cms.modules.agency.service.AgencyService;
import com.naiterui.ehp.bs.cms.modules.agency.vo.AgencyVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.HospitalPharmacyVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.PharmacySkuVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.WarehousePharmacyVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

import java.util.List;

@Validated
@Api(tags = "互联网医院")
@RestController
@RequestMapping("cms/agency")
public class AgencyController {

    @Autowired
    private AgencyService agencyService;

    @ApiOperation("互联网医院基础信息列表,返回值仅有 id 和name,业务选择框可以用这个")
    @GetMapping("/list/query")
    public ResponseEntity<List<AgencyVO>> agencyListQuery() {
        return ResponseEntity.ok(agencyService.agencyListQuery());
    }


    @ApiOperation("互联网医院列表")
    @SysLog("互联网医院列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'cms:agency:list')")
    public ResponseEntity<PageVO<AgencyVO>> agencyList(PageParamsVO pageParamsVO) {
        PageVO<AgencyVO> pageVO = agencyService.agencyList(pageParamsVO);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("关联药房/药店列表")
    @SysLog("关联药房/药店列表")
    @GetMapping("/warehousePharmacy/{id}")
    @PreAuthorize("hasPermission(authenticated,'cms:agency:relatedPharmacy')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "互联网医院ID", dataType = "int", paramType = "path", required = true),
    })
    public ResponseEntity<WarehousePharmacyVO> warehousePharmacy(@PathVariable("id") Long id) {
        WarehousePharmacyVO warehousePharmacyVO = agencyService.warehousePharmacy(id);
        return ResponseEntity.ok(warehousePharmacyVO);
    }

    @ApiOperation("关联药店")
    @SysLog("关联药店")
    @PostMapping("/relatedPharmacy")
    @PreAuthorize("hasPermission(authenticated,'cms:agency:relatedPharmacy')")
    public ResponseEntity<Boolean> relatedPharmacy(@Valid @RequestBody RelatedPharmacyParam param) {
        ResponseEntity<Boolean> responseEntity = agencyService.relatedPharmacy(param);
        return responseEntity;
    }

    @ApiOperation("互联网医院药店列表")
    @SysLog("互联网医院药店列表")
    @GetMapping("/pharmacyList")
    @PreAuthorize("hasPermission(authenticated,'cms:agency:pharmacyOffGoods')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "互联网医院ID", dataType = "int", paramType = "form", required = true),
    })
    public ResponseEntity<PageVO<HospitalPharmacyVO>> pharmacyList(PageParamsVO pageParamsVO, Long id) {
        PageVO<HospitalPharmacyVO> pageVO = agencyService.pharmacyList(pageParamsVO, id);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("互联网医院药店屏蔽商品列表")
    @SysLog("互联网医院药店屏蔽商品列表")
    @GetMapping("/pharmacyOffGoodsList")
    @PreAuthorize("hasPermission(authenticated,'cms:agency:pharmacyOffGoods')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "互联网医院ID", dataType = "int", paramType = "form", required = true),
            @ApiImplicitParam(name = "pharmacyId", value = "合作药店ID", dataType = "int", paramType = "form", required = true),
    })
    public ResponseEntity<PageVO<PharmacySkuVO>> pharmacyOffGoodsList(PageParamsVO pageParamsVO, Long id, Long pharmacyId) {
        PageVO<PharmacySkuVO> pageVO = agencyService.pharmacyOffGoodsList(pageParamsVO, id, pharmacyId);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("互联网医院药店商品列表搜索")
    @SysLog("互联网医院药店商品列表搜索")
    @GetMapping("/pharmacyGoodsSearch")
    @PreAuthorize("hasPermission(authenticated,'cms:agency:pharmacyOffGoods')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pharmacyId", value = "合作药店ID", dataType = "int", paramType = "form", required = true),
            @ApiImplicitParam(name = "keyword", value = "搜索关键词", dataType = "string", paramType = "form", required = true),
    })
    public ResponseEntity<PageVO<PharmacySkuVO>> pharmacyGoodsSearch(PageParamsVO pageParamsVO, Long pharmacyId, String keyword) {
        if (pharmacyId == null || StringUtils.isBlank(keyword)){
            return ResponseEntity.error("参数错误");
        }
        PageVO<PharmacySkuVO> pageVO = agencyService.pharmacyGoodsSearch(pageParamsVO, pharmacyId, keyword);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("互联网医院药店屏蔽商品保存")
    @SysLog("互联网医院药店屏蔽商品保存")
    @PostMapping("/pharmacyOffGoodsSave")
    @PreAuthorize("hasPermission(authenticated,'cms:agency:pharmacyOffGoods')")
    public ResponseEntity<Boolean> pharmacyOffGoodsSave(@Valid @RequestBody OffGoodsParam param) {
    	String userName = UserUtils.getUserName();
        agencyService.pharmacyOffGoodsSave(param.getId(), param.getPharmacyId(), param.getSkuIdList(), userName);
        return ResponseEntity.ok(true);
    }

}
