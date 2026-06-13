package com.drstrong.health.common.dto.recommend;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName WesternMedicationDrugCycleDTO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/25 13:34
 */
@Data
public class WesternMedicationDrugCycleDTO implements Serializable {
    private static final long serialVersionUID = 202503251335523523L;

    private String serialNumber;

    private String sourceCode;

    private String skuCode;
}
