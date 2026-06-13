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
@ApiModel("用药医生榜单出参")
public class DrugDoctorListResponse extends DrugListResponse{

    @ApiModelProperty("医生明细集合")
    private List<DateAndNameListResponse> doctorDateAndNameList;
}
