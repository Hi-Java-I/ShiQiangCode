package com.drstrong.health.assistant.model.response;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 短信信息response
 *
 * @Author ：leonis wu
 * @Date ： Created in 11:24 2024/10/10
 * @Description：短信信息response
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class SmsInfoResponse {

    /**
     * 主键ID
     */
    private Long id;

    /** 发送人 */
    private String sendPerson;

    /** 发送人UcID */
    private Long sendPersonId;

    /** 发送人角色 */
    private Integer sendPersonRole;

    /**
     * 发送人描述
     */
    private String sendPersonDesc;

    /** 接收人 */
    private String receivePerson;

    /** 接收人UcID */
    private Long receivePersonId;

    /** 接收人角色 */
    private Integer receivePersonRole;

    /**
     * 接收人描述
     */
    private String receivePersonDesc;

    /** 发送时间 */
    private Date sendTime;

    /** 发送状态 */
    private Integer sendStatus;

    /**
     * 失败状态描述
     */
    private String sendStatusDesc;

    /** 触达状态 1已触达 0未触达 */
    private Integer readStatus;

    /**
     * 已读状态描述
     */
    private String readStatusDesc;

    /**
     * 触达状态描述
     */
    private String reachStatusDesc;


    /** 发送类型(快照) */
    private String sendTypeSnapshot;

    /**
     * 主关联工单id
     */
    private Long mainRelatedWorkOrder;

    /** 短信详情 */
    private String smsInfo;

    /** 短信模板ID */
    private String templateId;

    /**
     * 医生用户中心ID
     */
    private Long doctorUcId;

    /**
     * 患者用户中心ID
     */
    private Long patientUcId;

    /**
     * 回调状态
     */
    private String callbackStatus;

}
