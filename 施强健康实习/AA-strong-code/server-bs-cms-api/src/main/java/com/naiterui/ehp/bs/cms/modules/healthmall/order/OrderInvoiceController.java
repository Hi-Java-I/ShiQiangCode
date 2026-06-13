package com.naiterui.ehp.bs.cms.modules.healthmall.order;


import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.OrderInvoiceSearchRequest;
import com.drstrong.health.order.model.vo.CmsOrderInvoiceBaseInfoVO;
import com.drstrong.health.order.remote.api.order.Order2CmsRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.CmsOrderInvoiceBaseInfoExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;


/**
 * @author zkp
 */
@RestController
@RequestMapping("/auth/operation/invoice")
@Slf4j
@Api(tags = {"订单发票管理"}, description = "订单发票管理")
public class OrderInvoiceController {


    @Resource
    Order2CmsRemoteApi order2CmsRemoteApi;


    @ApiOperation("发票列表")
    @PostMapping("/search")
    @PreAuthorize("hasPermission(authenticated,'oms:order:invoice:search')")
    Result<PageResult<CmsOrderInvoiceBaseInfoVO>> searchOrders(@RequestBody OrderInvoiceSearchRequest orderSearchRequest) {
        return order2CmsRemoteApi.pageSearchInvoiceOrders(orderSearchRequest);
    }


    @ApiOperation("发票列表导出")
    @PostMapping("/search/export")
    @PreAuthorize("hasPermission(authenticated,'oms:order:invoice:search:export')")
    public void exportSearchResult(@RequestBody OrderInvoiceSearchRequest orderSearchRequest, HttpServletResponse response) {
        Result<List<CmsOrderInvoiceBaseInfoVO>> listResult = order2CmsRemoteApi.listSearchInvoiceOrders(orderSearchRequest);
        if (Objects.isNull(listResult) || !listResult.isSuccess()) {
            throw new BusinessException("查询要导出的数据失败!!!");
        }
        List<CmsOrderInvoiceBaseInfoVO> data = listResult.getData();
        if (CollectionUtils.isEmpty(data)) {
            throw new BusinessException("导出数据为空，暂无法导出!");
        }

        List<CmsOrderInvoiceBaseInfoExcel> excelList = Lists.newArrayListWithCapacity(data.size());
        data.forEach(baseInfoVO -> {
            CmsOrderInvoiceBaseInfoExcel orderInvoiceBaseInfoExcel = new CmsOrderInvoiceBaseInfoExcel();
            BeanUtils.copyProperties(baseInfoVO, orderInvoiceBaseInfoExcel);
            excelList.add(orderInvoiceBaseInfoExcel);
        });

        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("中药订单发票信息导出明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), CmsOrderInvoiceBaseInfoExcel.class).sheet("中药订单发票信息导出明细").doWrite(excelList);
        } catch (Exception e) {
            log.error("中药订单列表导出失败!!!错误信息为:", e);
            throw new BusinessException("导出数据失败!!!");
        }
    }


    @ApiOperation("发票列表导出")
    @GetMapping("/export")
//TODO 设置权限   @PreAuthorize("hasPermission(authenticated,'oms:order:invoice:export')")
    public void exportResult(OrderInvoiceSearchRequest orderSearchRequest, HttpServletResponse response) {
        Result<List<CmsOrderInvoiceBaseInfoVO>> listResult = order2CmsRemoteApi.listSearchInvoiceOrders(orderSearchRequest);
        if (Objects.isNull(listResult) || !listResult.isSuccess()) {
            throw new BusinessException("查询要导出的数据失败!!!");
        }
        List<CmsOrderInvoiceBaseInfoVO> data = listResult.getData();
        if (CollectionUtils.isEmpty(data)) {
            throw new BusinessException("导出数据为空，暂无法导出!");
        }

        List<CmsOrderInvoiceBaseInfoExcel> excelList = Lists.newArrayListWithCapacity(data.size());
        data.forEach(baseInfoVO -> {
            CmsOrderInvoiceBaseInfoExcel orderInvoiceBaseInfoExcel = new CmsOrderInvoiceBaseInfoExcel();
            BeanUtils.copyProperties(baseInfoVO, orderInvoiceBaseInfoExcel);
            excelList.add(orderInvoiceBaseInfoExcel);
        });

        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("中药订单发票信息导出明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), CmsOrderInvoiceBaseInfoExcel.class).sheet("中药订单发票信息导出明细").doWrite(excelList);
        } catch (Exception e) {
            log.error("中药订单发票信息导出失败!!!错误信息为:", e);
            throw new BusinessException("导出数据失败!!!");
        }
    }


}
