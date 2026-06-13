package com.drstrong.health.assistant.cache;

import com.drstrong.health.assistant.constants.PopUpConstant;
import com.drstrong.health.redis.utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/25 17:47
 */
@Component
public class PopUpCacheManager {

    @Value("${give.the.thumbs.up.expire.time:86400}")
    private Long giveTheThumbsUpExpireTime;

    public static final String POP_UP_SCENE_PREFIX = "POP:UP:SCENE:MAX:TIMES:%s:%s";
    public static final String POP_UP_SCENE_VALUE = "DEFAULT";
    public static final Long POP_UP_SCENE_TIME = 86400L;

    @Autowired
    private RedisUtils redisUtils;

    public void setIfAbsent(Integer sceneType, Long ucUserId) {
        String key = String.format(POP_UP_SCENE_PREFIX, sceneType, ucUserId);
        redisUtils.setIfAbsent(key, POP_UP_SCENE_VALUE, getExpireTime(sceneType));
    }

    public Boolean hasKey(Integer sceneType, Long ucUserId) {
        String key = String.format(POP_UP_SCENE_PREFIX, sceneType, ucUserId);
        return redisUtils.hasKey(key);
    }

    private Long getExpireTime(Integer sceneType) {
        switch (sceneType) {
            case PopUpConstant.GIVE_THE_THUMBS_UP_SCENE_TYPE:
                return giveTheThumbsUpExpireTime;
            default:
                return POP_UP_SCENE_TIME;
        }
    }
}
