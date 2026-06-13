package cn.strong.letao.work.task.redis;

import cn.strong.leke.common.utils.StringUtils;
import cn.strong.letao.work.order.constants.task.TagTypeEnum;
import cn.strong.letao.work.task.constant.RedisTagType;
import cn.strong.letao.work.task.config.LetaoPushConfig;
import cn.strong.springboot.redis.utils.CacheLettuceUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author 张敏
 * @date 2024-05-07 19:33
 */
@Service
@Slf4j
public class CacheService {

    @Resource
    private LetaoPushConfig letaoPushConfig;

    public void deleteCacheNum(Long userId) {
        if(!letaoPushConfig.leotaoPushMessageIsEnable){
            return;
        }

        if (Objects.isNull(userId)) {
            return;
        }

        deleteCacheNum(userId, TagTypeEnum.TODO.getCode());
        deleteCacheNum(userId, TagTypeEnum.SCHEDULE.getCode());
    }

    public void deleteCacheNum(Long userId, int type) {
        if(!letaoPushConfig.leotaoPushMessageIsEnable){
            return;
        }

        if (Objects.isNull(userId)) {
            return;
        }

        try {
            String requestKey = RedisTagType.getTagTypeKey(userId, type);
            String field = RedisTagType.getTagField(type);
            log.info("CacheService#redis set userId:{} type:{} requestKey:{} field:{} ", userId, type, requestKey, field);
            CacheLettuceUtils.hdel(requestKey, field);
        } catch (Exception ex) {
            log.error("CacheService#redis set error", ex);
        }
    }

    public void setCacheNum(String requestKey, String field, Long unprocessedNum) {
        if(!letaoPushConfig.leotaoPushMessageIsEnable){
            return;
        }

        if (StringUtils.isEmpty(requestKey) || StringUtils.isEmpty(field) || Objects.isNull(unprocessedNum)) {
            return;
        }

        log.info("queryUnprocessedCacheNum#redis set  requestKey:{} field:{} unprocessedNum:{}", requestKey, field, unprocessedNum);
        CacheLettuceUtils.hset(requestKey, field, unprocessedNum);
        CacheLettuceUtils.expire(requestKey, RedisTagType.EXPIRED_TIME);
    }
}
