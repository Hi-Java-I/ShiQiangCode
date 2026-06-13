package com.drstrong.health.common.vo.team;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@ApiModel("销售端-团队数据明细出参")
public class TeamDataDetailByAssistantResponse {

    @ApiModelProperty(value = "用药明细集合")
    private DateAndNameListResponse teamDateAndNameList;

    @ApiModelProperty(value = "医生明细集合")
    private DateAndNameListResponse doctorDateAndNameList;
}
