package com.drstrong.health.common.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/3 11:29
 * @ClassName: OperationFailResponse
 * @Description : 操作失败返回类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OperationFailResponse {

    @ApiModelProperty(value = "业务ID")
    public Long businessId;

    @ApiModelProperty(value = "业务Code")
    private String businessCode;

    @ApiModelProperty(value = "业务类型")
    private Integer businessType;

    @ApiModelProperty(value = "失败原因")
    public String failReason;
}
