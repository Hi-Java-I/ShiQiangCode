package com.naiterui.ehp.bs.patient.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.DelFlagEnum;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/26 11:03
 */

@Getter
public enum WechatTextMessageTypeEnum {

    IMPROVE_INFORMATION(0, "完善信息"),
    PRE_HEALTH_INFO(1, "预上传病历"),
    RESERVE_DOCTOR_ADVICE_REMIND(2, "复诊预约单医嘱提醒"),
    UP_LOAD_INFO(4, "上传门诊病历");

    private final Integer value;
    private final String description;

    WechatTextMessageTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static boolean isImproveInformation(Integer value) {
        return Objects.equals(IMPROVE_INFORMATION.value, value);
    }

    public static boolean isPreHealthInfo(Integer value) {
        return Objects.equals(PRE_HEALTH_INFO.value, value);
    }

    public static boolean isReserveDoctorAdviceRemind(Integer value) {
        return Objects.equals(RESERVE_DOCTOR_ADVICE_REMIND.value, value);
    }

    public static boolean isUpLoadInfo(Integer value) {
        return Objects.equals(UP_LOAD_INFO.value, value);
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(WechatTextMessageTypeEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }
}
