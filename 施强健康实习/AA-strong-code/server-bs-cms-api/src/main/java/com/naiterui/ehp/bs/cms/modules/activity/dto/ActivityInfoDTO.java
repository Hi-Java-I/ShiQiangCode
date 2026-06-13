package com.naiterui.ehp.bs.cms.modules.activity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@Accessors(chain = true)
public class ActivityInfoDTO {

    /**
     * 线上
     */
    public static final Integer RECOM_TYPE_ONLINE = 0;
    /**
     * 线下
     */
    public static final Integer RECOM_TYPE_OUTLINE = 1;
    @ApiModelProperty(value = "活动类型")
    private Integer activityType;

    @ApiModelProperty(value = "处方ID")
    private Long recommendId;

    @ApiModelProperty(value = "活动ID")
    private Long activityTemplateId;

    @ApiModelProperty(value = "临观活动名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "药品名称")
    private String medicationName;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "治疗状态")
    private Integer cureStatus;

    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算")
    private Integer accountStatus;

    @ApiModelProperty(value = "购买开始日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date purchaseStartTime;

    @ApiModelProperty(value = "购买结束日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date purchaseEndTime;

    @ApiModelProperty(value = "判定治疗开始日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assertCureStartTime;

    @ApiModelProperty(value = "判定治疗结束日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assertCureEndTime;

    @ApiModelProperty(value = "判定结算开始日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assertAccountStartTime;

    @ApiModelProperty(value = "判定结算结束日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assertAccountEndTime;

    @NotNull(message = "当前页数不能为空")
    @ApiModelProperty(value = "当前页数", required = true)
    private Integer pageNo;

    @NotNull(message = "每页条数不能为空")
    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize;

    @ApiModelProperty(value = "模板启用状态，0-正常启用，1-停用")
    private Integer templateStatus;

    @ApiModelProperty(value = "入组状态，0-正常，1-已退组")
    private Integer groupStatus;
}
