package com.naiterui.ehp.bs.cms.modules.activity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ActivityDataVO {


    @ApiModelProperty(value = "活动id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long  activityId;

    @ApiModelProperty(value = "活动名称")
    private String  activityName;

    @ApiModelProperty(value = "活动类型 1线上 2线下")
    private Integer  activityType;

    @ApiModelProperty(value = "活动类型 1线上 2线下 string类型")
    private String  activityTypeString;

    @ApiModelProperty(value = "互联网医院id")
    private Integer  agencyId;

    @ApiModelProperty(value = "互联网医院名称")
    private String  agencyIdString;

    @ApiModelProperty(value = "医院名称")
    private String  hospitalName;

    @ApiModelProperty(value = "处方开具数")
    private Long  recomCnt;

    @ApiModelProperty(value = "处方购买数")
    private Long  recomBuyCnt;

    @ApiModelProperty(value = "患者数")
    private String  patientCount;

    @ApiModelProperty(value = "医生数")
    private String  doctorCount;

    @ApiModelProperty(value = "有效数")
    private Long  recomValidCount;


    @ApiModelProperty(value = "结算数")
    private Long  recomBalanceCount;

    @ApiModelProperty(value = "有效率")
    private String  recomValidrate;


}
