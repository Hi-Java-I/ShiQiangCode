package cn.strong.letao.work.order.model.request.base;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 施强健康扩展字段 json
 */
@Data
public class HealthExtraInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("事件请求唯一id")
    private Long requestId;
    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;
    @ApiModelProperty("患者ID")
    private Long patientId;
    @ApiModelProperty("患者姓名")
    private String ucPatientName;
    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("医生姓名")
    private String ucDoctorName;
    @ApiModelProperty("BD用户ID")
    private Long ucBDId;
    @ApiModelProperty("BD姓名")
    private String ucBDName;
    @ApiModelProperty("工单受理者ID")
    private Long acceptorId;
    @ApiModelProperty("工单受理者姓名")
    private String acceptorName;
    @ApiModelProperty("工单触发时主体角色的头像")
    private String icon;
    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;
    @ApiModelProperty("患者私聊群组id")
    private String assistantPatientGroupId;
    @ApiModelProperty("医生私聊群组id")
    private String assistantDoctorGroupId;
    @ApiModelProperty("转交标识：0-未转交，1-转交")
    private Integer transferFlag=0;
    @ApiModelProperty("随访计划id列表--废弃")
    private List<Long> follUpPlanIds;
    @ApiModelProperty("随访计划id")
    private Long follUpPlanId;
    @ApiModelProperty("处方id")
    private Long prescriptionId ;
    @ApiModelProperty("处方类型:   0:线上处方，1:线下处方")
    private Integer prescriptionType;
    @ApiModelProperty("提醒人")
    private String reminder;
    @ApiModelProperty("提醒人类型 施强健康自定义")
    private Integer reminderType;
    @ApiModelProperty("处方编号")
    private String serialNumber;

    @ApiModelProperty("父处方编号,就是治疗方案编号")
    private String parentInstanceSn;

    @ApiModelProperty("erp编号")
    private String erpSn;
    @ApiModelProperty("工单任务")
    private String workOrderTask;
    @ApiModelProperty("预约编号")
    private String orderNumber;
    @ApiModelProperty("用药结束时间")
    private Date medicationEndTime;
    @ApiModelProperty("售后单编号")
    private String afterSaleNumber;
    @ApiModelProperty("处理中失效 0:否 1:是")
    private Integer isDoingInvalid=0;
    @ApiModelProperty("问诊id")
    private  Long consultId;
    @ApiModelProperty("是否免费：0是、1否")
    private Integer freeType;
    @ApiModelProperty("导诊咨询群id")
    private String guideConsultGroupId;
    @ApiModelProperty("工单是否有效 0:无效 1:有效")
    private Integer isValid;
    @ApiModelProperty("疗效跟踪第N次")
    private Integer followingTimes;
    @ApiModelProperty("生成反馈第N次")
    private Integer feedbackNumber;

    @ApiModelProperty("随访流程ID")
    private Long followUpPlanFlowId;
    @ApiModelProperty("续方申请ID")
    private Long medicationRequireId;
    @ApiModelProperty("续方工单操作类型")
    private Integer renewalOperateType;
    @ApiModelProperty("是否沟通:0未沟通 1沟通")
    private Integer isCommunicate=0;
    @ApiModelProperty("1.BD点击取消续方申请 2.医生同意/拒绝该续方申请")
    private Integer completeType;
    @ApiModelProperty("签收日期 yyyy-MM-dd")
    private Date signForDate;

    @ApiModelProperty("用药周期id")
    private String patientMedicationScheduleId;

    @ApiModelProperty("预约单ID")
    private Long cureReserveId;

    @ApiModelProperty("预约就诊时间")
    private LocalDateTime cureReserveDate;

    @ApiModelProperty("完成方式")
    private Integer completeWay;

    @ApiModelProperty("工单分配标签：1-未处理；2-未处理未完成；3-已处理未完成；")
    private Integer allocateTag;

    @ApiModelProperty("首次处理时间")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime firstDealTime;

    @ApiModelProperty("门诊病历id")
    private String patientDiseaseId;

    @ApiModelProperty("推荐处方id")
    private Long prescriptionRecomId;

    @ApiModelProperty("推荐处方编号")
    private String prescriptionRecomSn;

    @ApiModelProperty("订单编号/处方编号")
    private String orderSn;

    @ApiModelProperty("父级工单ID")
    private Long parentWorkOrderId;

    @ApiModelProperty("复诊提醒子任务")
    private List<SubWorkOrder> subWorkOrder;

    @ApiModelProperty("疗效反馈/跟踪卡片id")
    private Long followUpPlanCardId;
    @ApiModelProperty("聊天提示")
    private String chatTips;

    @ApiModelProperty("患者随访计划详情表id")
    private Long followupPlanDetailId;
    
    @ApiModelProperty("主表patient_followup_plan 的 ID")
    private Long patientPlanId;

    @ApiModelProperty("随访计划ID")
    private Long followupPlanId;

    @ApiModelProperty("患者住院信息ID")
    private Long patientInpInfoId;

    @ApiModelProperty("随访执行阶段  排序")
    private Integer followupSequence;

    @ApiModelProperty("机构信息id")
    private Long orgId;

    @ApiModelProperty("聊天小结id")
    private String chatSummaryId;

    @ApiModelProperty("咨询类型")
    private Integer consultType;
}
