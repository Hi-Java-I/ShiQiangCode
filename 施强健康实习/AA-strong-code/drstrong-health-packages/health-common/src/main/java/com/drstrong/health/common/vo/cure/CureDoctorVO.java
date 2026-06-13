package com.drstrong.health.common.vo.cure;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class CureDoctorVO {

    @ApiModelProperty("医生用户中心id")
    private Long ucUserId;

    @ApiModelProperty("医生旧id")
    private Long id;

    @ApiModelProperty("医生姓名")
    private String name;

    @ApiModelProperty("头像url")
    private String headUrl;

    @ApiModelProperty("认证状态0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善")
    private Integer status;

    @ApiModelProperty("职称")
    private String academicTitle;

    @ApiModelProperty("科室")
    private String departmentName;

    @ApiModelProperty("医生备案机构ID，桐庐还是海南")
    private Integer agencyId;

    @ApiModelProperty("医院")
    private String hospitalName;
}
