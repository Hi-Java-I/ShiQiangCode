package com.naiterui.ehp.bs.cms.modules.healthmall.product;

import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.drstrong.health.product.model.request.product.ProductOperationLogRequest;
import com.drstrong.health.product.model.request.product.ProductSpecOperationLogRequest;
import com.drstrong.health.product.model.request.product.ProductWarehouseQueryRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.product.ProductOperationLogVO;
import com.drstrong.health.product.model.response.product.ProductWarehouseInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductWarehouseRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.ProductWarehouseInfoVoExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description ProductWarehouseController
 * @since 2023/10/10
 */
@Slf4j
@RestController
@Api(tags = "商品库")
@RequestMapping("/product/warehouse")
public class ProductWarehouseController {

    @Autowired
    private ProductWarehouseRemoteApi productWarehouseRemoteApi;

    @ApiOperation("分页查询")
    @PostMapping({"/pageQuery"})
    @PreAuthorize("hasPermission(authenticated,'product:warehouse:medicine:pageQuery')")
    public ResultVO<PageVO<ProductWarehouseInfoVO>> pageQueryProductWarehouseInfo(@RequestBody ProductWarehouseQueryRequest productManageQueryRequest) {
        return productWarehouseRemoteApi.pageQueryProductWarehouseInfo(productManageQueryRequest);
    }

    @ApiOperation("数据导出")
    @PostMapping({"/listQuery/export"})
    @PreAuthorize("hasPermission(authenticated,'product:warehouse:medicine:listQuery:export')")
    public void listProductWarehouseInfo(@RequestBody ProductWarehouseQueryRequest productManageQueryRequest, HttpServletResponse response) throws Exception {
        ResultVO<List<ProductWarehouseInfoVO>> listProductWarehouseInfo = productWarehouseRemoteApi.listProductWarehouseInfo(productManageQueryRequest);
        if (Objects.isNull(listProductWarehouseInfo) || CollectionUtils.isEmpty(listProductWarehouseInfo.getData())) {
            log.info("要导出的数据为空,请求的入参为:{}", JSONUtil.toJsonStr(productManageQueryRequest));
            throw new RuntimeException("未查询到需要导出的数据");
        }
        // 2.组装参数,设置文件名
        ProductWarehouseInfoVoExcel productWarehouseInfoVoExcel = ProductWarehouseInfoVoExcel.builder()
                .resultDataList(listProductWarehouseInfo.getData()).build();
        //写出文件
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode(productWarehouseInfoVoExcel.buildFileName(), "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        WriteSheet writeSheet = EasyExcel.writerSheet(0, productWarehouseInfoVoExcel.buildFileName()).build();
        // 创建居中样式
        WriteCellStyle centerCellStyle = new WriteCellStyle();
        centerCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        centerCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        EasyExcel.write(response.getOutputStream())
                .registerWriteHandler(new SimpleColumnWidthStyleStrategy(20))
                .registerWriteHandler(new HorizontalCellStyleStrategy(centerCellStyle, centerCellStyle))
                .head(productWarehouseInfoVoExcel.buildHeader())
                .sheet(0, writeSheet.getSheetName())
                .doWrite(productWarehouseInfoVoExcel.buildDataList());
    }

    @ApiOperation("商品操作日志分页查询")
    @PostMapping({"/operationLog/pageQuery"})
    @PreAuthorize("hasPermission(authenticated,'product:warehouse:medicine:operationLog:pageQuery')")
    public ResultVO<PageVO<ProductOperationLogVO>> queryProductOperationLogByPage(@RequestBody ProductOperationLogRequest productOperationLogRequest) {
        return productWarehouseRemoteApi.queryProductOperationLogByPage(productOperationLogRequest);
    }

    @ApiOperation("商品规格操作日志分页查询")
    @PostMapping({"/spec/operationLog/pageQuery"})
    @PreAuthorize("hasPermission(authenticated,'product:warehouse:medicinespec:operationLog:pageQuery')")
    public ResultVO<PageVO<ProductOperationLogVO>> queryProductSpecOperationLogByPage(@RequestBody ProductSpecOperationLogRequest productSpecOperationLogRequest) {
        return productWarehouseRemoteApi.queryProductSpecOperationLogByPage(productSpecOperationLogRequest);
    }
}
