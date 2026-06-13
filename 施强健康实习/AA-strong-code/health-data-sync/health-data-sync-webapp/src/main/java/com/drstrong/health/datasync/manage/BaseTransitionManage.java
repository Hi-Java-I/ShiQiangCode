package com.drstrong.health.datasync.manage;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.datasync.strategy.EhpPaseStrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.ParameterizedType;
import java.util.Collections;
import java.util.List;

@Slf4j
public abstract class BaseTransitionManage<T> implements TransitionManage<T>, InitializingBean {

    private final Class<T> tClass;

    @Override
    public boolean isHainan(T data) {
        return false;
    }


    @Override
    public boolean syncDataByMessage(CloudCanalMqBaseModel message) {
        List<T> sourceDataList = this.getData(message);
        List<T> hainanDataList =  getHaiNanData(sourceDataList);
        return syncDataByList(hainanDataList);
    }

    @SuppressWarnings("unchecked")
    public BaseTransitionManage() {
        ParameterizedType parameterizedType = (ParameterizedType)this.getClass().getGenericSuperclass();
        tClass = (Class<T>) parameterizedType.getActualTypeArguments()[0];
    }

    @Override
    public List<T> getData(CloudCanalMqBaseModel message) {
        List<T> data = null;
        try {
            if (CollectionUtils.isEmpty(message.getData())) {
                log.error("message data is null message:{}",message);
                return Collections.emptyList();
            }
            data = JSONObject.parseArray(JSONObject.toJSONString(message.getData()),tClass);
        }catch (Exception e){
            log.error("数据转换失败 message:{}",message);
        }
        return data;
    }

    @Override
    public List<T> getHaiNanData(CloudCanalMqBaseModel message) {
        return getHaiNanData(getData(message));
    }

    @Override
    public String getHaiNanDataString(CloudCanalMqBaseModel message) {
        return JSONObject.toJSONString(getHaiNanData(getData(message)));
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        TableName annotation = (tClass).getAnnotation(TableName.class);
        Assert.isFalse(annotation == null,"需要注解 @TableName");
        String tableName = annotation.value();
        Assert.isFalse(StringUtils.isBlank(tableName),"需要正确的表名");
        log.info("register :{} , class:{}",tableName,tClass);
        EhpPaseStrategy.register(tableName, this);
    }
}
