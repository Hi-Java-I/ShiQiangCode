package com.drstrong.health.user.utils;

import com.drstrong.health.product.util.DateUtil;
import com.drstrong.health.product.util.RedisKeyUtils;
import com.drstrong.health.user.constants.ActivityConstant;
import com.drstrong.health.user.service.redis.IRedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class GenerateUtil {

    private final IRedisService redisService;

    @Autowired
    public GenerateUtil(IRedisService redisService) {
        this.redisService = redisService;
    }
    public String generateActivityCode() {
        String prefix = ActivityConstant.ACTIVITY_PROJECT_MANAGE_PREFIX;
        StringBuilder number = new StringBuilder();
        number.append(prefix);
        number.append(DateUtil.formatDate(new Date(), "yyMMdd"));
        long serialNumber = redisService.incr(RedisKeyUtils.getSerialNum());
        number.append(String.format("%05d", serialNumber));
        return number.toString();

    }

    public String generateActivityOrgCode() {
        String prefix = ActivityConstant.ACTIVITY_PROJECT_ORG_PREFIX;
        StringBuilder number = new StringBuilder();
        number.append(prefix);
        number.append(DateUtil.formatDate(new Date(), "yyMMdd"));
        long serialNumber = redisService.incr(RedisKeyUtils.getSerialNum());
        number.append(String.format("%05d", serialNumber));
        return number.toString();

    }
}
