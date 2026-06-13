package com.drstrong.health.common.vo.workBench;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScanCodePatientInfoVO {

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者UC ID")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("0-新患者，1-老患者")
    private Integer isNew;

    @ApiModelProperty("奖励状态：0-未奖励，1-无奖励，2-首次奖励，3-非首次奖励")
    private Integer rewardState;

    @ApiModelProperty("扫码时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date scanTime;

    @ApiModelProperty("生效时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date validTime;

    @ApiModelProperty("失效时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date invalidTime;

    @ApiModelProperty("原因，0-系统判定，1-健管判定，2-未加入全病程服务")
    @Deprecated
    private Integer reason;

    @ApiModelProperty("审核结果：0-未生效，1-有效，2-无效")
    private Integer auditEffectiveResult;

    @ApiModelProperty("扫码ID")
    private Long scanId;

    @ApiModelProperty("'判定原因类型：0:未关联,\n" +
            "1:已关联待判定,\n" +
            "2:同周期已有关联,\n" +
            "3:三要素齐全,\n" +
            "4:同周期有已关联且已判定,\n" +
            "5:开方,\n" +
            "6:无需复诊,\n" +
            "7:新周期开始未确认复诊日期'")
    private Integer determineReasonType;

    @ApiModelProperty("扫码判定原因")
    private String scanCodeDetermineCause;

    @ApiModelProperty("全病程开始时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date cycleStartTime;
}
