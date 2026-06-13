package com.naiterui.ehp.bs.cms.modules.healthmall.ware.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.drstrong.health.product.enums.DosageFormEnum;
import com.drstrong.health.product.model.request.medicine.MedicineSpecRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.medicine.MedicineSpecVO;
import com.drstrong.health.ware.enums.SupplierLimitedEnum;
import com.drstrong.health.ware.model.request.*;
import com.drstrong.health.ware.model.response.SupplierSkuResponse;
import com.drstrong.health.ware.model.response.SyncMedicineResponse;
import com.drstrong.health.ware.model.response.TripartiteMedicineResponse;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.SupplierSkuRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.SupplierSkuExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.sku.SkuInfoVoExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.supplier.SupplierSkuInfoExcel;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 中药房一期 - 供应商商品维护
 *
 * @author lsx
 * @date 2022/8/2 15:15
 */
@RestController
@RequestMapping("/auth/supplier/sku")
@Slf4j
@Api(tags = {"供应商商品维护"}, description = "供应商商品维护")
public class SupplierSkuController {

    private static final String WULIAN_STOCK = "无限库存";
    private static final String NULL_STOCK = "--";

    @Resource
    SupplierSkuRemoteApi supplierSkuRemoteApi;

    @ApiOperation("添加/编辑供应商商品")
    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:sku:save')")
    public ResultVO<Object> save(@RequestBody SupplierSkuAddRequest supplierSkuAddRequest){
        Long userId = UserUtils.getUser().getId();
        return supplierSkuRemoteApi.save(supplierSkuAddRequest,userId);
    }

    @ApiOperation("供应商商品列表")
    @PostMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:sku:list')")
    public ResultVO<PageVO<SupplierSkuResponse>> list(@RequestBody SupplierSkuSearchRequest supplierSkuSearchRequest){
        return supplierSkuRemoteApi.list(supplierSkuSearchRequest);
    }

    @ApiOperation("供应商商品列表导出")
    @PostMapping("/export")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:sku:export')")
    public void export(@RequestBody SupplierSkuSearchRequest supplierSkuSearchRequest, HttpServletResponse response) throws IOException {
        // 1.调用远程接口查询
        ResultVO<List<SupplierSkuResponse>> export = supplierSkuRemoteApi.export(supplierSkuSearchRequest);
        List<SupplierSkuResponse> data = export.getData();
        if(CollectionUtil.isEmpty(data)){
            throw new RuntimeException("导出数据为空，无法导出！");
        }
        List<SupplierSkuExcel> collect = data.stream().map(d -> {
            SupplierSkuExcel supplierSkuExcel = new SupplierSkuExcel();
            BeanUtils.copyProperties(d, supplierSkuExcel);
            supplierSkuExcel.setThreshold(d.getThreshold().toString());
            supplierSkuExcel.setPhysicalQuantityStr(getPqStr(d));
            if (Objects.nonNull(d.getDosageForm())) {
                supplierSkuExcel.setDosageForm(DosageFormEnum.getValueByCode(d.getDosageForm()).getValue());
            }
            return supplierSkuExcel;
        }).collect(Collectors.toList());
        // 2.组装参数,设置文件名
        SupplierSkuInfoExcel skuInfoVoExcel = SupplierSkuInfoExcel.builder()
                .goodsType(supplierSkuSearchRequest.getGoodsType())
                .resultDataList(collect).build();
        // 3.写出文件
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode(skuInfoVoExcel.buildFileNameByGoodsType(), "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        WriteSheet writeSheet = EasyExcel.writerSheet(0, skuInfoVoExcel.buildFileNameByGoodsType()).build();
        EasyExcel.write(response.getOutputStream())
                .registerWriteHandler(new SimpleColumnWidthStyleStrategy(20))
                .head(skuInfoVoExcel.buildHeader())
                .sheet(0, writeSheet.getSheetName())
                .doWrite(skuInfoVoExcel.buildDataList());
    }

    private String getPqStr(SupplierSkuResponse d) {
        BigDecimal physicalQuantity = d.getPhysicalQuantity();
        Integer supplierLimited = d.getSupplierLimited();
        if(SupplierLimitedEnum.UN_LIMITED.getCode().equals(supplierLimited)){
            return WULIAN_STOCK;
        }
        if(Objects.isNull(physicalQuantity)){
            return NULL_STOCK;
        }
        return physicalQuantity.toString();
    }

    @ApiOperation("三方药材信息校验")
    @PostMapping("/check")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:sku:check')")
    public ResultVO<String> check(@RequestBody CheckRequest checkRequest){
        return supplierSkuRemoteApi.check(checkRequest);
    }

    @ApiOperation("批量删除")
    @PostMapping("/removeBatch")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:sku:removeBatch')")
    public ResultVO<Object> removeBatch(@RequestBody @NotEmpty List<Long> ids){
        Long userId = UserUtils.getUser().getId();
        return supplierSkuRemoteApi.removeBatch(ids,userId);
    }

    @ApiOperation("批量上下架")
    @PostMapping("/upOrDown")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:sku:upOrDown')")
    public ResultVO<Object> upOrDown(@RequestBody UpOrDownRequest upOrDownRequest){
        Long userId = UserUtils.getUser().getId();
        return supplierSkuRemoteApi.upOrDown(upOrDownRequest,userId);
    }

    @ApiOperation("三方药材信息查询")
    @PostMapping("/search")
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:sku:search')")
    public ResultVO<TripartiteMedicineResponse> search(@RequestBody CheckRequest checkRequest){
        return supplierSkuRemoteApi.searchTripartiteMedicine(checkRequest);
    }

    @ApiOperation("供应商同步sku时的商品库规格搜索")
    @PostMapping({"/spec/info/page"})
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:query:medicineSpec')")
    public ResultVO<PageVO<MedicineSpecVO>> queryMedicineSpecInfoPage(@RequestBody SupplierSkuSpecReqest supplierSkuSpecReqest) {
        return supplierSkuRemoteApi.queryMedicineSpecInfoPage(supplierSkuSpecReqest);
    }

    @ApiOperation("供应商同步商品")
    @PostMapping({"/syncMedicine"})
    @PreAuthorize("hasPermission(authenticated,'ware:supplier:Sync:medicine')")
    public ResultVO<List<SyncMedicineResponse>> supplierSyncMedicine(@RequestBody SyncMedicineRequest syncMedicineRequest) {
        return supplierSkuRemoteApi.supplierSyncMedicine(syncMedicineRequest);
    }

}
