package com.naiterui.ehp.bs.recommend.enums;

public enum OutRecommendTypeEnum {

    /**
     * 线下处方
     */
    OFFLINE(1),

    /**
     * 中药处方
     */
    CHINESE(2),

    /**
     * 西药处方
     */
    WESTERN(3),

    /**
     * 健康辅助方
     */
    HEALTH(4);

    private Integer value;

    OutRecommendTypeEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return this.value;
    }
}
