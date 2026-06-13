package com.naiterui.ehp.bs.cms.modules.maintain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/5/18
 * @Description:
 */
@Data
@ApiModel(value = "AllExistUnitVO",description = "所有已存在医院")
public class AllExistUnitVO implements Serializable {
    private static final long serialVersionUID = 1311192092394755048L;

    @ApiModelProperty(value = "省份Id",name = "provinceId")
    private Long provinceId;
    @ApiModelProperty(value = "省份",name = "provinceName")
    private String provinceName;
    @ApiModelProperty(value = "市id",name = "cityId")
    private Long cityId;
    @ApiModelProperty(value = "市",name = "cityName")
    private String cityName;
    @ApiModelProperty(value = "区id",name = "areaId")
    private Long areaId;
    @ApiModelProperty(value = "区",name = "areaName")
    private String areaName;
    @ApiModelProperty(value = "医院id",name = "unitId")
    private Long unitId;
    @ApiModelProperty(value = "医院",name = "unitName")
    private String unitName;
    @ApiModelProperty(value = "服务包开启 0 开启 1 关闭",name = "servicePackOn")
    private Integer servicePackOn;
    @ApiModelProperty(value = "详细地址",name = "address")
    private String address;
    @ApiModelProperty(value = "联系电话",name = "phone")
    private String phone;
    @ApiModelProperty(value = "医院性质 0-无,1-专科医院,2-综合医院",name = "hospitalType")
    private Integer hospitalType;
    @ApiModelProperty(value = "医院性质名称",name = "hospitalName")
    private String hospitalName;
    @ApiModelProperty(value = "医院等级类型",name = "levelType")
    private Integer levelType;
    @ApiModelProperty(value = "医院等级名称",name = "levelName")
    private String levelName;
    @ApiModelProperty(value = "经纬度坐标值",name = "coordinate")
    private String coordinate;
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
    @ApiModelProperty(value = "合作医院默认收货地址 0-关闭 1-开启")
    private Integer addressSwitch;
    @ApiModelProperty(value = "收货地址-省份Id",name = "addressProvinceId")
    private Long addressProvinceId;
    @ApiModelProperty(value = "收货地址-市id",name = "addressCityId")
    private Long addressCityId;
    @ApiModelProperty(value = "收货地址-区id",name = "addressAreaId")
    private Long addressAreaId;
    @ApiModelProperty(value = "收货人",name = "receiver")
    private String receiver;
    @ApiModelProperty(value = "详细地址",name = "addr")
    private String addr;
    @ApiModelProperty(value = "电话",name = "addressPhone")
    private String addressPhone;
    private String shippingAddress;
}