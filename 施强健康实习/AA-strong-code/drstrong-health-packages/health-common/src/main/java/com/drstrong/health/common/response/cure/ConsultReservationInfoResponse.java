package com.drstrong.health.common.response.cure;


import com.drstrong.health.common.vo.DoctorInfoVO;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("问诊预约单信息 响应值")
public class ConsultReservationInfoResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("会议ID")
    private String roomId;

    @ApiModelProperty("会议状态")
    private String roomStatus;

    @ApiModelProperty("医生账户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty("患者账户中心Id")
    private Long ucPatientId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("患者Id")
    private Long patientId;

    @ApiModelProperty("关联问诊id")
    private String consultId;

    @ApiModelProperty("问诊状态")
    private Integer consultStatus;

    @ApiModelProperty("问诊类型")
    private Integer consultType;

    @ApiModelProperty("确认状态(0:未确认 1:已确认)")
    private Integer confirmStatus;

    @ApiModelProperty("执行状态(0:未进行  1:进行中)")
    private Integer performStatus;

    @ApiModelProperty("就诊人id")
    private Long patientProfileId;

    @ApiModelProperty("就诊人姓名")
    private String patientName;

    @ApiModelProperty("就诊人性别")
    private Integer patientGender;

    @ApiModelProperty("就诊人年龄")
    private Integer patientAge;

    @ApiModelProperty("患者手机")
    private String patientPhone;

    @ApiModelProperty("病情咨询id")
    private Long medicalConditionDescriptionId;

    @ApiModelProperty("剩余毫秒数")
    private Long leftMillisecond;

    @ApiModelProperty("病情咨询内容")
    private String description;

    @ApiModelProperty("病情咨询图片")
    private List<String> checkListImages;

    @ApiModelProperty("通话时间备注")
    private String talkTimeRemark;

    @ApiModelProperty("期望通话开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expectedStartTime;

    @ApiModelProperty("期望通话结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expectedEndTime;

    @ApiModelProperty("确认通话时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date confirmTime;

    @ApiModelProperty("通话时长")
    private Integer callDuration;

    @ApiModelProperty("剩余时长")
    private Integer remainingDuration;

    @ApiModelProperty("确认人角色")
    private Integer confirmerRole;

    @ApiModelProperty("确认人ucId")
    private Long confirmerUcId;

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("医生私聊群ID")
    private String doctorPrivateGroupId;

    @ApiModelProperty("完成情况")
    private Integer completionStatus;

    @ApiModelProperty("补充说明")
    private String additionalNotes;

    @ApiModelProperty("医生信息")
    private DoctorInfoVO doctorInfo;

    @ApiModelProperty("bd和医生通话记录")
    private List<String> bdCallDoctorRecordsText;

    @ApiModelProperty("订单")
    private ConsultOrderInfoResponse consultOrderInfo;

    @ApiModelProperty("通话记录")
    private List<CallDetailRecordVO> callDetailRecords;

    @ApiModelProperty("已确认咨询")
    private List<DateConfirmConsultReservationResponse> confirmedConsults;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    @ApiModelProperty("操作指引")
    private String roomOperationGuideToPatient;

}
