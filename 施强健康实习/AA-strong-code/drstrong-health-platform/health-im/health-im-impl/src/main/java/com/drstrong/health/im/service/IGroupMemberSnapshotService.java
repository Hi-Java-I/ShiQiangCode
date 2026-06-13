package com.drstrong.health.im.service;


import com.drstrong.health.im.domain.mongo.GroupMemberSnapshot;
import com.drstrong.health.im.domain.mongo.ImGroup;

import java.util.Set;

/**
 * @description: 群组service
 * @author: zhangzhenwu
 * @date: 2024-06-26
 */
public interface IGroupMemberSnapshotService {

    /**
     * 通过ID查询群成员快照
     *
     * @param id
     * @return
     */
    GroupMemberSnapshot getGroupMemberSnapshotById(String id);


    /**
     * 通过groupId查询/初始化最新群成员快照ID
     *
     * @param groupId
     * @return
     */
    String getOrInitLastGroupMemberSnapshotIdByGroupId(String groupId);

    void saveGroupMemberSnapshot(String groupId);

    void saveGroupMemberSnapshotInfo(ImGroup imGroup);

    void batchSaveGroupMemberSnapshot(Set<String> groupIdList);
}
