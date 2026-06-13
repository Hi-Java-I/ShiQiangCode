package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description RecommendDoctorSearchTraceRecordReq
 * @since 2024/12/16
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecommendDoctorSearchTraceRecordReq implements Serializable {

    @ApiModelProperty("导诊工单ID")
    private Long workOrderId;

    @ApiModelProperty("医生姓名")
    private String name;

    @ApiModelProperty("医院名")
    private String hospitalName;

    @ApiModelProperty("医生科室Id")
    private Long departmentId;

    @ApiModelProperty("区域id")
    private Long cityId;
}
