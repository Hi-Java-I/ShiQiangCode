package com.naiterui.ehp.bs.cms.modules.healthmall.ware.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.product.model.request.chinese.ChineseManagerSkuRequest;
import com.drstrong.health.product.model.request.product.v3.ProductManageQueryRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.ware.constants.GlobalConstant;
import com.drstrong.health.ware.model.request.SkuStockAddOrUpdateRequest;
import com.drstrong.health.ware.model.response.SkuCanStockResponse;
import com.drstrong.health.ware.model.response.SkuStockManageResponse;
import com.drstrong.health.ware.model.response.SkuStockResponse;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.StockManageRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.MedicineSkuStockManageExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.SkuStockManageExcel;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 中药房一期 - 库存管理
 *
 * @author lsx
 * @date 2022/8/2 15:15
 */
@RestController
@RequestMapping("/auth/stock/manage")
@Slf4j
@Api(tags = {"库存管理"}, description = "库存管理")
public class StockManagerController {

    private static final String WULIAN_STOCK = "无限库存";
    private static final String NULL_STOCK = "--";

    @Resource
    StockManageRemoteApi stockManageRemoteApi;

    @ApiOperation("根据sku编码查询库存管理信息")
    @GetMapping("/get")
    public ResultVO<List<SkuStockResponse>> get(@RequestParam("skuCode") String skuCode){
        return stockManageRemoteApi.get(skuCode);
    }

    @ApiOperation("根据sku编码查询可用库存")
    @PostMapping("/getBySkuCodes")
    public ResultVO<List<SkuCanStockResponse>> getBySkuCodes(@RequestBody List<String> skuCodes){
         return stockManageRemoteApi.getBySkuCodes(skuCodes);
    }

    @ApiOperation("添加、编辑sku库存管理")
    @PostMapping("/saveOrUpdate")
    public ResultVO<Object> saveOrUpdate(@RequestBody SkuStockAddOrUpdateRequest skuStockAddOrUpdateRequest){
        Long userId = UserUtils.getUser().getId();
        return stockManageRemoteApi.saveOrUpdate(skuStockAddOrUpdateRequest, userId);
    }

    @ApiOperation("分页列表查询sku库存管理")
    @PostMapping("/page/list")
    @PreAuthorize("hasPermission(authenticated,'ware:stock:manage:list')")
    public ResultVO<PageVO<SkuStockManageResponse>> pageList(@RequestBody ChineseManagerSkuRequest chineseManagerSkuRequest){
        return stockManageRemoteApi.pageList(chineseManagerSkuRequest);
    }

    @ApiOperation("sku库存管理导出")
    @PostMapping("/export")
    @PreAuthorize("hasPermission(authenticated,'ware:stock:manage:export')")
    public void export(@RequestBody ChineseManagerSkuRequest chineseManagerSkuRequest, HttpServletResponse response) throws IOException {
        ResultVO<List<SkuStockManageResponse>> export = stockManageRemoteApi.export(chineseManagerSkuRequest);
        List<SkuStockManageExcel> collect = doExcelConvert(export);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("中药库存导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), SkuStockManageExcel.class).sheet("中药库存导出明细").doWrite(collect);
    }

    @ApiOperation("分页查询药品sku库存管理")
    @PostMapping("/medicine/page/list")
    @PreAuthorize("hasPermission(authenticated,'ware:stock:manage:medicine:list')")
    public ResultVO<PageVO<SkuStockManageResponse>> pageMedicineList(@RequestBody ProductManageQueryRequest productManageQueryRequest){
        return stockManageRemoteApi.pageMedicineList(productManageQueryRequest);
    }

    @ApiOperation("药品sku库存管理导出")
    @PostMapping("/medicine/export")
    @PreAuthorize("hasPermission(authenticated,'ware:stock:manage:medicine:export')")
    public void medicineExport(@RequestBody ProductManageQueryRequest productManageQueryRequest, HttpServletResponse response) throws IOException {
        ResultVO<List<SkuStockManageResponse>> export = stockManageRemoteApi.medicineExport(productManageQueryRequest);
        List<MedicineSkuStockManageExcel> collect = doMedicineSkuExcelConvert(export);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("药品库存导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), MedicineSkuStockManageExcel.class).sheet("药品库存导出明细").doWrite(collect);
    }

    private List<MedicineSkuStockManageExcel> doMedicineSkuExcelConvert(ResultVO<List<SkuStockManageResponse>> export) {
        List<SkuStockManageResponse> data = export.getData();
        if (CollectionUtil.isEmpty(data)) {
            throw new RuntimeException("导出数据为空，无法导出！");
        }
        return data.stream().map(d -> {
            MedicineSkuStockManageExcel skuStockManageExcel = new MedicineSkuStockManageExcel();
            BeanUtils.copyProperties(d, skuStockManageExcel);
            fill(skuStockManageExcel, d);
            return skuStockManageExcel;
        }).collect(Collectors.toList());
    }

    private void fill(MedicineSkuStockManageExcel skuStockManageExcel, SkuStockManageResponse d) {
        Integer frontStatus = d.getFrontStatus();
        if(GlobalConstant.FRONT_STATUS_ONE.equals(frontStatus)){
            skuStockManageExcel.setVirtualQuantityStr(d.getVirtualQuantity().toString());
            skuStockManageExcel.setAvailableQuantityStr(d.getAvailableQuantity().toString());
        }
        if(GlobalConstant.FRONT_STATUS_TWO.equals(frontStatus)){
            skuStockManageExcel.setVirtualQuantityStr(WULIAN_STOCK);
            skuStockManageExcel.setAvailableQuantityStr(WULIAN_STOCK);
        }
        if(GlobalConstant.FRONT_STATUS_THREE.equals(frontStatus)){
            skuStockManageExcel.setVirtualQuantityStr(NULL_STOCK);
            skuStockManageExcel.setAvailableQuantityStr(NULL_STOCK);
        }
    }

    private List<SkuStockManageExcel> doExcelConvert(ResultVO<List<SkuStockManageResponse>> export) {
        List<SkuStockManageResponse> data = export.getData();
        if (CollectionUtil.isEmpty(data)) {
            throw new RuntimeException("导出数据为空，无法导出！");
        }
        return data.stream().map(d -> {
            SkuStockManageExcel skuStockManageExcel = new SkuStockManageExcel();
            BeanUtils.copyProperties(d, skuStockManageExcel);
            fill(skuStockManageExcel, d);
            return skuStockManageExcel;
        }).collect(Collectors.toList());
    }

    private void fill(SkuStockManageExcel skuStockManageExcel, SkuStockManageResponse d) {
        Integer frontStatus = d.getFrontStatus();
        if(GlobalConstant.FRONT_STATUS_ONE.equals(frontStatus)){
            skuStockManageExcel.setVirtualQuantityStr(d.getVirtualQuantity().toString());
            skuStockManageExcel.setAvailableQuantityStr(d.getAvailableQuantity().toString());
        }
        if(GlobalConstant.FRONT_STATUS_TWO.equals(frontStatus)){
            skuStockManageExcel.setVirtualQuantityStr(WULIAN_STOCK);
            skuStockManageExcel.setAvailableQuantityStr(WULIAN_STOCK);
        }
        if(GlobalConstant.FRONT_STATUS_THREE.equals(frontStatus)){
            skuStockManageExcel.setVirtualQuantityStr(NULL_STOCK);
            skuStockManageExcel.setAvailableQuantityStr(NULL_STOCK);
        }
    }

}
