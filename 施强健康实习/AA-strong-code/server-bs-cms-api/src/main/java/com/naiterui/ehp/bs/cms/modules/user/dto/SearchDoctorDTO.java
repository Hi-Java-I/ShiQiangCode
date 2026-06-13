package com.naiterui.ehp.bs.cms.modules.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/12/13
 */
@Data
public class SearchDoctorDTO {

    @ApiModelProperty("医生id")
    private Long id;

    @ApiModelProperty("医生用户中心id")
    private Long ucUserId;

    @ApiModelProperty("医生姓名")
    private String name;

    @ApiModelProperty("职级：0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private Integer titleId;

    @ApiModelProperty("医生擅长")
    private String expertise;

    @ApiModelProperty("医生科室")
    private String departmentName;

    @ApiModelProperty("科室id")
    private Long departmentId;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("医院等级")
    private String levelType;

    @ApiModelProperty("医院地址")
    private String address;

    @ApiModelProperty("医生城市名称")
    private String doctorCityName;

    @ApiModelProperty("医生城市省份名称")
    private String doctorCityParentName;

    @ApiModelProperty("头像地址")
    private String headUrl;

}
