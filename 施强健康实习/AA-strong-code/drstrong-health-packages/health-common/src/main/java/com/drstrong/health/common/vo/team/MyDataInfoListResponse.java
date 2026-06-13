package com.drstrong.health.common.vo.team;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@ApiModel("我的数据明细集合出参")
public class MyDataInfoListResponse extends TeamDataInfoListResponse {

    @ApiModelProperty(value = "排名")
    private Integer ranking;

}
