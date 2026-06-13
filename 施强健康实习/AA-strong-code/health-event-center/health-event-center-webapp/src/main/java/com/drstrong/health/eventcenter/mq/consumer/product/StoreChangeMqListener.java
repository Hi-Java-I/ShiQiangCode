//package com.drstrong.health.eventcenter.mq.consumer.product;
//
//import com.alibaba.fastjson.JSON;
//import com.drstrong.health.eventcenter.feign.product.ProductFeignClient;
//import com.drstrong.health.product.mq.model.product.StoreChangeEvent;
//import com.yomahub.tlog.core.mq.TLogMqWrapBean;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
///**
// * 店铺变更事件
// *
// * @author gujiadi@cnstrong.cn
// * @date 2022/8/3
// */
//@Slf4j
//@Component
//@RocketMQMessageListener(topic = "${product.mall.product.store.change.topic}", selectorExpression = "${product.mall.product.store.change.tag}", consumerGroup = "${product.mall.product.store.change.group}")
//public class StoreChangeMqListener implements RocketMQListener<TLogMqWrapBean<StoreChangeEvent>> {
//
//    @Autowired
//    private ProductFeignClient productFeignClient;
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void onMessage(TLogMqWrapBean<StoreChangeEvent> tLogMqWrapBean) {
//        log.info("【{}】---【product服务】---【店铺变更事件】---请求体：{}", tLogMqWrapBean.getT().getMessageId(), JSON.toJSONString(tLogMqWrapBean.getT()));
//        productFeignClient.storeChange(tLogMqWrapBean);
//        log.info("【{}】---【店铺变更事件】---消费成功", tLogMqWrapBean.getT().getMessageId());
//    }
//}
