package com.drstrong.health.user.dto.response.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ActivityRecordDetailResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("量表记录id")
    private Long scaleResultId;

    @ApiModelProperty("量表id")
    private Long scaleId;

    @ApiModelProperty("量表状态 1已填写")
    private Integer scaleStatus;

    @ApiModelProperty("更新时间")
    private Date changedAt;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("填写时间")
    private Date writingAt;

    @ApiModelProperty("量表图片")
    private List<String> scaleImages;




}
