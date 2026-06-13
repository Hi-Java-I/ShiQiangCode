package com.naiterui.ehp.bs.cms.modules.healthmall.order;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.response.financial.FinancialBuyFreightResponse;
import com.drstrong.health.order.model.response.financial.FinancialBuyItemResponse;
import com.drstrong.health.order.remote.api.order.Order2CmsFinancialRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.FinancialBuyFreightExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.FinancialBuyItemExcel;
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
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

import static com.drstrong.health.cooperation.hospital.constants.AnalyseConstants.YEAR_OF_DAY;


@RestController
@RequestMapping("/auth/operation/financial/order")
@Slf4j
@Api(tags = {"财务报表"}, description = "财务报表")
public class OrderFinancialController {
    @Resource
    private Order2CmsFinancialRemoteApi remoteApi;

    @ApiOperation("财务管理-中药购买明细-列表")
    @PostMapping({"/buy-item/page"})
    @PreAuthorize("hasPermission(authenticated,'financial:buy:item:page')")
    public Result<PageResult<FinancialBuyItemResponse>> buyItemPage(@RequestBody @Valid FinancialRequest request){
        checkRequestTime(request);
        return remoteApi.buyItemPage(request);
    }

    @ApiOperation("财务管理-中药购买明细-导出数据")
    @PostMapping({"/buy-item/data"})
    @PreAuthorize("hasPermission(authenticated,'financial:buy:item:data')")
    public void buyItemList(@RequestBody @Valid FinancialRequest request , HttpServletResponse response){
        checkRequestTime(request);
        Result<List<FinancialBuyItemResponse>> listResult =  remoteApi.buyItemList(request);
        Assert.isFalse(Objects.isNull(listResult) || !listResult.isSuccess() , () -> new BusinessException("查询要导出的数据失败!!!"));
        List<FinancialBuyItemResponse> listResultData = listResult.getData();
        Assert.isFalse(CollectionUtils.isEmpty(listResultData) , () -> new BusinessException("导出数据为空，暂无法导出!"));
        List<FinancialBuyItemExcel> excelList = BeanUtil.copyToList(listResultData,FinancialBuyItemExcel.class);
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("中药购买明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), FinancialBuyItemExcel.class).sheet("中药购买明细").doWrite(excelList);
          //  EasyExcel.write("/Users/devjys/excelTest/购买明细"+ new Date().getTime()+".xlsx", FinancialBuyItemExcel.class).sheet("购买明细").doWrite(excelList);
        } catch (Exception e) {
            log.error("中药购买明细导出失败!!!错误信息为:", e);
            throw new BusinessException("导出数据失败!!!");
        }
    }

    @ApiOperation("财务管理-购买运费-列表")
    @PostMapping({"/buy-freight/page"})
    @PreAuthorize("hasPermission(authenticated,'financial:buy:freight:page')")
    public Result<PageResult<FinancialBuyFreightResponse>> buyFreightPage(@RequestBody @Valid FinancialRequest request){
        checkRequestTime(request);
        return remoteApi.buyFreightPage(request);
    }

    @ApiOperation("财务管理-购买运费-导出数据")
    @PostMapping({"/buy-freight/data"})
    @PreAuthorize("hasPermission(authenticated,'financial:buy:freight:data')")
    public void buyFreightList(@RequestBody @Valid FinancialRequest request , HttpServletResponse response){
        checkRequestTime(request);
        Result<List<FinancialBuyFreightResponse>> listResult =  remoteApi.buyFreightList(request);
        Assert.isFalse(Objects.isNull(listResult) || !listResult.isSuccess() , () -> new BusinessException("查询要导出的数据失败!!!"));
        List<FinancialBuyFreightResponse> listResultData = listResult.getData();
        Assert.isFalse(CollectionUtils.isEmpty(listResultData) , () -> new BusinessException("导出数据为空，暂无法导出!"));
        List<FinancialBuyFreightExcel> excelList = BeanUtil.copyToList(listResultData,FinancialBuyFreightExcel.class);
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("中药运费购买明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), FinancialBuyFreightExcel.class).sheet("中药运费购买明细").doWrite(excelList);
          //  EasyExcel.write("/Users/devjys/excelTest/运费收入明细"+ new Date().getTime()+".xlsx", FinancialBuyFreightExcel.class).sheet("购买明细").doWrite(excelList);
        } catch (Exception e) {
            log.error("中药购买明细导出失败!!!错误信息为:", e);
            throw new BusinessException("导出数据失败!!!");
        }
    }


    private void checkRequestTime(FinancialRequest request) {
        Assert.isFalse(
                (request.getOrderCreateStartTime() !=  null && request.getOrderCreateEndTime() !=  null) &&
                        ChronoUnit.DAYS.between(request.getOrderCreateStartTime(), request.getOrderCreateEndTime()) > YEAR_OF_DAY,
                () -> new BusinessException("创建时间间距最大不得超过一年"));
        Assert.isFalse(
                (request.getPayStartTime() != null && request.getPayEndTime() !=  null) &&
                        ChronoUnit.DAYS.between(request.getPayStartTime(), request.getPayEndTime()) > YEAR_OF_DAY,
                () -> new BusinessException("支付时间间距最大不得超过一年"));
        Assert.isFalse(
                (request.getDeliveryStartTime() !=  null && request.getDeliveryEndTime() !=  null) &&
                        ChronoUnit.DAYS.between(request.getDeliveryStartTime(), request.getDeliveryEndTime()) > YEAR_OF_DAY,
                () -> new BusinessException("发货时间间距最大不得超过一年"));
    }
}
