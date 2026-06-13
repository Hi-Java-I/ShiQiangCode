package com.drstrong.health.common.vo.team;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@ApiModel("销售端-全部团队数据出参")
public class AllTeamDataByByAssistantResponse {

    @ApiModelProperty(value = "团队明细集合")
    private List<DateAndNameListResponse> teamDateAndNameList;

    @ApiModelProperty(value = "团队数据集合")
    private TeamDataInfoListResponse teamDataInfoList;

}
