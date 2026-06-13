package com.drstrong.health.common.im;


import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 问诊预约
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ConsultReservationInfoMessage implements ImMessage {

    @ApiModelProperty(value = "卡片title")
    private String title;

    @ApiModelProperty(value = "子标题")
    private String subTitle;

    @ApiModelProperty(value = "卡片title")
    private String titleToDoctor;

    @ApiModelProperty(value = "卡片title")
    private String titleToPatient;

    @ApiModelProperty(value = "卡片title")
    private String titleToBd;

    @ApiModelProperty(value = "卡片title")
    private String titleToDoctorAssistant;

    @ApiModelProperty(value = "医生uc_id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者uc_id")
    private Long ucPatientId;

    @ApiModelProperty(value = "问诊ID")
    private Long consultId;

    @ApiModelProperty(value = "问诊类型：0图文问诊、1音视频问诊、2电话咨询")
    private Integer consultType;

    @ApiModelProperty(value = "咨询预约信息ID")
    private Long consultReservationInfoId;

    @ApiModelProperty(value = "就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty(value = "就诊人姓名")
    private String patientName;

    @ApiModelProperty(value = "就诊人性别")
    private String patientGender;

    @ApiModelProperty(value = "就诊人年龄")
    private String patientAge;

    @ApiModelProperty(value = "确认通话/视频时间")
    private String confirmTime;

    @ApiModelProperty(value = "确认状态(0:未确认 1:已确认)")
    private Integer confirmStatus;

    @ApiModelProperty(value = "显示确认时间")
    private String showConfirmTime;

    @ApiModelProperty(value = "期望开始时间")
    private String expectedStartTime;

    @ApiModelProperty(value = "期望结束时间")
    private String expectedEndTime;

    @ApiModelProperty(value = "咨询事件类型")
    private Integer eventType;

    @ApiModelProperty(value = "咨询事件描述")
    private String eventTypeDesc;

    @ApiModelProperty(value = "发送人ID")
    private String fromUerId;

    @ApiModelProperty(value = "发送人类型")
    private Integer fromUserType;

    @ApiModelProperty(value = "确认记录ID")
    private Long confirmRecordId;

    @ApiModelProperty(value = "实际开始时间")
    private String realStartTime;


}
