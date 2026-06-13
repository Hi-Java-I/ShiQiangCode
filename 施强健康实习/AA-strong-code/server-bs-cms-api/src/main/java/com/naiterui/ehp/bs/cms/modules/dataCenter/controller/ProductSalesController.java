package com.naiterui.ehp.bs.cms.modules.dataCenter.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.ProductSaleHistoryDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.ProductSalesDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.ProductSalesService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesHistoryQueryVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesQueryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @Auther: lw
 * @Date: 2020/5/29
 * @Description:
 */
@Slf4j
@Validated
@Api(tags = "产品销售数据")
@RestController
@RequestMapping("product/sales")
public class ProductSalesController {
    @Autowired
    private ProductSalesService productSalesService;

    @SysLog("获取产品销售数据")
    @PostMapping("/list")
    @ApiOperation("产品销售数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:product')")
    public ResponseEntity<ProductSalesDTO> list(@RequestBody ProductSalesQueryVO query) throws BusinessException {
        log.info("产品销售数据 body:{}", query);
        return ResponseEntity.ok(productSalesService.queryPage(query));
    }

    @SysLog("导出产品销售数据")
    @GetMapping("/export")
    @ApiOperation("导出产品销售数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:product')")
    public void export(ProductSalesQueryVO query, HttpServletRequest request, HttpServletResponse response) throws Exception {
        log.info("导出产品销售数据 body:{}", query);
        productSalesService.export(query, request, response);
    }
    
    @SysLog("药品历史价格")
    @GetMapping("/history/list")
    @ApiOperation("药品历史价格")
    @PreAuthorize("hasPermission(authenticated,'data:center:product')")
    public ResponseEntity<ProductSaleHistoryDTO> historyPrice(NewPageParamsVO pageParamsVO, ProductSalesHistoryQueryVO query) throws Exception {
        log.info("药品历史价格 query,:{}", query.toString());
        return ResponseEntity.ok(productSalesService.historyPrice(pageParamsVO,query));
    }
    
}