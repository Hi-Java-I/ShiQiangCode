package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 填写问诊评价消息 29001
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FillConsultEvaluationMsg implements ImMessage {
    /**
     * 评价id
     */
    private Long evaluationId;

    /**
     * 问诊id
     */
    private Long consultId;

}
