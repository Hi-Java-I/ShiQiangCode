package com.naiterui.ehp.bs.cms.modules.hospital.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author: wuhuan
 * @decription: 医院号源配置信息
 * @date: 2024/12/6 13:54
 */
@Data
public class HospitalSourceVo implements Serializable {

    private static final long serialVersionUID = -5857188873932147221L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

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

    @ApiModelProperty(value = "是否推送患者到随访系统 0-不推送 1-推送")
    private Integer pushFollowup;
}
