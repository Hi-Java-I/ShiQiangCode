package com.naiterui.ehp.bs.cms.modules.dataCenter.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.dataCenter.query.SalesTiledQuery;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.SalesTiledService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.SalesTiledVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @Auther: lw
 * @Date: 2021/1/20
 * @Description:
 */
@Slf4j
@Api(tags = "操作数据接口")
@RestController
@RequestMapping("data/sales/tiled")
public class SalesTileController {
    
    @Autowired
    private SalesTiledService salesTiledService;

    @SysLog("客户销售数据平铺展示")
    @PostMapping("/list")
    @ApiOperation("客户销售数据平铺展示")
    @PreAuthorize("hasPermission(authenticated,'data:center:sales:tiled')")
    public ResponseEntity<PageVO<SalesTiledVO>> getList(@RequestBody SalesTiledQuery query) throws BusinessException {
        return ResponseEntity.ok(salesTiledService.getList(query));
    }
    
    @SysLog("客户销售数据平铺展示导出")
    @GetMapping("/export")
    @ApiOperation("客户销售数据平铺展示导出")
    @PreAuthorize("hasPermission(authenticated,'data:center:sales:tiled')")
    public void export(SalesTiledQuery query, HttpServletResponse response) throws IOException, BusinessException {
        salesTiledService.export(query,response);
    }
}