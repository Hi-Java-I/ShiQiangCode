package com.drstrong.health.common.constant;

import lombok.Data;

@Data
public class GlobalConstant {
    private GlobalConstant() {

    }

    public static final Long ADMIN = 0L;

    public static final String ADMIN_STR = "admin";
    public static final String UNKNOWN = "UNKNOWN";

    public static final Long DEFAULT = 0L;

    public static final Long INIT = -1L;

    public static final Long MANUAL = -2L;

    public static final Long BIND_WX = -3L;

    public static final String TOKEN_HEADER = "token";

    public static final String USER_ID_HEADER = "_u";
    public static final String USER_ID_HEAD = "ucUserId";

    public static final String ORIGIN_HEADER = "_o";
    public static final String ORIGIN_HEAD = "origin";

    public static final String MODEL_HEADER = "_m";
    public static final String MODEL_HEAD = "model";

    public static final String PLATFORM_HEADER = "_c";
    public static final String PLATFORM_HEAD = "platformType";

    public static final String GATEWAY_HEADER = "_g";
    public static final String GATEWAY_HEAD = "gateway";

    public static final String ROLE_HEADER = "_r";
    public static final String ROLE_HEAD = "role";

    public static final String VERSION_HEADER = "_v";

    public static final String GATEWAY_VALUE = "wAyTqCXIvH8na1t";

    public static final String EMPTY_STRING = "";

    public static final String UTF8 = "UTF-8";

    public static final String REQUEST_ID = "x-request-id";

    public static final String CALL_CHAIN = "x-call-chain";
    // 仅做蓝绿
    public static final String ENV_KEY = "env";
    // 仅做蓝绿
    public static final String UC_USER_ID_KEY = "x-uc-user-id";

    /**
     * 默认的客服电话,这里写死用于远程接口调用失败时进行兜底,服务中建议通过配置的方式获取,可以随时修改
     */
    public static final String DEFAULT_CUSTOMER_PHONE = "95148";
}
