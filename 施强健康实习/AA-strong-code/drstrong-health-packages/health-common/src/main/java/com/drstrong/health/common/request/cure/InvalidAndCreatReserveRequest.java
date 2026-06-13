package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class InvalidAndCreatReserveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "待取消的预约单ID")
    // @NotNull(message = "待取消的预约单ID不能为空")
    private Long cancelReserveId;

    @ApiModelProperty(value = "原因type：0: 正常  \n" +
            "取消预约理由：\n" +
            "1 已有其他安排，无法接诊  \n" +
            "2 患者计划有变，提出取消\n" +
            "3 其他\n" +
            "4 健管编辑诊疗记录\n" +
            "未就诊理由：\n" +
            "11：当前时间正在忙，无法接诊  \n" +
            "12：患者计划有变，提出取消\n" +
            "13：其他")
    // @NotNull(message = "待取消原因不能为空")
    private Integer failReasonType;

    @ApiModelProperty(value = "取消理由  或者  未就诊理由")
    // @NotEmpty(message = "待取消理由不能为空")
    private String failReasonContent;

    @ApiModelProperty(value = "修改人")
    // @NotNull(message = "修改人不能为空")
    private Long updateBy;

    @ApiModelProperty(value = "修改人角色")
    private Integer updateRole;

    @ApiModelProperty(value = "业务源类型：0-线下挂号预约，1-线下门诊病历，2-线上处方")
    private Integer businessSourceType;

    @ApiModelProperty(value = "业务id 病历时为病历的mongoId")
    private String businessSourceId;

    @ApiModelProperty(value = "新创建的复诊预约单 走新流程")
    private CureReserveInfoRequest newCureReserveInfo;

}
