package com.drstrong.health.common.vo.recom;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName WesternMedicationDrugCycleDTO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/25 13:34
 */
@Data
public class WesternMedicationDrugCycleVO implements Serializable {
    private static final long serialVersionUID = 202503251347523523L;

    private String serialNumber;

    private String sourceCode;

    private String skuCode;

    private Double drugCycleResult;
}
