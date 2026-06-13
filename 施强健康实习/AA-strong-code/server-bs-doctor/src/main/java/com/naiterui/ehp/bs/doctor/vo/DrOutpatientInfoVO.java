//package com.naiterui.ehp.bs.doctor.vo;
//
//import com.fasterxml.jackson.annotation.JsonRawValue;
//import io.swagger.annotations.ApiModel;
//import io.swagger.annotations.ApiModelProperty;
//import lombok.Data;
//import lombok.experimental.Accessors;
//
//import java.util.Date;
//
///**
// * 医生坐诊机构信息VO
// */
//@Accessors(chain = true)
//@Data
//@ApiModel("医生坐诊机构信息VO")
//public class DrOutpatientInfoVO {
//
//    @ApiModelProperty("自增主键")
//    private Long drOutpatientInfoId;
//
//    @ApiModelProperty("医生ID")
//    private Long doctorId;
//
//    @ApiModelProperty("医生UCID")
//    private Long ucDoctorId;
//
//    @ApiModelProperty("医院ID")
//    private Long hospitalId;
//
//    @ApiModelProperty("医院名")
//    private String hospitalName;
//
//    @ApiModelProperty("医院简称")
//    private String simpleHospitalName;
//
//    @ApiModelProperty("医院地址")
//    private String hospitalAddress;
//
//    @ApiModelProperty("经纬度坐标值")
//    private String coordinate;
//
//    @ApiModelProperty("预约挂号开关:0-开，1-关")
//    private Integer registerFlag;
//
//    @ApiModelProperty("第一执业医院:0-否，1-是")
//    private Integer firstHospitalFlag;
//
//    @ApiModelProperty("号源来源(0:施强健康,1:医院 HIS)")
//    private Integer sourceType;
//
//    @ApiModelProperty("出诊时间")
//    @JsonRawValue
//    private String consultationTime;
//
//    @ApiModelProperty("备注")
//    private String remark;
//
//    @ApiModelProperty("创建时间")
//    private Date createdAt;
//
//    @ApiModelProperty("操作用户角色")
//    private Integer ucRole;
//
//    @ApiModelProperty("操作用户ID")
//    private Long ucUserId;
//
//
//}