package com.drstrong.health.common.response.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiSceneResponse implements Serializable {

    @ApiModelProperty(value = "编号")
    private Long id;

    @ApiModelProperty(value = "场景码")
    private String sceneCode;

    @ApiModelProperty(value = "医生ucId")
    private Integer doctorUserId;

    @ApiModelProperty(value = "患者ucId")
    private Long patientUserId;

    @ApiModelProperty(value = "场景扩展信息")
    private String sceneInfo;

    @ApiModelProperty(value = "场景开始时间")
    private Date sceneStartTime;

    @ApiModelProperty(value = "场景结束时间")
    private Date sceneEndTime;

    @ApiModelProperty("场景相关业务id")
    private String businessId;

    @ApiModelProperty("场景的服务方式")
    private String serviceWay;

}
