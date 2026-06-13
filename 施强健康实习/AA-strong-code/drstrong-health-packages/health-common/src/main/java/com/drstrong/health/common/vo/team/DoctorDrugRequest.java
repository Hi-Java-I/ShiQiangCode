package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/13
 */
@Data
@ApiModel("医生用药榜单入参")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorDrugRequest extends TeamDataRequest {

    @ApiModelProperty(value = "医生团队ID")
    private Long teamId;

    @ApiModelProperty(value = "SKU ID")
    private Long skuId;

    @ApiModelProperty(value = "SKU CODE")
    private String skuCode;
}
