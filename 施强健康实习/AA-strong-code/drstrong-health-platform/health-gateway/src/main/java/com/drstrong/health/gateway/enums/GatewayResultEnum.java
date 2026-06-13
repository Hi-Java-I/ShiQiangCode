package com.drstrong.health.gateway.enums;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum GatewayResultEnum implements IBaseResult {
    /// 30000
    UPDATE_ROUTE_FAIL("30000", "更新网关路由失败"),
    DELETE_ROUTE_FAIL("30001", "删除网关路由失败"),
    ;
    private final String code;
    private final String message;
}
