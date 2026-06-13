package com.drstrong.health.user.utils;

import cn.hutool.core.map.BiMap;
import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 16:47
 */
@Slf4j
@Component
public class LinLongUtils {

    @Value("#{${strong.tenantIdMap}}")
    private HashMap<Integer,Integer> strongTenantIdMap;

    public Integer convertTenantId(Integer strongAgencyId) {
        BiMap<Integer, Integer> tenantIdMap = new BiMap<>(strongTenantIdMap);
        if (MapUtil.isNotEmpty(tenantIdMap)) {
            return tenantIdMap.get(strongAgencyId);
        } else {
            log.error("[施强健康]转TenantId失败，未配置企业ID转换映射配置！");
            return strongAgencyId;
        }
    }
}
