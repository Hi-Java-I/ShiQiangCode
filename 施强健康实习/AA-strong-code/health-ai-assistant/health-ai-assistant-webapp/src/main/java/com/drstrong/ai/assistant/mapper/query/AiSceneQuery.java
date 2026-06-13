package com.drstrong.ai.assistant.mapper.query;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * AI场景查询query
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 21:40 2025/7/31
 * @description ：AI场景查询query
 */
@Data
@Accessors(chain = true)
public class AiSceneQuery {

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
     * 业务相关id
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
    private List<Integer> sceneStates;

    /**
     * 不等于的场景状态
     */
    private Integer notSceneState;
}
