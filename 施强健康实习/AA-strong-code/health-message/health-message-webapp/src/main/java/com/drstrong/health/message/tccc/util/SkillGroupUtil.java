package com.drstrong.health.message.tccc.util;

import cn.hutool.core.map.BiMap;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.utils.UserUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/7/10
 */
@Component
public class SkillGroupUtil {

    /**
     * 用户类型和tccc技能组id映射
     * 暂根据用户类型确定技能组，技能组id可以在tccc管理界面查到
     */
    @Value("#{${tccc.userTypeSkillGroupIdMapNew}}")
    private HashMap<Integer, HashMap<Integer, String>> userTypeSkillGroupIdMap;

    /**
     * 拨打白名单
     */
    @Value("#{${tccc.white.list}}")
    private HashMap<Integer, HashMap<Integer, String>> tcccWhiteListSkillGroupIdMap;

    @Value("${tccc.white.list.key:999}")
    private Integer tcccWhiteListKey;

    public Integer getCalleeTypeBySkillGroupIdAndCallerType(Integer callerType, String skillGroupId) {
        Integer calleeType = isUserInWhitelist() ? new BiMap<>(tcccWhiteListSkillGroupIdMap.get(callerType)).getKey(skillGroupId) : null;
        if (StrUtil.isEmpty(skillGroupId)) {
            BiMap<Integer, String> biMap = new BiMap<>(userTypeSkillGroupIdMap.get(callerType));
            calleeType = biMap.getKey(skillGroupId);
        }
        return calleeType;
    }

    public String getSkillGroupIdByCallerTypeAndCalleeType(Integer callerType, Integer calleeType) {
        String skillGroupId = isUserInWhitelist() ? new BiMap<>(tcccWhiteListSkillGroupIdMap.get(callerType)).get(calleeType) : null;
        if (StrUtil.isEmpty(skillGroupId)) {
            BiMap<Integer, String> biMap = new BiMap<>(userTypeSkillGroupIdMap.get(callerType));
            skillGroupId = biMap.get(calleeType);
        }
        return skillGroupId;
    }

    private boolean isUserInWhitelist() {
        return tcccWhiteListSkillGroupIdMap.get(tcccWhiteListKey).values().stream()
                .anyMatch(value -> Arrays.asList(value.split(StrUtil.COMMA)).contains(UserUtil.getUserId().toString()));
    }
}
