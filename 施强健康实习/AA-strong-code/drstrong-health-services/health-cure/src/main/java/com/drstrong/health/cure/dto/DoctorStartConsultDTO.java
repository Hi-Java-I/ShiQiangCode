package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorStartConsultDTO {

    private String groupId;

    /**
     * 问诊类型：问诊类型：0图文问诊、1音视频问诊
     */
    private Integer consultType;

    /**
     * 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊
     */
    private Integer consultStatus;

    /**
     * 发起人类型：0患者发起、1医生发起, -1系统发起
     */
    private Integer creatorType;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 开始时间（付费从支付成功算起；免费和创建时间相同）
     */
    private Date startTime;

    /**
     * 价格，以分为单位
     */
    private Integer price;

    /**
     * 问诊来源：0：在线问诊  1：预约挂号  6：医生主动续方 7：患者申请续方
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

    @ApiModelProperty("就诊人id")
    private Long patientProfileId;
}
