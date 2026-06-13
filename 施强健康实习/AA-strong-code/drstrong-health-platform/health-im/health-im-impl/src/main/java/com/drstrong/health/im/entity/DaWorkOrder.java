package com.drstrong.health.im.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
* 医生助手工单信息表
*
* @author zzw
* @date 2022-05-05 10:04:41
*/
@Data
@TableName("da_work_order")
public class DaWorkOrder {

    /**
    * 主键id
    */
    private Long id;

    /**
    * 医生助手id
    */
    private Long ucAssistantId;

    /**
    * 医生用户中心id
    */
    private Long ucDoctorId;

    /**
    * 医生id
    */
    private Long doctorId;

    /**
    * 患者用户中心id
    */
    private Long ucPatientId;

    /**
    * 患者id
    */
    private Long patientId;

    /**
    * 工单事件表da_event表的event_id
    */
    private String eventId;

    /**
    * 工单事件触发业务id
    */
    private String businessId;

    /**
    * 工单事件触发业务扩展
    */
    private String businessExtend;

    /**
    * 工单状态：1：待分配 2 待处理 3 处理中 4 已完成 5 已失效
    */
    private Integer orderStatus;

    /**
    * 开始处理工单时间
    */
    private Date manageStartTime;

    /**
    * 结束处理工单时间
    */
    private Date manageEndTime;

    /**
    * 医患群组id
    */
    private String doctorPatientGroupId;

    /**
    * 私聊群组id
    */
    private String assistantPatientGroupId;

    /**
    * 创建时间
    */
    private Date createdAt;

    /**
    * 创建人
    */
    private Long createdBy;

    /**
    * 修改时间
    */
    private Date changedAt;

    /**
    * 修改人
    */
    private Long changedBy;

    /**
    * 开始分配工单时间
    */
    private Date manageAllotTime;

    /**
    * 失效工单时间
    */
    private Date manageExpireTime;

    /**
    * 转交标识：0-未转交，1-转交
    */
    private Integer transferFlag;

    /**
    * 优先级
    */
    private Integer priority;
}