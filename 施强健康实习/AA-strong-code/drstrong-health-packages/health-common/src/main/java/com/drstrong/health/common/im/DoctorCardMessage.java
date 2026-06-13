package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 消息类型：医生名片 （29201）
 *
 * @author xushaohua
 * @date 2022/12/12
 */
@Data
public class DoctorCardMessage implements ImMessage {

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

    @ApiModelProperty("科室id")
    private Integer departmentId;

    @ApiModelProperty("医生科室")
    private String departmentName;

    @ApiModelProperty(value = "医院id")
    private Integer hospitalId;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("医院等级类型 0：无；1：一级甲等；2：一级乙等；3：一级丙等；4：二级甲等；5：二级乙等；6：二级丙等；7：三甲特等；8：三级甲等；9：三级乙等；10：三级丙等")
    private Integer hospitalLevelType;

    @ApiModelProperty("医院级别：医院等级类型 0：无；1：一级甲等；2：一级乙等；3：一级丙等；4：二级甲等；5：二级乙等；6：二级丙等；7：三甲特等；8：三级甲等；9：三级乙等；10：三级丙等")
    private String hospitalLevel;

    @ApiModelProperty(value = "医生认证状态（0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善）")
    private Integer authStatus;

    @ApiModelProperty(value = "医生职称Id")
    private Integer titleId;

    @ApiModelProperty(value = "医生职称")
    private String title;

    @ApiModelProperty(value = "擅长")
    private String expertise;

    @ApiModelProperty(value = "互联网医院类型 0：无  1：海南  2：桐庐")
    private Integer agencyId;

}
