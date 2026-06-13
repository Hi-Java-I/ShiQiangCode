package com.naiterui.ehp.bs.recommend.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PrescriptionInfoVO {

    @ApiModelProperty(value = "处方ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "处方类型")
    private Integer type;

    @ApiModelProperty(value = "推荐方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "处方药品明细")
    private List<String> medicationList;

    @ApiModelProperty(value = "购买时间")
    private String purchaseTime;

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;
}
