package com.drstrong.health.eventcenter.mq.consumer.product;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventcenter.feign.ware.WareFeignClient;
import com.drstrong.health.product.mq.model.change.MedicineWarehouseChangeEvent;
import com.drstrong.health.ware.model.dto.change.MedicineWarehouseChangeDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 商品信息变更的MQ处理类
 *
 * @author liuqiuyi
 * @date 2023/8/3 14:37
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "product", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${product.change.topic}", selectorExpression = "${product.change.tag}", consumerGroup = "${product.change.group}")
public class MallProductChangeEventConsumer implements RocketMQListener<MedicineWarehouseChangeEvent> {

    @Autowired
    WareFeignClient wareFeignClient;

    @Override
    public void onMessage(MedicineWarehouseChangeEvent medicineWarehouseChangeEvent) {
        log.info("【{}】---【product服务】---【商品信息表更】---请求体：{}", medicineWarehouseChangeEvent.getMessageId(), JSON.toJSONString(medicineWarehouseChangeEvent));
        Result<Void> result = wareFeignClient.medicineWarehouseChange(medicineWarehouseChangeEvent);
        if (ObjectUtil.isEmpty(result) || !result.isSuccess()) {
            log.error("调用ware服务进行商品信息表更失败，请求参数为：{}，返回值：{}", JSONUtil.toJsonStr(medicineWarehouseChangeEvent), JSONUtil.toJsonStr(result));
        }
        log.info("【{}】---【商品信息表更】---消费成功", medicineWarehouseChangeEvent.getMessageId());
    }

}
