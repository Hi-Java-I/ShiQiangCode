package com.naiterui.ehp.bs.recommend.controller.v2.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@ApiModel(value = "LastRecomServiceVO", description = "最近处方服务 VO")
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LastRecomServiceVO {
    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "类型：1线下处方、2中药处方、3西药处方、4健康辅助方")
    private Integer type;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @ApiModelProperty(value = "处方时间")
    private Date createdAt;

    @ApiModelProperty(value = "患者用户中心Id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "患者姓名")
    private String doctorName;

    @ApiModelProperty(value = "处方订单id")
    private Long orderId;

    @ApiModelProperty(value = "处方购买状态，0未购、1已购、2失效")
    private Integer buyStatus;

    @ApiModelProperty(value = "售后状态，0未售后、1售后")
    private Integer postsaleStatus;

    /**
     *  "0.无标识（无关联活动且非推荐处方）" +
     *  "1.推荐-修改（无关联活动且推荐处方有修改）" +
     *  "2.推荐-无修改（无关联活动且推荐处方无修改）" +
     *  "3.临观-治疗中（有关联活动且临观状态为治疗中）" +
     *  "4.需要根据治疗状态(cureStatus)和结算状态(accountStatus
     *  "临观-有效(cureStatus=5)/无效(cureStatus=4)/失访(cureStatus=3)/治愈(cureStatus=2)" +
     *  "结算状态: 待结算(accountStatus=0,1)/不结算(accountStatus=2)/确认结算(accountStatus=3,4)" +
     *  "举例：cureStatus=5,accountStatus=1时，展示：临观-有效-待结算 特殊情况两个状态都是0的时候 只展示临观标识")
     */
    @ApiModelProperty(value = "临观标志描述，客户端直接展示即可")
    private String activityFlagDesc;

    @ApiModelProperty(value = "治疗状态: 0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer cureStatus;

    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算")
    private Integer accountStatus;

    @ApiModelProperty(value = "处方来源：1推荐方 2常用方 4新建处方")
    private Integer prescriptionSource;

    @ApiModelProperty(value = "处方是否修改: 0否 1是")
    private Integer modify;

}
