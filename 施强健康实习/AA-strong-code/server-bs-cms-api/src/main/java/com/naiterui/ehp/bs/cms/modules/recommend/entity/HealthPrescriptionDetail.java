package com.naiterui.ehp.bs.cms.modules.recommend.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_health_prescription_detail")
public class HealthPrescriptionDetail implements java.io.Serializable {

    private Long id;
    private Long prescriptionId;
    private Long productId;
    private Long skuId;
    private String skuName;
    private Integer quantity;
    private Integer salePrice;
    private Date createdAt;

    private Date changedAt;

}