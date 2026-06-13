package com.drstrong.health.order.controller;

import cn.hutool.http.HttpUtil;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.order.model.OrderFeedBackMock;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.remote.outer.B2cRemoteService;
import com.drstrong.health.order.service.IDepositBusinessService;
import com.drstrong.health.order.service.IDepositOrderStatusService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.ware.model.deposit.OrderFeedback;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author Mars
 * @description 测试服务联通性
 * @createDate 2022/4/1 9:50
 */
@RestController
@RequestMapping("/mock")
@Slf4j
public class MockController {

    @Autowired
    private B2cRemoteService b2cRemoteService;
    @Resource
    private IDepositBusinessService depositBusinessService;
    @Resource
    private IDepositOrderStatusService depositOrderStatusService;
    @Resource
    private IOrderService orderService;

    @GetMapping("/echo")
    public String echoB2C() {
        return b2cRemoteService.echo();
    }

    @GetMapping("/curl")
    public String curl(String u) {
        return HttpUtil.get(u);
    }

    @GetMapping
    public String success() {
        return "success";
    }

    @GetMapping("/updateLogistic")
    public String updateLogistic() {
        depositBusinessService.systemAutoConfirmChinese();
        return "success";
    }

    @PostMapping("/delivery-zb-order")
    public void deliveryZbOrder(@RequestBody OrderFeedBackMock orderFeedBackMock){
        log.info("delivery-zb-order:mock:param:{}", JsonUtils.toJSONString(orderFeedBackMock));
        OrderDO orderDO = orderService.findByOrderSn(orderFeedBackMock.getOrderSn());
        OrderFeedback orderFeedback = new OrderFeedback();
        BeanUtils.copyProperties(orderFeedBackMock,orderFeedback);
        depositOrderStatusService.confirmOrderStatus(orderDO,orderFeedback);
    }
}
