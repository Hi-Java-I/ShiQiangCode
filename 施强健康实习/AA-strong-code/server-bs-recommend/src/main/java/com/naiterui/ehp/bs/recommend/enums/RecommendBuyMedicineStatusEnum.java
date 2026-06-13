package com.naiterui.ehp.bs.recommend.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zws
 * 推荐用药是否购药状态
 */
@Getter
public enum RecommendBuyMedicineStatusEnum {
    /**
     * 购买
     */
    BUY(-1, "购买"),
    /**
     * 未购
     */
    NOT_BUY(0, "未购"),
    /**
     * 已全部购买
     */
    ALL_BUY(1, "已全部购买"),
    /**
     * 已下单（未回调）
     */
    ORDER(2, "已下单（未回调）"),
    /**
     * 部分购买
     */
    PART_BUY(3, "部分购买"),
    /**
     * 已取消
     */
    CANCEL(4, "已取消"),
    /**
     * 已删除
     */
    DELETE(5, "已删除"),
    ;

    private final Integer code;
    private final String des;

    RecommendBuyMedicineStatusEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    private static List<Integer> getBuyList() {
        return Arrays.asList(ALL_BUY.code, PART_BUY.code);
    }

    public static List<Integer> getStatusListByCode(Integer index) {
        if (RecommendBuyMedicineStatusEnum.BUY.code.equals(index)) {
            return getBuyList();
        }
        return Arrays.stream(RecommendBuyMedicineStatusEnum.values())
                .filter(status -> status.code.equals(index))
                .map(RecommendBuyMedicineStatusEnum::getCode).collect(Collectors.toList());
    }

    public static String getDesByCode(Integer code) {
        return Arrays.stream(RecommendBuyMedicineStatusEnum.values())
                .filter(status -> status.code.equals(code))
                .map(RecommendBuyMedicineStatusEnum::getDes).findFirst().orElse("");
    }

    public static String checkCode(Integer code) {
        return Arrays.stream(RecommendBuyMedicineStatusEnum.values())
                .filter(status -> status.code.equals(code))
                .map(RecommendBuyMedicineStatusEnum::getDes).findFirst().orElseThrow(() -> new RuntimeException("处方状态不存在"));
    }
}
