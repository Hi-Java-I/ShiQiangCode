package com.drstrong.health.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PolicyCooperationModelEnum {

    /**
     * 政策合作模式：0-销售明细模式（医生和团队提成默认该模式） 1-总提成模式 2-医生汇总提成模式
     */
    SALE_DETAILS(0, "销售明细模式"),
    ALL_SCALE(1,  "总提成模式"),
    SUMMARY(2, "医生汇总提成模式"),
    ;

    private Integer code;

    private String value;


    public static String getValueByCode(Integer code) {
        return Arrays.stream(PolicyCooperationModelEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst().map(PolicyCooperationModelEnum::getValue).orElse(null);
    }

    /**
     * 根据code获取枚举值
     * @param code
     * @return
     */
    public static PolicyCooperationModelEnum getByCode(Integer code) {
        return Arrays.stream(PolicyCooperationModelEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst().orElse(null);
    }

}
