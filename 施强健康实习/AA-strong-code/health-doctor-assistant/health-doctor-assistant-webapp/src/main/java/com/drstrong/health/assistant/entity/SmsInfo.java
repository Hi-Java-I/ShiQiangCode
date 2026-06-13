package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 短信信息实体类
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:31 2024/10/10
 * @Description：短信信息实体类
 * @Modified By：
 */

@Data
@Accessors(chain = true)
@TableName("sms_info")
public class SmsInfo {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 发送人 */
    private String sendPerson;

    /** 发送人UcID */
    private Long sendPersonId;

    /** 发送人角色 */
    private Integer sendPersonRole;

    /** 接收人 */
    private String receivePerson;

    /** 接收人电话 */
    private String receivePhone;

    /** 接收人UcID */
    private Long receivePersonId;

    /** 接收人角色 */
    private Integer receivePersonRole;

    /** 医生ucId */
    private Long doctorUcId;

    /** 患者ucId */
    private Long patientUcId;

    /** 发送时间 */

    @TableField(fill = FieldFill.INSERT)
    private Date sendTime;

    /** 发送状态 */
    private Integer sendStatus;

    /** 回调状态 */
    private String callbackStatus;

    /** 已读状态 */
    private Integer readStatus;

    /** 发送类型(快照) */
    private String sendTypeSnapshot;

    /** 主关联工单 */
    private Long mainRelatedWorkOrder;

    /** 关联工单(id array)，使用String代替JSON */
    private String relatedWorkOrder;

    /** 短信详情 */
    private String smsInfo;

    /** 短信唯一标识 */
    private String smsId;

    /** 短信模板ID */
    private String templateId;

    /** 失败重试次数 */
    private Integer retryCount;

    /** 发送结果提示次数 */
    private Integer sendResultsPromptsCount;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /** 创建人 */
    private Long createdBy;

    /** 修改时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /** 修改人 */
    private Long changedBy;

    /** 删除标记：0未删除，1已删除 */
    @TableLogic
    private Integer deleteFlag;

    /** 短信链接唯一码 */
    private String mid;

    /** 触达时间*/
    @TableField(fill = FieldFill.UPDATE)
    private Date readTime;
}
