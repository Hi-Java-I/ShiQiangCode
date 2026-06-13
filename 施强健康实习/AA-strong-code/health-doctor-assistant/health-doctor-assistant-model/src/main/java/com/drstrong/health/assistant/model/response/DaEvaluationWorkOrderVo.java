package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2024/9/18 14:37
 */
@Data
public class DaEvaluationWorkOrderVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("医生助手id")
    private Long ucDoctorAssistantId;

    @ApiModelProperty("医生助手姓名")
    private String assistantName;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("工单ID")
    private Long workOrderId;

    @ApiModelProperty("满意度id")
    private Long evaluationId;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;

    @ApiModelProperty("ERP ID")
    private String erpId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("评价状态：0待评价、1已评价、2已失效")
    private Integer evaluateStatus;

    @ApiModelProperty("评价结果")
    private Integer evaluateResult;

    @ApiModelProperty("评价时间")
    private Date evaluateTime;
}
