package com.drstrong.health.im.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.utils.UserUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Data
@Slf4j
public class AIProperties {


    @ApolloJsonValue("${bd.ai.function.permission.config:[-1]}")
    private List<Long> bdAIFunctionPermission;

    public Boolean checkBdAIFunctionPermission() {
        // 如果角色不是 ASSISTANT，直接返回 false
        if (ObjectUtil.notEqual(UserUtil.getRole(), AccountTypeEnum.ASSISTANT.getValue())) {
            return Boolean.FALSE;
        }

        // 如果 bdAIFunctionPermission 为空，直接返回 true
        if (CollUtil.isEmpty(bdAIFunctionPermission)) {
            return Boolean.TRUE;
        }

        // 获取当前用户 ID
        Long bdUcId = UserUtil.getUserId();

        // 如果 bdAIFunctionPermission 包含当前用户 ID，返回 true
        return bdAIFunctionPermission.contains(bdUcId);
    }

}
