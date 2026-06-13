package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Auther: xck
 * @Date: 2025/12/10 10:13
 * @Description:
 */
@Data
public class SmsInfoListRequest implements Serializable {

    /**
     * 医生ucId
     */
    private Long ucDoctorId;

    /**
     * 患者ucId
     */
    private Long ucPatientId;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 发送状态 0-失败 1-成功
     * {@link com.drstrong.health.assistant.enums.SmsStatusEnum}
     */
    private Integer sendStatus;

    /**
     * 发送人ucId
     */
    private Long sendPersonId;

    /**
     * 条数
     */
    private Integer limitNum;
}
