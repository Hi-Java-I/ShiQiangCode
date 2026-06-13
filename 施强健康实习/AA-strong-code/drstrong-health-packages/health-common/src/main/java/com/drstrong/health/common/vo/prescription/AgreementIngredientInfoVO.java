package com.drstrong.health.common.vo.prescription;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description AgreementIngredientInfoVO
 * @since 2024/7/19
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AgreementIngredientInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private String medicineName;

    private Integer medicineNum;
}
