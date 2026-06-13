package com.drstrong.health.message.service.systemalarm;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.message.mq.constant.MessageConstant;
import com.drstrong.health.message.properties.WholeProcessAlarmProperties;
import com.drstrong.health.message.service.ISendService;
import com.drstrong.health.message.util.EnterpriseWechatUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/2/22 15:08
 */

@Slf4j
@Service
public class WholeProcessAlarmEnterpriseWechatSendServiceImpl  implements ISendService {
    @Resource
    private WholeProcessAlarmProperties wholeProcessAlarmProperties;

    @Resource
    Environment environment;

    @Override
    public boolean enabled() {
        return wholeProcessAlarmProperties.getEnabled();
    }

    @Override
    public void send(Integer msgType, String message) {
        if (Boolean.TRUE.equals(enabled())) {
            String template = wholeProcessAlarmProperties.getTemplates().get(String.valueOf(msgType));
            if (CharSequenceUtil.isNotEmpty(template) && CharSequenceUtil.isNotEmpty(message)) {
                message = Arrays.toString(environment.getActiveProfiles()) + MessageConstant.STAR_KEY + message;
                String[] parts = CharSequenceUtil.splitToArray(message, MessageConstant.STAR_KEY);
                EnterpriseWechatUtil.sendMarkdownMsg(String.format(template, parts), wholeProcessAlarmProperties.getWebhook());
            }
        }
    }
}
