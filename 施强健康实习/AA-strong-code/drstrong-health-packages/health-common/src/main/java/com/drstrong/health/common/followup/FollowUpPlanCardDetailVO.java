package com.drstrong.health.common.followup;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName FollowUpPlanCardDetailVO
 * @Description
 * @Author xuchenkang
 * @Date 2024/6/18 21:35
 */
@Data
public class FollowUpPlanCardDetailVO implements Serializable {
    private static final long serialVersionUID = 202406182136523523L;
    /**
     * 主键
     */
    private Long id;

    /**
     * 用药计划id
     */
    private Long medicationScheduleId;

    /**
     * 阶段名称  药品签收  第一次中期回访 ……
     */
    private String cardName;

    /**
     * 处方笺编号
     */
    private String serialNumber;

    /**
     * 卡片推送状态 0：未推送 1：已推送 2：取消推送 3：已评价
     */
    private Integer cardStatus;

    /**
     * 卡片推送时间
     */
    private Date cardSendTime;

    /**
     * 卡片评价时间
     */
    private Date cardEvaluateTime;

    /**
     * 评价结果状态1：很好，2：良好，3：一般，4：不好，5：无回复
     */
    private Integer cardResultStatus;

    /**
     *  就诊人ID
     */
    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;


    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 不好时关联工单id
     */
    private Long relationBusinessId;

    /**
     * 卡片消息id
     */
    private String cardMsgId;

    /**
     * 取消推送原因
     */
    private String unSendReason;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人(ucDoctorId)
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人(ucPatientId)
     */
    private Long changedBy;

    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    private Boolean deletedFlag;

    /**
     * 卡片类型：1：疗效跟踪 2：疗效反馈
     */
    private Integer cardType;

    /**
     * 疗效反馈评价结果
     * {@link com.drstrong.health.common.enums.FlowFeedbackResultEnum}
     */
    private Integer flowFeedbackResultStatus;
}
