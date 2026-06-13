package com.drstrong.health.order.listener;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.mq.model.event.OrderInfoToMongoEvent;
import com.drstrong.health.order.service.IWholeOrderInfoMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @ClassName: OrderInfoToMongoListener
 * @Author:fant
 * @Description: 订单信息同步至Mongodb的监听者
 * @Date:Create in 15:58 2021/12/19
 * @version: v1.0
 */
@Component
@Slf4j
@Deprecated
public class OrderInfoToMongoListener {

    @Resource
    private IWholeOrderInfoMongoService wholeOrderInfoMongoService;


    @Async("orderInfoToMongoTaskExecutor")
    @EventListener
    public void handlerEvent(OrderInfoToMongoEvent orderInfoToMongoEvent) {
        OrderInfoToMongoEvent.OrderMongoCombineInfo source = (OrderInfoToMongoEvent.OrderMongoCombineInfo) orderInfoToMongoEvent.getSource();
		log.info("orderInfoToMongoTask start,param:{}", JSONUtil.toJsonStr(source));
        if (null == source || null == source.getOrderDO()) {
            log.warn("orderInfoToMongoTask info is null");
            return;
        }
        wholeOrderInfoMongoService.orderInfoToMongo(source);
        log.info("orderInfoToMongoTask end");
    }

}
