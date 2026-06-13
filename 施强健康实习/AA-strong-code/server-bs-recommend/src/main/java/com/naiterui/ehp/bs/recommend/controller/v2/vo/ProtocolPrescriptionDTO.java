package com.naiterui.ehp.bs.recommend.controller.v2.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/3/27 14:51
 */
@Data
public class ProtocolPrescriptionDTO {
    @ApiModelProperty("协定方编码")
    private String prescriptionSn;

    private Integer medicineNum;

    private BigDecimal medicineCycle;

    private String medicineCycleUnit;
}
