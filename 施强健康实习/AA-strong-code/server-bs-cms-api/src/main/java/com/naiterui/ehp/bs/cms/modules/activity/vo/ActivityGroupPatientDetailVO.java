package com.naiterui.ehp.bs.cms.modules.activity.vo;

import com.drstrong.health.common.vo.checklist.ChecklistSimpleVO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanFlowVO;
import com.drstrong.health.followup.remote.domain.vo.SurveySendDaVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
public class ActivityGroupPatientDetailVO {

    @ApiModelProperty(value = "临观组详情id")
    private Long activityGroupPatientDetailId;

    @ApiModelProperty(value = "入组符合：0-已入组，1-未符合入组，2-待判定")
    private Integer effective;

    @ApiModelProperty(value = "病例状态：0-有效  1-无效  2-待判定")
    private Integer caseStatus;

    @ApiModelProperty(value = "患者在组状态：0-正常，1-到期退组，2-医生移除组，3-下架退组，4-发起售后退组，5-医助移除组，6-运营人员移除组")
    private Integer groupStatus;

    @ApiModelProperty(value = "入组时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date joinGroupTime;

    @ApiModelProperty(value = "退组时间",required = false)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date quitGroupTime;

    @ApiModelProperty(value = "线上：处方购买时间-线下：上传时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date prescriptionPurchaseTime;

    @ApiModelProperty(value = "推荐处方模板id")
    private Long prescriptionRecomId;

    @ApiModelProperty(value = "推荐处方模板名称")
    private String prescriptionRecomName;

    @ApiModelProperty(value = "临观活动ID")
    private Long activityTemplateId;

    @ApiModelProperty(value = "患者性别: 性别  0女1男")
    private Integer gender;

    /**
     * 随访计划id
     */
    @ApiModelProperty(value = "随访计划id",required = true)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long followupPlanId;

    /**
     * 活动模板名称
     */
    @ApiModelProperty(value = "活动模板名称")
    private String activityTemplateName;

    /**
     * 处方id 根据activity_type区分线上线下
     */
    @ApiModelProperty(value = "处方id 根据activity_type区分线上线下",required = true)
    private Long prescriptionId;

    /**
     * 处方类型：0：线上  1：线下
     */
    @ApiModelProperty(value = "处方类型：0：线上  1：线下",required = true)
    private Integer prescriptionType;

    /**
     * 处方笺编号
     */
    @ApiModelProperty(value = "处方笺编号",required = true)
    private String serialNumber;

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    @ApiModelProperty(value = "医生用户中心id",required = true)
    private Long ucDoctorId;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id",required = true)
    private Long patientId;

    /**
     * 患者用户中心id
     */
    @ApiModelProperty(value = "患者用户中心id",required = true)
    private Long ucPatientId;

    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名",required = true)
    private String doctorName;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名",required = true)
    private String patientName;

    /**
     * 用药周期
     */
    @ApiModelProperty(value = "用药周期",required = true)
    private Integer medicationCycle;

    /**
     * 互联网医院类型 0：无  1：海南  2：桐庐
     */
    @ApiModelProperty(value = "互联网医院类型 0：无  1：海南  2：桐庐",required = true)
    private Integer agencyId;

    /**
     * 计划状态 0：未开始 1：进行中 2：已结束  3: 已取消
     */
    @ApiModelProperty(value = "计划状态 0：未开始 1：进行中 2：已结束  3: 已取消",required = true)
    private Integer planStatus;

    /**
     * 计划开始时间
     */
    @ApiModelProperty(value = "计划开始时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    /*@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")*/
    private Date beginTime;

    /**
     * 计划结束时间
     */
    @ApiModelProperty(value = "计划结束时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date endTime;

    /**
     * 随访计划流程列表
     */
    @ApiModelProperty(value = "随访计划流程列表",required = true)
    private List<FollowUpPlanFlowVO> followUpPlanFlows;

    /**
     * 关联量表信息
     */
    @ApiModelProperty(value = "关联量表信息",required = true)
    private List<SurveySendDaVO> surveySendDaVos;

    /**
     * 关联检查单信息
     */
    @ApiModelProperty(value = "关联检查单信息",required = true)
    private List<ChecklistSimpleVO> checklistInfos;

    /**
     * 关联处方列表
     */
    @ApiModelProperty(value = "关联处方列表",required = true)
    private List<String> relevancyPrescriptions;

    /**
     * 是否临观(0:否，1:是)
     */
    @ApiModelProperty(value = "临观标识")
    private Integer activityFlag;

    /**
     * 临观随访标识 0 无  2 临观随访
     */
    @ApiModelProperty(value = "临观随访标识")
    private Integer activityPlanFlag;

}
