package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import javax.validation.constraints.NotNull;

@Data
@Accessors(chain = true)
public class ActivityDTO {

    /**
     * 活动类型
     */
    @ApiModelProperty(value = "活动类型",required = true)
    @NotNull(message = "活动类型")
    private Integer activityType;

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    @NotNull(message = "医生id")
    private Integer doctorId;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id",required = false)
    private Integer patientId;

    /**
     * 结算状态
     */
    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算",required = false)
    private Integer accountStatus;

    @NotNull(message = "当前页数不能为空")
    @ApiModelProperty(value = "当前页数", required = true)
    private Integer pageNo;

    @NotNull(message = "每页条数不能为空")
    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize;
}
