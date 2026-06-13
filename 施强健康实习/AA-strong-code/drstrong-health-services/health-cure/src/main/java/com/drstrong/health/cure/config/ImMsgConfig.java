package com.drstrong.health.cure.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/7/9 11:19
 * @ClassName: ImMsgConfig
 * @Description : IM消息配置项
 */
@Getter
@Configuration
public class ImMsgConfig {

    /**
     * 待接诊各端可见配置
     */
    @Value("#{'${cure.consult.doctor.to-be-treated.visible.setting}'.split(',')}")
    private List<Integer> doctorTreatedConsultMsgVisibleSetting;

    /**
     * 待接诊各端红点提醒配置
     */
    @Value("#{'${cure.consult.doctor.to-be-treated.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> doctorTreatedConsultMsgRedDotReminderSetting;

    /**
     * 问诊开始各端可见配置
     */
    @Value("#{'${cure.start.consult.visible.setting}'.split(',')}")
    private List<Integer> startConsultMsgVisibleSetting;

    /**
     * 问诊开始各端红点提醒配置
     */
    @Value("#{'${cure.start.consult.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> startConsultMsgRedDotReminderSetting;

    /**
     * 问诊结束各端可见配置
     */
    @Value("#{'${cure.close.consult.visible.setting}'.split(',')}")
    private List<Integer> closeConsultMsgVisibleSetting;

    /**
     * 问诊结束各端红点提醒配置
     */
    @Value("#{'${cure.close.consult.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> closeConsultMsgRedDotReminderSetting;

    /**
     * 复诊预约单各端可见配置
     */
    @Value("#{'${cure.reserve.follow.up.appointment.visible.setting}'.split(',')}")
    private List<Integer> cureReserveFollowUpAppointmentVisibleSetting;

    /**
     * 复诊预约单各端红点提醒配置
     */
    @Value("#{'${cure.reserve.follow.up.appointment.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> cureReserveFollowUpAppointmentRedDotReminderSetting;


    /**
     * 咨询预约提醒各端可见配置
     */
    @Value("#{'${consult.reservation.remind.visible.setting}'.split(',')}")
    private List<Integer> consultReservationRemindVisibleSetting;

    /**
     * 电话咨询申请红点配置
     */
    @Value("#{'${phone.consult.apply.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> phoneConsultApplyRedDotReminderSetting;

    /**
     * 视频咨询申请红点配置
     */
    @Value("#{'${video.consult.apply.red-dot-reminder.setting}'.split(',')}")
     private List<Integer> videoConsultApplyRedDotReminderSetting;
}
