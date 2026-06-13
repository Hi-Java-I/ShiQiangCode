package com.drstrong.health.order.mq;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.mq.model.event.LogisticsOrderMongoEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @description: 同步订单物流信息 生产者
 * @author: Mars
 * @date: 2022/1/6 11:40
 */
@Slf4j
@Service
public class OrderLogisticsHandler extends BaseMqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    /**
     * 同步物流信息到Mongo
     */
    public void sendOrderLogistics(LogisticsOrderDO logisticsOrderDO) {
        if (Objects.isNull(logisticsOrderDO)) {
            log.warn("OrderLogisticsHandler sendOrderLogistics中logisticsOrderDO为空");
            return;
        }
        OrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO = BeanUtil.copyProperties(logisticsOrderDO, OrderInfoMongoDO.LogisticsOrderMongoDO.class);
        LogisticsOrderMongoEvent logisticsOrderMongoEvent = LogisticsOrderMongoEvent.builder()
                .logisticsOrderDO(logisticsOrderMongoDO)
                .build();
        log.info("OrderLogisticsHandler sendOrderLogistics, logisticsOrderMongoEvent={}", JSONUtil.toJsonStr(logisticsOrderMongoEvent));
        this.sendMsg(mqTopicConfig.getOrderLogisticsTopic(), mqTopicConfig.getOrderLogisticsTag(), logisticsOrderMongoEvent);
    }
}
