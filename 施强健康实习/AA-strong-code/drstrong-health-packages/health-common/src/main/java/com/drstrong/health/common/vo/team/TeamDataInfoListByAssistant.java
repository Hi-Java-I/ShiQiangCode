package com.drstrong.health.common.vo.team;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/14
 */
@Data
@ApiModel("销售端-团队数据详情出参")
public class TeamDataInfoListByAssistant {

    @ApiModelProperty(value = "处方数汇总")
    private BigDecimal prescriptionCount = BigDecimal.ZERO;

    @ApiModelProperty(value = "销售额汇总")
    private BigDecimal salesCount = new BigDecimal("0.00");

    @ApiModelProperty(value = "团队医生数据集合")
    private List<TeamDataInfoByAssistantResponse> dataList;
}
