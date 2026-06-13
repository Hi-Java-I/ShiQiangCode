package com.drstrong.health.im.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.im.domain.mongo.GroupMember;
import com.drstrong.health.im.domain.mongo.GroupMemberSnapshot;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.service.IGroupMemberSnapshotService;
import com.drstrong.health.im.service.mongo.IGroupMemberSnapshotMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.transaction.Transactional;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @description: 群成员快照服务实现类
 * @author: zhangzhenwu
 * @date: 2024-06-25
 */
@Slf4j
@Service
public class GroupMemberSnapshotServiceImpl implements IGroupMemberSnapshotService {

    @Resource
    private IGroupMemberSnapshotMongoService groupMemberSnapshotMongoService;

    @Resource
    private ImGroupMongoService groupMongoService;


    @Override
    public GroupMemberSnapshot getGroupMemberSnapshotById(String id) {
        log.info("通过id查询群成员快照,id:{}", id);
        return groupMemberSnapshotMongoService.getGroupMemberSnapshotById(id);
    }

    @Override
    public String getOrInitLastGroupMemberSnapshotIdByGroupId(String groupId) {
        log.info("通过群组Id查询最新群成员快照ID,groupId:{}", groupId);
        String lastGroupMemberSnapshotId = groupMemberSnapshotMongoService.getLastGroupMemberSnapshotIdByGroupId(groupId);
        if (StrUtil.isEmpty(lastGroupMemberSnapshotId)) {
            log.info("groupId:{}不存在群成员快照,初始化群成员快照", groupId);
            List<GroupMember> groupMembers = groupMongoService.getGroupMembersInfo(groupId);
            if (CollUtil.isEmpty(groupMembers)) {
                log.error("初始化群成员快照群成员不存在,groupId:{}", groupId);
                return null;
            }
            groupMembers = groupMembers.stream().filter(member -> !BooleanUtil.isTrue(member.getDeleteFlag())).collect(Collectors.toList());
            GroupMemberSnapshot groupMemberSnapshot = new GroupMemberSnapshot();
            Date currentDate = DateUtil.getCurrentDate();
            groupMemberSnapshot.setGroupId(groupId);
            groupMemberSnapshot.setStartTime(currentDate);
            groupMemberSnapshot.setEndTime(null);
            groupMemberSnapshot.setCreatedAt(currentDate);
            groupMemberSnapshot.setGroupMembers(groupMembers);
            groupMemberSnapshotMongoService.insertGroupMemberSnapshot(groupMemberSnapshot);
            lastGroupMemberSnapshotId = groupMemberSnapshot.getId();
        }
        return lastGroupMemberSnapshotId;
    }

    @Override
    public void batchSaveGroupMemberSnapshot(Set<String> groupIdList) {
        log.info("批量处理保存群成员快照,groupIds:{}", groupIdList);
        if (CollectionUtils.isEmpty(groupIdList)) {
            return;
        }
        try {
            List<ImGroup> imGroupList = groupMongoService.getGroupByGroupIds(groupIdList);
            Map<String, ImGroup> imGroupMap = Optional.ofNullable(imGroupList).orElse(Lists.newArrayList()).stream().collect(Collectors.toMap(ImGroup::getGroupId, Function.identity()));
            for (String groupId : groupIdList) {
                if (Objects.nonNull(imGroupMap.get(groupId))) {
                    SpringUtil.getBean(GroupMemberSnapshotServiceImpl.class).saveGroupMemberSnapshotInfo(imGroupMap.get(groupId));
                }
            }
        } catch (Exception e) {
            log.warn("invoke banchSaveGroupMemberSnapshot error,groupIdList:{}", groupIdList, e);
        }
    }

    @Override
    public void saveGroupMemberSnapshot(String groupId) {
        SpringUtil.getBean(GroupMemberSnapshotServiceImpl.class).batchSaveGroupMemberSnapshot(Sets.newHashSet(groupId));
    }

    /**
     * 群信息发生变更时记录群组快照(建群、销毁群、成员入群、成员退群)
     *
     * @param imGroup 群组信息
     */
    @Transactional(rollbackOn = Exception.class)
    @Override
    public void saveGroupMemberSnapshotInfo(ImGroup imGroup) {
        if (ObjectUtil.isNull(imGroup)) {
            log.error("保存群成员快照群组不能为空");
            return;
        }

        String groupId = imGroup.getGroupId();
        log.info("saveGroupMemberSnapshotInfo, groupId:{}", groupId);
        if (StrUtil.isEmpty(groupId)) {
            return;
        }
        List<GroupMember> groupMembers = Optional.ofNullable(imGroup.getGroupMembers()).orElse(new ArrayList<>());
        groupMembers.add(imGroup.getOwnerInfo());
        groupMembers = groupMembers.stream().filter(member -> !BooleanUtil.isTrue(member.getDeleteFlag())).collect(Collectors.toList());
        if (CollUtil.isEmpty(groupMembers)) {
            log.warn("群组成员为空,groupId:{}", groupId);
            return;
        }
        GroupMemberSnapshot groupMemberSnapshot = new GroupMemberSnapshot();
        Date currentDate = DateUtil.getCurrentDate();
        groupMemberSnapshot.setGroupId(groupId);
        groupMemberSnapshot.setStartTime(currentDate);
        groupMemberSnapshot.setEndTime(null);
        groupMemberSnapshot.setCreatedAt(currentDate);
        groupMemberSnapshot.setGroupMembers(groupMembers);
        GroupMemberSnapshot lastGroupMemberSnapshot = groupMemberSnapshotMongoService.getLastGroupMemberSnapshotByGroupId(groupId);
        if (Objects.nonNull(lastGroupMemberSnapshot)) {
            //存在上一张群快照记录
            groupMemberSnapshotMongoService.updateGroupMemberSnapshot(lastGroupMemberSnapshot, currentDate);
        } else {
            groupMemberSnapshot.setStartTime(imGroup.getCreateTime());
        }
        groupMemberSnapshotMongoService.insertGroupMemberSnapshot(groupMemberSnapshot);
    }
}
