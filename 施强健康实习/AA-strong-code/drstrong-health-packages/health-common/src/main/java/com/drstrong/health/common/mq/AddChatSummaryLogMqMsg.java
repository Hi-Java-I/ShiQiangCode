package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddChatSummaryLogMqMsg extends BaseMessage {

    /**
     * 聊天小结ID
     */
    private String chatSummaryId;

    /**
     * 内容
     */
    private String contents;

    /**
     *   1 医生，0患者，6销售， 7 医助
     */
    private Integer createByIdentityType;

    /**
     * 环信username  即平台的用户id
     */
    private Long createBy;

    /**
     * 修改时间
     */
    private Long createdAt;

    /**
     * 是否首次更新
     */
    private Boolean firstUpdate;


    @Override
    public String getSerialNumber() {
        return null;
    }
}
