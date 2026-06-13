package com.drstrong.health.third.party.push.getui.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.third.party.enums.GeTuiCommonEnum;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.model.push.getui.request.SingleCidRequest;
import com.drstrong.health.third.party.model.push.getui.response.PushReceiptResult;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.push.getui.dto.GeTuiResult;
import com.drstrong.health.third.party.push.getui.dto.invoke.*;
import com.drstrong.health.third.party.push.getui.dto.invoke.android.AndroidDTO;
import com.drstrong.health.third.party.push.getui.dto.invoke.android.GTNotification;
import com.drstrong.health.third.party.push.getui.dto.invoke.android.ThirdNotification;
import com.drstrong.health.third.party.push.getui.dto.invoke.android.Ups;
import com.drstrong.health.third.party.push.getui.dto.invoke.harmony.HarmonyDTO;
import com.drstrong.health.third.party.push.getui.dto.invoke.harmony.HarmonyNotification;
import com.drstrong.health.third.party.push.getui.dto.invoke.ios.Alert;
import com.drstrong.health.third.party.push.getui.dto.invoke.ios.Aps;
import com.drstrong.health.third.party.push.getui.dto.invoke.ios.IosDTO;
import com.drstrong.health.third.party.push.getui.dto.request.GeTuiRequest;
import com.drstrong.health.third.party.push.getui.entity.UserCidRelationEntity;
import com.drstrong.health.third.party.push.getui.mapper.UserCidRelationMapper;
import com.drstrong.health.third.party.push.getui.properties.GeTuiProperties;
import com.drstrong.health.third.party.push.getui.properties.GeTuiPushProperties;
import com.drstrong.health.third.party.push.getui.service.IPushService;
import com.drstrong.health.third.party.push.getui.utils.GeTuiRequestUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/14 20:52
 */
@Service
@Slf4j
public class GeTuiPushServiceImpl implements IPushService {

    @Resource
    private GeTuiProperties geTuiProperties;

    @Resource
    private GeTuiPushProperties geTuiPushProperties;

    @Resource
    private UserCidRelationMapper userCidRelationMapper;

    @Resource
    private GeTuiRequestUtils geTuiRequestUtils;


    @Override
    public GeTuiResult<Void> singleCid(SingleCidRequest singleCidRequest) {
        PushDTO<Audience> pushDTO = pushDTO(singleCidRequest);
        if (fullCid(pushDTO, singleCidRequest)) {
            GeTuiRequest geTuiRequest = new GeTuiRequest();
            geTuiRequest.setUrl(geTuiProperties.getSingleCidUrl());
            geTuiRequest.setParams(geTuiRequestUtils.convertObjectToTreeMap(pushDTO));
            return geTuiRequestUtils.execute(geTuiRequest, true);
        } else {
            log.info("用户CID不存在 不进行推送, appTerminalCode:{}, role:{}, ucUserId:{}", singleCidRequest.getAppTerminalCode(), singleCidRequest.getUcUserRole(), singleCidRequest.getUcUserId());
            return GeTuiResult.fail("用户CID不存在");
        }
    }

    @Override
    public GeTuiResult<Void> singleBatchCid(List<SingleCidRequest> singleBatchCidRequest) {
        return null;
    }

    @Override
    public HashMap<String, String> singlePushReceipt(List<PushReceiptResult> pushReceiptResultList) {
        log.info("接受个推单推推送回执,pushReceiptResult:{}", JSONObject.toJSON(pushReceiptResultList));
        if(CollUtil.isEmpty(pushReceiptResultList)){
            return Maps.newHashMap();
        }
        for (PushReceiptResult pushReceiptResult : pushReceiptResultList) {
            if (ObjectUtil.notEqual(pushReceiptResult.getCode(), "200")) {
                log.error("个推单推推送回执异常,pushReceiptResult:{}", JSONObject.toJSON(pushReceiptResult));
            }
        }
        HashMap<String, String> result = Maps.newHashMap();
        result.put("code", "0");
        result.put("result", "ok");
        return result;
    }

    private PushDTO<Audience> pushDTO(SingleCidRequest singleCidRequest) {
        PushDTO<Audience> pushDTO = new PushDTO<Audience>();
        pushDTO.setRequest_id(System.currentTimeMillis() + "");
        pushDTO.setGroup_name(singleCidRequest.getTaskGroupName());

        Settings settings = new Settings();
        Strategy strategy = new Strategy();
        strategy.setIos(4);
        settings.setStrategy(strategy);
        pushDTO.setSettings(settings);

        PushMessage pushMessage = new PushMessage();
        GTNotification notification = new GTNotification();
        notification.setTitle(singleCidRequest.getTitle());
        notification.setBody(singleCidRequest.getBody());
        notification.setClick_type(GeTuiCommonEnum.ClickTypeEnum.TYPE_INTENT.type);
        notification.setIntent(String.format(geTuiPushProperties.getIntent(), URLUtil.encode(singleCidRequest.getPayload())));
        notification.setPayload(singleCidRequest.getPayload());
        notification.setBagde_num(singleCidRequest.getNumber());
        pushMessage.setTransmission(JSONUtil.toJsonStr(notification));
        pushDTO.setPush_message(pushMessage);

        PushChannel pushChannel = new PushChannel();

        if (!YesNoEnum.isYes(singleCidRequest.getPushType())) {
            buildAndroid(singleCidRequest, pushChannel);
        }

        IosDTO iosDTO = new IosDTO();
        Aps aps = new Aps();
        Alert alert = new Alert();
        alert.setTitle(singleCidRequest.getTitle());
        alert.setBody(singleCidRequest.getBody());
        aps.setAlert(alert);
        aps.setContentAvailable(0);
        aps.setSound("default");
        iosDTO.setAps(aps);
        iosDTO.setType("notify");
        iosDTO.setPayload(singleCidRequest.getPayload());
        iosDTO.setAutoBadge(Optional.ofNullable(singleCidRequest.getNumber()).orElse(1).toString());
        pushChannel.setIos(iosDTO);
        pushDTO.setPush_channel(pushChannel);

//        HarmonyDTO harmonyDTO = new HarmonyDTO();
//        pushChannel.setHarmony(harmonyDTO);
//        HarmonyNotification harmonyNotification = new HarmonyNotification();
//        harmonyDTO.setNotification(harmonyNotification);
//        harmonyNotification.setTitle(singleCidRequest.getTitle());
//        harmonyNotification.setBody(singleCidRequest.getBody());
//        harmonyNotification.setCategory("MARKETING");
//        harmonyNotification.setClick_type("want");
//        harmonyNotification.setWant("{\"deviceId\":\"\",\"bundleName\":\"com.getui.push\",\"abilityName\":\"TestAbility\",\"uri\":\"https://www.test.com:8080/push/test\",\"action\":\"com.test.action\",\"parameters\":{\"name\":\"Getui\",\"age\":12}}");

        return pushDTO;
    }

    private void buildAndroid(SingleCidRequest singleCidRequest, PushChannel pushChannel) {
        AndroidDTO androidDTO = new AndroidDTO();
        Ups ups = new Ups();
        ThirdNotification thirdNotification = new ThirdNotification();
        thirdNotification.setClick_type(GeTuiCommonEnum.ClickTypeEnum.TYPE_INTENT.type);
        thirdNotification.setTitle(singleCidRequest.getTitle());
        thirdNotification.setBody(singleCidRequest.getBody());
        thirdNotification.setIntent(String.format(geTuiPushProperties.getIntent(), URLUtil.encode(singleCidRequest.getPayload())));
        ups.setNotification(thirdNotification);

        //设置options 方式一
        ups.addOption("HW", "/message/android/notification/badge/class", geTuiPushProperties.getBadgeClass());
        ups.addOption("HW", "/message/android/notification/badge/set_num", singleCidRequest.getNumber());
        ups.addOption("HW", "/message/android/category", "WORK");
        ups.addOption("HO", "/android/notification/badge/badgeClass", geTuiPushProperties.getBadgeClass());
        ups.addOption("HO", "/android/notification/badge/setNum", singleCidRequest.getNumber());
        ups.addOption("HO", "/android/notification/importance", "NORMAL");
        ups.addOption("XM", "/extra.channel_id", "117665");
        ups.addOption("OP", "/category", "TODO");
        ups.addOption("OP", "/notify_level", 2);
        ups.addOption("VV", "/category", "TODO");

        androidDTO.setUps(ups);
        pushChannel.setAndroid(androidDTO);
    }

    private Boolean fullCid(PushDTO<Audience> pushDTO, SingleCidRequest singleCidRequest) {
        UserCidRelationEntity userCidRelationEntity = userCidRelationMapper.selectUserCid(singleCidRequest.getAppTerminalCode(), singleCidRequest.getUcUserRole(), singleCidRequest.getUcUserId());
        if (userCidRelationEntity != null && StrUtil.isNotEmpty(userCidRelationEntity.getUserCid())) {
            Audience audience = new Audience();
            audience.addCid(userCidRelationEntity.getUserCid());
            pushDTO.setAudience(audience);
            return true;
        }
        return false;
    }
}
