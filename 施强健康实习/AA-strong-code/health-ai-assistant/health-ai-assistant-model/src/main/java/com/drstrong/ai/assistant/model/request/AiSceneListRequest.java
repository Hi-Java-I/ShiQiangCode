package com.drstrong.ai.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * 医患场景列表查询request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 21:24 2025/7/29
 * @description ：医患场景列表查询request
 */
@Data
@Accessors(chain = true)
public class AiSceneListRequest {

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
     * 场景开始时间
     */
    private Date sceneStartTime;

    /**
     * 场景结束时间
     */
    private Date sceneEndTime;

    /**
     * 开启关闭状态 0-关闭 1-开启
     */
    private Integer openState;

    /**
     * 场景注册状态
     * @see com.drstrong.ai.assistant.model.enums.SceneStateEnum
     */
    private Integer sceneState;

    /**
     * 场景注册状态
     * @see com.drstrong.ai.assistant.model.enums.SceneStateEnum
     */
    private List<Integer> sceneStates;

}
