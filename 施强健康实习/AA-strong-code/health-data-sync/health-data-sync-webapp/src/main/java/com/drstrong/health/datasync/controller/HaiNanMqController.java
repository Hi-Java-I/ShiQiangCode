package com.drstrong.health.datasync.controller;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.manage.TransitionManage;
import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.datasync.strategy.EhpPaseStrategy;
import com.drstrong.health.datasync.utils.SourceTableUtil;
import com.drstrong.health.datasync.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.drstrong.health.datasync.utils.FieldUtil.getPrimaryQuery;

@Slf4j
@RestController
@RequestMapping("/inner/data-sync/hainan")
public class HaiNanMqController {

    protected  static Map<Class<?>, Set<Class<?>>> sourceTableMap;

    private static final int SEND_HTTP_TO_HM = 1;
    private static final int NOT_HTTP_TO_HM = 0;

    @Value("${health.data.sync.sendHttpToHM}")
    private Integer isSendHttpToHm;

    public HaiNanMqController() {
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

    @PostMapping("/cloud-canal-sync")
    public void haiNanDataCouldCanalSyncConsumer(@RequestBody CloudCanalMqBaseModel message) {
        log.info("controller begin consumer canal sync message:{}", message);
        if (message == null) return;
        String tableName = message.getTable();
        if (StringUtils.isBlank(tableName)) {
            log.error("获取表名失败 message:{}", message);
            return;
        }
        TransitionManage transitionManage = EhpPaseStrategy.getResource(tableName);
        if (transitionManage == null) {
            log.error("该表没有制定对应策略 tableName:{}", tableName);
            return;
        }
        List dataList = transitionManage.getHaiNanData(message);
        if (CollectionUtils.isEmpty(dataList)) return;
        Assert.isTrue(transitionManage.syncDataByList(dataList), () -> new BusinessException("数据同步失败" + JSONObject.toJSONString(message)));
        log.info("controller end consumer canal sync message success!:{}", message);
    }

    @PostMapping("/copy-sync")
    public void haiNanDataCopySyncConsumer(@RequestBody SyncDataMessage message) {
        log.info("controller begin consumer copy sync message:{}",message);
        if (message == null) return;
        if (StringUtils.isBlank(message.getTableName())){
            log.error("获取表名失败 message:{}",message);
        }
        Set<Class<?>> modelSet = null;
        try {
            modelSet = sourceTableMap.get(message.classByName());
        } catch (ClassNotFoundException e) {
            log.error("获取clazz 失败 message:{} , SyncDataMessage:{}",e.getMessage(),message);
            throw new RuntimeException(e);
        }
        if (modelSet == null) return;
        for (Class<?> i : modelSet) {
            ServiceImpl service =  SpringContextUtil.getServiceByModel(i);
            Object o  = JSONObject.parseObject(JSONObject.toJSONString(message.getData()),i);
            QueryWrapper queryWrapper =  getPrimaryQuery(o);
            service.saveOrUpdate(o,queryWrapper);
            log.info("save copy sync data :{}",JSONObject.toJSONString(o));
        }
        log.info("controller end consumer copy sync message success!:{}",message);
    }

    @PostMapping("/hm-sync")
    public void haiNanSyncHmConsumer(@RequestBody SyncDataMessage message) {
        log.info("controller begin consumer delay sync message:{}",message);
        if (message == null) return;
        String tableName = message.getTableName();
        if (StringUtils.isBlank(tableName)){
            log.error("获取表名失败 message:{}",message);
            return;
        }
        TransitionManage transitionManage =  EhpPaseStrategy.getResource(tableName);
        if (transitionManage == null) {
            log.error("该表没有制定对应策略 tableName:{}",tableName);
            return;
        }
        if (Objects.equals(SEND_HTTP_TO_HM,isSendHttpToHm)){
            transitionManage.sendHttpToHm(message);
        }else {
            log.info("NOT_HTTP_TO_HM data:{}",JSONObject.toJSONString(message));
        }
        log.info("controller end consumer delay sync message success!:{}",message);
    }


}
