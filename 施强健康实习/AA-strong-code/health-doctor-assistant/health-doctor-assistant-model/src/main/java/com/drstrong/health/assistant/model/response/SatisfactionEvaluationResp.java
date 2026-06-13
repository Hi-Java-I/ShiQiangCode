package com.drstrong.health.assistant.model.response;

import com.baomidou.mybatisplus.annotation.TableField;
import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2024/9/2 15:30
 */
@Data
public class SatisfactionEvaluationResp implements Serializable {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("医生助手id")
    private Long ucDoctorAssistantId;

    @ApiModelProperty("医生助手姓名")
    private String assistantName;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("工单ID")
    private Long workOrderId;

    @ApiModelProperty("满意度id")
    private Long evaluationId;

    @ApiModelProperty("ERP ID")
    private String erpId;

    @ApiModelProperty("评价时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date evaluateTime;

    @ApiModelProperty("评价状态 0待评价、1已评价、2已失效")
    private Integer evaluateStatus;

    @ApiModelProperty("评价结果")
    private Integer evaluateResult;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;
}
