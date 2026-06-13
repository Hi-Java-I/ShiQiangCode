package com.drstrong.health.assistant.model.response;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@ApiModel("示例请求实体类")
public class LeTaoWorkOrderVO implements Serializable {

    @ApiModelProperty("工单id")
    private String workOrderId;

    @ApiModelProperty("工单标题")
    private String title;

    @ApiModelProperty("工单任务")
    private String workOrderTask;

    @ApiModelProperty("工单状态")
    private Integer workOrderStatus;

    @ApiModelProperty("工单状态描述")
    private String workOrderStatusDesc;

    @ApiModelProperty("工单子状态")
    private Integer workOrderSubStatus;

    @ApiModelProperty("工单子状态描述")
    private String workOrderSubStatusDesc;

    @ApiModelProperty("工单状态标签")
    private Integer stateTag;

    @ApiModelProperty("工单状态标签描述")
    private String stateTagDesc;

    @ApiModelProperty("工单创建时间")
    private Date createdAt;

    @ApiModelProperty("工单过期时间")
    private Date timeoutAt;

    @ApiModelProperty("提醒人")
    private String reminder;

    @ApiModelProperty("待提醒人类型：0：患者，1：医生")
    private Integer remindedType;

    @ApiModelProperty("用户中心医生id")
    private Long ucDoctorId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("用户中心医生名")
    private String ucDoctorName;

    @ApiModelProperty("用户中心患者id")
    private Long ucPatientId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("用户中心患者名")
    private String ucPatientName;

    @ApiModelProperty("转交标识：0-未转交，1-转交")
    private Integer transferFlag;

    @ApiModelProperty("转交状态描述")
    private String transferFlagDesc;

    @ApiModelProperty("转交id")
    private Long transferId;

    @ApiModelProperty("优先级")
    private Integer priority;

    @ApiModelProperty("工单类型")
    private Integer businessType;

    @ApiModelProperty("工单类型描述")
    private String businessTypeDesc;

    @ApiModelProperty("分配时间")
    private Date startTime;

    @ApiModelProperty("处理时间")
    private Date dealTime;

    @ApiModelProperty("完成时间")
    private Date completeTime;

    @ApiModelProperty("是否临观")
    private Integer activityFlag;

    @ApiModelProperty("处方编号")
    private String serialNumber;

    @ApiModelProperty("父处方编号,就是治疗方案编号")
    private String prescriptionSn;

    private Integer recomType;
    private Long recomId;

    private Long prescriptionRecomId;

    @ApiModelProperty("预约单编号")
    private String reserveSn;

    @ApiModelProperty("随访id")
    private Long follUpPlanId;

    @ApiModelProperty("群聊id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊群id")
    private String assistantPatientGroupId;

    @ApiModelProperty("导诊群id")
    private String guideConsultGroupId;

    @ApiModelProperty("医生私聊群组id")
    private String assistantDoctorGroupId;

    @ApiModelProperty("所属人")
    private String belongErpSn;

    @ApiModelProperty("所属人名字")
    private String acceptorName;

    @ApiModelProperty("处理中失效 0:否 1:是")
    private Integer isDoingInvalid;

    @ApiModelProperty("工单是否有效 0:无效 1:有效")
    private Integer isValid;

    @ApiModelProperty("被分配次数")
    private Integer allocatedNum;

    @ApiModelProperty("复诊跟踪工单 未复诊原因展示文案")
    private String unRevisitReasonStr;

    @ApiModelProperty("首次分配时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date firstStartTime;

    @ApiModelProperty("首次处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date firstDealTime;

    @ApiModelProperty("回滚次数")
    private Long rollbackNumber;

    @ApiModelProperty("完成人")
    private String completeName;

    @ApiModelProperty("业务编码")
    private String bussinessCode;

    @ApiModelProperty("院内记录标识 true-显示 false-不显示")
    private Boolean insideHospitalFlag;

    @ApiModelProperty("随访计划展示页标识 true-随访计划 false-患者档案")
    private Boolean followUpOrderFlag;

    @ApiModelProperty("患者随访id")
    private Long patientPlanId;

    @ApiModelProperty("患者随访阶段id")
    private Long patientPlanDetailId;

    @ApiModelProperty("医院名称")
    private String hospitalFollowName = "杭州桐庐施强互联网医院";

    @ApiModelProperty("医院图片")
    private String hospitalFollowUrl = "https://file.drstrong.cn/frontend/hospital-zj/strong.png";

    @ApiModelProperty("机构信息id")
    private Long orgId;

    @ApiModelProperty("随访计划ID")
    private Long followupPlanId;

    @ApiModelProperty("问诊id")
    private String consultId;

    @ApiModelProperty("问诊类型")
    private Integer consultType;

    public Date getTimeoutAt() {
        if (null != timeoutAt && timeoutAt.before(DateUtil.date())) {
            return timeoutAt;
        } else {
            return null;
        }
    }
}
