package com.drstrong.health.assistant.model.response;

import cn.strong.letao.work.order.model.request.query.UpdateRemarkRecordReq;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
@ApiModel("群聊工单")
public class GroupWorkOrderVO implements Serializable {

    @ApiModelProperty("工单id")
    private String workOrderId;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;

    @ApiModelProperty("工单业务类型描述")
    private String workBusinessTypeDesc;

    @ApiModelProperty("工单创建时间")
    private Date createAt;

    @ApiModelProperty("转交：0-未转交，1-转交")
    private Integer transferFlag;

    @ApiModelProperty("工单状态")
    private Integer workOrderStatus;

    @ApiModelProperty("工单标题")
    private String title;

    @ApiModelProperty("处理人姓名")
    private String handler;

    @ApiModelProperty("处理人类型")
    private Integer handlerType;

    @ApiModelProperty("归属处理人")
    private Boolean belongCurrentHandler;

    @ApiModelProperty("工单优先级")
    private Integer priority;

    @ApiModelProperty("工单任务")
    private String workOrderTask;

    @ApiModelProperty("处方编号")
    private String serialNumber;

    @ApiModelProperty("是否临观量表 0否 1是")
    private Integer activityFlag;

    @ApiModelProperty("工单处理时间")
    private Date dealTime;

    @ApiModelProperty("预约单编号")
    private String reserveSn;

    @ApiModelProperty("子状态:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6过期")
    private Integer workOrderSubStatus;

    @ApiModelProperty("随访流程id")
    private Long follUpPlanFlowId;

    @ApiModelProperty("处理中失效 0:否 1:是")
    private Integer isDoingInvalid;

    @ApiModelProperty("随访id")
    private Long follUpPlanId;

    @ApiModelProperty("分配次数")
    private Integer allocatedNum;

    @ApiModelProperty("完成标签")
    private Integer stateTag;

    @ApiModelProperty("当前处理人乐桃用户id")
    private Long currentHandlerLetaoUserId;

    @ApiModelProperty("当前处理人名字")
    private String currentHandlerName;

    @ApiModelProperty("是否是当前工单")
    private Boolean currentWorkOrderFlag;

    @ApiModelProperty("快速导航业务id")
    private String quickDealNavigationBusinessId;

    @ApiModelProperty("快速导航业务日期")
    private String quickDealNavigationBusinessDate;

    @ApiModelProperty("快速导航关联人类型")
    private Integer quickDealNavigationRelationAccountType;

    @ApiModelProperty("快速导航业务需求跟踪文案")
    private String quickDealNavigationBusinessFollowRemark;

    @ApiModelProperty("其他快速导航业务短信文案")
    private String quickDealNavigationOtherRemark;

    @ApiModelProperty(value = "操作人姓名")
    private String operationName;

    @ApiModelProperty(value = "操作人角色")
    private Integer operationRole;

    @ApiModelProperty(value = "操作时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date operationTime;

    @ApiModelProperty("快速导航栏是否展示标识：0-不展示，1-展示")
    private Integer quickDealNavigationDisplayFlag = 1;

    @ApiModelProperty("工单备注")
    private String remark;

    @ApiModelProperty("挂起状态：0-不挂起；1-健管挂起；2-自动挂起")
    private Integer suspendTag;

    @ApiModelProperty("备注信息 - 中台远程接口获取")
    private UpdateRemarkRecordReq updateRemarkRecordReq;


    @ApiModelProperty("工单隐藏 仅仅用于医生注册工单")
    private Boolean hideStatus=false;

    @ApiModelProperty("生成反馈第N次")
    private Integer feedbackNumber;

    @ApiModelProperty("用药周期id")
    private Long medicationScheduleId;

    @ApiModelProperty("疗效反馈/跟踪卡片id")
    private Long followUpPlanCardId;

    @ApiModelProperty("扩展信息,json格式")
    private String extraInfo;

    @ApiModelProperty("院内记录标识 true-显示 false-不显示")
    private Boolean insideHospitalFlag;

    @ApiModelProperty("随访计划展示页标识 true-随访计划 false-患者档案")
    private Boolean followUpOrderFlag;

    @ApiModelProperty("患者随访id")
    private Long patientPlanId;

    @ApiModelProperty("患者随访阶段id")
    private Long patientPlanDetailId;

    @ApiModelProperty("患者id")
    private Long ucPatientId;

    @ApiModelProperty("机构信息")
    private Long orgId;

    @ApiModelProperty("随访计划ID")
    private Long followupPlanId;

    @ApiModelProperty("业务id")
    private String businessId;
}
