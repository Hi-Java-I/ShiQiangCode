package com.naiterui.ehp.bs.recommend.bean;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 中医推荐用药
 */
@Data
@Builder
public class RecommandDrugChinese implements Serializable {
    private static final long serialVersionUID = 7305760054193657424L;

    @ApiModelProperty(value = "复诊预约ID")
    private Long reserveId;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "预约状态 0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方 5 待患者确认")
    private Integer reserveState;

    @ApiModelProperty(value = "医生确认结果：0-未确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer doctorConfirmType;

    @ApiModelProperty(value = "患者确认结果：0-未确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer patientConfirmType;

    @ApiModelProperty(value = "复诊日期")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;

    @ApiModelProperty(value = "复诊日期 字符串 格式 yyyy-MM-dd")
    private String reserveDateStr;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "患者是否购买标识 0-未购买 1-已购买")
    private Integer buyFlag = 0;

    /**
     * 推荐用药的标识
     */
    private Long recommandId;

    /**
     * 求药标识
     */
    private Long requireId;

    /**
     * 推荐用药状态0：默认（不需要审核）,1：审核中,2：审核通过,3：审核不通过
     */
    private Integer recommandStatus;

    /**
     * 是否显示阳光化费用：<code>isPublic</code>
     * 0：否；1：是
     */
    private Integer showPublicFee = 0;

    /**
     * 推荐用药的明细
     */
    private String items;
    @ApiModelProperty(value = "小计")
    private String summation;
    @ApiModelProperty(value = "用法用量")
    private String usage;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;
    @ApiModelProperty(value = "合计")
    private String prescriptionAmount;

    /**
     * 无效标识(0 正常 1 处方作废、2 病历作废、3 处方和病历作废)
     */
    private Integer invalid;

    /**
     * 审核描述
     */
    private String auditDesc;

    /**
     * 中医诊断
     */
    private String diagnosis;

    /**
     * 西医诊断
     */
    private String westernDiagnosis;

    /**
     * 关联处方名
     */
    private String relationPrescriptionName;

    /**
     * 处方业务类型 1:协定方 2:常用方 4:推荐处方
     */
    private Integer prescriptionBusinessType;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 患者性别
     */
    private Integer patientGender;

    /**
     * 患者年龄
     */
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    private String patientAgeUnit;

    /**
     * 中药默认图片
     */
    private String chineseDefaultImage;
}
