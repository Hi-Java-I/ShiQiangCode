package com.drstrong.ai.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 医患AI场景关闭 request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 21:25 2025/7/29
 * @description ：医患AI场景关闭 request
 */
@Data
@Accessors(chain = true)
public class AiSceneCloseRequest {

    /**
     * 场景码
     */
    private List<String> sceneCodes;

    /**
     * 场景码
     */
    private String sceneCode;

    /**
     * 患者ucUserId
     */
    private Long patientUserId;

    /**
     * 医生ucUserId
     */
    private Long doctorUserId;

    /**
     * 场景关联业务id
     */
    private String businessId;

    /**
     * 开启关闭状态 0-关闭 1-开启
     */
    private Integer openState;
}
