package com.naiterui.ehp.bs.doctor.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class HospitalListDTO {

    @ApiModelProperty("坐诊机构ID")
    private Long hospitalId;

    @ApiModelProperty("医生名")
    private String hospitalName;

    @ApiModelProperty("查询的页码")
    private Integer pageNo = 1;

    @ApiModelProperty("查询的条数")
    private Integer pageSize = 10;

}