package com.naiterui.ehp.bs.recommend.vo.prescription.offline;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.activity.ActivityInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 医助端线下临观处方详情
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class PresOfflineDetailDalVO {

    /**
     * 线下处方id
     */
    @ApiModelProperty(value = "线下处方id",required = true)
    private Long prescriptionId;

    @ApiModelProperty(value = "就诊人id", required = true)
    private Long patientProfileId;

    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    /**
     * 线下处方笺编号
     */
    @ApiModelProperty(value = "线下处方笺编号",required = true)
    private String serialNumber;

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
     * 关联随访计划id
     */
    @ApiModelProperty(value = "关联随访计划id",required = true)
    private Long followUpPlanId;

    @ApiModelProperty(value = "随访计划ids")
    private List<Long> followupPlanIds;

    /**
     * 用药周期
     */
    @ApiModelProperty(value = "用药周期",required = true)
    private Integer medicineCycle;

    /**
     * 购药时间
     */
    @ApiModelProperty(value = "购药时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date purchaseTime;

    /**
     * 提交时间
     */
    @ApiModelProperty(value = "提交时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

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

    /**
     * 医助是否修改活动标识(0:否，1:是)
     */
    @ApiModelProperty(value = "医助是否修改活动标识(0:否，1:是)",required = true)
    private Integer daModifyFlag;

    /**
     * 临床诊断id
     */
    /*@ApiModelProperty(value = "临床诊断id",required = true)
    private Long diagnosisId;*/

    /**
     * 临床诊断名称
     */
    @ApiModelProperty(value = "临床诊断名称",required = true)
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
     * 活动信息
     */
    @ApiModelProperty(value = "活动信息",required = true)
    private ActivityInfoVO activityInfoVO;

    /**
     * 当前有效的活动列表信息
     */
    @ApiModelProperty(value = "有效活动列表信息",required = true)
    private List<ActivityTemplateBO> activityTemplateInfos;

    /**
     * 检查单图片列表
     */
    /*@ApiModelProperty(value = "检查单图片列表",required = true)
    private List<String> checklistUrls;*/
    @ApiModelProperty(value = "诊断")
    private List<DiagnosisRecomVO> diagnosisInfoList;

}
