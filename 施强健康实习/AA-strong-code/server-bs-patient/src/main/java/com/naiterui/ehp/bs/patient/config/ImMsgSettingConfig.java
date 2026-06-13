package com.naiterui.ehp.bs.patient.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/7/11 15:46
 * @ClassName: ImMsgSettingConfig
 * @Description : IM消息通用配置
 */
@Data
@Component
public class ImMsgSettingConfig {

    /**
     * 医生发送量表IM消息各端可见配置
     */
    @Value("#{'${doctor.send.survey.msg.visible.setting}'.split(',')}")
    private List<Integer> doctorSendSurveyMsgVisibleSetting;

    /**
     * 医生发送量表IM消息各端红点提醒配置
     */
    @Value("#{'${doctor.send.survey.msg.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> doctorSendSurveyMsgRedDotReminderSetting;
}
