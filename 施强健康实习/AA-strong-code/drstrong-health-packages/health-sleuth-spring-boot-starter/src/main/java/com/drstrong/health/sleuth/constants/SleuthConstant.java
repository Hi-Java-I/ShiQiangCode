package com.drstrong.health.sleuth.constants;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/4 11:01
 */
public class SleuthConstant {
    private SleuthConstant() {

    }

    public static final String SLEUTH_PREFIX = "sleuth-plugin";

    public static final String UNKNOWN = "UNKNOWN";

    public static final String REQUEST_ID = "x-request-id";

    public static final String TRACE_ID = "x-trace-id";

    public static final String CALL_CHAIN = "x-call-chain";
    // 仅做蓝绿
    public static final String ENV_KEY = "env";

    public static final String ENV_CONFIG_KEY = "target_env";
    // 仅做蓝绿
    public static final String UC_USER_ID_KEY = "x-uc-user-id";
}
