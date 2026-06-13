package com.drstrong.health.assistant.model.request.ai.workOrder;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName AiWorkOrderCreateReq
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/16 11:44
 */
@Data
public class AiWorkOrderCreateReq implements Serializable {
    private static final long serialVersionUID = 202510161145523523L;
    private Long ucPatientId;
    private Long ucDoctorId;
    private String chatSummaryId;
    @ApiModelProperty("是否投诉转人工 0否 1是")
    private Integer isComplaint = 0;
}
