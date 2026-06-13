package com.drstrong.health.common.followup;

import io.swagger.models.auth.In;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName FollowUpPlanCardUpdateVO
 * @Description
 * @Author xuchenkang
 * @Date 2024/6/18 19:40
 */
@Data
public class FollowUpPlanCardUpdateVO implements Serializable {

    private Long cardId;

    private Integer cardStatus;

    private String cardMsgId;

    private String unSendReason;

    private Integer cardResultStatus;

    private Long relationBusinessId;

    private Date updateSendTime;

    private Integer cardType;

    /**
     * 疗效反馈评价结果
     * {@link com.drstrong.health.common.enums.FlowFeedbackResultEnum}
     */
    private Integer flowFeedbackResultStatus;

}
