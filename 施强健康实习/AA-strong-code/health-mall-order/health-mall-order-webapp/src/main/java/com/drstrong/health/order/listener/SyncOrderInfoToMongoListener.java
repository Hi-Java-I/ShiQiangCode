package com.drstrong.health.order.listener;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.mq.model.event.SyncOrderInfoToMongoEvent;
import com.drstrong.health.order.service.OrderInfoMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * SyncOrderInfoToMongoEvent事件监听器
 *
 * @author phuang
 */
@Component
@Slf4j
public class SyncOrderInfoToMongoListener {

    @Resource
    private OrderInfoMongoService orderInfoMongoService;

    @Async("orderInfoToMongoTaskExecutor")
    @EventListener
    public void handlerEvent(SyncOrderInfoToMongoEvent syncOrderInfoToMongoEvent) {
        SyncOrderInfoToMongoEvent.OrderMongoInfo source = (SyncOrderInfoToMongoEvent.OrderMongoInfo) syncOrderInfoToMongoEvent.getSource();
        log.info("SyncOrderInfoToMongoListener sync task start,source:{}", JSONUtil.toJsonStr(source));
        if (Objects.isNull(source) || Objects.isNull(source.getOrderDO())) {
            log.warn("orderInfoToMongoTask info is null");
            return;
        }
        orderInfoMongoService.syncOrderInfoToMongo(source);
        log.info("SyncOrderInfoToMongoListener sync end");
    }

}
