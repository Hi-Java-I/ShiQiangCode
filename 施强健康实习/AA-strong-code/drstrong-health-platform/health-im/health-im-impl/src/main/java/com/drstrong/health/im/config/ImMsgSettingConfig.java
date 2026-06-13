package com.drstrong.health.im.config;

import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/7/11 15:16
 * @ClassName: ImMsgSettingConfig
 * @Description : IM消息通用配置
 */
@Data
@Component
public class ImMsgSettingConfig {

    /**
     * BD/健管发送沟通小结IM消息各端可见配置
     */
    @Value("#{'${push.chat.summary.msg.visible.setting}'.split(',')}")
    private List<Integer> pushChatSummaryMsgVisibleSetting;

    /**
     * BD/健管发送沟通小结IM消息各端红点展示配置
     */
    @Value("#{'${push.chat.summary.msg.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> pushChatSummaryMsgRedDotReminderSetting;

    /**
     * ai消息各端红点展示配置
     */
    @ApolloJsonValue("${ai.agent.msg.red-dot-reminder.setting:[1]}")
    private List<Integer> aiAgentMsgRedDotReminderSetting;
}
