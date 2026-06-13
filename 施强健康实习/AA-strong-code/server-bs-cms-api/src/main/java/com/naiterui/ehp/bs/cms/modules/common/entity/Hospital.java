package com.naiterui.ehp.bs.cms.modules.common.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_hospital")
public class Hospital extends BaseEntity {

	private static final long serialVersionUID = 360312649414685471L;

	private Integer cityId;
    private String name;
    private String address;
    private String level;
    private String phone;
    /** 特色专科 */
    private String specDepartment;
    /** 主要设备 */
    private String equipment;
    /** 网址 */
    private String website;
    /** 乘车路线 */
    private String busRoute;
    /** 等级类型 */
    private Integer levelType;
    /** 屏蔽状态 0：正常；1：屏蔽 */
    private Integer hide;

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

    /**
     * 是否推送患者到随访系统 0-不推送 1-推送
     */
    private Integer pushFollowup;

    /**
     * his对接配置
     */
    private String his_integrations;

    /**
     * 合作医院默认收货地址 0-关闭 1-开启
     */
    private Integer addressSwitch;

    /**
     * 收货地址
     */
    private String shippingAddress;
}
