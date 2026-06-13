package com.drstrong.health.cure.util;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.constant.ImMsgConstant;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.cure.config.ImMsgConfig;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/7/10 14:19
 * @ClassName: ImMsgSettingUtil
 * @Description : IM消息配置工具类
 */
@Component
@Slf4j
public class ImMsgSettingUtil {

    @Resource
    private ImMsgConfig imMsgConfig;

    /**
     * 配置类型枚举定义
     */
    public enum ConfigType {
        /**
         * 待接诊
         */
        DOCTOR_TREATED_CONSULT,

        /**
         * 问诊开始
         */
        START_CONSULT,

        /**
         * 问诊结束
         */
        CLOSE_CONSULT,

        /**
         * 复诊预约
         */
        FOLLOW_UP_APPOINTMENT,

        /**
         * 电话咨询申请
         */
        PHONE_CONSULT_APPLY,

        /**
         * 视频咨询申请
         */
         VIDEO_CONSULT_APPLY,

        /**
         * 咨询未确认时间
         */
        CONSULT_NOT_CONFIRMED

    }

    /**
     * 动态加载IM配置
     *
     * @param configType 配置类型
     * @return 配置映射
     */
    public Map<String, Object> loadingImSettingBodyMap(ConfigType configType) {
        // 获取对应配置的可见性和红点设置
        List<Integer> visibleSettings = getVisibleSettings(configType);
        List<Integer> redDotSettings = getRedDotSettings(configType);

        // 如果配置为空，返回空映射
        if (CollectionUtil.isEmpty(visibleSettings) && CollectionUtil.isEmpty(redDotSettings)) {
            return Maps.newHashMap();
        }

        // 创建组合配置映射
        Map<String, Object> configMap = new HashMap<>();

        // 添加可见性配置
        if (CollectionUtil.isNotEmpty(visibleSettings)) {
            configMap.putAll(ImMsgUtil.loadSettings(ImMsgConstant.BODY_VISIBLE_SETTING, visibleSettings));
        }

        // 添加红点配置
        if (CollectionUtil.isNotEmpty(redDotSettings)) {
            configMap.putAll(ImMsgUtil.loadSettings(ImMsgConstant.BODY_RED_DOT_REMINDER_SETTING, redDotSettings));
        }

        return configMap;
    }

    /**
     * 动态构建IM扩展映射
     *
     * @param configType 配置类型
     * @return 扩展映射
     */
    public Map<String, Object> buildImSettingExtMap(ConfigType configType) {
        // 获取原始配置
        List<Integer> visibleSettings = getVisibleSettings(configType);
        List<Integer> redDotSettings = getRedDotSettings(configType);
        Boolean silentMsgSettings = getSilentMsgSettings(configType);

        // 创建扩展映射
        Map<String, Object> extMap = new HashMap<>();

        // 添加原始配置
        if (visibleSettings != null) {
            extMap.put(ImMsgConstant.EXT_VISIBLE_SETTING, visibleSettings);
        }

        if (redDotSettings != null) {
            extMap.put(ImMsgConstant.EXT_RED_DOT_REMINDER_SETTING, redDotSettings);
        }

        // 添加上静默消息配置
        extMap.put("em_ignore_notification", silentMsgSettings);

        return extMap;
    }

    /**
     * 根据配置类型获取可见性设置
     */
    private List<Integer> getVisibleSettings(ConfigType configType) {
        switch (configType) {
            case DOCTOR_TREATED_CONSULT:
                return imMsgConfig.getDoctorTreatedConsultMsgVisibleSetting();
            case START_CONSULT:
                return imMsgConfig.getStartConsultMsgVisibleSetting();
            case CLOSE_CONSULT:
                return imMsgConfig.getCloseConsultMsgVisibleSetting();
            case FOLLOW_UP_APPOINTMENT:
                return imMsgConfig.getCureReserveFollowUpAppointmentVisibleSetting();
            case CONSULT_NOT_CONFIRMED:
                return imMsgConfig.getConsultReservationRemindVisibleSetting();
            default:
                log.warn("Unknown config type for visible settings: {}", configType);
                return Lists.newArrayList();
        }
    }

    /**
     * 根据配置类型获取红点设置
     */
    private List<Integer> getRedDotSettings(ConfigType configType) {
        switch (configType) {
            case DOCTOR_TREATED_CONSULT:
                return imMsgConfig.getDoctorTreatedConsultMsgRedDotReminderSetting();
            case START_CONSULT:
                return imMsgConfig.getStartConsultMsgRedDotReminderSetting();
            case CLOSE_CONSULT:
                return imMsgConfig.getCloseConsultMsgRedDotReminderSetting();
            case FOLLOW_UP_APPOINTMENT:
                return imMsgConfig.getCureReserveFollowUpAppointmentRedDotReminderSetting();
            case PHONE_CONSULT_APPLY:
                return imMsgConfig.getPhoneConsultApplyRedDotReminderSetting();
            case VIDEO_CONSULT_APPLY:
                return imMsgConfig.getVideoConsultApplyRedDotReminderSetting();
            default:
                log.warn("Unknown config type for red dot settings: {}", configType);
                return Lists.newArrayList();
        }
    }

    private Boolean getSilentMsgSettings(ConfigType configType) {
        switch (configType) {
            case DOCTOR_TREATED_CONSULT:
            case START_CONSULT:
            case CLOSE_CONSULT:
            case FOLLOW_UP_APPOINTMENT:
                return Boolean.TRUE;
            default:
                log.warn("Unknown config type for silent msg settings: {}", configType);
                return Boolean.FALSE;
        }
    }
}
