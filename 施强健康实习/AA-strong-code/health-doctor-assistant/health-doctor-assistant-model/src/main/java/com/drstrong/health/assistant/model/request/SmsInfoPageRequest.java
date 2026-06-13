package com.drstrong.health.assistant.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 短信信息page request
 *
 * @Author ：leonis wu
 * @Date ： Created in 11:20 2024/10/10
 * @Description：短信信息page request
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class SmsInfoPageRequest {

    /**
     * 发送开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date sendStartTime;

    /**
     * 发送结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date sendEndTime;

    /** 医生ucId */
    private Long doctorUcId;

    /** 患者ucId */
    private Long patientUcId;

    /**
     * 工单id
     */
    private Long workOrderId;

    /**
     * 接收人角色
     * {@link com.drstrong.health.common.enums.AccountTypeEnum}
     */
    private Integer receivePersonRole;

    /**
     * 接收人姓名
     */
    private String receivePersonName;

    /**
     * 发送人角色
     * {@link com.drstrong.health.common.enums.AccountTypeEnum}
     */
    private Integer sendPersonRole;

    /**
     * 发送人姓名
     */
    private String sendPersonName;

    /**
     * 发送类型
     */
    private String sendType;

    /**
     * 发送状态 0-失败 1-成功
     * {@link com.drstrong.health.assistant.enums.SmsStatusEnum}
     */
    private Integer sendStatus;

    /**
     * 已读状态 0-未读 1-已读
     * {@link com.drstrong.health.assistant.enums.SmsStatusEnum}
     */
    private Integer readStatus;

    /**
     * 页码
     */
    private Integer pageNo = 1;

    /**
     * 页码大小
     */
    private Integer pageSize = 10;

}
