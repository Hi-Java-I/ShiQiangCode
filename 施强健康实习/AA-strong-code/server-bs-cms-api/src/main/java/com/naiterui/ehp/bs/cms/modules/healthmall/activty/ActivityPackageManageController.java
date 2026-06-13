package com.naiterui.ehp.bs.cms.modules.healthmall.activty;

import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.drstrong.health.product.model.dto.product.ActivityPackageDetailDTO;
import com.drstrong.health.product.model.dto.sku.SkuBusinessListDTO;
import com.drstrong.health.product.model.request.product.ActivityPackageManageQueryRequest;
import com.drstrong.health.product.model.request.product.SaveOrUpdateActivityPackageRequest;
import com.drstrong.health.product.model.request.sku.QuerySkuBusinessListRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.product.PackageManageListVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.activty.PackageManageRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.activty.PackageInfoVoExcel;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;

/**
 * huangpeng
 * 2023/7/10 16:02
 */
@RestController
@RequestMapping("/auth/package")
@Slf4j
@Api(tags = {"活动套餐管理"}, description = "活动套餐管理")
public class ActivityPackageManageController {

    @Autowired
    private PackageManageRemoteApi packageManageRemoteApi;

    @ApiOperation("套餐管理页面查询")
    @PostMapping({"/page/query"})
    @PreAuthorize("hasPermission(authenticated,'store:package:page:query')")
    ResultVO<PageVO<PackageManageListVO>> pageQuerySkuManageInfo(@RequestBody ActivityPackageManageQueryRequest activityPackageManageQueryRequest) {
        return packageManageRemoteApi.pageQuerySkuManageInfo(activityPackageManageQueryRequest);
    }

    @ApiOperation("套餐管理页面查询后导出")
    @PostMapping({"/query/all/export"})
    @PreAuthorize("hasPermission(authenticated,'store:package:query:export')")
    public void listSkuManageInfo(@RequestBody ActivityPackageManageQueryRequest activityPackageManageQueryRequest, HttpServletResponse response) throws Exception {
        //调用远程接口,获取结果
        ResultVO<List<PackageManageListVO>> listResultVO = packageManageRemoteApi.listActivityPackageManageInfo(activityPackageManageQueryRequest);
        if (Objects.isNull(listResultVO) || CollectionUtils.isEmpty(listResultVO.getData())) {
            log.info("要导出的数据为空,请求的入参为:{}", JSONUtil.toJsonStr(activityPackageManageQueryRequest));
            throw new RuntimeException("未查询到需要导出的数据");
        }
        //组装参数,设置文件名
        PackageInfoVoExcel packageInfoVoExcel = PackageInfoVoExcel.builder()
                .resultDataList(listResultVO.getData()).build();
        //写出文件
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode(packageInfoVoExcel.getFileName(), "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        WriteSheet writeSheet = EasyExcel.writerSheet(0, packageInfoVoExcel.getFileName()).build();
        // 创建居中样式
        WriteCellStyle centerCellStyle = new WriteCellStyle();
        centerCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        centerCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        EasyExcel.write(response.getOutputStream())
                .registerWriteHandler(new SimpleColumnWidthStyleStrategy(20))
                .registerWriteHandler(new HorizontalCellStyleStrategy(centerCellStyle, centerCellStyle))
                .head(packageInfoVoExcel.buildHeader())
                .sheet(0, writeSheet.getSheetName())
                .doWrite(packageInfoVoExcel.buildDataList());
    }

    @ApiOperation("保存或更新店铺的套餐信息")
    @PostMapping({"/save-or-update"})
    @PreAuthorize("hasPermission(authenticated,'store:package:saveOrUpdate')")
    ResultVO<Void> saveOrUpdateStoreProduct(@RequestBody @Valid SaveOrUpdateActivityPackageRequest saveOrUpdateActivityPackageRequest) {
        JwtUser user = UserUtils.getUser();
        saveOrUpdateActivityPackageRequest.setOperatorId(user.getId());
        saveOrUpdateActivityPackageRequest.setOperatorName(user.getUsername());
        return packageManageRemoteApi.saveOrUpdateActivityPackage(saveOrUpdateActivityPackageRequest);
    }

    @ApiOperation("根据code查询详情")
    @GetMapping("/query/by-code")
    @PreAuthorize("hasPermission(authenticated,'store:package:query:byCode')")
    ResultVO<ActivityPackageDetailDTO> queryDetailByCode(@RequestParam("activityPackageCode") String activityPackageCode) {
        return packageManageRemoteApi.queryDetailByCode(activityPackageCode);
    }

    @ApiOperation("添加套餐时的sku搜索列表")
    @PostMapping({"/page/querySku"})
    @PreAuthorize("hasPermission(authenticated,'store:package:page:querySku')")
    ResultVO<PageVO<SkuBusinessListDTO>> getSkuBusinessList(@RequestBody @Valid QuerySkuBusinessListRequest querySkuBusinessListRequest) {
        return packageManageRemoteApi.getSkuBusinessList(querySkuBusinessListRequest);
    }

}
