package com.naiterui.ehp.bs.cms.modules.activity.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;


@Data
@Accessors(chain = true)
public class ActionBusinessInfoDTO {

    @ApiModelProperty(value = "量表id")
    @NotNull(message = "量表id不能为空")
    private Long businessId;

    @ApiModelProperty(value = "量表名")
    // @NotNull(message = "量表名不能为空")
    private String businessName;

}