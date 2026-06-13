package com.drstrong.health.im.constants;

public class QiniuConstants {
    /**
     * 七牛回源鉴权：url路径的请求头key
     */
    public static final String REQUEST_HEADER_OF_ORIGIN_REAL_URL = "ali-origin-real-url";

    /**
     * 聊天文件url标识
     */
    public static final String CHAT_URL_REMARK = "/chat/";
    /**
     * 病历url标识
     */
    public static final String EMR_URL_REMARK = "/emr/";
    /**
     * 意见反馈url标识
     */
    public static final String FEEDBACK_URL_REMARK = "/feedback/";

    /**
     * 请求头key：用户中心id【弃用】
     */
    public static final String QINIU_HEAD_UC_USER_ID = "_u";

    /**
     * 请求头key：:用户中心id
     * 不能以以下划线开头；大写会被转小写
     */
    public static final String STRONG_HEAD_UC_USER_ID = "strong-user-id";
    /**
     * 请求头key：用户类型，0患者，1医生，6销售，7医生助手
     */
    public static final String STRONG_HEAD_USER_TYPE = "strong-user-type";
    /**
     * 请求头key：平台，1安卓，2ios，3小程序，4flutter
     */
    public static final String STRONG_HEAD_PLATFORM = "strong-platform";
    /**
     * 请求头key：客户端版本号
     */
    public static final String STRONG_HEAD_VERSION = "strong-version";

}
