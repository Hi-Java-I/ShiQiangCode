package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/2/28 10:34
 */
@Data
public class PatientCountRequest implements Serializable {
    @ApiModelProperty("开始日期")
    private LocalDateTime startDateTime;
    @ApiModelProperty("结束日期")
    private LocalDateTime endDateTime;
    @ApiModelProperty("随机查询数量")
    private Long randNumber;
    @ApiModelProperty("医生用户中心id")
    private List<Long> ucDoctorIds;

    @ApiModelProperty("患者用户中心ids")
    private List<Long> ucPatientIds;
}