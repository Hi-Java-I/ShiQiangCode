package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
public class ChatSummaryLogDTO {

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
    private Long createAt;
}
