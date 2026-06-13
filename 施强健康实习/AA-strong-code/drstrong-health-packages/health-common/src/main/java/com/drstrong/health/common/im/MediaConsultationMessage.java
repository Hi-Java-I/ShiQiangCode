package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 图文咨询发生的消息体
 * MEDIA_CONSULTATION(50020, "custom", "图文咨询")
 */
@Data
@Accessors(chain = true)
public class MediaConsultationMessage implements ImMessage, Serializable {

    public static final String DEFAULT_CARD_NAME = "图文咨询";

    @ApiModelProperty("卡片名称")
    private String cardName = DEFAULT_CARD_NAME;

    @ApiModelProperty("问诊ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long cureConsultId;

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("所属患者账号ID")
    private Long patientId;

    @ApiModelProperty("所属医生账号ID")
    private Long doctorId;

    @ApiModelProperty("所属患者账号ucID")
    private Long ucPatientId;

    @ApiModelProperty("所属医生账号ucID")
    private Long ucDoctorId;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人姓名")
    private String patientProfileName;

    @ApiModelProperty("性别：0-女 1-男 2-未知")
    private Integer gender;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("关系：0-本人 1-父亲 2-母亲 3-爱人 4-子女 5-亲戚朋友 6-其他 com.drstrong.health.common.enums.PatientProfileRelationTypeEnum")
    private Integer relation;

}
