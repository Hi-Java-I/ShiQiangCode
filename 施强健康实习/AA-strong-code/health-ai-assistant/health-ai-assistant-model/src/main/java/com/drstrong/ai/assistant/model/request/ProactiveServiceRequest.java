package com.drstrong.ai.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/11/6 20:41
 */
@Data
@Accessors(chain = true)
public class ProactiveServiceRequest implements Serializable {

    /**
     * 场景码
     */
    private String sceneCode;

    /**
     * 患者ucUserId
     */
    private Long ucPatientId;

    /**
     * 医生ucUserId
     */
    private Long ucDoctorId;

}
