package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 医院表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_hospital")
public class DrHospitalEntity implements Serializable {
    private static final long serialVersionUID = 1511622627012934318L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 城市ID
     */
    private Integer cityId;

    /**
     * 医院名称
     */
    private String name;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 地址信息
     */
    private String address;

    /**
     * 级别
     */
    private String level;

    private String phone;

    /**
     * 特色专科
     */
    private String specDepartment;

    /**
     * 主要设备
     */
    private String equipment;

    /**
     * 网址
     */
    private String website;

    /**
     * 巴士路线
     */
    private String busRoute;

    /**
     * 等级类型 0：无；1：一级甲等；2：一级乙等；3：一级丙等；4：二级甲等；5：二级乙等；6：二级丙等；7：三甲特等；8：三级甲等；9：三级乙等；10：三级丙等
     */
    private Integer levelType;

    /**
     * 屏蔽状态 0：正常；1：屏蔽
     */
    private Integer hide;

    /**
     * 经纬度坐标值
     */
    private String coordinate;

    /**
     * 医院性质 0-无,1-专科医院,2-综合医院
     */
    private Integer hospitalType;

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

}
