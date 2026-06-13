package com.drstrong.health.user.service.source.strategy;


import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/8/15 11:25
 */
public interface SourceStrategy {


    // 执行主逻辑
    Object execute(SourceCommonRequest sourceCommonRequest);

    // 参数校验（默认实现可覆盖）
    default void validateParams(String payload) {
        Ensure.that(payload).isNotNull().orThrowBusinessException("非法入参");
    }

}
