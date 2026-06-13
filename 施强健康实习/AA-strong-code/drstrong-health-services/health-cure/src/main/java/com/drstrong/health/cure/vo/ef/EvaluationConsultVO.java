package com.drstrong.health.cure.vo.ef;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.entity.ef.EfEvaluation;
import com.drstrong.health.cure.enums.EvaluatorTypeEnum;
import com.drstrong.health.cure.vo.old.PatientRemarkNameVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lx
 * @date 2022/4/2 10:33
 */
@Data
@ApiModel
public class EvaluationConsultVO {

    @ApiModelProperty("评价id")
    private Long id;

    @ApiModelProperty("问诊id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long businessId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("老id")
    private Long doctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("患者老id")
    private Long patientId;

    @ApiModelProperty("分值")
    private BigDecimal score;

    @ApiModelProperty("评价状态：0待评价，1已评价")
    private Integer evaluateStatus;

    @ApiModelProperty("所属互联网医院id")
    private Integer agencyId;

    @ApiModelProperty("评价内容")
    private String content;

    @ApiModelProperty("审核状态：0待审核，1审核通过，2审核不通过")
    private Integer auditStatus;

    @ApiModelProperty("审核时间")
    private String auditTime;

    @ApiModelProperty("审核人")
    private Long auditId;

    @ApiModelProperty("是否精选 0 默认 1 精选")
    private Integer chosenStatus;

    @ApiModelProperty("精选人id")
    private Long chosenId;

    @ApiModelProperty("精选时间")
    private String chosenTime;

    @ApiModelProperty("评价人类型 0 系统评价 1 患者  2 医助")
    private Integer evaluatorType;

    @ApiModelProperty("评价人id")
    private Long evaluatorId;

    @ApiModelProperty("评价时间")
    private String evaluateTime;

    @ApiModelProperty("创建时间")
    private String createdAt;

    @ApiModelProperty("改变时间")
    private String changedAt;

    @ApiModelProperty("所属互联网医院")
    private String agencyName;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("评价人姓名")
    private String evaluatorName;

    @ApiModelProperty("头像url")
    private String patientHeadUrl;

    /**
     * 设置患者信息
     */
    public void setPatientInfo(PatientVO patientVO, PatientRemarkNameVO patientRemarkNameVO, Integer role) {
        patientVO = Optional.ofNullable(patientVO).orElse(new PatientVO());
        patientRemarkNameVO = Optional.ofNullable(patientRemarkNameVO).orElse(new PatientRemarkNameVO());

        this.setPatientHeadUrl(patientVO.getHeadUrl());
        this.setPatientId(patientVO.getId());

        if(Objects.isNull(role)){
            role = UserUtil.getRole();
        }

        //患者端患者姓名需要部分隐藏
        if (AccountTypeEnum.isPatient(role)) {
            if (CharSequenceUtil.isNotEmpty(patientVO.getName())) {
                this.setPatientName(EvaluatorTypeEnum.transformNoSensitiveName(patientVO.getName()));
            } else {
                this.setPatientName(EvaluatorTypeEnum.transformNoSensitiveId(String.valueOf(ucPatientId)));
            }
        } else {
            //医生端和销售端患者姓名处理
            if (CharSequenceUtil.isNotEmpty(patientVO.getName())) {
                this.setPatientName(patientVO.getName());
            } else if (CharSequenceUtil.isNotEmpty(patientRemarkNameVO.getRemarkName()) && AccountTypeEnum.isAssistant(role)) {
                //销售端有备注名
                this.setPatientName(patientRemarkNameVO.getRemarkName());
            } else if (CharSequenceUtil.isNotEmpty(patientVO.getNickName())) {
                this.setPatientName(patientVO.getNickName());
            } else {
                this.setPatientName(new StringBuilder(EvaluatorTypeEnum.PATIENT.getDes()).append(StrPool.C_UNDERLINE).append(ucPatientId).toString());
            }
        }
    }

    /**
     * 处理时间，未进行的默认时间处理为null
     */
    public void dealCmsTime(EfEvaluation record) {
        if (record != null) {
            this.setAuditTime(Objects.equals(YesNoEnum.NO.getValue(), auditStatus) ? null : DateUtil.formatDateTime(record.getAuditTime()));
            this.setEvaluateTime(Objects.equals(YesNoEnum.NO.getValue(), evaluateStatus) ? null : DateUtil.formatDateTime(record.getEvaluateTime()));
            this.setChosenTime(Objects.equals(YesNoEnum.NO.getValue(), chosenStatus) ? null : DateUtil.formatDateTime(record.getChosenTime()));
        }
    }

    public void dealClientTime(EfEvaluation record, Integer role) {
        if(Objects.isNull(role)){
            role = UserUtil.getRole();
        }
        if (record != null) {
            this.dealCmsTime(record);
            final Date originalEvaluateTime = record.getEvaluateTime();
            if (AccountTypeEnum.isDoctor(role) && originalEvaluateTime != null) {
                this.setEvaluateTime(DateUtil.format(originalEvaluateTime, "yyyy/MM/dd HH:mm"));
            }
        }
    }

    /**
     * 设置医生信息
     */
    public void setDoctorInfo(DoctorVO doctorInfo) {
        Ensure.that(doctorInfo).isNotNull().orThrowBusinessException("非法医生id");
        this.setDoctorId(doctorInfo.getId());
    }
}
