package com.naiterui.ehp.bs.patient.vo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/29
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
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
     * 处方价格
     */
    private String newPrice;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单Sn
     */
    private String orderSn;

    /**
     * 预约时间
     */
    private String reserveDate;

    /**
     * 预约ID
     */
    private String reserveId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 联合处方父编号
     */
    private String parentInstanceSn;

    private String orgId;

    private String projectId;

    public String getRecomType() {
        return recomType == null ? "" : recomType;
    }


    public String getPrice() {
        return price == null ? "" : price;
    }

}
