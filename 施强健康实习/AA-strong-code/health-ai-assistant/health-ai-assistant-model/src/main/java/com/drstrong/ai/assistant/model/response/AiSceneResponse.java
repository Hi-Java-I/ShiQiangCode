package com.drstrong.ai.assistant.model.response;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 医患场景response
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:14 2025/7/7
 * @description ：医患场景response
 */
@Data
@Accessors(chain = true)
public class AiSceneResponse {

    /**
     * 主键id
     */
    private Long id;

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
     * 场景相关businessId
     */
    private String businessId;

    /**
     * 场景扩展信息
     */
    private String sceneInfo;

    /**
     * service way
     */
    private String serviceWay;

    /**
     * 场景开始时间
     */
    private Date sceneStartTime;

    /**
     * 场景结束时间
     */
    private Date sceneEndTime;
}
