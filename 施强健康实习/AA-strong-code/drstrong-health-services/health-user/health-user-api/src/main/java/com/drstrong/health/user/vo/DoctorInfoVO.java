package com.drstrong.health.user.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("用户中心简单VO类")
public class DoctorInfoVO {

    @ApiModelProperty("医生id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;

    @ApiModelProperty("医生ucId")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("头像地址")
    private String headUrl;

    @ApiModelProperty("医生简介")
    private String introduction;

    @ApiModelProperty("医生科室")
    private String departmentName;

    @ApiModelProperty("科室id")
    private Integer departmentId;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("医院等级类型 0：无；1：一级甲等；2：一级乙等；3：一级丙等；4：二级甲等；5：二级乙等；6：二级丙等；7：三甲特等；8：三级甲等；9：三级乙等；10：三级丙等")
    private Integer hospitalLevelType;

    @ApiModelProperty("医院级别：医院等级类型 0：无；1：一级甲等；2：一级乙等；3：一级丙等；4：二级甲等；5：二级乙等；6：二级丙等；7：三甲特等；8：三级甲等；9：三级乙等；10：三级丙等")
    private String hospitalLevel;

    @ApiModelProperty(value = "医生认证状态（0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善）")
    private Integer authStatus;

    @ApiModelProperty(value = "医生职称")
    private String title = "";

    @ApiModelProperty(value = "医生职称Id")
    private Integer titleId;

    private Integer hospitalId;

    @ApiModelProperty(value = "擅长")
    private String expertise = "";

    @ApiModelProperty(value = "互联网医院类型 0：无  1：海南  2：桐庐")
    private Integer agencyId;
}
