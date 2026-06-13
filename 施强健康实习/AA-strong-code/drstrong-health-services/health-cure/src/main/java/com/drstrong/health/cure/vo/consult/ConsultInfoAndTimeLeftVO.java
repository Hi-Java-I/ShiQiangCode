package com.drstrong.health.cure.vo.consult;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class ConsultInfoAndTimeLeftVO {

    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("发起人类型：0患者发起、1医生发起")
    private Integer creatorType;

    @ApiModelProperty("问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊")
    private Integer consultStatus;

    @ApiModelProperty("问诊类型：0图文问诊、1音视频问诊")
    private Integer consultType;

    @ApiModelProperty(value = "群组id")
    private String groupId;

    @ApiModelProperty("图文咨询费ID")
    private Long consultFeeConfigId;

    @ApiModelProperty(notes = "价格，单位分")
    private Integer price;

    @ApiModelProperty("剩余毫秒数")
    private Long leftMillisecond;

    @ApiModelProperty("有效时间")
    private Integer effectiveHours;
    @ApiModelProperty("是否免费")
    private Integer free;
    @ApiModelProperty("当前价格（分）")
    private Integer currentPrice;

    @ApiModelProperty("剩余次数(-1表示无限次)")
    private Integer remainTimes;

    @ApiModelProperty(value = "原始次数(-1表示无限次)")
    private Integer originalTimes;

    @ApiModelProperty("是否存在未支付订单")
    private Boolean hasNoPayOrder;

    @ApiModelProperty("未支付订单编号")
    private String noPayOrderSn;

    @ApiModelProperty("图文咨询费ID")
    private Long newestConsultFeeConfigId;
    @ApiModelProperty("就诊人相关信息")
    private PatientProfileCommonVO patientProfileCommonVO;

}
