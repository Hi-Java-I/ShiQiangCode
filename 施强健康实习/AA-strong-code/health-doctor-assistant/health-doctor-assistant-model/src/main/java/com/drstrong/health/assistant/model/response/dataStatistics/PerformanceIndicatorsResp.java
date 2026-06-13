package com.drstrong.health.assistant.model.response.dataStatistics;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/8/31 9:49
 */
@Data
@ApiModel("绩效指标")
public class PerformanceIndicatorsResp implements Serializable {

    @ApiModelProperty("成功服务医生人数")
    private List<SuccessfulServiceDoctorResp> serviceDoctorResps;

    @ApiModelProperty("成功服务患者数")
    private List<SuccessfulServicePatientResp> servicePatientResps;

    @ApiModelProperty("评价人")
    private String userName;

    @ApiModelProperty("评价时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date evaluateTime;

    @ApiModelProperty("评价等级")
    private String evaluateLevel;

    @ApiModelProperty("评价等级标识 1满意 2不满意")
    private Integer evaluateLevelSign;

    @ApiModelProperty("满意度评价")
    private List<SatisfactionEvaluationResp> evaluationResps;

}
