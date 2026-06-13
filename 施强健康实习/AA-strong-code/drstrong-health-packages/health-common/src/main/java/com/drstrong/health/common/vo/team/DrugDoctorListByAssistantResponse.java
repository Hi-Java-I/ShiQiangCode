package com.drstrong.health.common.vo.team;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@ApiModel("用药销量榜单出参")
public class DrugDoctorListByAssistantResponse extends DrugDoctorListResponse{

    @ApiModelProperty(value = "团队数据明细集合出参")
    private TeamDataInfoListResponse teamDateAndNumList;

}
