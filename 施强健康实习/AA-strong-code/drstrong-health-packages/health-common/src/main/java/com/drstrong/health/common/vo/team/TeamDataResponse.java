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
@ApiModel("医生团队数据出参")
public class TeamDataResponse extends MyDataResponse {

    @ApiModelProperty(value = "线下门诊预约数")
    private BigDecimal offlineInterviewCnt = BigDecimal.ZERO;

    @ApiModelProperty(value = "新增患者数")
    private BigDecimal patientCnt = BigDecimal.ZERO;

    @ApiModelProperty(value = "随访量表收集数")
    private BigDecimal scaleCnt = BigDecimal.ZERO;

    @ApiModelProperty(value = "已购处方数")
    private BigDecimal recomBuyCnt = BigDecimal.ZERO;

}
