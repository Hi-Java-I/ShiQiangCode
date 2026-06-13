package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description: 判定处方
 * @author: xushaohua
 * @date: 2023-9-5
 */
@Data
public class DetermineEffectivenessDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "操作类型：0-判定 1-修改判定", required = true)
    @NotNull(message = "操作类型：0-判定 1-修改判定")
    private Integer operationType;

    @ApiModelProperty(value = "处方笺编号", required = true)
    @NotNull(message = "处方笺编号不能为空")
    private String serialNumber;

    @ApiModelProperty(value = "判定结果", required = true)
    @NotNull(message = "判定结果: 2-治愈 3-失访 4-无效 5-有效")
    @Max(value = 5, message = "判定结果超出范围")
    @Min(value = 2, message = "判定结果超出范围")
    private Integer determineResult;

    @ApiModelProperty(value = "判定来源：1-系统判定 2-系统非续方 3-BD工单 4-BD其他  5-健管工单 6-健管其他  PrescriptionEffectivenessSourceEnum", required = true)
    @NotNull(message = "判定来源不能为空")
    private Integer originalSource;

    @ApiModelProperty(value = "处方ID", required = true)
    private Long recomId;

    @ApiModelProperty(value = "人员id")
    private Long ucUserId;

    @ApiModelProperty(value = "角色类型")
    private Integer roleType;
}
