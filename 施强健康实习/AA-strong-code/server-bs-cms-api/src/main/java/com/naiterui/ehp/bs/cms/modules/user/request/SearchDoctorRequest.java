package com.naiterui.ehp.bs.cms.modules.user.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/12/13
 */
@ApiModel
@Data
public class SearchDoctorRequest {

    @ApiModelProperty("医生姓名")
    private String name;

    @ApiModelProperty("医院名")
    private String hospitalName;

    @ApiModelProperty("医生科室Id")
    private Long departmentId;

    @ApiModelProperty("区域id")
    private Long cityId;

    @ApiModelProperty("每页条数")
    private Integer pageSize;

    @ApiModelProperty("页数")
    private Integer currPage;

}
