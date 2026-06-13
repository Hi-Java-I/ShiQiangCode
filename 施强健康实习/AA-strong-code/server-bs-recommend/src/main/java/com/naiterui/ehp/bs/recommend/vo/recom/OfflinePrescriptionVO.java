package com.naiterui.ehp.bs.recommend.vo.recom;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.recommend.vo.MedicationPlanVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @ClassName: OfflineRecomVO
 * @Author:fant
 * @Description: 线下处方对象
 * @Date:Create in 11:33 2022/6/14
 * @version: v1.0
 */
@Data
@ApiModel("线下处方信息")
public class OfflinePrescriptionVO implements Serializable {
    private static final long serialVersionUID = 972316970490932212L;

    @ApiModelProperty(value = "线下处方id")
    private Long id;

    @ApiModelProperty(value = "处方编号 ")
    private String serialNumber;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("患者老id")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "医生id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /**
     * 用药周期
     */
    @ApiModelProperty(value = "用药周期", required = true)
    private Integer medicineCycle;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    @ApiModelProperty(value = "创建人姓名")
    private String createdName;

    @ApiModelProperty(value = "用户角色类型 1-患者 2-医生 3-销售 4-医生助手")
    private Integer uploadType;

    @ApiModelProperty(value = "就诊诊断")
    private List<String> diagnosisList;

    @ApiModelProperty(value = "治疗状态: 0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer cureStatus;

    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算")
    private Integer accountStatus;

    @ApiModelProperty(value = "随访计划id")
    private Long daPlanId;

    @ApiModelProperty(value = "随访计划ids")
    private List<Long> followupPlanIds;

    @ApiModelProperty(value = "是否临观(0:否，1:是)")
    private Integer activityFlag;

    @ApiModelProperty(value = "处方购买时间")
    private Date purchaseTime;

    @ApiModelProperty(value = "处方开具时间")
    private Date presSendTime;

    @ApiModelProperty(value = "判定结算时间")
    private Date assertAccountTime;

    @ApiModelProperty(value = "临观活动名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "处方药品")
    private List<MedicationPlanVO.OfflineMedicine> offlineMedicineList;

    /**
     * 各个角色权限 1表示此角色有权限 0表示无权限
     *
     * 患者上传全部为 1
     * 医生上传（上传、线下观察） doctor 固定为 1，patient、assistant、DoctorAssistant可自定义
     * 销售上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 销售建档 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 固定为 0
     * 医助上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 辅助账号上传 doctor固定为 1，DoctorAssistant为1，assistant、patient、可自定义
     */
    private Integer doctorPermission;
    private Integer patientPermission;
    private Integer assistPermission;
    private Integer doctorAssistantPermission;
    private Integer doctorHelperPermission;


    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    @ApiModelProperty(value = "治疗判定时间")
    private Date assertCureTime;

    @ApiModelProperty(value = "判定人-健管姓名")
    private String assertCureName;

    @ApiModelProperty(value = "用药计划id，与新疗效跟踪关联")
    private Long medicationScheduleId;

    @ApiModelProperty(value = "是否新疗效跟踪")
    private Boolean ifNew;
}
