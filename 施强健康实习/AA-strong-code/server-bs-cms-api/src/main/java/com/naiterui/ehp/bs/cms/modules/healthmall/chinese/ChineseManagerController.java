package com.naiterui.ehp.bs.cms.modules.healthmall.chinese;

import com.alibaba.excel.EasyExcel;
import com.drstrong.health.product.enums.DosageFormEnum;
import com.drstrong.health.product.model.request.chinese.ChineseManagerSkuRequest;
import com.drstrong.health.product.model.request.chinese.QueryChineseMedicineRequest;
import com.drstrong.health.product.model.request.chinese.UpdateSkuStateRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.chinese.ChineseManagerSkuVO;
import com.drstrong.health.product.model.response.chinese.ChineseMedicineResponse;
import com.drstrong.health.product.model.response.chinese.SaveOrUpdateSkuVO;
import com.drstrong.health.product.model.response.chinese.SupplierBaseInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.chinese.ChineseManagerRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.ChineseManagerSkuExcel;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;

/**
 * 中药房一期 - 中药管理
 *
 * @author liuqiuyi
 * @date 2022/8/2 15:15
 */
@RestController
@RequestMapping("/auth/chinese/manage")
@Slf4j
@Api(tags = {"中药管理"}, description = "中药管理")
public class ChineseManagerController {
    @Resource
    ChineseManagerRemoteApi chineseManagerRemoteApi;

    @ApiOperation("中药管理页面，列表查询")
    @PostMapping("/page/sku/info")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:page:sku')")
    public ResultVO<PageVO<ChineseManagerSkuVO>> pageChineseManagerSku(@RequestBody ChineseManagerSkuRequest skuRequest) {
        ResultVO<PageVO<ChineseManagerSkuVO>> pageVOResultVO = chineseManagerRemoteApi.pageChineseManagerSku(skuRequest);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(pageVOResultVO.getData().getResult())){
            pageVOResultVO.getData().getResult().forEach(i-> i.setPrice(Objects.equals(i.getDosageForm(),DosageFormEnum.DOSAGE_FROM_PREPARED_SLICES.getCode())?null:i.getPrice()));
        }
        return pageVOResultVO;
    }

    @ApiOperation("中药管理页面，列表查询并导出")
    @PostMapping("/sku/info/export")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:page:sku:export')")
    public void chineseManagerSkuInfoExport(@RequestBody ChineseManagerSkuRequest skuRequest, HttpServletResponse response) throws IOException {
        ResultVO<List<ChineseManagerSkuVO>> listChineseManagerSkuExport = chineseManagerRemoteApi.listChineseManagerSkuExport(skuRequest);
        if (Objects.isNull(listChineseManagerSkuExport) || CollectionUtils.isEmpty(listChineseManagerSkuExport.getData())) {
            throw new RuntimeException("导出数据为空，无法导出！");
        }
        List<ChineseManagerSkuVO> managerSkuVOList = listChineseManagerSkuExport.getData();
        List<ChineseManagerSkuExcel> chineseManagerSkuExcels = Lists.newArrayListWithCapacity(managerSkuVOList.size());
        managerSkuVOList.forEach(chineseManagerSkuVO -> {
            ChineseManagerSkuExcel chineseManagerSkuExcel = new ChineseManagerSkuExcel();
            BeanUtils.copyProperties(chineseManagerSkuVO, chineseManagerSkuExcel);
            chineseManagerSkuExcel.setDosageForm(DosageFormEnum.getValueByCode(chineseManagerSkuVO.getDosageForm()).getValue());
            chineseManagerSkuExcel.setPrice(Objects.equals(chineseManagerSkuVO.getDosageForm(),DosageFormEnum.DOSAGE_FROM_PREPARED_SLICES.getCode())?null:chineseManagerSkuVO.getPrice());
            if (!CollectionUtils.isEmpty(chineseManagerSkuVO.getSupplierName())) {
                chineseManagerSkuExcel.setSupplierName(String.join(",", chineseManagerSkuVO.getSupplierName()));
            } else {
                chineseManagerSkuExcel.setSupplierName("");
            }
            chineseManagerSkuExcels.add(chineseManagerSkuExcel);
        });

        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("中药管理导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ChineseManagerSkuExcel.class).sheet("中药管理导出明细").doWrite(chineseManagerSkuExcels);
    }

    @ApiOperation("中药管理页面，关键字查询药材基础信息")
    @PostMapping("/keyword/search")
    ResultVO<List<ChineseMedicineResponse>> likeQueryChineseMedicine(@RequestBody QueryChineseMedicineRequest queryChineseMedicineRequest){
        return chineseManagerRemoteApi.likeQueryChineseMedicine(queryChineseMedicineRequest);
    }

    @ApiOperation("中药管理页面，保存sku")
    @PostMapping("/sku/save")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:save:sku')")
    ResultVO<Object> saveOrUpdateSku(@RequestBody @Valid SaveOrUpdateSkuVO saveOrUpdateSkuVO) {
        JwtUser user = UserUtils.getUser();
        saveOrUpdateSkuVO.setOperatorId(user.getId());
        return chineseManagerRemoteApi.saveOrUpdateSku(saveOrUpdateSkuVO);
    }

    @ApiOperation("中药管理页面，根据skuCode获取sku详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuCode", value = "sku编码", dataType = "String", paramType = "query", required = true)
    })
    @GetMapping("/get/sku")
    ResultVO<SaveOrUpdateSkuVO> getSkuByCode(@RequestParam("skuCode") String skuCode) {
        return chineseManagerRemoteApi.getSkuByCode(skuCode);
    }

    @ApiOperation("中药管理页面，sku批量上下架")
    @PostMapping("/update/sku/state")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:update:sku:status')")
    ResultVO<Object> listUpdateSkuState(@RequestBody UpdateSkuStateRequest updateSkuStateRequest) {
        JwtUser user = UserUtils.getUser();
        updateSkuStateRequest.setOperatorId(user.getId());
        return chineseManagerRemoteApi.listUpdateSkuState(updateSkuStateRequest);
    }

    @ApiOperation("根据店铺 id 获取店铺关联的供应商")
    @GetMapping("/store/supplier")
    ResultVO<List<SupplierBaseInfoVO>> getStoreSupplierInfo(@RequestParam("storeId") Long storeId, @RequestParam("medicineCode") String medicineCode) {
        return chineseManagerRemoteApi.getStoreSupplierInfo(storeId, medicineCode);
    }
}
