package com.drstrong.health.cure.service.reserve.cahce;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/31 9:39
 */

@Component
@Slf4j
public class PatientScanReserveCacheManager {
    private static final String PATIENT_SCAN_RESERVE_PREFIX = "CURE:SCAN:RESERVE:%s";

    @Value("${cure.patient.scan.reserve.expire:86400}")
    private Integer expireTime = 86400;

    @Value("${cure.patient.scan.reserve.remarks:患者已扫码确认就诊}")
    public String remarks = "患者已扫码确认就诊";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void setCache(Long reserveId) {
        String key = generateCacheKey(reserveId);
        redisTemplate.opsForValue().set(key, 1, expireTime);
    }

    public boolean existCache(Long reserveId) {
        String key = generateCacheKey(reserveId);
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void delCache(Long reserveId) {
        String key = generateCacheKey(reserveId);
        redisTemplate.delete(key);
    }

    private String generateCacheKey(Long reserveId) {
        return String.format(PATIENT_SCAN_RESERVE_PREFIX, reserveId);
    }
}
