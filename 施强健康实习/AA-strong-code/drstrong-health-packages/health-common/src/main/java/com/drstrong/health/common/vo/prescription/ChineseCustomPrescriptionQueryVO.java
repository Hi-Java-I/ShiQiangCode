package com.drstrong.health.common.vo.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@ApiModel(value = "中医常用方列表查询对象")
@Data
public class ChineseCustomPrescriptionQueryVO implements Serializable {

    private static final long serialVersionUID = -8908140557038524582L;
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
