package com.naiterui.ehp.bs.patient.constants;

/**
 * 处方类型
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/30
 */
public enum RecommendTypeEnum {

    //中西药处方
    RECOM(1),

    //健康辅助方
    HEALTH(2),
    ;
    private Integer value;

    RecommendTypeEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return this.value;
    }
}
