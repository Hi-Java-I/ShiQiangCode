package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ActivityProjectDoctorDetailRequest extends PageRequestDTO {

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("ucUserId")
    private Long ucUserId;

    @ApiModelProperty("医生名称")
    private String doctorName;

    @ApiModelProperty("认证状态")
    private Integer authStatus;

    @ApiModelProperty("平台临税状态")
    private Integer taxStatus;

    @ApiModelProperty("三方注册状态")
    private Integer registerStatus;

    @ApiModelProperty("三方标识 ThirdPartyEnum")
    private Integer thirdPartyType;

    @ApiModelProperty("认证状态集合")
    private List<Integer> authStatusList;

    @ApiModelProperty("平台临税状态集合")
    private List<Integer> taxStatusList;

    @ApiModelProperty("三方注册状态集合")
    private List<Integer> registerStatusList;

    @ApiModelProperty("银行卡标识 0无银行卡 1有银行卡")
    private Integer bankFlag;

}
