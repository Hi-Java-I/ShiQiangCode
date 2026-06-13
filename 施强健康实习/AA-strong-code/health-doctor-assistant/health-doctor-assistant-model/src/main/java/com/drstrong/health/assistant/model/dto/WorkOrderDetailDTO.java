package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class WorkOrderDetailDTO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    /**
     * 工单id
     */
    private Long workOrderId;

    /**
     * 工单状态 ：空 ：全部 1：待分配 2 待处理 3 处理中 4 已完成 5 已失效
     */
    private Integer orderStatus;
    /**
     * 待提醒人类型 0：患者，1：医生 2：销售
     */
    private Integer toBeRemindedType;
    /**
     * 医生姓名,模糊搜索
     */
    private Long ucDoctorId;
    /**
     * 医生姓名,模糊搜索
     */
    private String ucDoctorName;

    private String ucDoctorNickname;

    private Long ucPatientId;

    /**
     * 患者姓名,模糊搜索
     */
    private String ucPatientName;

    private String patientNickName;

    /**
     * 代办事项
     */
    private String eventContent;
    /**
     * 阶段
     */
    private String stageContent;
    /**
     * 代办类型
     */
    private String eventTypeContent;
    /**
     * 分配时间
     */
    private Date manageAllotTime;
    /**
     * 结束时间
     */
    private Date manageEndTime;
    /**
     * 开始处理工单时间
     */
    private Date manageStartTime;
    /**
     * 工单过期时间时间
     */
    private Date manageExpireTime;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 医患群组id
     */
    private String doctorPatientGroupId;

    /**
     * 私聊群组id
     */
    private String assistantPatientGroupId;

    private String serialNumber;

    private String businessId;
    /**
     * 转交id
     */
    private Long transferId;

    /**
     * 转交标识：0-未转交，1-转交
     */
    private Integer transferFlag;

    /** 优先级*/
    private Integer priority;

    /**
     * 事件id
     */
    private String eventId;

}
