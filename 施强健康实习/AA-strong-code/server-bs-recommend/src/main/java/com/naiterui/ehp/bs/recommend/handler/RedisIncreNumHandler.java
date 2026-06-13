package com.naiterui.ehp.bs.recommend.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * @author huangpeng
 * @description RedisIncreNumHandler
 * @since 2024/11/15
 */
@Service
public class RedisIncreNumHandler {

    @Autowired
    private RedisTemplate<String, String> stringRedisTemplate;

    @Value("${prescription.number.initial.value:2703}")
    private Integer prescriptionNumberInitialValue;

    public Long getIncrePrescriptionNumber() {
        String key = "prescription_number:";
        stringRedisTemplate.opsForValue().setIfAbsent(key, prescriptionNumberInitialValue.toString());
        return stringRedisTemplate.opsForValue().increment(key, 1);
    }
}
