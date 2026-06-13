package com.drstrong.health.cure.request;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * @author aliangstory
 */
@Data
public class LeTaoNoticeMessageRequest implements Serializable {

    /***
     * 消息内容
     */
    private String content;

    /***
     * 消息格式
     */
    private String contentFormat = "0";

    /***
     * 业务唯一code
     */
    private String msgBizCode;

    /***
     * 操作人id
     */
    private Long operatorId;

    /***
     * 接收人ids
     */
    private List<Long> receiverUserIds;

    /***
     * 标题
     */
    private String title;

    /**
     * 跳转链接
     */
    private String linkUrl;

    /**
     * 链接类型 0:默认 1:web 2:h5 3:pad 4:app
     */
    private String linkType;
}
