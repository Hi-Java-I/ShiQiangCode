package com.drstrong.health.assistant.model.response.requireFollow;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName RequireFollowListVO
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/14 17:21
 */
@Data
public class RequireFollowListVO implements Serializable {
    private static final long serialVersionUID = 202411141743523523L;

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("时间")
    private String time;

    @ApiModelProperty("内容")
    private String  title;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("埋点id")
    private Long eventBusinessId;

    @ApiModelProperty("埋点Type")
    private String eventType;

    @ApiModelProperty("问诊埋点发起人")
    private Integer creatorType;

    @ApiModelProperty("医助ucId")
    private Long doctorAssistantId;
}
