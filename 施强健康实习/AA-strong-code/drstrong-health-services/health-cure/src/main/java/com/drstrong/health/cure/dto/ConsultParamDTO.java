package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@NoArgsConstructor
@Accessors(chain = true)
public class ConsultParamDTO {

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 问诊类型：问诊类型：0图文问诊、1音视频问诊
     */
    private Integer consultType;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    @ApiModelProperty("就诊人id")
    private Long patientProfileId;

    /**
     * 医助用户中心id
     */
    private Long ucDoctorAssistantId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消
     */
    private Integer consultStatus;

    /**
     * 价格，以分为单位
     */
    private Integer consultPrice;

    /**
     * redisKey
     */
    private String consultRedisKey;

    /**
     * 问诊发起人类型：0患者发起、1医生发起、2医助发起
     */
    private Integer creatorType;

    /**
     * 是否免费
     */
    private boolean free;

    /**
     * 是否为医助发起的问诊
     */
    private boolean doctorAssistantStart;

    /**
     * 就医记录id
     */
    private String patientDiseaseId;


    /**
     * 开启问诊后是否发送防疫消息
     */
    private Boolean sendConsultMessage;

    /**
     * 问诊来源
     */
    private Integer consultSource;

    /**
     * 问诊对话次数(-1表示无限次)
     */
    private Long times;

    /**
     * 问诊时长,以分为单位
     */
    private Long duration;

    /**
     * 医生付费配置ID
     */
    private Long freeConfigId;

}
