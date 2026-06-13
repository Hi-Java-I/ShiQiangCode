package com.drstrong.health.common.response.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024/6/11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OperationPrescriptionFailResponse {

    @ApiModelProperty(value = "处方ID")
    public Long id;

    @ApiModelProperty(value = "处方编码")
    public String presentationSn;

    @ApiModelProperty(value = "处方名称")
    public String name;

    @ApiModelProperty(value = "失败原因")
    public String failReason;
}
