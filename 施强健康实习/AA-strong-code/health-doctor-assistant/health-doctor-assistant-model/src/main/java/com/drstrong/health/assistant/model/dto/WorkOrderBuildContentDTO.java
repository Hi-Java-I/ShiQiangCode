package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName WorkOrderBuildContentDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/16 16:40
 */
@Data
public class WorkOrderBuildContentDTO implements Serializable {
    private static final long serialVersionUID = 202407161641523523L;

    private String processTitle;

    private WorkOrderContentDTO workOrderConstant;
}
