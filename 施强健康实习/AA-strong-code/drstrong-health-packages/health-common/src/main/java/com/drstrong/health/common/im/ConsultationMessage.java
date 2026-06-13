package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 问诊咨询消息体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ConsultationMessage implements ImMessage {

    @ApiModelProperty(value = "医生uc_id")
    private String ucDoctorId;

    @ApiModelProperty(value = "患者uc_id")
    private String ucPatientId;

    @ApiModelProperty(value = "价格，元")
    private String price;

    @ApiModelProperty(value = "医生消息内容")
    private String toDoctor;

    @ApiModelProperty(value = "患者消息内容")
    private String toPatient;

    @ApiModelProperty(value = "医助消息内容")
    private String toBd;

    @ApiModelProperty(value = "健管消息内容")
    private String toDa;

    @ApiModelProperty(value = "问诊id")
    private String consultId;

    @ApiModelProperty(value = "条数")
    private String giftTimes;

    @ApiModelProperty(value = "时间")
    private String giftDuration;

    @ApiModelProperty(value = "标记文本")
    private String markText;

}
