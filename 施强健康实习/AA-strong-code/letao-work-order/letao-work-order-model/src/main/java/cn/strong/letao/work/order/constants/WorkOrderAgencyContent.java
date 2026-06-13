package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * 用户查询工单类型
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:28.
 */
@Getter
@AllArgsConstructor
@ConfigMappingName("工单待办消息文案")
public enum WorkOrderAgencyContent implements BaseCode<Integer, String>{
    /**
     * 私聊回复工单
     */
    BD_REPLY(WorkOrderType.BD_REPLY.getCode(),"私聊工单",
            WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(),
            "您有一条来自${username}的私聊工单",  "与\"${username}\"患者的会话已超过${expiretime}无人应答，请尽快处理！",
            "\"${username}\"（患者）私聊工单", "" ,"https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://chat?groupId=${sessionId}&workOrderId=${workOrderId}&plat=letalk&currentPagePath=letalk://workordernative"),
    /**
     * 私聊抄送工单
     * finish=true 表示自动完成工单
     */
    BD_MANAGER_COPY(WorkOrderType.BD_MANAGER_CC.getCode(), "私聊抄送工单",
            WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(),
            "您有一条来自\"${username}\"的私聊抄送工单", "\"${username}\"BD与患者的会话已超过${expiretime}无人应答，请及时处理！",
            "\"${username}\"（BD）私聊抄送工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}?finish=true",
            ""),
    /**
     * 建档工单--回复
     */
    BUILD_RECORD_REPLY(3,"建档工单",WorkOrderBusinessType.BUILD_RECORD.getCode(),
            "您有一条来自${username}的建档工单",  "",
            "\"${username}\"（患者）建档工单", "" ,"https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://patientdetails?patientId=${patientId}&doctorId=${doctorId}&workOrderId=${workOrderId}"),
    /**
     * 建档抄送工单
     */
    BUILD_RECORD_COPY(4,"建档抄送工单",WorkOrderBusinessType.BUILD_RECORD.getCode(),
            "您有一条来自${username}的建档抄送工单",  "",
            "\"${username}\"（患者）建档抄送工单", "" ,"https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}?finish=true",
            ""),
    /**
     * 待付款工单--回复
     */
    TO_BE_PAY_REPLY(5,"待付款工单",WorkOrderBusinessType.TO_BE_PAY.getCode(),
            "您有一条来自${username}的待付款工单",  "",
            "\"${username}\"（患者）待付款工单", "" ,"https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://chat?groupId=${sessionId}&workOrderId=${workOrderId}&plat=letalk&currentPagePath=letalk://workordernative"),
    /**
     * 点对点工单
     */
    P2P(WorkOrderType.CUSTOM.getCode(),"自定义工单", WorkOrderBusinessType.CUSTOM.getCode(),
            "您有一条来自${username}（${jobName}）的自定义工单",  "",
            "${title}", "" ,"https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}?toUserType=${toUserType}",
            ""),
    /**
     * 续方申请工单
     */
    RENEWAL_APPLICATION(6,"续方工单",WorkOrderBusinessType.RENEWAL_APPLICATION.getCode(),
            "您有一条来自${username}的续方预处理工单",  "",
            "\"${username}\"（患者）续方预处理工单", "" ,"https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    FOLLOWUP_REMINDER(7, "复诊提醒工单", WorkOrderBusinessType.REMINDER.getCode(),
            "您有一条来自${username}的复诊提醒工单", "",
            "\"${username}\"（患者）复诊提醒工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    OPEN_RESERVATION(8, "开通预约工单", WorkOrderBusinessType.OPEN_RESERVATION.getCode(),
            "您有一条来自${username}的开通预约工单", "",
            "\"${username}\"（医生）开通预约工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    TOMORROW_CLINIC(9, "明日就诊工单", WorkOrderBusinessType.TOMORROW_CLINIC.getCode(),
            "您有一条明日就诊工单", "",
            "明日就诊工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    RESERVE_MEDICAL_RECORD(10, "预约病历工单", WorkOrderBusinessType.RESERVE_MEDICAL_RECORD.getCode(),
            "您有一条来自${username}的预约病历工单", "",
            "\"${username}\"（患者）预约病历工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    RESERVE_NOT_COMPLETED(11, "预约未完成工单", WorkOrderBusinessType.RESERVE_NOT_COMPLETED.getCode(),
            "您有一条来自${username}的预约未完成工单", "",
            "\"${username}\"（患者）预约未完成工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    SIGN_FOR_FOLLOWUP(12, "签收待跟进工单", WorkOrderBusinessType.SIGN_FOR.getCode(),
            "您有一条来自${username}的签收待跟进工单", "",
            "\"${username}\"（患者）签收待跟进工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    WAIT_RECEIVE(13, "待接诊工单", WorkOrderBusinessType.WAIT_RECEIVE.getCode(),
            "您有一条来自${username}的待接诊工单", "",
            "\"${username}\"（患者）待接诊工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    SUPPLEMENT_MEDICAL_RECORD(14, "补充诊疗记录工单", WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode(),
            "您有一条来自${username}的补充诊疗记录工单", "",
            "\"${username}\"（患者）补充诊疗记录工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    EFFECTIVENESS(15, "疗效判定工单", WorkOrderBusinessType.EFFECTIVENESS.getCode(),
            "您有一条来自${username}的疗效判定工单", "",
            "\"${username}\"（患者）疗效判定工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    PRESCRIPTION_RECOM_DENIED(16, "推荐处方审核未通过工单", WorkOrderBusinessType.PRESCRIPTION_RECOM_DENIED.getCode(),
            "您有一条来自${username}的推荐处方审核未通过工单", "",
            "\"${username}\"（医生）推荐处方审核未通过工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),
    AGREEMENT_APPROVAL(17, "协定方待审核工单", WorkOrderBusinessType.AGREEMENT_APPROVAL.getCode(),
            "您有一条来自${username}的协定方待审核工单", "",
            "\"${username}\"（医生）协定方待审核工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),
    AGREEMENT_DOCTOR_FAIL(18, "协定方医生审核不通过工单", WorkOrderBusinessType.AGREEMENT_DOCTOR_FAIL.getCode(),
            "您有一条来自${username}的协定方医生审核不通过工单", "",
            "\"${username}\"（医生）协定方医生审核不通过工单", "", "https://letao.cnstrong.cn/letao-workbench-h5/#/workOrder/orderDetail/${workOrderId}",
            "cnstronghealth://workorder?workOrderId=${workOrderId}"),

    ;

    private final Integer code;
    private final String name;
    private final Integer businessType;
    private final String title;

    private final String content;

    private String phoneTitle;

    private String webHref;
    private String phoneHref;
    private String phoneSessionHref;

}
