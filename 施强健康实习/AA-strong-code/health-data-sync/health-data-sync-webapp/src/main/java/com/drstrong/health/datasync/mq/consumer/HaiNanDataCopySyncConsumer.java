package com.drstrong.health.datasync.mq.consumer;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.datasync.utils.SourceTableUtil;
import com.drstrong.health.datasync.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

import static com.drstrong.health.datasync.utils.FieldUtil.getPrimaryQuery;

@Component
@RocketMQMessageListener(topic = "${data.sync.rocketmq.producer.topic.dataCopySync}", consumerGroup = "${data.sync.rocketmq.producer.group.dataCopySync}")
@Slf4j
public class HaiNanDataCopySyncConsumer implements RocketMQListener<SyncDataMessage> {
    protected  static Map<Class<?>, Set<Class<?>>> sourceTableMap;


    public HaiNanDataCopySyncConsumer() {
        System.out.println("同步海南copy表对应关系");
        sourceTableMap = SourceTableUtil.getAllClassMap();
        sourceTableMap.forEach((k,v)->{
            System.out.println("key:"+k.getName());
            for (Class<?> i : v) {
                System.out.println("value:" + i.getName());
            }
            System.out.println("==========");
        });
    }

    @Override
    public void onMessage(SyncDataMessage message) {
        log.info("HaiNanDataCopySyncConsumer mq begin received message:{}",message);
        if (message == null) return;
        if (StringUtils.isBlank(message.getTableName())){
            log.error("HaiNanDataCopySyncConsumer 获取表名失败 message:{}",message);
        }
        Set<Class<?>> modelSet = null;
        try {
            modelSet = sourceTableMap.get(message.classByName());
        } catch (ClassNotFoundException e) {
            log.error("HaiNanDataCopySyncConsumer 获取clazz 失败 message:{} , SyncDataMessage:{}",e.getMessage(),message);
            throw new RuntimeException(e);
        }
        if (modelSet == null) return;
        for (Class<?> i : modelSet) {
            ServiceImpl service =  SpringContextUtil.getServiceByModel(i);
            Object o  = JSONObject.parseObject(JSONObject.toJSONString(message.getData()),i);
            QueryWrapper queryWrapper =  getPrimaryQuery(o);
            service.saveOrUpdate(o,queryWrapper);
            log.info("HaiNanDataCopySyncConsumer save copy sync data :{}",JSONObject.toJSONString(o));
        }
        log.info("HaiNanDataCopySyncConsumer mq end consumer copy sync message end success!:{}",message);
    }
}
