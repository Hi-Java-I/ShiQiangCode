package com.drstrong.health.user.constants;

public class SmsCacheConstants {
    private SmsCacheConstants() {

    }

    public static final String SMS_PREFIX = "USER:SMS:";

    /**
     * 绑定手机号
     */
    public static final int ACTION_TYPE_BIND = 1;

    /**
     * 换绑手机号
     */
    public static final int ACTION_TYPE_CHANGE = 2;


    /**
     * redis key:登录验证码，获取短信验证码
     */
    public static final String PHONE_LOGIN_KEY = "LOGIN:";
    public static final String PHONE_CANCEL_KEY = "CANCEL:";
    public static final String PHONE_REGISTER_TCCC_KEY = "REGISTER:TCCC:";


    /**
     * redis key:换绑手机验证码，获取短信验证码
     */
    public static final String PHONE_BIND_KEY = "BIND:";

    /**
     * redis key:注册，短信发送时间记录，用户60秒间隔控制
     */
    public static final String PHONE_SEND_TIME_KEY = "SEND:INTERVAL:";
    /**
     * redis key:注册，短信发送时间记录，用户每天10条发送量控制
     */
    public static final String PHONE_SEND_COUNT_KEY = "SEND:COUNT:";

    public static final String PHONE_DAY_SEND_COUNT_KEY = "SEND:DAYCOUNT:";


    public static String getCacheKey(String cacheKey, String mobile) {
        return SMS_PREFIX + cacheKey + mobile;
    }


    public static String getActionTypeKey(Integer actionType){
        if (actionType == ACTION_TYPE_BIND){
            return SMS_PREFIX + PHONE_LOGIN_KEY;
        }else if (actionType == ACTION_TYPE_CHANGE){
            return SMS_PREFIX + PHONE_BIND_KEY;
        }else {
            return SMS_PREFIX + PHONE_CANCEL_KEY;
        }
    }

}
