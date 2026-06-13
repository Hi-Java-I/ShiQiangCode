package com.drstrong.health.assistant.model.response.backlog;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/5/15 09:19
 */
@Data
public class BacklogDoctorTeamConsultVO implements Serializable {

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者ucId")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者名字")
    private String patientName;

    @ApiModelProperty("头像地址")
    private String headUrl;

    @ApiModelProperty("患者年龄")
    private Integer age;

    @ApiModelProperty("患者性别：0.女 1.男")
    private Integer gender;

    @ApiModelProperty(value = "团长名字")
    private String teamLeaderName;

    @ApiModelProperty(value = "项目名称")
    private String projectName;

    @ApiModelProperty(value = "失效倒计时（秒）")
    private Long expiryCountdown;
}
