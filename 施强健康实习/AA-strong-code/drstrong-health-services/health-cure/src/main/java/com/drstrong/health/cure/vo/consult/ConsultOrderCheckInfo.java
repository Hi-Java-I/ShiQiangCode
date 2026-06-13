package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @description ConsultOrderCheckInfo
 * @author huangpeng
 * @since 2025/11/6
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class ConsultOrderCheckInfo {

    @ApiModelProperty("订单支付状态：0待支付、1支付成功、2支付失败、3取消支付")
    private Integer payStatus;

    @ApiModelProperty("问诊订单编号")
    private String orderSn;

    @ApiModelProperty("问诊ID")
    private String consultId;

    @ApiModelProperty("问诊类型: 0图文问诊、1音视频问诊")
    private Integer consultType;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("群聊ID")
    private String groupId;

    @ApiModelProperty("待支付订单倒计时")
    private Long leftMillisecond;

    @ApiModelProperty("医生用户姓名")
    private String doctorName;

    @ApiModelProperty("医生用户头像")
    private String doctorHeadUrl;

    @ApiModelProperty("配置ID")
    private Long freeConfigId;

    @ApiModelProperty("订单价格是否变更")
    private Boolean priceChangeFlag = Boolean.FALSE;

    @ApiModelProperty("医生配置的咨询价格(分)")
    private Long configCharge;

    @ApiModelProperty("最新医生配置的咨询次数")
    private Long configTimes;

    @ApiModelProperty("最新医生配置的咨询时长(分)")
    private Long configDuration;

    @ApiModelProperty("医生配置的咨询价格(分)")
    private Long newConfigCharge;

    @ApiModelProperty("最新医生配置的咨询次数")
    private Long newConfigTimes;

    @ApiModelProperty("最新医生配置的咨询时长(分)")
    private Long newConfigDuration;
}
