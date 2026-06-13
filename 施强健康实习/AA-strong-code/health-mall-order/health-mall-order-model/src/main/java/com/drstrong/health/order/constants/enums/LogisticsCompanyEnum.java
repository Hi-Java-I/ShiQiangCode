package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @description: 物流公司 枚举类
 * @author: Mars
 * @date: 2021/12/25 23:55
 */
@Getter
@AllArgsConstructor
public enum LogisticsCompanyEnum {
    ZTO(1L, "zhongtong", "中通快递", null),
    HTKY(2L, "huitongkuaidi", "百世快递", null),
    SF(3L, "shunfeng","顺丰速运", "SF"),
    TCM_SF(4L, "chineseMedicineShunfeng", "中药顺丰速运", null),
    EMS(5L, "chineseMedicineYouzheng","邮政快递", null),
    JD(6L, "jingdong", "京东快递", "JD");

    private final Long id;

    private final String code;

    private final String name;

    private final String tag;

    public static String getNameById(Long id) {
        if (Objects.isNull(id)) {
            return "";
        }
        for (LogisticsCompanyEnum value : LogisticsCompanyEnum.values()) {
            if (Objects.equals(value.getId(), id)) {
                return value.getName();
            }
        }
        return "";
    }

}
