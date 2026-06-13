package com.drstrong.health.third.party.face.tencent.cache;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.third.party.face.tencent.domain.TicketCache;
import com.drstrong.health.third.party.face.tencent.properties.TencentProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/10/31 14:14
 */
@Component
@Slf4j
public class TencentCacheManager {
    @Resource
    private TencentProperties tencentProperties;

    @Resource
    private RedisUtils redisUtils;

    public void setTicket(TicketCache ticketCache) {
        if (null != ticketCache && !ticketCache.isIllegal()) {
            redisUtils.set(tencentProperties.getApiTicketCacheKey(), JSON.toJSONString(ticketCache), tencentProperties.getExpireTime());
        }
    }

    public TicketCache getTicket() {
        return JSON.parseObject((String) redisUtils.get(tencentProperties.getApiTicketCacheKey()), TicketCache.class);
    }

}
