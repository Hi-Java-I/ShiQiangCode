package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 多选消息卡片 29403
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShareDiseaseCaseMessage implements ImMessage {
    /**
     * id
     */
    private Long caseId;

    /**
     * 名称
     */
    private String caseName;

    /**
     * 描述
     */
    private String caseDesc;

}
