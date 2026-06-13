package com.drstrong.health.im.domain.mongo;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Document(collection = "im_mult_msg")
@Data
@Accessors(chain = true)
public class ImMultMsg implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * mongoId
     */
    private String _id;

    /**
     * 消息发送者，环信的id
     */
    private String from;

    /**
     * 消息接收者
     */
    private String to;

    /**
     * 消息源，例如存储groupId表示从哪个群里转发出来的
     */
    private String resource;

    /**
     * 消息源类型：1群聊、2单聊（2023.3.16暂无）
     */
    private Integer resourceType;

    /**
     * 消息id列表
     */
    private List<Long> msgIds;

    /**
     * 创建时间
     */
    private Date createTime;
}
