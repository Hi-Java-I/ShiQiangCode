package com.drstrong.health.common.request.emr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 线上病历列表查询 request
 *
 * @Author ：leonis wu
 * @Date ： Created in 09:35 2024/9/4
 * @Description： 线上病历列表查询 request
 * @Modified By：
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "线上病历列表查询request")
public class MedicalRecordListRequest {
    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("患者Id")
    private Long patientId;

    @ApiModelProperty("创建开始时间")
    private Date createStartTime;

    @ApiModelProperty("创建结束时间")
    private Date createEndTime;
}
