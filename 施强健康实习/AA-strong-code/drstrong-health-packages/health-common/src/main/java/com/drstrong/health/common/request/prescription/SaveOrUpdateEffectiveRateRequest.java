package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@ApiModel(value = "有效率请求参数")
@Accessors(chain = true)
public class SaveOrUpdateEffectiveRateRequest {

    @ApiModelProperty(value = "推荐处方ID", required = true)
    private Long presRecomId;

    @ApiModelProperty(value = "医生端展示开关：0-关闭  1-打开", required = true)
    private Integer effectiveDoctorShowSwitch;

    @ApiModelProperty(value = "有效率展示值的开关：0-展示系统有效率  1-展示自定义有效率", required = true)
    private Integer effectiveValueSwitch;

    @ApiModelProperty("自定义有效率")
    private BigDecimal customEfficiency;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("处方业务类型 1:协定方 4:推荐处方")
    private Integer prescriptionBusinessType;

}
