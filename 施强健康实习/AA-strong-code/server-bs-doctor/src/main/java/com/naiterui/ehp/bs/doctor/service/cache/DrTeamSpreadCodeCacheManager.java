package com.naiterui.ehp.bs.doctor.service.cache;

import cn.hutool.core.text.CharSequenceUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bs.doctor.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/27 14:29
 */
@Component
@Slf4j
public class DrTeamSpreadCodeCacheManager {
    public static final String SPREAD_TEAM_URL_KEY = CommonConstant.REDIS_PRE_DR + "team_code_";

    @Value("${drteam.speadCode.cacheTime:86400}")
    private Integer spreadCodeCacheTime;


    public void setSpreadCode(Long teamId, Integer agencyId, String url) {
        String cacheKey = getSpreadCode(teamId, agencyId);
        RedisUtils.set(cacheKey, url, spreadCodeCacheTime);
    }

    public String getSpreadCode(Long teamId, Integer agencyId) {
        Object o = RedisUtils.get(getTeamSpreadCodeKey(teamId, agencyId));
        return null != o ? String.valueOf(o) : CharSequenceUtil.EMPTY;
    }

    public String getTeamSpreadCodeKey(Long teamId, Integer agencyId) {
        return SPREAD_TEAM_URL_KEY + agencyId + "_" + teamId;
    }

}
