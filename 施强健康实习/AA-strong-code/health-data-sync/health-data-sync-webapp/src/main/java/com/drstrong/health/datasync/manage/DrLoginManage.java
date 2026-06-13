package com.drstrong.health.datasync.manage;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.config.CacheConfig;
import com.drstrong.health.datasync.manage.sync.login.DrLogin2HaiNanDrLogin;
import com.drstrong.health.datasync.model.ehp.entity.DrLogin;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.datasync.mq.producer.BaseMqMessageHandler;
import com.drstrong.health.datasync.strategy.EhpSyncStrategy;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

@Component
@Slf4j
public class DrLoginManage extends BaseTransitionManage<DrLogin>{

    @Resource(name = "cache")
    private Cache<String, Set<Long>> cache;

    @Resource
    private BaseMqMessageHandler baseMqMessageHandler;

    @Value("${health.data.sync.hainan.url.doctor.host}")
    private String hainanDoctorHost;

    @Value("${health.data.sync.hainan.url.loginDataUpload}")
    private String loginDataUploadUrl;
    @Value("${data.sync.rocketmq.producer.topic.dataHttpDelaySync}")
    public String dataHttpDelayTopic;
    @Override
    public boolean isHainan(DrLogin data, Set<Long> doctorIdSet) {
        return doctorIdSet.contains(data.getId());
    }

    @Override
    public boolean syncDataByList(List<DrLogin> dataList) {
        //1、更新/插入 覆盖表
        for (DrLogin drLogin : dataList){
            EhpSyncStrategy.getResource(DrLogin2HaiNanDrLogin.class).saveOrUpdateBySource(drLogin);
           // EhpSyncStrategy.getResource(DrLogin2HaiNanDoctor.class).saveOrUpdateBySource(drLogin);
        }
        //2、通过HTTP请求 海南服务器处方服务 上传监管平台接口  再发延时队列。
        for (DrLogin i : dataList){
            baseMqMessageHandler.sendDelayMsg(dataHttpDelayTopic,"",1,new SyncDataMessage<>(i));
        }
        return true;
    }

    @Override
    public List<DrLogin> getHaiNanData(List<DrLogin> dataList) {
        List<DrLogin> r = new ArrayList<>();
        Set<Long> doctorIds = cache.getIfPresent(CacheConfig.HAINAN_USER_ID_CACHE_KEY);
        dataList.forEach(i -> {
            if (doctorIds!=null && isHainan(i,doctorIds)) {
                r.add(i);
            }
        });
        return r;
    }

    @Override
    public void sendHttpToHm(SyncDataMessage<DrLogin> syncDataMessage) {
        log.info("开始发送登陆信息上传海南监管平台HTTP请求 message:{}", JSONObject.toJSONString(syncDataMessage));
        String id;
        try {
            id = JSONObject.parseObject(JSONObject.toJSONString(syncDataMessage.getData())).getString("id");
        } catch (Exception e) {
            log.error("获取参数失败 message:{} syncDataMessage:{}", e.getMessage(), syncDataMessage);
            return;
        }
        HttpRequest httpRequest = HttpUtil.createPost(hainanDoctorHost + loginDataUploadUrl);
        httpRequest.contentType("application/json");
        httpRequest.body(id);
        HttpResponse httpResponse = httpRequest.execute();
        log.info("登陆信息上传海南监管平台HTTP响应  httpResponse:{}", httpResponse);
        if (!Objects.equals(httpResponse.getStatus(), 200) || !Objects.equals((int) JSONUtil.parse(httpResponse.body()).getByPath("code"), 0)) {
            throw new BusinessException("登陆信息上传 http请求失败");
        }
    }


}
