package com.drstrong.health.order.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description AgreementSaleDTO
 * @since 2024/7/17
 */
@Data
public class AgreementSaleDTO implements Serializable {

    private String prescriptionSn;

    private Integer saleCount;

    private Long businessId;
}
