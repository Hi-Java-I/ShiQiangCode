package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.Data;

/**
 * @Author zth
 * @Date 2025/02/05/16:08
 */
@Data
public class AdSubTaskRecordDetailDTO {
    private String businessId;
    private String conditionStatus;
    private Long operatorId;
    private Integer operatorRole;
    private Long workOrderId;
    private Boolean bdWork;
    private Boolean operateWork;



}
