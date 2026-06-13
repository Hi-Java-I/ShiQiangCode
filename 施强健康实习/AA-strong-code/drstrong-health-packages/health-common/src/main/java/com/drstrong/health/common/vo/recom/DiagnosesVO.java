package com.drstrong.health.common.vo.recom;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class DiagnosesVO implements Serializable {
    private static final long serialVersionUID = 7468503030693716117L;

    @ApiModelProperty("诊断id")
    private Long id;

    @ApiModelProperty("诊断名称")
    private String name;

    @ApiModelProperty("诊断备注")
    private String remark;
}
