package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
public class ChatSummaryPushDTO {
    /**
     * 聊天小结ID
     */
    private String chatSummaryId;

    /**
     * 内容
     */
    private String contents;

    /**
     * 卡片标题
     */
    private String cardTitle;

    /**
     * 小结业务 2:处方待购
     */
    private Integer businessType;

}
