package com.naiterui.ehp.bs.recommend.controller.v2.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@ApiModel(value = "RecomActivityInfoVO", description = "处方临观信息 VO")
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecomActivityInfoVO {
    @ApiModelProperty(value = "处方id")
    private Long recomId;

    @ApiModelProperty("处方编号")
    private String serialNumber;

    @ApiModelProperty(value = "处方来源：1推荐方 2常用方 4新建处方")
    private Integer prescriptionSource;

    @ApiModelProperty(value = "处方是否修改: 0否 1是")
    private Integer modify;

    @ApiModelProperty(value = "临观活动记录id")
    private Long activityRecordId;

    @ApiModelProperty(value = "治疗状态: 0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer cureStatus;

    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算")
    private Integer accountStatus;

    @ApiModelProperty(value = "是否临观: 0否 1是")
    private Integer activityFlag;
    /**
     * 临观活动标志描述
     * "0.无标识（无关联活动且非推荐处方）" +
     * "1.推荐-修改（无关联活动且推荐处方有修改）" +
     * "2.推荐-无修改（无关联活动且推荐处方无修改）" +
     * "3.临观-治疗中（有关联活动且临观状态为治疗中）" +
     * "4.需要根据治疗状态(cureStatus)和结算状态(accountStatus)判断展示：" +
     * "临观-有效(cureStatus=5)/无效(cureStatus=4)/失访(cureStatus=3)/治愈(cureStatus=2)" +
     * "结算状态: 待结算(accountStatus=0,1)/不结算(accountStatus=2)/确认结算(accountStatus=3,4)" +
     * "特殊情况两个状态都是0的时候 只展示临观标识" +
     * "举例：cureStatus=5,accountStatus=1时，展示：临观-有效-待结算 "
     */
    private String activityFlagDesc;
}
