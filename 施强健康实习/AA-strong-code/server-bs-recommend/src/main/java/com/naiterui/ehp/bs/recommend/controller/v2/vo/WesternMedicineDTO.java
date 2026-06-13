package com.naiterui.ehp.bs.recommend.controller.v2.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/3/27 14:52
 */
@Data
public class WesternMedicineDTO {
    @ApiModelProperty("西药id")
    private Long medicineId;

    private Integer medicineNum;

    private Double medicineCycle;

    private String medicineCycleUnit;
}
