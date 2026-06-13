package com.naiterui.ehp.bs.patient.service.cache;

import com.naiterui.common.redis.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/28 15:30
 */
@Component
@Slf4j
public class DrTeamPatientCacheManager {
    public static final String DRTEAM_PATIENT_PREFIX = "PATIENT:DRTEAM:";

    @Value("${drteam.newuser.recordCacheTime:86400}")
    private Integer drTeamNewUserCacheTime;

    public void setDrTeamNewUserCache(String unionId, Long teamId) {
        String cacheKey = generateCacheKey(unionId);
        RedisUtil.valueOps().set(cacheKey, teamId, drTeamNewUserCacheTime);
    }

    public Long getDrTeamNewUserCache(String unionId) {
        try {
            String cacheKey = generateCacheKey(unionId);
            return Long.valueOf(RedisUtil.valueOps().getString(cacheKey));
        } catch (Exception e) {
            log.error("获取新人团队缓存失败", e);
            return null;
        }
    }

    public void delDrTeamNewUserCache(String unionId) {
        RedisUtil.keyOps().delete(generateCacheKey(unionId));
    }

    public String generateCacheKey(String unionId) {
        return DRTEAM_PATIENT_PREFIX + unionId;
    }
}
