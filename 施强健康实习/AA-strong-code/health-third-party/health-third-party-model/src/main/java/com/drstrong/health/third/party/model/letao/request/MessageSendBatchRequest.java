package com.drstrong.health.third.party.model.letao.request;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/10 19:45
 */
@Data
public class MessageSendBatchRequest implements Serializable {
    private String content;

    private String contentFormat = "0";

    private String link;

    private String linkName;

    private String msgBizCode;

    private Long operatorId;

    private List<Long> receiverUserIds;

    private String title;

    private List<MessageLinkDTO> links;
}
