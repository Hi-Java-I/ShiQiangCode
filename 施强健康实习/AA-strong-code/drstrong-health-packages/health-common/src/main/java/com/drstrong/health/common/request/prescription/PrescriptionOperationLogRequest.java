package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/2/8
 */
@Data
public class PrescriptionOperationLogRequest {

    @ApiModelProperty(name="current", value = "当前页码")
    private Integer current = 1;

    @ApiModelProperty(name="pages", value = "每页显示记录数据")
    private Integer pages = 10;

    @NotNull(message = "业务ID不能为空")
    @ApiModelProperty("业务ID")
    private String businessId;

    @ApiModelProperty("业务类型")
    private Integer businessType;
}
