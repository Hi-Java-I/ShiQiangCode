package com.naiterui.ehp.bs.recommend.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

@Getter
public enum RecommendBuyMedicineStatusDisplayEnum {
    /**
     * 购买
     */
    BUY(-1, "购买", -1, ""),
    /**
     * 未购
     */
    NOT_BUY(0, "未购", 0, "未购"),
    /**
     * 已全部购买
     */
    ALL_BUY(1, "已全部购买", 1, "已购"),
    /**
     * 已下单（未回调）
     */
    ORDER(2, "已下单（未回调）", 0, "未购"),
    /**
     * 部分购买
     */
    PART_BUY(3, "部分购买", 1, "已购"),
    /**
     * 已取消
     */
    CANCEL(4, "已取消", 2, "失效"),
    /**
     * 已删除
     */
    DELETE(5, "已删除", 2, "失效"),
    ;

    private final Integer code;
    private final String des;
    private final Integer displayCode;
    private final String displayDesc;

    RecommendBuyMedicineStatusDisplayEnum(Integer code, String des, Integer displayCode, String displayDesc) {
        this.code = code;
        this.des = des;
        this.displayCode = displayCode;
        this.displayDesc = displayDesc;
    }

    public static Integer getDisplayCodeByCode(Integer code) {
        return Arrays.stream(RecommendBuyMedicineStatusDisplayEnum.values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(RecommendBuyMedicineStatusDisplayEnum::getDisplayCode).orElse(0);
    }

    public static Integer getDisplayCodeByCodeAndExpireDate(Integer code, Date expireDate) {
        boolean haveBought = Objects.equals(code, ALL_BUY.getCode()) || Objects.equals(code, PART_BUY.getCode());
        boolean expired = expireDate != null && new Date().compareTo(expireDate) > 0;
        if (!haveBought && expired){
            // 未购且处方已过期，也返回【失效】状态
            return CANCEL.getDisplayCode();
        }
        return Arrays.stream(RecommendBuyMedicineStatusDisplayEnum.values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(RecommendBuyMedicineStatusDisplayEnum::getDisplayCode).orElse(0);
    }
}
