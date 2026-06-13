package com.drstrong.health.datasync.strategy;

import com.drstrong.health.datasync.manage.sync.BaseSyncManage;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.ParameterizedType;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class EhpSyncStrategy {
    public static final Map<String, BaseSyncManage> strategies = new ConcurrentHashMap<>();
    EhpSyncStrategy() {

    }

    public static void register(String key, BaseSyncManage value) {
        if (StringUtils.isNotBlank(key) && null != value) {
            strategies.put(key, value);
        }
    }

    public static <S,F,T> BaseSyncManage<S,F,T> getResource(Class<S> templateClazz , Class<F> fromClazz ,Class<T> toClazz) {
        return strategies.get(templateClazz.getName()+fromClazz.getName()+toClazz.getName());
    }
    public static <S,F,T,E extends Class> BaseSyncManage<S,F,T> getResource(E manageClass) {
        ParameterizedType parameterizedType = (ParameterizedType)manageClass.getGenericSuperclass();
        String clazzS = ((Class<S>) parameterizedType.getActualTypeArguments()[0]).getName();
        String clazzF = ((Class<F>) parameterizedType.getActualTypeArguments()[1]).getName();
        String clazzT = ((Class<T>) parameterizedType.getActualTypeArguments()[2]).getName();
        return strategies.get(clazzS+clazzF+clazzT);
    }
}
