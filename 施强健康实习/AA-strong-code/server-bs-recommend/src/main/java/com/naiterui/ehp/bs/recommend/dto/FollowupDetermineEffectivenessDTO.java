package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description: 判定处方
 * @author: xushaohua
 * @date: 2023-9-5
 */
@Data
public class FollowupDetermineEffectivenessDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "判定来源：1-系统判定 2-系统非续方 3-BD工单 4-BD其他  5-健管工单 6-健管其他  PrescriptionEffectivenessSourceEnum", required = true)
    @NotNull(message = "判定来源不能为空")
    private Integer originalSource;

    @ApiModelProperty(value = "判定结果: 2-治愈 3-失访 4-无效 5-有效", required = true)
    @NotNull(message = "判定结果不能为空")
    private Integer determineResult;

    @ApiModelProperty(value = "平台随访计划ID", required = true)
    private Long followupPlanId;

}
