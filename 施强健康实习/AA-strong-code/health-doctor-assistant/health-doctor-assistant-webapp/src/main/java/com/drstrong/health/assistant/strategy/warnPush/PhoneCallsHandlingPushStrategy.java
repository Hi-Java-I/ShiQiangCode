package com.drstrong.health.assistant.strategy.warnPush;

import com.drstrong.health.message.remote.api.systemAlarm.SystemAlarmApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 *
 * @Description 电话处理情况推送
 * @Author wxy
 * @Date 2025/12/19 11:38
 **/
@Slf4j
@Component
public class PhoneCallsHandlingPushStrategy implements HealthManagePushStrategy {

    @Resource
    private SystemAlarmApi systemAlarmApi;

    @Override
    public void pushHealthManageWarn() {

        //远程调用
        systemAlarmApi.sendPushPhoneCallsHandling();
    }


    @Override
    public String getStrategyName() {
        return "电话处理情况";
    }

    @Override
    public int order() {
        return 2;
    }

}
