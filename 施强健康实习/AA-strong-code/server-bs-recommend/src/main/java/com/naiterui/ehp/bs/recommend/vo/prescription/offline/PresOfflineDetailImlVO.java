package com.naiterui.ehp.bs.recommend.vo.prescription.offline;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * IM页 线下处方观察详情
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class PresOfflineDetailImlVO {

    /**
     * 线下处方id
     */
    @ApiModelProperty(value = "线下处方id",required = true)
    private Long prescriptionId;

    /**
     * 当前活动id
     */
    @ApiModelProperty(value = "当前活动id",required = true)
    private Long activityTemplateId;

    /**
     * 当前活动名称
     */
    @ApiModelProperty(value = "当前活动名称",required = true)
    private String activityTemplateName;

    /**
     * 当前活动是否被医助修改过
     */
    @ApiModelProperty(value = "当前活动是否被医助修改过",required = true)
    private boolean modifiedFlag;

    /**
     * 用药周期
     */
    @ApiModelProperty(value = "用药周期",required = true)
    private Integer medicineCycle;

    /**
     * 购药时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "购药时间",required = true)
    private Date purchaseTime;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id",required = true)
    private Long patientId;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名",required = true)
    private String patientName;

    /**
     * 患者手机号
     */
    @ApiModelProperty(value = "患者手机号",required = true)
    private String patientPhone;

 /*   *//**
     * 临床诊断id
     *//*
    @ApiModelProperty(value = "临床诊断id",required = true)
    private Long diagnosisId;*/

    /**
     * 临床诊断名称
     */
    @ApiModelProperty(value = "临床诊断名称列表",required = true)
    private List<String> diagnosisNames;

    /**
     * 处方药品spuId列表
     */
    @ApiModelProperty(value = "处方药品spuId列表",required = true)
    private List<String> spuNames;

    /**
     * 处方图片列表
     */
    @ApiModelProperty(value = "处方图片列表",required = true)
    private List<String> prescriptionPicUrls;

    /**
     * 检查单图片列表
     */
    @ApiModelProperty(value = "检查单图片列表",required = true)
    private List<String> checklistUrls;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisRecomVO> diagnosisInfoList;
}
