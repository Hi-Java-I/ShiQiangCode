package com.drstrong.health.assistant.service.fullcourse;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/4 11:38
 */
@Component
@Slf4j
public class FullCourseServicesCacheManager {
    private static final String FULL_COURSE_SERVICES_PREFIX = "DOCTORASSISTANT:FULLCOURSE:%s";

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Value("${fullCourseServicesFlag.expire:86400}")
    private Integer fullCourseServicesFlagExpire;


    public void pushFullCourseServicesFlag(Long ucDoctorId, Long ucPatientId) {
        String key = generateTodayKey();
        String value = generateValue(ucDoctorId, ucPatientId);
        redisTemplate.opsForList().leftPush(key, value);
        redisTemplate.expire(key, fullCourseServicesFlagExpire, TimeUnit.SECONDS);
    }

    public void removeFullCourseServicesFlag(Long ucDoctorId, Long ucPatientId) {
        String key = generateYesterdayKey();
        String value = generateValue(ucDoctorId, ucPatientId);
        redisTemplate.opsForList().remove(key, 0, value);
    }

    public List<String> rangeFullCourseServicesFlag(boolean isYesterday) {
        String key = isYesterday ? generateYesterdayKey() : generateTodayKey();
        return redisTemplate.opsForList().range(key, 0, -1);
    }

    public String generateValue(Long ucDoctorId, Long ucPatientId) {
        return String.format("%s-%s", ucDoctorId, ucPatientId);
    }

    public String generateTodayKey() {
        return String.format(FULL_COURSE_SERVICES_PREFIX, DateUtil.format(DateUtil.date(), "yyyy-MM-dd"));
    }

    public String generateYesterdayKey() {
        return String.format(FULL_COURSE_SERVICES_PREFIX, DateUtil.format(DateUtil.offsetDay(DateUtil.date(), -1), "yyyy-MM-dd"));
    }
}
