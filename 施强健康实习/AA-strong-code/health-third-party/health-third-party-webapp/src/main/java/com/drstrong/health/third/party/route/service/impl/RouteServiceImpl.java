package com.drstrong.health.third.party.route.service.impl;

import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.third.party.model.route.request.RouteMappingRequest;
import com.drstrong.health.third.party.route.service.IRouteService;
import com.drstrong.health.third.party.route.util.RouteUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * @description 路由服务
 * @author qiaojie
 **/
@Slf4j
@Service
public class RouteServiceImpl implements IRouteService {

    /**
     * 回调映射关系保存时间 3600 秒
     */
    private long routeExpired = 86400L;

    /**
     * 回调有效锁 时间范围
     */
    @Value("${callback.valid.lock.start.value:2022-10-01}")
    private String callbackValidLockStartValue;

    @Value("${callback.valid.lock.end.value:2022-10-02}")
    private String callbackValidLockEndValue;

    @Resource
    private RedisUtils redisUtils;

    @Override
    public void recordMapping(RouteMappingRequest request) {
        boolean hasLock = this.getValidLock();
        if (!hasLock) {
            return;
        }
        redisUtils.set(RouteUtil.getMappingKey(request.getCallbackType(), request.getBusinessId()), String.format("%s:%s", request.getEnv(), request.getTargetEnv()), routeExpired);
    }

    @Override
    public String getMapping(String key) {
        Object o = redisUtils.get(key);
        if(Objects.isNull(o)){
            return StringUtils.EMPTY;
        }
        return o.toString();
    }

    @Override
    public boolean getValidLock() {
        LocalDate start = LocalDate.parse(callbackValidLockStartValue, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDate end = LocalDate.parse(callbackValidLockEndValue, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        if(start.isAfter(LocalDate.now()) || end.isBefore(LocalDate.now())){
            return false;
        }
        return true;
    }

}
