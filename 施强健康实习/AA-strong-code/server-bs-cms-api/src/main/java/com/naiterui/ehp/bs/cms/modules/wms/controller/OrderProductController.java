package com.naiterui.ehp.bs.cms.modules.wms.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.wms.params.OrderProductParams;
import com.naiterui.ehp.bs.cms.modules.wms.service.OrderProductService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.OrderProductVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ReturnOrderProductVO;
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


/**
 * 商品明细数据
 */
@Slf4j
@Validated
@Api(tags = "商品明细数据")
@RestController
@RequestMapping("wms/orderProduct")
public class OrderProductController {


    @Autowired
    private OrderProductService orderProductService;

    @SysLog("商品购买明细列表")
    @GetMapping("/list")
    @ApiOperation("商品购买明细列表")
    @PreAuthorize("hasPermission(authenticated,'wms:orderProduct:list')")
    public ResponseEntity<PageVO<OrderProductVO>> list(PageParamsVO pageParamsVO, OrderProductParams orderProductParams) throws BusinessException {
        log.info("商品明细列表,参数pageParamsVO:{},orderProductParams:{}",pageParamsVO.toString(), orderProductParams.toString());
        long startTime = System.currentTimeMillis();
        PageVO<OrderProductVO> page = orderProductService.queryPage(pageParamsVO, orderProductParams);
        log.info("药品明细列表总耗时：{}",System.currentTimeMillis()-startTime);
        return ResponseEntity.ok(page);
    }

    @SysLog("商品退货明细列表")
    @GetMapping("/returnList")
    @ApiOperation("商品明细列表")
    @PreAuthorize("hasPermission(authenticated,'wms:orderProduct:list')")
    public ResponseEntity<PageVO<ReturnOrderProductVO>> returnList(PageParamsVO pageParamsVO, OrderProductParams orderProductParams) throws BusinessException {
        log.info("药品明细列表,参数pageParamsVO:{},orderDrug:{}",pageParamsVO.toString(), orderProductParams.toString());
        long startTime = System.currentTimeMillis();
        PageVO<ReturnOrderProductVO> page = orderProductService.queryReturnPage(pageParamsVO, orderProductParams);
        log.info("药品明细列表总耗时：{}",System.currentTimeMillis()-startTime);
        return ResponseEntity.ok(page);
    }

    @SysLog("商品明细导出")
    @GetMapping("/export")
    @ApiOperation("商品明细列表导出")
    @PreAuthorize("hasPermission(authenticated,'wms:orderProduct:list')")
    public void export(PageParamsVO pageParamsVO, OrderProductParams orderProductParams, HttpServletRequest request, HttpServletResponse response) throws Exception {
        this.orderProductService.export(pageParamsVO, orderProductParams, request, response);
    }

    @SysLog("商品退货明细导出")
    @GetMapping("/exportReturnData")
    @ApiOperation("商品退货明细列表导出")
    @PreAuthorize("hasPermission(authenticated,'wms:orderProduct:list')")
    public void exportReturnData(PageParamsVO pageParamsVO, OrderProductParams orderProductParams, HttpServletRequest request, HttpServletResponse response) throws Exception {
        this.orderProductService.exportReturnData(pageParamsVO, orderProductParams, request, response);
    }
}
