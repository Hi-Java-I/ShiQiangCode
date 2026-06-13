package com.drstrong.health.common.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author zth
 * @Date 2025/03/18/18:03
 */
@Data
public class PreOrSupMedicalRecordsResponse {
    @ApiModelProperty(value = "诊断")
    private List<String> diagnosisName;

    @ApiModelProperty(value = "复诊日期")
    private String reserveDate;

    @ApiModelProperty(value = "复诊日期")
    private Integer reserveDetail;

    @ApiModelProperty(value = "医生姓氏")
    private String surName;

    @ApiModelProperty(value = "复诊方式")
    private Integer reserveType;
    
    @ApiModelProperty(value = "前端缓存控制")
    private Integer cacheControl;

    @ApiModelProperty(value = "行为源头")
    private Integer sourceBusinessType;

}
