package com.drstrong.health.assistant.model.response.schedule;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel("日程详情VO类")
public class ScheduleThemeDetailVO extends ScheduleThemeVO{

    /**
     * 处方类型
     */
    private Integer prescriptionType;

    /**
     * 处方id
     */
    private Long prescriptionId;

    /**
     * 随访id
     */
    private Long followUpPlanId;

    /**
     * 用药结束时间
     */
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date medicationEndTime;


    /**
     * 删除标识：0-未删除，1-已删除
     */
    private Integer delFlag;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;
}
