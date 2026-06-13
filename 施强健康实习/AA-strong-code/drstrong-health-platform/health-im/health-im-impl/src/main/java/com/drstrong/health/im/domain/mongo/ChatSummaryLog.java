package com.drstrong.health.im.domain.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "im_chat_summary_log")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class ChatSummaryLog {

    /**
     * mongoId
     */
    private String _id;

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
     * 是否首次更新
     */
    private Boolean firstUpdate;

    /**
     * 环信username  即平台的用户id
     */
    private Long createBy;

    /**
     * 修改时间
     */
    private Long createdAt;


}
