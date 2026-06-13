package com.drstrong.health.order.controller.customer;

import cn.strong.common.base.Page;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.order.facade.IMyOrderFacade;
import com.drstrong.health.order.model.vo.MyOrderVO;
import com.drstrong.health.order.model.vo.OrderBaseVO;
import com.naiterui.ehp.bp.bo.b2c.mall.OrderNumVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @ClassName: MyOrderController
 * @Author:fant
 * @Description: 我的订单页面控制器
 * @Date:Create in 18:00 2021/12/2
 * @version: v1.0.0
 */
@RestController
@Slf4j
@Api(tags = {"v1.0", "myOrder"}, value = "我的订单")
@RequestMapping("/auth/customer/order/my")
public class MyOrderController {

    @Resource
    private IMyOrderFacade myOrderFacade;

    /**
     * 我的订单列表接口（全部/待付款/待发货/待收货/已取消）
     *
     * @return
     */
    @ApiOperation("我的订单列表接口")
    @GetMapping("/list")
    public Result<List<MyOrderVO>> myOrderList(@ApiParam("订单状态 0:全部，1：待付款；2：待发货；3：待收货；4：已完成；5:已取消") @RequestParam("orderStatus") @NotNull(message = "orderStatus不能为空") Integer orderStatus, @RequestParam("curPage") @NotNull(message = "curPage不能为空") Integer curPage, @NotNull(message = "pageSize不能为空") @RequestParam("pageSize") Integer pageSize) {
        Long userId = UserUtil.getUserId();
        Page<MyOrderVO> page = new Page<>(curPage, pageSize);
        List<MyOrderVO> resultList = myOrderFacade.getMyOrderList(orderStatus,userId, page);
        return Result.success(resultList);
    }

    /**
     * 我的订单列表接口（全部/待付款/待发货/待收货/已取消）
     *
     * @return
     */
    @ApiOperation("我的订单详情接口")
    @GetMapping("/detail")
    public Result<OrderBaseVO> myOrderDetail(@ApiParam("订单号") @NotBlank(message = "orderSn不能为空") String orderSn) {
        return Result.success(myOrderFacade.getMyOrderDetail(orderSn));
    }


    /**
     * 我的订单：获取待发货，待付款的订单个数
     *
     * @return
     */
    @ApiOperation("我的订单：获取待发货，待付款的订单个数")
    @GetMapping("/num")
    public Result<OrderNumVO> getOrderNum() {
        Long userId = UserUtil.getUserId();
        return Result.success(myOrderFacade.getOrderNum(userId));
    }

    /**
     * 查询医生和患者关联的订单，按订单ID倒序排列，只取第一条记录
     *
     * @param ucDoctorId 医生ID
     * @param ucPatientId 患者ID
     * @return 订单信息
     */
    @ApiOperation("根据uc医患查询最新一条订单")
    @GetMapping("/selectOrderByDoctorAndPatient")
    public Result<MyOrderVO> getDoctorPatientOrder(
            @ApiParam("医生ID") @RequestParam("ucDoctorId") Long ucDoctorId,
            @ApiParam("患者ID") @RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(myOrderFacade.getDoctorPatientOrder(ucDoctorId, ucPatientId));
    }
}
