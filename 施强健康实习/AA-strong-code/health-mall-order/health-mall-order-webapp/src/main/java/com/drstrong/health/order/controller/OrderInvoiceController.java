package com.drstrong.health.order.controller;

import com.drstrong.health.order.service.IOrderInvoiceService;
import com.drstrong.health.product.model.response.result.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc 订单电子发票相关 中药发票接口都在这里 com.drstrong.health.order.controller.combine.OrderCombineController
 * @createTime 2021/12/27 20:57
 * @since
 */
@RestController
@RequestMapping("/order/invoice")
@Api(tags = "订单电子发票相关")
public class OrderInvoiceController {

    @Resource
    private IOrderInvoiceService orderInvoiceService;
//    @ApiOperation(value = "查看发票：根据订单号获得查看发票url地址")
//    @GetMapping(value = "/url/query")
//    public ResultVO<String> getInvoiceQueryUrl(@RequestParam("orderSn") String orderSn) {
//        String result = orderInvoiceService.getInvoiceQueryUrl(orderSn);
//        return ResultVO.success(result,"成功");
//    }

//    @ApiOperation(value = "开发票：根据订单号获得开票url地址")
//    @GetMapping(value = "/url/get")
//    public ResultVO<String> getInvoiceUrl(@RequestParam("orderSn") String orderSn) {
//        return ResultVO.success(orderInvoiceService.getInvoiceApplyUrl(orderSn), "成功");
//    }

}
