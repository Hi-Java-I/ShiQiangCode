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
@ApiModel("团队数据明细出参")
public class TeamDataDetailResponse {

    @ApiModelProperty(value = "团队数据明细集合出参")
    private TeamDataInfoListResponse teamDateAndNumList;

    @ApiModelProperty(value = "我的数据明细集合出参")
    private MyDataInfoListResponse myDateAndNameList;

    @ApiModelProperty(value = "团队医生明细细集合出参")
    private List<DateAndNameListResponse> doctorDateAndNameList;
}
