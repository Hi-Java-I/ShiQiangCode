package com.drstrong.health.message.service.systemalarm;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.message.mq.constant.MessageConstant;
import com.drstrong.health.message.mq.enums.SystemAlarmTypeEnum;
import com.drstrong.health.message.properties.SystemAlarmProperties;
import com.drstrong.health.message.service.ISendService;
import com.drstrong.health.message.util.EnterpriseWechatUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;

@Slf4j
@Service
public class SystemAlarmEnterpriseWechatSendServiceImpl implements ISendService {
    @Resource
    private SystemAlarmProperties systemAlarmProperties;

    @Resource
    Environment environment;


    @Override
    public boolean enabled() {
        return systemAlarmProperties.getEnabled();
    }

    @Override
    public void send(Integer msgType, String message) {
        if (Boolean.FALSE.equals(enabled())) {
            return;
        }
        // 文本告警
        if (ObjectUtil.equal(SystemAlarmTypeEnum.TEXT_MESSAGE.getValue(), msgType)) {
            EnterpriseWechatUtil.sendTextMsg(Lists.newArrayList("@all"), message, systemAlarmProperties.getWebhook());
            return;
        }
        // 其余类型的告警，走之前的逻辑
        String template = systemAlarmProperties.getTemplates().get(String.valueOf(msgType));
        if (CharSequenceUtil.isNotEmpty(template) && CharSequenceUtil.isNotEmpty(message)) {
            message = Arrays.toString(environment.getActiveProfiles()) + MessageConstant.STAR_KEY + message;
            EnterpriseWechatUtil.sendMarkdownMsg(String.format(template, (Object[]) CharSequenceUtil.splitToArray(message, MessageConstant.STAR_KEY)), systemAlarmProperties.getWebhook());
        }
    }

}
