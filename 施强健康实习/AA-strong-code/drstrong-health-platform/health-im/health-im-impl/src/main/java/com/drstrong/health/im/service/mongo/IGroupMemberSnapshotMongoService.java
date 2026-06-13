package com.drstrong.health.im.service.mongo;

import com.drstrong.health.im.domain.mongo.GroupMemberSnapshot;
import com.drstrong.health.im.domain.mongo.ImGroup;
import org.springframework.data.mongodb.core.query.Update;

import java.util.Date;
import java.util.List;

/**
 * @description: 所有mongo相关操作
 * @author: zhangzhenwu
 * @date: 2024-06-25
 */
public interface IGroupMemberSnapshotMongoService {

    /**
     * 保存群成员快照
     *
     * @param groupMemberSnapshot
     * @return
     */
    void insertGroupMemberSnapshot(GroupMemberSnapshot groupMemberSnapshot);

    void updateGroupMemberSnapshot(GroupMemberSnapshot groupMemberSnapshot, Date date);

    /**
     * 查询群成员快照
     *
     * @param id
     * @return
     */
    GroupMemberSnapshot getGroupMemberSnapshotById(String id);

    /**
     * 通过groupId查询最新群成员快照id
     *
     * @param groupId
     * @return
     */
    String getLastGroupMemberSnapshotIdByGroupId(String groupId);

    GroupMemberSnapshot getLastGroupMemberSnapshotByGroupId(String groupId);

    List<GroupMemberSnapshot> getGroupMemberSnapshotByIdList(List<String> idList);

}
