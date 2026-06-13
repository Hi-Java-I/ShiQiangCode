package com.naiterui.ehp.bs.cms.modules.activity.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;


@Data
@Accessors(chain = true)
public class ActivityGroupListDTO {

    @ApiModelProperty(value = "当前页码", required = true)
    private Integer pageNo = 1;

    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize = 10;

    @ApiModelProperty(value = "活动模板主键ID", required = true)
    @NotNull(message = "活动模板id不能为空")
    private Long activityTemplateId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "入组符合：0-已入组，1-未符合入组，2-待判定")
    private Integer effective;

    @ApiModelProperty(value = "病例状态：0-有效  1-无效  2-待判定")
    private Integer caseStatus;

    @ApiModelProperty(value = "患者在组状态：0-正常，-1-已退组")
    private Integer groupStatus;

}