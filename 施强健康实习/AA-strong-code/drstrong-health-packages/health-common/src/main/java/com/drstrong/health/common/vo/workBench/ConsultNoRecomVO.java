package com.drstrong.health.common.vo.workBench;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@ApiModel("问诊无开方数据")
public class ConsultNoRecomVO {

    @ApiModelProperty("问诊id")
    private Long consultId;
    @ApiModelProperty("问诊开始时间")
    private Date startTime;
    @ApiModelProperty("问诊结束时间")
    private Date endTime;
    @ApiModelProperty("问诊医生ucId")
    private Long doctorUcId;
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("患者id")
    private Long patientId;
    @ApiModelProperty("患者名称")
    private String patientName;
    @ApiModelProperty("问诊处方id")
    private Long recomId;
    @ApiModelProperty("问诊会话id")
    private Long sessionId;
    @ApiModelProperty("处方状态 0有效 1无效")
    private Integer invalid;
    @ApiModelProperty("处方审核日志id")
    private Long auditLogId;
    @ApiModelProperty("处方状态 0未审核 1审核通过 2审核拒绝")
    private Integer status;
}
