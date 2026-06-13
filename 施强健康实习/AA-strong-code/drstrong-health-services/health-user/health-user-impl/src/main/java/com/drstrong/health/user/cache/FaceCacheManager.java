package com.drstrong.health.user.cache;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.properties.face.FaceProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 14:32
 */
@Component
@Slf4j
public class FaceCacheManager {
    private static final String FACE_TIMES_LIMIT_PREFIX = "USER:FACE:MAX:TIMES:%s";
    private static final String FACE_ORDER_NO_PREFIX = "USER:FACE:ORDER:NO:%s";

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private FaceProperties faceProperties;


    public String getOrderNO(Long ucUserId) {
        Object o = redisUtils.get(String.format(FACE_ORDER_NO_PREFIX, ucUserId));
        return null != o ? String.valueOf(o) : CharSequenceUtil.EMPTY;
    }

    public void setOrderNO(Long ucUserId, String orderNo) {
        redisUtils.set(String.format(FACE_ORDER_NO_PREFIX, ucUserId), orderNo, faceProperties.getFaceOrderNoExpireTime());
    }

    public void delOrderNo(Long ucUserId) {
        redisUtils.del(String.format(FACE_ORDER_NO_PREFIX, ucUserId));
    }


    public boolean isExceeded(Long ucUserId) {
        return faceProperties.getFaceLimitMax() < incrTimes(ucUserId);
    }

    public long incrTimes(Long ucUserId) {
        String key = String.format(FACE_TIMES_LIMIT_PREFIX, ucUserId);
        long times = redisUtils.incr(key, 1);
        redisUtils.expire(key, faceProperties.getFaceLimitExpireTime());
        return times;
    }

    public void delTimes(Long ucUserId) {
        redisUtils.del(String.format(FACE_TIMES_LIMIT_PREFIX, ucUserId));
    }
}
