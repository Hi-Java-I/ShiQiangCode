package com.drstrong.health.common.vo.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@ApiModel(value = "西药常用方列表查询对象")
@Data
public class WesternCustomPrescriptionQueryVO implements Serializable {

    private static final long serialVersionUID = -5895359890216368930L;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "医生ucID")
    private Long ucDoctorId;
    @ApiModelProperty(value = "搜索关键词")
    private String keyword;

    @ApiModelProperty("页码")
    private int page = 1;

    @ApiModelProperty("每页记录数")
    private int num;
}
