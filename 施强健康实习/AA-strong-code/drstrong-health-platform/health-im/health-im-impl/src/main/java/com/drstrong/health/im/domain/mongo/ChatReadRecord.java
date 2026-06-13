package com.drstrong.health.im.domain.mongo;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * IM消息已读记录
 *
 * @author zhangzhenwu
 */
@Document(collection = "im_chat_read_record")
@Data
@Accessors(chain = true)
public class ChatReadRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * mongoId
     */
    @Field("_id")
    private String id;

    /**
     * 消息的 ID
     */
    private Long msgId;

    /**
     * 消息已读人
     */
    private List<ReadMsgMember> reader;

    /**
     * 追加消息已读人(群成员快照之外)
     */
    private List<ReadMsgMember> extraReaders;

    /**
     * 群成员快照ID
     */
    private String groupMemberSnapshotId;

    /**
     * 创建时间
     */
    private Date createdAt;
}
