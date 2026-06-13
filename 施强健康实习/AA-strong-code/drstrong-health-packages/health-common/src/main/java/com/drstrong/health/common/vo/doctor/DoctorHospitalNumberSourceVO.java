package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @author wuheng
 */
@Data
@ApiModel("医生对应医院号源信息")
public class DoctorHospitalNumberSourceVO {

    @ApiModelProperty(value = "号源来源(0:施强健康,1:医院)")
    private Integer sourceType;

    @ApiModelProperty(value = "可提前挂号时间(天)")
    private Integer advanceDays;

    @ApiModelProperty(value = "黑名单内容")
    private String blacklistContent;

    @ApiModelProperty(value = "就诊须知")
    private String medicalNotice;

    @ApiModelProperty(value = "挂号指引信息")
    private String registrationGuidance;

    @ApiModelProperty(value = "挂号指引信息（0不显示 1显示）")
    private Integer isGuidanceShown;

    @ApiModelProperty(value = "去挂号类型（0不显示 1跳转小程序）")
    private Integer registrationType;

    @ApiModelProperty(value = "appId")
    private String appId;

    @ApiModelProperty(value = "链接")
    private String resourceUrl;

    @ApiModelProperty(value = "温馨提示")
    private String warmPrompt;

    @ApiModelProperty(value = "医院具体实现类编码")
    private String reserveAppointCode;

}
