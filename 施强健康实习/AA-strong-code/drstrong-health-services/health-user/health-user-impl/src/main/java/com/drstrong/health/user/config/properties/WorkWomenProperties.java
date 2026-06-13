package com.drstrong.health.user.config.properties;

import cn.hutool.core.collection.CollectionUtil;
import com.google.common.collect.Sets;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2025/5/15 15:36
 */
@Data
@Configuration
public class WorkWomenProperties {

    @Value("#{${workWomen.userOrgId.init}}")
    private Map<Long, String> workWomenUserOrgIdInitMap;

    public Set<Long> getUserOrgIds(Long userId) {
        if (CollectionUtil.isEmpty(workWomenUserOrgIdInitMap) || !workWomenUserOrgIdInitMap.containsKey(userId)) {
            return Sets.newHashSet();
        }
        return Arrays.stream(workWomenUserOrgIdInitMap.get(userId).split(",")).map(Long::valueOf).collect(Collectors.toSet());
    }
}
