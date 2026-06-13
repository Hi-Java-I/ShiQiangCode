package com.naiterui.ehp.bs.cms.modules.healthmall.postsale;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.postsale.model.request.financial.FinancialRequest;
import com.drstrong.health.postsale.model.response.financial.FinancialRefundFreightResponse;
import com.drstrong.health.postsale.model.response.financial.FinancialRefundItemResponse;
import com.drstrong.health.postsale.remote.api.Postsale2CmsFinancialRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.FinancialRefundFreightExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.FinancialRefundItemExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.drstrong.health.cooperation.hospital.constants.AnalyseConstants.YEAR_OF_DAY;

@RestController
@RequestMapping("/auth/operation/financial/postsale")
@Slf4j
@Api(tags = {"财务报表"}, description = "财务报表")
public class PostsaleFinancialController {

    @Resource
    private Postsale2CmsFinancialRemoteApi remoteApi;

    @ApiOperation("财务管理-中药退款明细-列表")
    @PostMapping({"/refund-item/page"})
    @PreAuthorize("hasPermission(authenticated,'financial:refund:item:page')")
    public Result<PageResult<FinancialRefundItemResponse>> refundItemPage(@RequestBody @Valid FinancialRequest request){
        checkRequestTime(request);
        return remoteApi.refundItemPage(request);
    }

    @ApiOperation("财务管理-中药退款明细-导出数据")
    @PostMapping({"/refund-item/data"})
    @PreAuthorize("hasPermission(authenticated,'financial:refund:item:data')")
    public void refundItemList(@RequestBody @Valid FinancialRequest request , HttpServletResponse response){
        checkRequestTime(request);
        Result<List<FinancialRefundItemResponse>> listResult =  remoteApi.refundItemList(request);
        Assert.isFalse(Objects.isNull(listResult) || !listResult.isSuccess() , () -> new BusinessException("查询要导出的数据失败!!!"));
        List<FinancialRefundItemResponse> listResultData = listResult.getData();
        Assert.isFalse(CollectionUtils.isEmpty(listResultData) , () -> new BusinessException("导出数据为空，暂无法导出!"));
        List<FinancialRefundItemExcel> excelList = BeanUtil.copyToList(listResultData, FinancialRefundItemExcel.class);
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("中药退款明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), FinancialRefundItemExcel.class).sheet("中药退款明细").doWrite(excelList);
            //EasyExcel.write("/Users/devjys/excelTest/退款明细"+ new Date().getTime()+".xlsx", FinancialRefundItemExcel.class).sheet("退款明细").doWrite(excelList);
        } catch (Exception e) {
            log.error("中药退款明细导出失败!!!错误信息为:", e);
            throw new BusinessException("导出数据失败!!!");
        }
    }

    @ApiOperation("财务管理-退款运费-列表")
    @PostMapping({"/refund-freight/page"})
    @PreAuthorize("hasPermission(authenticated,'financial:refund:freight:page')")
    public Result<PageResult<FinancialRefundFreightResponse>> refundFreightPage(@RequestBody @Valid FinancialRequest request){
        checkRequestTime(request);
        return remoteApi.refundFreightPage(request);
    }

    @ApiOperation("财务管理-退款运费-导出数据")
    @PostMapping({"/refund-freight/data"})
    @PreAuthorize("hasPermission(authenticated,'financial:refund:freight:data')")
    public void refundFreightList(@RequestBody @Valid FinancialRequest request , HttpServletResponse response){
        checkRequestTime(request);
        Result<List<FinancialRefundFreightResponse>> listResult =  remoteApi.refundFreightList(request);
        Assert.isFalse(Objects.isNull(listResult) || !listResult.isSuccess() , () -> new BusinessException("查询要导出的数据失败!!!"));
        List<FinancialRefundFreightResponse> listResultData = listResult.getData();
        Assert.isFalse(CollectionUtils.isEmpty(listResultData) , () -> new BusinessException("导出数据为空，暂无法导出!"));
        List<FinancialRefundFreightExcel> excelList = BeanUtil.copyToList(listResultData, FinancialRefundFreightExcel.class);
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("中药运费退款明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), FinancialRefundFreightExcel.class).sheet("中药运费退款明细").doWrite(excelList);
            //EasyExcel.write("/Users/devjys/excelTest/运费退款明细"+ new Date().getTime()+".xlsx", FinancialRefundFreightExcel.class).sheet("退款明细").doWrite(excelList);
        } catch (Exception e) {
            log.error("中药退款明细导出失败!!!错误信息为:", e);
            throw new BusinessException("导出数据失败!!!");
        }
    }

    private void checkRequestTime(FinancialRequest request) {
        Assert.isFalse(
                (request.getCreateStartTime() !=  null && request.getCreateEndTime() !=  null) &&
                        ChronoUnit.DAYS.between(request.getCreateStartTime(), request.getCreateEndTime()) > YEAR_OF_DAY,
                () -> new BusinessException("创建时间间距最大不得超过一年"));
        Assert.isFalse(
                (request.getRefundAtStartTime() !=  null && request.getRefundAtEndTime() !=  null) &&
                        ChronoUnit.DAYS.between(request.getRefundAtStartTime(), request.getRefundAtEndTime()) > YEAR_OF_DAY,
                () -> new BusinessException("退款时间间距最大不得超过一年"));
        Assert.isFalse(
                (request.getDeliveryStartTime() !=  null && request.getDeliveryEndTime() !=  null) &&
                        ChronoUnit.DAYS.between(request.getDeliveryStartTime(), request.getDeliveryEndTime()) > YEAR_OF_DAY,
                () -> new BusinessException("发货时间间距最大不得超过一年"));
        Assert.isFalse(
                (request.getReturnedAtStartTime() !=  null && request.getReturnedAtEndTime() !=  null) &&
                        ChronoUnit.DAYS.between(request.getReturnedAtStartTime(), request.getReturnedAtEndTime()) > YEAR_OF_DAY,
                () -> new BusinessException("退货时间间距最大不得超过一年"));

    }


}
