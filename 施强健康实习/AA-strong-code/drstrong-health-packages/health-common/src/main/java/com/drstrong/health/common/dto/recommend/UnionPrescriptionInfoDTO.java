package com.drstrong.health.common.dto.recommend;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class UnionPrescriptionInfoDTO implements Serializable {

    private static final long serialVersionUID = 1;

    @ApiModelProperty(value = "协定方编号、推荐处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "数量")
    private Integer num;


    @ApiModelProperty(value = "服用禁忌")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "药房备注")
    private String pharmacyRemark;
}
