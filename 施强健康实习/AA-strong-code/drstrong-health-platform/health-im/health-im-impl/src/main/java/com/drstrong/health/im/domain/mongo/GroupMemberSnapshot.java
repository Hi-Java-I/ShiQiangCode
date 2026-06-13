package com.drstrong.health.im.domain.mongo;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 群成员快照
 * @author: zhangzhenwu
 * @date: 2024-6-25
 */
@Document(collection = "im_group_member_snapshot")
@Data
@Accessors(chain = true)
public class GroupMemberSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * mongoId
     */
    @Id
    private String id;

    /**
     * 群组ID
     */
    private String groupId;

    /**
     * 快照开始时间
     */
    private Date startTime;

    /**
     * 快照结束时间
     */
    private Date endTime;

    /**
     * 群成员信息
     */
    private List<GroupMember> groupMembers;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 是否被删除 0 否  1 被删除
     */
    private Boolean deleteFlag = Boolean.FALSE;
}
