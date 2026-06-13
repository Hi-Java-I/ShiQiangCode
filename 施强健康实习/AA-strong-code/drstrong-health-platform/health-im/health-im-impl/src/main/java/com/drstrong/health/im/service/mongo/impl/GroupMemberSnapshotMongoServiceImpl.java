package com.drstrong.health.im.service.mongo.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.im.domain.mongo.GroupMemberSnapshot;
import com.drstrong.health.im.service.mongo.IGroupMemberSnapshotMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * @description: mongo相关操作实现类
 * @author: zhangzhenwu
 * @date: 2024-06-25
 */
@Service
@Slf4j
public class GroupMemberSnapshotMongoServiceImpl implements IGroupMemberSnapshotMongoService {

    private static final String COLLECTION_IM_GROUP_MEMBER_SNAPSHOT = "im_group_member_snapshot";

    @Resource
    private MongoTemplate mongoTemplate;

    @Override
    public void insertGroupMemberSnapshot(GroupMemberSnapshot groupMemberSnapshot) {
        mongoTemplate.insert(groupMemberSnapshot, COLLECTION_IM_GROUP_MEMBER_SNAPSHOT);
    }

    @Override
    public void updateGroupMemberSnapshot(GroupMemberSnapshot groupMemberSnapshot, Date date) {
        Update update = new Update().set("endTime", date);
        Query query = Query.query(Criteria.where("_id").is(groupMemberSnapshot.getId()));
        mongoTemplate.updateFirst(query, update, COLLECTION_IM_GROUP_MEMBER_SNAPSHOT);
    }

    @Override
    public GroupMemberSnapshot getGroupMemberSnapshotById(String id) {
        GroupMemberSnapshot groupMemberSnapshot = mongoTemplate.findOne(Query.query(
                Criteria.where("_id").is(id)), GroupMemberSnapshot.class);
        return groupMemberSnapshot;
    }

    @Override
    public List<GroupMemberSnapshot> getGroupMemberSnapshotByIdList(List<String> idList) {
        return mongoTemplate.find(Query.query(
                Criteria.where("_id").in(idList)), GroupMemberSnapshot.class);
    }

    @Override
    public String getLastGroupMemberSnapshotIdByGroupId(String groupId) {
        Query query = Query.query(Criteria.where("groupId").is(groupId))
                .with(Sort.by(Sort.Order.desc("_id")))
                .limit(1);
        // 只查询患者id一个字段
        query.fields().include("_id");
        GroupMemberSnapshot groupMemberSnapshot = mongoTemplate.findOne(query, GroupMemberSnapshot.class);
        return ObjectUtil.isNotNull(groupMemberSnapshot) ? groupMemberSnapshot.getId() : StrUtil.EMPTY;
    }

    @Override
    public GroupMemberSnapshot getLastGroupMemberSnapshotByGroupId(String groupId) {
        Query query = Query.query(Criteria.where("groupId").is(groupId))
                .with(Sort.by(Sort.Order.desc("_id")))
                .limit(1);
        return mongoTemplate.findOne(query, GroupMemberSnapshot.class);
    }
}

