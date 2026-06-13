package com.naiterui.ehp.bs.cms.modules.oms.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.service.OrderDrugService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


/**
 * 药品明细数据
 */
@Slf4j
@Validated
@Api(tags = "药品明细数据")
@RestController
@RequestMapping("oms/orderDrug")
public class OrderDrugController {

    @Autowired
    private OrderDrugService orderDrugService;
    
    /**
     * 列表
     */
    @GetMapping("/list")
    @ApiOperation("药品购买明细列表")
    @PreAuthorize("hasPermission(authenticated,'oms:orderDrug:list')")
    public ResponseEntity<PageVO<OrderDrugVO>> list(PageParamsVO pageParamsVO, OrderDrugVO orderDrug) throws BusinessException {
        log.info("药品明细列表,参数pageParamsVO:{},orderDrug:{}",pageParamsVO.toString(), orderDrug.toString());
        long startTime = System.currentTimeMillis();
        PageVO<OrderDrugVO> page = this.orderDrugService.queryPage(pageParamsVO, orderDrug);
        log.info("药品明细列表总耗时：{}",System.currentTimeMillis()-startTime);
        return ResponseEntity.ok(page);
    }
    /**
     * 列表
     */
    @GetMapping("/returnList")
    @ApiOperation("药品明细列表")
    @PreAuthorize("hasPermission(authenticated,'oms:orderDrug:list')")
    public ResponseEntity<PageVO<ReturnOrderDrugVO>> returnList(PageParamsVO pageParamsVO, OrderDrugVO orderDrug) throws BusinessException {
        log.info("药品明细列表,参数pageParamsVO:{},orderDrug:{}",pageParamsVO.toString(), orderDrug.toString());
        long startTime = System.currentTimeMillis();
        PageVO<ReturnOrderDrugVO> page = this.orderDrugService.queryReturnPage(pageParamsVO, orderDrug);
        log.info("药品明细列表总耗时：{}",System.currentTimeMillis()-startTime);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/export")
    @ApiOperation("药品明细列表")
    @PreAuthorize("hasPermission(authenticated,'oms:orderDrug:list')")
    public void export(PageParamsVO pageParamsVO, OrderDrugVO orderDrug, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        this.orderDrugService.export(pageParamsVO, orderDrug, request, response);
    }

    @GetMapping("/exportReturnData")
    @ApiOperation("药品退货明细列表")
    @PreAuthorize("hasPermission(authenticated,'oms:orderDrug:list')")
    public void exportReturnData(PageParamsVO pageParamsVO, OrderDrugVO orderDrug, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        this.orderDrugService.exportReturnData(pageParamsVO, orderDrug, request, response);
    }

    @GetMapping("/freightIncomeList")
    @ApiOperation("运费购买列表")
    @PreAuthorize("hasPermission(authenticated,'oms:orderDrug:freightIncome')")
    public ResponseEntity<PageVO<FeightIncomeVO>> freightIncomeList(PageParamsVO pageParamsVO, FeightParamVO feightIncome ) throws  BusinessException {
         PageVO<FeightIncomeVO> page = this.orderDrugService.queryFreightIncome(pageParamsVO, feightIncome);
         return ResponseEntity.ok(page);
    }

    @GetMapping("/freightRefundList")
    @ApiOperation("运费退货列表")
    @PreAuthorize("hasPermission(authenticated,'oms:orderDrug:freightRefund')")
    public ResponseEntity<PageVO<FeightRefundVO>> freightRefundList(PageParamsVO pageParamsVO, FeightParamVO feightRefund ) throws  BusinessException {
        PageVO<FeightRefundVO> page = this.orderDrugService.queryFeightRefund(pageParamsVO, feightRefund);
        return ResponseEntity.ok(page);
    }
    @GetMapping("/exportFreightIncome")
    @ApiOperation("运费购买导出")
    @PreAuthorize("hasPermission(authenticated,'oms:orderDrug:exportFreightIncome')")
    public ResponseEntity<Void> exportFreightIncome(PageParamsVO pageParamsVO, FeightParamVO feightIncome, HttpServletRequest request, HttpServletResponse response ) throws IOException, BusinessException {
        this.orderDrugService.exportFreightIncome(pageParamsVO, feightIncome,   request,   response);
        return ResponseEntity.ok();
    }

    @GetMapping("/exportFreightRefund")
    @ApiOperation("运费退货导出")
    @PreAuthorize("hasPermission(authenticated,'oms:orderDrug:exportFreightRefund')")
    public ResponseEntity<Void> exportFreightRefund(PageParamsVO pageParamsVO, FeightParamVO feightRefund, HttpServletRequest request, HttpServletResponse response ) throws IOException, BusinessException {
        this.orderDrugService.exportFeightRefund(pageParamsVO, feightRefund,   request,   response);
        return ResponseEntity.ok();
    }
}