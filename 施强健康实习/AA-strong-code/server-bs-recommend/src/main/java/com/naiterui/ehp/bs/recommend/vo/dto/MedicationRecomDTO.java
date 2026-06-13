package com.naiterui.ehp.bs.recommend.vo.dto;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/29
 */
@Data
public class MedicationRecomDTO {

    /**
     * 处方ID
     */
    private Long recomId;

    /**
     * 处方类型
     */
    private String recomType;

    /**
     * 处方价格
     */
    private String price;

    /**
     * 订单ID
     */
    private Long orderId;

    public String getRecomType() {
        return recomType == null ? "" : recomType;
    }


    public String getPrice() {
        return price == null ? "" : price;
    }
}
