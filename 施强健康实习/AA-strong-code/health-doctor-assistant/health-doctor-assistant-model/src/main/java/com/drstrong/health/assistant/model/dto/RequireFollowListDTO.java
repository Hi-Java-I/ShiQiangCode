package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @ClassName RequireFollowHitSceneDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/19 20:46
 */
@Data
public class RequireFollowListDTO implements Serializable {
    private static final long serialVersionUID = 202411261156523523L;

    /**
     * 自增主键
     */
    private Long id;

    /**
     * 自增主键
     */
    private List<Long> idList;

    /**
     * 患者UCID
     */
    private Long ucPatientId;

    /**
     * 医生UCID
     */
    private Long ucDoctorId;

    /**
     * 发放状态 0：未推送 1：已推送 2：取消推送 3；无需跟踪
     */
    private Integer recordSendStatus;

    /**
     * 发放状态 0：未推送 1：已推送 2：取消推送 3；无需跟踪
     */
    private List<Integer> recordSendStatusList;

    /**
     * 创建场景：0：初始状态或健管提交 1：患者未绑定医生 2：补充诊疗记录无需复诊 3：患者已绑定医生未发起问诊 4：患者问诊后开具处方无复诊日期 5：患者补充诊疗记录无复诊日期 6：患者问诊后未开具处方
     */
    private Integer recordHitScene;

    /**
     * 健管填写关联工单ID
     */
    private Long businessWorkOrderId;

    /**
     * 推送成功后，关联的患者私聊工单
     */
    private Long privateChatWorkOrderId;

    /**
     * 推送成功后，关联的患者私聊工单
     */
    private List<Long> privateChatWorkOrderIds;

}
