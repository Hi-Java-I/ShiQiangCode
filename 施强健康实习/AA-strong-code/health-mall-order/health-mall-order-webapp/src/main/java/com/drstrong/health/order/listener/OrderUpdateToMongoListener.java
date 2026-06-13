package com.drstrong.health.order.listener;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import com.drstrong.health.order.model.event.OrderUpdateToMongoEvent;
import com.drstrong.health.order.service.IWholeOrderInfoMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;

/**
 * @ClassName: OrderUpdateToMongoListener
 * @Author:fant
 * @Description: 订单修改信息同步至mongodb监听者
 * @Date:Create in 19:17 2021/12/29
 * @version: v1.0
 */
@Component
@Slf4j
public class OrderUpdateToMongoListener {

    @Resource
    private IWholeOrderInfoMongoService wholeOrderInfoMongoService;


    @Async("orderUpdateToMongoExecutor")
    @EventListener
    public void handlerEvent(OrderUpdateToMongoEvent orderUpdateToMongoEvent) {
        log.info("orderUpdateToMongoTask start");
        OrderStatusDTO source = (OrderStatusDTO) orderUpdateToMongoEvent.getSource();
        if (null == source || CollectionUtils.isEmpty(source.getOrderSns())) {
            log.warn("orderUpdateToMongoTask info is null");
            return;
        }
        log.info("orderUpdateToMongoTask start param:{}", JSONUtil.toJsonStr(source));
        wholeOrderInfoMongoService.orderUpdateToMongo(source);
        log.info("orderUpdateToMongoTask end");
    }
}
