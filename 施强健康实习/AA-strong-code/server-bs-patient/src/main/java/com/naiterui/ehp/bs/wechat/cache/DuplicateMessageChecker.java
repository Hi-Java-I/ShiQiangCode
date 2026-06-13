package com.naiterui.ehp.bs.wechat.cache;

import com.naiterui.common.redis.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/8/3 12:05
 */

@Component
@Slf4j
public class DuplicateMessageChecker {
    @Value(value = "${duplicate.interval:7200}")
    private Integer duplicateInterval;

    @Value(value = "${duplicate.log.switch:true}")
    private Boolean duplicateLogSwitch;

    @Value(value = "${duplicate.switch:true}")
    private Boolean duplicateSwitch;

    private static final String REDIS_KEY_PREFIX = "duplicate_template_message:";

    public boolean isDuplicate(String messageId) {
        if (Boolean.FALSE.equals(duplicateSwitch)) {
            return false;
        }

        Long result = RedisUtil.valueOps().setNx(REDIS_KEY_PREFIX + messageId, "1");
        RedisUtil.keyOps().expire(REDIS_KEY_PREFIX + messageId, duplicateInterval);
        if (duplicateLogSwitch) {
            log.info("开始记录防重复缓存，messageId：{}", messageId);
        }
        return result == 0L;
    }
}