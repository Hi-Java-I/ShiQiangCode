package com.drstrong.health.common.response.doctorassistant;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AssistantPatientIfCreateResponse
 * @Description
 * @Author xuchenkang
 * @Date 2024/9/6 9:18
 */
@Data
public class AssistantPatientIfCreateResponse implements Serializable {
    private static final long serialVersionUID = 202409060919523523L;

    private Boolean ifCreateFlag;

    private Long workOrderId;
}
