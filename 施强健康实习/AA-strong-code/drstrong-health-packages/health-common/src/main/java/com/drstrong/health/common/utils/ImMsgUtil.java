package com.drstrong.health.common.utils;

import com.drstrong.health.common.enums.AccountTypeEnum;
import org.apache.commons.lang3.tuple.Pair;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/7/10 10:23
 * @ClassName: ImMsgUtil
 * @Description : IM消息通用工具类
 */
public class ImMsgUtil {

    // 账户类型枚举映射（避免重复判断）
    private static final Map<Integer, String> ACCOUNT_TYPE_MAP = new HashMap<>();

    static {
        ACCOUNT_TYPE_MAP.put(AccountTypeEnum.DOCTOR.getValue(), "doctor");
        ACCOUNT_TYPE_MAP.put(AccountTypeEnum.PATIENT.getValue(), "patient");
        ACCOUNT_TYPE_MAP.put(AccountTypeEnum.ASSISTANT.getValue(), "assistant");
        ACCOUNT_TYPE_MAP.put(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), "doctorAssistant");
    }

    /**
     * 灵活加载配置
     * @param configType 配置类型（"VisibleSetting" 或 "RedDotReminderSetting"）
     *                   VisibleSetting         true不展示，false展示
     *                   RedDotReminderSetting  true不展示，false展示
     * @param settings 配置列表
     * @return 配置Map
     */
    public static Map<String, Object> loadSettings(String configType, List<Integer> settings) {
        Map<String, Object> configMap = new HashMap<>();

        if (settings == null || configType == null) {
            return configMap;
        }

        // 初始化所有账户类型为true
        ACCOUNT_TYPE_MAP.values().forEach(type ->
                configMap.put(type + configType, "true")
        );

        // 根据配置设置false
        settings.forEach(setting -> {
            String accountType = ACCOUNT_TYPE_MAP.get(setting);
            if (accountType != null) {
                configMap.put(accountType + configType, "false");
            }
        });

        return configMap;
    }

    /**
     * 组合加载多种配置
     * @param configs 配置参数对（配置类型 + 设置列表）
     * @return 组合配置Map
     */
    @SafeVarargs
    public static Map<String, Object> loadMultipleSettings(Pair<String, List<Integer>>... configs) {
        Map<String, Object> combinedMap = new HashMap<>();

        for (Pair<String, List<Integer>> config : configs) {
            if (config != null) {
                Map<String, Object> singleConfig = loadSettings(config.getKey(), config.getValue());
                combinedMap.putAll(singleConfig);
            }
        }

        return combinedMap;
    }
}
