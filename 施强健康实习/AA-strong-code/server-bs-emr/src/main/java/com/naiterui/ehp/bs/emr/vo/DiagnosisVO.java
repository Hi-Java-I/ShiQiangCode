package com.naiterui.ehp.bs.emr.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class DiagnosisVO implements Serializable {
    private static final long serialVersionUID = -8759107012669029840L;
    @ApiModelProperty("诊断ID")
    private Long id;

    @ApiModelProperty("诊断名称")
    private String name;

    @ApiModelProperty("诊断备注")
    private String remark;
}
