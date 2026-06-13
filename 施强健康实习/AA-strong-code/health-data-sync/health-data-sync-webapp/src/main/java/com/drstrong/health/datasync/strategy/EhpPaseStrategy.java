package com.drstrong.health.datasync.strategy;

import com.drstrong.health.datasync.manage.TransitionManage;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class EhpPaseStrategy {

    public static final Map<String, TransitionManage> strategies = new ConcurrentHashMap<>();

    EhpPaseStrategy() {

    }

    public static void register(String key, TransitionManage value) {
        if (StringUtils.isNotBlank(key) && null != value) {
            strategies.put(key, value);
        }
    }

    public static TransitionManage getResource(String serverName) {
        return strategies.get(serverName);
    }

}
