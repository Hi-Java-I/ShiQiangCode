package com.drstrong.health.common.response.prescription;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/26 11:16
 */
@Data
public class AgreementPrescriptionResponse implements Serializable {
    private Long businessId;

    private String prescriptionSn;

    private Long doctorId;

    private Long singlePrice;

    private String prescriptionName;

    private Integer instanceNum;

    private Integer dosageType;

    private String prescriptionCode;

    private String zbProductCode;

    private Integer postsNum;

    private Long prescriptionAmount;

    public Long getSinglePrice() {
        if (null != postsNum && 0 != postsNum) {
            return prescriptionAmount / postsNum;
        } else {
            return 0L;
        }
    }
}
