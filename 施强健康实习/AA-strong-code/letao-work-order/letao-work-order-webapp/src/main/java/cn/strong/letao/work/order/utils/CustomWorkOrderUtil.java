package cn.strong.letao.work.order.utils;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.springboot.redis.utils.CacheLettuceUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * @author Mars
 * @date 2022/11/26 20:06
 */
@Slf4j
public class CustomWorkOrderUtil {
    private CustomWorkOrderUtil() {}

    public static final String CUSTOM_PREFIX = "custom:";

    public static void setCache(Long workOrderId, Integer stateCode, List<Long> userIdList, String msgKey) {
        if (Objects.isNull(stateCode)) {
            return;
        }

        for (Long userId : userIdList) {
            // key为custom:workOrderId:userId，value为Hash值（其中，hashKey为消息类型，value为msgKey）
            CacheLettuceUtils.hset(CUSTOM_PREFIX + workOrderId + ":" + userId, stateCode + "", msgKey);
            log.info("setCache workOrderId={}, userId={}, stateCode={}, msgKey={}", workOrderId, userId, stateCode, msgKey);
        }
    }

    public static void deleteCache(Long workOrderId, Integer stateCode, List<Long> userIdList) {
        if (Objects.isNull(stateCode)) {
            deleteCache(workOrderId, userIdList);
            return;
        }

        for (Long userId : userIdList) {
            // key为custom:workOrderId:userId，value为Hash值（其中，hashKey为消息类型，value为msgKey）
            CacheLettuceUtils.hdel(CUSTOM_PREFIX + workOrderId + ":" + userId, stateCode + "");
            log.info("deleteCache workOrderId={}, userId={}, stateCode={}", workOrderId, userId, stateCode);
        }
    }

    public static void deleteCache(Long workOrderId, List<Long> userIdList) {
        for (Long userId : userIdList) {
            // key为custom:workOrderId:userId，value为Hash值（其中，hashKey为消息类型，value为msgKey）
            CacheLettuceUtils.delete(CUSTOM_PREFIX + workOrderId + ":"  + userId);
            log.info("deleteCache workOrderId={}, userId={}", workOrderId, userId);
        }
    }

    public static Object getMsgKey(Long workOrderId, Long userId, Integer stateCode) {
        if (Objects.isNull(stateCode)) {
            return null;
        }

        return CacheLettuceUtils.hget(CUSTOM_PREFIX + workOrderId + ":" + userId, stateCode + "");
    }

    public static Collection<Object> getMsgKeys(Long workOrderId, Long userId) {
        Map<String, Object> resultMap = CacheLettuceUtils.hgetAll(CUSTOM_PREFIX + workOrderId + ":" + userId);
        if (CollectionUtils.isEmpty(resultMap)) {
            return null;
        }
        return resultMap.values();
    }

}
