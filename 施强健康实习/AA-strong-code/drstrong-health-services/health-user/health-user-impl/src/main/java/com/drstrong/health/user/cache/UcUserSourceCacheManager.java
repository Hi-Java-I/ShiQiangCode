package com.drstrong.health.user.cache;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.constants.UcUserSourceCacheConstants;
import com.drstrong.health.user.domain.source.UcUserSourceInfo;
import com.drstrong.health.user.dto.UcUserLocationDTO;
import com.drstrong.health.user.properties.usercenter.UcUserSourceProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 用户来源缓存管理器
 */
@Component
@Slf4j
public class UcUserSourceCacheManager {
    @Resource
    private UcUserSourceProperties ucUserSourceProperties;
    @Autowired
    private RedisUtils redisUtils;

    public void setInfo(UcUserSourceInfo ucUserSourceInfo) {
        if (redisUtils.hasKey(UcUserSourceCacheConstants.getUserSourceRegisterKey(ucUserSourceInfo.getInviteeUnionId()))){
            log.info("用户：{} 来源缓存已存在，不再覆盖", ucUserSourceInfo.getInviteeUnionId());
            return;
        }
        redisUtils.set(UcUserSourceCacheConstants.getUserSourceRegisterKey(ucUserSourceInfo.getInviteeUnionId())
                , JSON.toJSONString(ucUserSourceInfo)
                , ucUserSourceProperties.getRegisterRecordExpire());
    }

    public UcUserSourceInfo getInfo(String unionId) {
        try {
            return JSON.parseObject((String) redisUtils.get(UcUserSourceCacheConstants.getUserSourceRegisterKey(unionId)), UcUserSourceInfo.class);
        } catch (Exception e) {
            log.error("从缓存中获取用户注册来源信息失败，unionId:{}", unionId, e);
        }
        return null;
    }

    public void delInfo(String unionId) {
        redisUtils.del(UcUserSourceCacheConstants.getUserSourceRegisterKey(unionId));
    }

    public Long ttl(String unionId) {
        return redisUtils.getExpire(UcUserSourceCacheConstants.getUserSourceRegisterKey(unionId));
    }


    //用户位置信息缓存7天

    /**
     * 用户位置信息缓存七天
     * @param ucUserLocationDTO
     */
    public void setLocation(UcUserLocationDTO ucUserLocationDTO) {
        redisUtils.set(UcUserSourceCacheConstants.getUserSourceLocationKey(ucUserLocationDTO.getUcUserId())
                , JSON.toJSONString(ucUserLocationDTO)
                , ucUserSourceProperties.getRegisterRecordExpire() * 7);
    }


    /**
     * 获取用户缓存位置信息
     * @param ucUserId
     * @return
     */
    public UcUserLocationDTO getLocation(Long ucUserId) {
        try {
            return JSON.parseObject((String) redisUtils.get(UcUserSourceCacheConstants.getUserSourceLocationKey(ucUserId)), UcUserLocationDTO.class);
        } catch (Exception e) {
            log.error("从缓存中获取用户位置信息失败，unionId:{}", ucUserId, e);
        }
        return null;
    }


}
