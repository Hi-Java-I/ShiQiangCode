package com.naiterui.ehp.bs.cms.modules.active.enums;

import lombok.Getter;

/**
 * @author zws
 * 统计端
 */
@Getter
public enum ApiExecutorEnum {

    /**
     * 公司友盟账号授权
     * */
    API_EXECUTOR_1("3624818", "VXLQghT2k1Z", "gateway.open.umeng.com"),
    API_EXECUTOR_2("5663405", "7AIg63uX8VU", "gateway.open.umeng.com");

    private final String appKey;
    private final String secKey;
    private final String serverHost;

    private ApiExecutorEnum(String appKey, String secKey, String serverHost) {
        this.appKey = appKey;
        this.secKey = secKey;
        this.serverHost = serverHost;
    }

    public static Integer getTotalNumber() {
        return ApiExecutorEnum.values().length;
    }

    public static ApiExecutorEnum[] getApiExecutor() {
        return ApiExecutorEnum.class.getEnumConstants();
    }
}

