package com.drstrong.health.consumer.properties;

import cn.hutool.core.collection.CollUtil;
import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2025/07/30
 */
@Component
@Data
@Slf4j
public class PrescriptionWaitBuyAgentProperties {

    @ApolloJsonValue("${pre.wait.buy.agent.black_list.group_ids:[]}")
    private Set<String> blackListGroupIds;

    @ApolloJsonValue("${pre.wait.buy.agent.white_list.group_ids:[]}")
    private Set<String> whiteListGroupIds;

    public Boolean checkGroupIdInBlackList(String groupId) {
        if (CollUtil.isEmpty(blackListGroupIds)) {
            return Boolean.FALSE;
        }
        return blackListGroupIds.contains(groupId);
    }

    public Boolean checkGroupIdInWhiteList(String groupId) {
        if (CollUtil.isEmpty(whiteListGroupIds)) {
            return Boolean.TRUE;
        }
        return whiteListGroupIds.contains(groupId);
    }

}
