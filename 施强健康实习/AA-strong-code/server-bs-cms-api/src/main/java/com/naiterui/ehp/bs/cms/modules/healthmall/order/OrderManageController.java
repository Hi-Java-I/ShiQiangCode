package com.naiterui.ehp.bs.cms.modules.healthmall.order;

import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.constants.enums.OrderOperateTypeEnum;
import com.drstrong.health.order.model.dto.OrderDTO;
import com.drstrong.health.order.model.dto.OrderInfoBeforePostsaleVO;
import com.drstrong.health.order.model.request.CmsOrderRequest;
import com.drstrong.health.order.model.request.OrderSearchRequest;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.remote.api.order.Order2CmsRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.CmsOrderBaseInfoExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.CmsOrderInfoExcel;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;

/**
 * 订单管理端 controller
 *
 * @author liuqiuyi
 * @date 2021/12/31 15:19
 */
@RestController
@RequestMapping("/auth/operation/order")
@Slf4j
@Validated
@Api(tags = {"订单管理"})
public class OrderManageController {

    @Resource
    private Order2CmsRemoteApi order2CmsRemoteApi;

    /**
     * 运营后台订单列表搜查接口
     *
     * @return
     */
    @PostMapping("/pageQuery")
    @PreAuthorize("hasPermission(authenticated,'oms:order:pageQuery')")
    public Result<PageResult<CmsOrderInfoVO>> pageQueryOrder(@RequestBody @Valid CmsOrderRequest cmsOrderRequest) {
        return order2CmsRemoteApi.pageQueryOrder(cmsOrderRequest);
    }

    @PostMapping("/export")
    @PreAuthorize("hasPermission(authenticated,'oms:order:export')")
    public void exportOrderList(@RequestBody @Valid CmsOrderRequest cmsOrderRequest, HttpServletResponse response) throws Exception {
        Result<List<CmsOrderInfoVO>> orderResult = order2CmsRemoteApi.queryOrderList(cmsOrderRequest);
        if (Objects.isNull(orderResult) || !orderResult.isSuccess()) {
            throw new BusinessException("查询要导出的数据失败!!!");
        }
        List<CmsOrderInfoVO> orderInfoVOList = orderResult.getData();
        if (CollectionUtils.isEmpty(orderInfoVOList)) {
            throw new BusinessException("导出数据为空,暂无法导出!");
        }
        List<CmsOrderInfoExcel> excels = cn.hutool.core.bean.BeanUtil.copyToList(orderInfoVOList, CmsOrderInfoExcel.class);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("订单导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), CmsOrderInfoExcel.class).sheet("订单导出明细").doWrite(excels);
    }

    /**
     * CMS订单详情接口
     *
     * @return
     */
    @GetMapping("/detailInfo")
    @PreAuthorize("hasPermission(authenticated,'oms:order:detailInfo')")
    public Result<CmsOrderDetailVO> queryOrderDetail(@NotBlank(message = "订单编号不能为空") @RequestParam("orderSn") String orderSn) {
        return order2CmsRemoteApi.queryOrderDetail(orderSn);
    }

    /**
     * 订单类型枚举值集合
     *
     * @return
     */
    @GetMapping("/getOrderTypeList")
    public Result<List<OrderTypeVO>> getOrderTypeList() {
        return order2CmsRemoteApi.getOrderTypeList();
    }

    /**
     * 发起售后前获取订单信息
     *
     * @param orderSn
     * @return
     * @see
     */
    @GetMapping("/getOrderInfoBeforePostsale")
    @PreAuthorize("hasPermission(authenticated,'oms:order:getOrderInfoBeforePostsale')")
    public Result<OrderInfoBeforePostsaleVO> getOrderInfoBeforePostsale(@NotBlank(message = "订单编号不能为空") @RequestParam("orderSn") String orderSn) {
        return order2CmsRemoteApi.getOrderInfoBeforePostsale(orderSn);
    }

    /**
     * 运营后台订单列表搜查接口
     *
     * @return
     */
    @Deprecated
    @PostMapping("/search")
    @PreAuthorize("hasPermission(authenticated,'oms:order:search')")
    Result<PageResult<CmsOrderBaseInfoVO>> searchOrders(@RequestBody OrderSearchRequest orderSearchRequest) {
        return order2CmsRemoteApi.searchOrders(orderSearchRequest);
    }

    @Deprecated
    @ApiOperation("商品维护列表导出")
    @PostMapping("/search/export")
    @PreAuthorize("hasPermission(authenticated,'oms:order:search:export')")
    public void exportSearchResult(@RequestBody OrderSearchRequest orderSearchRequest, HttpServletResponse response) {
        Result<List<CmsOrderBaseInfoVO>> listResult = order2CmsRemoteApi.searchAllOrders(orderSearchRequest);
        if (Objects.isNull(listResult) || !listResult.isSuccess()) {
            throw new BusinessException("查询要导出的数据失败!!!");
        }
        List<CmsOrderBaseInfoVO> baseInfoVOList = listResult.getData();
        if (CollectionUtils.isEmpty(baseInfoVOList)) {
            throw new BusinessException("导出数据为空，暂无法导出!");
        }

        List<CmsOrderBaseInfoExcel> cmsOrderBaseInfoExcels = Lists.newArrayListWithCapacity(baseInfoVOList.size());
        baseInfoVOList.forEach(baseInfoVO -> {
            CmsOrderBaseInfoExcel orderBaseInfoExcel = new CmsOrderBaseInfoExcel();
            BeanUtils.copyProperties(baseInfoVO, orderBaseInfoExcel);
            cmsOrderBaseInfoExcels.add(orderBaseInfoExcel);
        });
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("中药订单导出明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), CmsOrderBaseInfoExcel.class).sheet("中药订单导出明细").doWrite(cmsOrderBaseInfoExcels);
        } catch (Exception e) {
            log.error("中药订单列表导出失败!!!错误信息为:", e);
            throw new BusinessException("导出数据失败!!!");
        }
    }

    /**
     * 运营后台订单详情接口
     *
     * @return
     */
    @Deprecated
    @GetMapping("/detail")
    @PreAuthorize("hasPermission(authenticated,'oms:order:detail')")
    Result<CmsOrderDetailInfoVO> orderDetailSearch(@RequestParam("orderSn") String orderSn, @RequestParam("oldOrderFlag") Integer oldOrderFlag) {
        return order2CmsRemoteApi.orderDetailSearch(orderSn, oldOrderFlag);
    }

    @ApiOperation("运营后台:发起售后页面数据查询接口")
    @GetMapping("/postsale-order-info")
    @PreAuthorize("hasPermission(authenticated,'oms:order:postsale')")
    @Deprecated
    Result<OrderDTO> getPostsaleOrderInfo(@RequestParam("orderSn") String orderSn) {
        return order2CmsRemoteApi.getPostsaleOrderInfo(orderSn);
    }

    @ApiOperation("运营后台:客服手动取消接口")
    @GetMapping("/cancel")
    @PreAuthorize("hasPermission(authenticated,'oms:order:cancel')")
    Result<String> cancelOrder(@RequestParam("orderSn") String orderSn) {
        JwtUser user = UserUtils.getUser();
        return order2CmsRemoteApi.cancelOrder(orderSn, OrderOperateTypeEnum.ADMIN.getCode(), user.getId());
    }

    @ApiOperation("运营后台:订单子状态列表获取")
    @GetMapping("/status/list")
    Result<List<StatusVO>> getSubOrderStatusList() {
        return order2CmsRemoteApi.getSubOrderStatusList();
    }

    @ApiOperation("运营后台:订单父状态列表获取")
    @GetMapping("/parent/status/list")
    @PreAuthorize("hasPermission(authenticated,'oms:order:parent:status:list')")
    Result<List<StatusVO>> getOrderStatusList() {
        return order2CmsRemoteApi.getOrderStatusList();
    }

    @ApiOperation("运营后台:发票状态获取")
    @GetMapping("/invoice/status/list")
    Result<List<StatusVO>> getOrderInvoiceStatusList() {
        return order2CmsRemoteApi.getOrderInvoiceStatusList();
    }

    @ApiOperation("运营后台:修改收货地址信息")
    @PostMapping("/address/update")
    @PreAuthorize("hasPermission(authenticated,'oms:order:address:update')")
    Result<Boolean> updateAddress(@RequestBody @Valid OrderAddressVO orderAddressVO) {
        JwtUser user = UserUtils.getUser();
        orderAddressVO.setOperatorId(user.getId());
        return order2CmsRemoteApi.updateAddress(orderAddressVO);
    }

    @ApiOperation("后门接口：手动点击自动审核")
    @GetMapping("/autoCheck")
    @PreAuthorize("hasPermission(authenticated,'oms:order:autoCheck')")
    Result<String> autoCheck(@RequestParam("orderSn") String orderSn) {
        return order2CmsRemoteApi.autoCheck(orderSn);
    }

}
