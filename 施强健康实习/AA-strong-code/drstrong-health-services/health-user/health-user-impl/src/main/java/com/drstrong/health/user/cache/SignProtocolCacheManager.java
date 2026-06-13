package com.drstrong.health.user.cache;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.third.party.enums.LinLongBizEnum;
import com.drstrong.health.third.party.model.tax.linlong.response.BizStatusModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/25 17:47
 */
@Component
public class SignProtocolCacheManager {
    public static final String SIGN_PROTOCOL_MAX_RETRY_TIMES_PREFIX = "USER:SIGN:PROTOCOL:MAX:TIMES:%s";

    public static final String BIZ_AUDIT_ERROR_RESULT = "BIZ:AUDIT:ERROR:RESULT:%s";


    @Autowired
    private RedisUtils redisUtils;

    public long incrTimes(Long ucUserId) {
        return redisUtils.incr(String.format(SIGN_PROTOCOL_MAX_RETRY_TIMES_PREFIX, ucUserId), 1);
    }

    public void delTimes(Long ucUserId) {
        redisUtils.del(String.format(SIGN_PROTOCOL_MAX_RETRY_TIMES_PREFIX, ucUserId));
    }


    public void setBizAuditError(List<BizStatusModel> bizResult) {
        Map<String, String> result = bizResult.stream().filter(o -> !LinLongBizEnum.isStrongSuccess(o.getCode()))
                .collect(Collectors.toMap(BizStatusModel::getIdNo, o -> LinLongBizEnum.getDescriptionByValue(o.getCode())));
        redisUtils.lSet(String.format(BIZ_AUDIT_ERROR_RESULT, DateUtil.format(new Date(), "yyyyMMdd")), result, 86400 * 2);
    }

    public List<Object> getBizAuditError(String date) {
        String dateTime = Optional.ofNullable(date).orElse(DateUtil.format(new Date(), "yyyyMMdd"));
        return redisUtils.lGet(String.format(BIZ_AUDIT_ERROR_RESULT, dateTime), 0, -1);
    }

}
