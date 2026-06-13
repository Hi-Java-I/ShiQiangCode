package com.naiterui.ehp.bs.cms.modules.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * @author liping
 * @since 2022/12/13
 */
@ApiModel
@Data
public class SearchDoctorQueryDTO {

    @ApiModelProperty("医生姓名")
    private String name;

    @ApiModelProperty("医院名")
    private String hospitalName;

    @ApiModelProperty("医生科室Id")
    private Set<Long> departmentIdSet;

    @ApiModelProperty("区域Id")
    private Set<Long> cityIdSet;

}
