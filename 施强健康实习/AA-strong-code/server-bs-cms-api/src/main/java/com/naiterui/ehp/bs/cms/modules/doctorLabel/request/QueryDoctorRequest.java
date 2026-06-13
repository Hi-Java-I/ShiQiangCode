package com.naiterui.ehp.bs.cms.modules.doctorLabel.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/1/13
 */
@Data
@ApiModel(value = "QueryDoctorRequest", description = "自定义标签根据id查询医生信息请求参数")
public class QueryDoctorRequest {

    @ApiModelProperty(value = "医生id", required = true)
    private Long doctorId;

}
