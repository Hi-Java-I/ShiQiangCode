package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2024/11/7 11:07
 */
@Data
@ApiModel("疗效判定请求体")
public class DetermineEffectivenessReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "操作类型：0-判定 1-修改判定", required = true)
    private Integer operationType;

    @ApiModelProperty(value = "处方笺编号", required = true)
    private String serialNumber;

    @ApiModelProperty(value = "判定结果: 2-治愈 3-失访 4-无效 5-有效", required = true)
    private Integer determineResult;

    @ApiModelProperty(value = "判定来源：1-系统判定 2-系统非续方 3-BD工单 4-BD其他  5-健管工单 6-健管其他  PrescriptionEffectivenessSourceEnum", required = true)
    private Integer originalSource;

    @ApiModelProperty(value = "处方ID", required = true)
    private Long recomId;

    @ApiModelProperty(value = "人员id")
    private Long ucUserId;

    @ApiModelProperty(value = "角色类型")
    private Integer roleType;
}
