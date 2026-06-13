package com.naiterui.ehp.bs.cms.modules.mall.vo;

import lombok.Data;

/**
 * @author lx
 * @date 2022/9/15 19:34
 */
@Data
public class HealthPrescriptionPostSaleVO {

    /**
     * 健康辅助方id
     */
    private Long healthPrescriptionId;

    /**
     * 售后状态(0:待收货未退款(待收货),1:已收货待退款(待退款),2:(已结束)已退款,3:已取消,4:待收货已退款,5:需报损)
     */
    private Integer salesStatus;
}
