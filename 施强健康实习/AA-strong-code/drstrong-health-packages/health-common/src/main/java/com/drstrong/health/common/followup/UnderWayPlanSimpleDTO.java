package com.drstrong.health.common.followup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author liping
 * @since 2023/7/14
 */
@Accessors(chain = true)
@Data
public class UnderWayPlanSimpleDTO implements Serializable {

    @ApiModelProperty(value = "医生UCID",required = true)
    @NotNull(message = "医生UCID不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    @NotNull(message = "患者用户中心id不能为空")
    private Long ucPatientId;

    @ApiModelProperty(value = "不用传这个参数", required = false)
    private List<Integer> followupStatus;

}
