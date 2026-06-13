package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 满意度评价消息卡片
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SatisfactionEvaluationMessage implements ImMessage {
    /**
     * 满意度评价id
     */
    private Long id;

    /**
     * 患者id
     */
    private Long ucPatientId;

    /**
     * 评价结果：1很不满、2不满、3一般、4满意、5很满意
     */
    private Integer evaluateResult;

    /**
     * 私聊群id
     */
    private String privateGroupId;

    /**
     * 失效标识：0-未失效，1-已失效
     */
    private Integer invalidFlag = 0;
}
