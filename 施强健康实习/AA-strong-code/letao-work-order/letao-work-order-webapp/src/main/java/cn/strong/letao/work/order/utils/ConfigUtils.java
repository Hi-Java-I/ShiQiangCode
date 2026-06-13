package cn.strong.letao.work.order.utils;

import cn.strong.common.enums.ConfigMappingNameResolver;
import cn.strong.letao.work.order.constants.WorkOrderType;

import java.util.HashMap;
import java.util.Map;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/13 11:04.
 */
public class ConfigUtils {
    private ConfigUtils() {}

    private static final Map<String, Map<String, String>> CONFIG_MAP = new HashMap<>();

    static {
        CONFIG_MAP.putAll(ConfigMappingNameResolver.getAllConfig(WorkOrderType.class.getPackage().getName()));
    }

    public static Map<String, Map<String, String>> getAllConfig() {
        return CONFIG_MAP;
    }
}
