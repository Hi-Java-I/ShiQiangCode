package com.drstrong.health.common.vo.prescription;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description AgreementSaleVO
 * @since 2024/7/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AgreementSaleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String prescriptionSn;

    private Integer sevenDaySales;
}
