package com.drstrong.health.common.utils;

import java.util.Objects;

public class DoctorUtil {

    /**
     * 医生复诊预约开关-开启
     */
    public static final Integer DR_REGISTER_SWITCH_OPEN = 0;

    /**
     * 医生复诊预约开关-关闭
     */
    public static final Integer DR_REGISTER_SWITCH_CLOSE = 1;

    /**
     * 医生复诊预约未设置时间格式
     */
    public static final String NOT_SET_CONSULTATIONTIME = "{\"1\":[0,0,0],\"2\":[0,0,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,0,0],\"6\":[0,0,0],\"7\":[0,0,0]}";

    /**
     * 根据医生设置的开关返回复诊时间
     * @param registerFlag
     * @param consultationTime
     * @return
     */
    public static String getConsultationTimeByFlag(Integer registerFlag, String consultationTime) {
        if (Objects.equals(registerFlag, DR_REGISTER_SWITCH_CLOSE)) {
            return NOT_SET_CONSULTATIONTIME;
        }
        return consultationTime;
    }

}
