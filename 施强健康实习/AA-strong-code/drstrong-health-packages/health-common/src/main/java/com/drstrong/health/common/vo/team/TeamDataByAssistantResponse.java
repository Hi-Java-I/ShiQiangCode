package com.drstrong.health.common.vo.team;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@ApiModel("销售端-全部团队数据出参")
public class TeamDataByAssistantResponse {

    @ApiModelProperty(value = "销售额")
    private BigDecimal sales = new BigDecimal("0.00");

    @ApiModelProperty(value = "处方数")
    private BigDecimal prescriptionNum = BigDecimal.ZERO;

    @ApiModelProperty(value = "医助服务数")
    private BigDecimal doctorAssistantServiceNum = BigDecimal.ZERO;
}
