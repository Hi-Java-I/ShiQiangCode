package com.drstrong.health.user.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/7/11 14:36
 * @ClassName: ImMsgSettingConfig
 * @Description : IM消息配置Config
 */
@Component
@Data
public class ImMsgSettingConfig {

    /**
     * 量表填写各端可见配置
     */
    @Value("#{'${user.answer.survey.visible.setting}'.split(',')}")
    private List<Integer> userAnswerSurveyVisibleSetting;

    /**
     * 量表填写各端红点提醒配置
     */
    @Value("#{'${user.answer.survey.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> userAnswerSurveyRedDotReminderSetting;
}
