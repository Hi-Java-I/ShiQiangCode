package com.naiterui.ehp.bs.recommend.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ActivityMedicationVO {

    /**
     * 药品ID
     */
    @ApiModelProperty(value = "药品ID")
    Long id;

    /**
     * 药品名
     */
    @ApiModelProperty(value = "药品名")
    String medicationName;
}
