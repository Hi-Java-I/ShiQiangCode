package com.drstrong.health.user.constants;

public class UcUserSourceCacheConstants {
    private static final String USER_SOURCE_REGISTER_KEY = "USER:SOURCE:REGISTER:%s";

    private static final String USER_SOURCE_BIND_KEY = "USER:SOURCE:BIND:%s_%s";

    private static final String USER_SOURCE_BIND_REGISTER_KEY = "USER:SOURCE:BIND:REGISTER:%s_%s";


    private static final String USER_SOURCE_LOCATION_KEY = "USER:SOURCE:LOCATION:%s";

    public static String getUserSourceRegisterKey(String unionId) {
        return String.format(USER_SOURCE_REGISTER_KEY, unionId);
    }

    /**
     * 获取用户绑定RedisKey
     * @param ucUserId 绑定人
     * @param beUserId 被绑定人
     * @return
     */
    public static String getUserSourceBindKey(Long ucUserId, Long beUserId) {
        return String.format(USER_SOURCE_BIND_KEY, ucUserId, beUserId);
    }


    public static String getUserSourceBindRegisterKey(String unionId, Long beUserId) {
        return String.format(USER_SOURCE_BIND_REGISTER_KEY, unionId, beUserId);
    }


    /**
     * 获取用户位置key
     * @param ucUserId
     * @return
     */
    public static String getUserSourceLocationKey(Long ucUserId) {
        return String.format(USER_SOURCE_LOCATION_KEY, ucUserId);
    }

}
