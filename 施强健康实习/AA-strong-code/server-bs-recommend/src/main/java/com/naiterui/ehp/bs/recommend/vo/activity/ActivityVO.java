package com.naiterui.ehp.bs.recommend.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ActivityVO {

    @ApiModelProperty(value = "活动id")
    private Long id;

    @ApiModelProperty(value = "购买时间")
    private String purchaseTime;

    @ApiModelProperty(value = "活动药品")
    private List<ActivityMedicationVO> medication;

    @ApiModelProperty(value = "治疗状态0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer cureStatus;

    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算")
    private Integer accountStatus;

    @ApiModelProperty(value = "结算时间")
    private Date assertAccountTime;

    @ApiModelProperty(value = "模板类型 0: 线上 1：线下")
    private Integer activityType;

    @ApiModelProperty(value = "处方id")
    private Long recommendId;

    @ApiModelProperty(value = "推荐处方名")
    private String prescriptionName;

    @ApiModelProperty(value = "活动有效状态0,无效 1,有效")
    private Integer effectiveStatus;

    @ApiModelProperty(value = "患者id")
    private Long patientId;
}
