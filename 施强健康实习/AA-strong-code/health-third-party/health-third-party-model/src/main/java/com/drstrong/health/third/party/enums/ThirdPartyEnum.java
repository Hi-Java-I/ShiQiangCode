package com.drstrong.health.third.party.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 16:27
 */
@Getter
@AllArgsConstructor
public enum ThirdPartyEnum {
    /**
     *
     */
    LIN_LONG_YUN(1, "霖珑云"),
    TENCENT_CLOUD(2, "腾讯云"),
    HUAWEI_CLOUD(3, "华为云"),
    ZB(4, "中宝"),
    ZK(5, "振康"),
    YT(6, "英特"),
    MAYCUR(7, "每刻"),
    LETAO(8, "乐桃"),
    BIG_DATA(9, "大数据"),
    HEALTH_WAY(101, "健康之路"),
    HUI_YI_DAO(102, "慧医道"),
    GE_TUI(103, "个推"),
    WAN_LI_NIU(104, "万里牛");

    private final Integer value;
    private final String description;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(ThirdPartyEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(ThirdPartyEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }
}
