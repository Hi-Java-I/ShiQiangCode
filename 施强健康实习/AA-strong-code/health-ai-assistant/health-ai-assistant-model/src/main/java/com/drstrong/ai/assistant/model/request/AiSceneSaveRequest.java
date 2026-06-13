package com.drstrong.ai.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 医患场景保存request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:36 2025/7/7
 * @description ：医患场景保存request
 */
@Data
@Accessors(chain = true)
public class AiSceneSaveRequest {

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
     * 场景相关业务id
     */
    private String businessId;

    /**
     * 场景扩展信息
     */
    private String sceneInfo;

    /**
     * 场景注册状态
     * @see com.drstrong.ai.assistant.model.enums.SceneStateEnum
     */
    private Integer sceneState;

}
