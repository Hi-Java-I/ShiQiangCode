package com.naiterui.ehp.bs.cms.modules.mall.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.exception.StockServiceException;
import com.naiterui.ehp.bs.cms.modules.mall.vo.PostSaleVO;
import com.naiterui.ehp.bs.cms.modules.mall.vo.ZBConfirm;
import com.naiterui.ehp.bs.cms.modules.oms.dto.SalesReasonDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 订单远程接口
 *
 * @author wangzehao
 * @date 2019-01-28 11:42
 * @since 1.0.0
 */
@RequestMapping("/inner/cms/postsale")
//@FeignClient(name = "postsale", url = "${ehp.domain.b2c}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C, configuration = BusinessFeignClientsConfiguration.class)
public interface IPostSaleOrderFeignClient {


    /**
     * 审核前退款请求接口
     */
    @PostMapping("cancelRefund/{orderId}")
    ResponseVO cancelRefund(@PathVariable("orderId") Long orderId,
                            @RequestParam("operator") String operator,
                            @RequestBody SalesReasonDTO dto) throws Exception;

    /**
     * TODO
     * 发送中宝订单明细退货
     */
    @GetMapping("syncOrderDetail")
    ResponseVO syncOrderDetail(@RequestBody PostSaleVO updateOrder) throws Exception;

    /**
     * 退款请求接口
     */
    @PostMapping("refundOrder")
    ResponseVO refundOrder(@RequestBody PostSaleVO updateOrder,@RequestParam("operator") String operator) throws Exception;

    /**
     * 修改订单
     */
    @PostMapping("updateOrder")
    @ApiOperation(value = "售后退款修改保存订单")
    String updateOrder( PostSaleVO updateOrder,
                                 @RequestParam("operator") String operator) throws BusinessException, StockServiceException;


    @PostMapping("confirmReceipt")
    @ApiOperation(value = "中宝系统是否确认收货")
    ZBConfirm confirmReceipt(@RequestParam("saleId") Long salesId, @RequestParam("operator")String operator) ;

    @GetMapping("/deptTiming")
    void deptTiming();

    /**
     * 初始化组织架构
     * @param startDate
     * @param endDate
     */
    @GetMapping("/deptInitOrder")
    void deptInitOrder(@RequestParam("startDate") String startDate, @RequestParam("endDate")String endDate);

    @GetMapping("/deptInitRecom")
    void deptInitRecom(@RequestParam("startDate") String startDate, @RequestParam("endDate")String endDate);
}
