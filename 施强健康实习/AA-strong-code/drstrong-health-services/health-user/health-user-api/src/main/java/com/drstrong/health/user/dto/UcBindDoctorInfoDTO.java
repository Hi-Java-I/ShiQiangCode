package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author zkp
 * @Date 2023 01 18 14 20
 **/
@Data
public class UcBindDoctorInfoDTO {

    private static final long serialVersionUID = -6853987561735774024L;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("医生姓名")
    private String doctorName;
    @ApiModelProperty("医生职称")
    private String academicTitle;
    @ApiModelProperty("医生科室")
    private String departmentName;
    @ApiModelProperty("执业医院")
    private String hospitalName;

    @ApiModelProperty("绑定来源")
    private Integer bindSource;

    @ApiModelProperty("绑定来源")
    private String bindSourceDesc;
    @ApiModelProperty("绑定时间")
    private Date bindTime;
    @ApiModelProperty("全病程标记")
    private Integer courseServicesFlag;
    @ApiModelProperty("全病程标记原因")
    private String courseServicesCause;

}
