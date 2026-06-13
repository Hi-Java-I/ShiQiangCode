package com.drstrong.health.message.service.systemalarm;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.message.mq.constant.MessageConstant;
import com.drstrong.health.message.properties.ConstructionAlarmProperties;
import com.drstrong.health.message.properties.SystemAlarmProperties;
import com.drstrong.health.message.service.ISendService;
import com.drstrong.health.message.util.EnterpriseWechatUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 *
 * @Description
 * @Author wxy
 * @Date 2025/12/19 11:10
 **/
@Slf4j
@Service
public class ConstructionAlarmEnterpriseWechatSendServiceImpl implements ISendService {

    @Resource
    private ConstructionAlarmProperties constructionAlarmProperties;

    @Resource
    Environment environment;


    @Override
    public boolean enabled() {
        return constructionAlarmProperties.getEnabled();
    }

    @Override
    public void send(Integer msgType, String message) {
        if (enabled() && CharSequenceUtil.isNotEmpty(message)) {
            // 获取 webhook 列表
            List<String> webhooks = constructionAlarmProperties.getWebhooks();

            if (CollUtil.isEmpty(webhooks)) {
                log.warn("Webhook list is empty, skip sending message");
                return;
            }
            for (String webhook : webhooks) {
                if (CharSequenceUtil.isNotEmpty(webhook)) {
                    EnterpriseWechatUtil.sendMarkdownMsg(message, webhook);
                }
            }
        }
    }

}
