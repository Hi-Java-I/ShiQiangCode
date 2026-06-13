package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 医院表
 */
@Accessors(chain = true)
@Data
@TableName("dr_hospital")
@ApiModel("医院表实体类")
public class DrHospital {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("自增主键")
    private Long id;

    @ApiModelProperty("城市ID")
    private Integer cityId;

    @ApiModelProperty("医院名称")
    private String name;

    @ApiModelProperty("地址信息")
    private String address;

    @ApiModelProperty("医院级别")
    private String level;

    @ApiModelProperty("联系电话")
    private String phone;

    @ApiModelProperty("特色专科")
    private String specDepartment;

    @ApiModelProperty("主要设备")
    private String equipment;

    @ApiModelProperty("网址")
    private String website;

    @ApiModelProperty("巴士路线")
    private String busRoute;

    @ApiModelProperty("等级类型: 0-无,1-一级甲等,2-一级乙等,3-一级丙等,4-二级甲等,5-二级乙等,6-二级丙等,7-三甲特等,8-三级甲等,9-三级乙等,10-三级丙等")
    private Integer levelType;

    @ApiModelProperty("屏蔽状态: 0-正常,1-屏蔽")
    private Integer hide;

    @ApiModelProperty("服务包状态: 0-开启,1-关闭")
    private Integer servicePackOn;

    @ApiModelProperty("医院性质: 0-无,1-专科医院,2-综合医院")
    private Integer hospitalType;

    @ApiModelProperty("经纬度坐标值")
    private String coordinate;

    @ApiModelProperty("号源来源: 0-施强健康,1-医院")
    private Integer sourceType;

    @ApiModelProperty("可提前挂号时间(天)")
    private Integer advanceDays;

    @ApiModelProperty("就诊须知")
    private String medicalNotice;

    @ApiModelProperty("黑名单内容")
    private String blacklistContent;

    @ApiModelProperty("挂号指引信息")
    private String registrationGuidance;

    @ApiModelProperty("是否显示挂号指引: 0-不显示,1-显示")
    private Integer isGuidanceShown;

    @ApiModelProperty("去挂号类型: 0-不显示,1-跳转小程序")
    private Integer registrationType;

    @ApiModelProperty("小程序AppID")
    private String appId;

    @ApiModelProperty("资源链接")
    private String resourceUrl;

    @ApiModelProperty("温馨提示")
    private String warmPrompt;

    @ApiModelProperty("是否推送患者到随访系统: 0-不推送,1-推送")
    private Integer pushFollowup;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @ApiModelProperty("修改人")
    private String changedBy;
}