package com.drstrong.health.user.service.activity;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 活动表单推送规则工厂
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:33 2025/3/14
 * @description ：活动表单推送规则工厂
 */
@Component
@Slf4j
public class ActivityRecordFactory {

    @Value("${activity.project.scale.config}")
    private String scaleConfig;

    public RecordPushHandle getRecordPushHandle(String projectCode) {
        JSONObject jsonObject = JSON.parseObject(scaleConfig);
        String strategy = jsonObject.getString(projectCode);
        if (StrUtil.isNotEmpty(strategy)) {
            return SpringUtil.getBean(strategy.split("@")[0]);
        }
        return SpringUtil.getBean(NormalRecordPushHandle.class);
    }

    public RecordCallbackHandle getRecordCallbackHandle(String projectCode) {
        JSONObject jsonObject = JSON.parseObject(scaleConfig);
        String strategy = jsonObject.getString(projectCode);
        if (StrUtil.isNotEmpty(strategy)) {
            return SpringUtil.getBean(strategy.split("@")[1]);
        }
        return SpringUtil.getBean(NormalRecordCallbackHandle.class);
    }

}
