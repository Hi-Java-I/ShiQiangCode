package com.naiterui.ehp.bs.recommend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;


@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityInfoDTO implements Serializable {

    private static final long serialVersionUID = -1926573347363468602L;
    @ApiModelProperty(value = "活动类型")
    private Integer activityType;

    @ApiModelProperty(value = "处方ID")
    private Long recommendId;

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    @ApiModelProperty(value = "活动ID")
    private Long activityTemplateId;

    @ApiModelProperty(value = "临观活动名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "药品名称")
    private String medicationName;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "治疗状态0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer cureStatus;

    @ApiModelProperty(value = "治疗状态0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer accountStatus;

    @ApiModelProperty(value = "购买开始日期")
    private Date purchaseStartTime;

    @ApiModelProperty(value = "购买开始日期")
    private Date purchaseEndTime;

    @ApiModelProperty(value = "判定治疗开始日期")
    private Date assertCureStartTime;

    @ApiModelProperty(value = "判定治疗结束日期")
    private Date assertCureEndTime;

    @ApiModelProperty(value = "判定结算开始日期")
    private Date assertAccountStartTime;

    @ApiModelProperty(value = "判定结算结束日期")
    private Date assertAccountEndTime;

    @ApiModelProperty(value = "分页参数：页码 不填默认为1", required = false)
    private Integer pageNo = 1;

    @ApiModelProperty(value = "分页参数：每页数据条数 不填默认为20", required = false)
    private Integer pageSize = 20;

    @ApiModelProperty(value = "模板启用状态，0-正常启用，1-停用")
    private Integer templateStatus;

    @ApiModelProperty(value = "入组状态，0-正常，1-已退组")
    private Integer groupStatus;

    @ApiModelProperty(value = "是否临观(0:否，1:是)")
    private Integer activityFlag;
}
