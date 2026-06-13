package com.drstrong.health.common.vo.prescription;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description PrescriptionRecomSaleVO
 * @since 2024/7/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrescriptionRecomSaleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String serialNumber;

    private Integer sevenDaySales;
}
