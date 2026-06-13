package com.drstrong.health.common.vo.recom;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/2/20
 */
@Data
public class CheckUsePrescriptionResponse {

    @ApiModelProperty("推荐处方ID")
    private Long prescriptionRecomId;

    @ApiModelProperty("协定方处方编号")
    private String prescriptionSn;
}
