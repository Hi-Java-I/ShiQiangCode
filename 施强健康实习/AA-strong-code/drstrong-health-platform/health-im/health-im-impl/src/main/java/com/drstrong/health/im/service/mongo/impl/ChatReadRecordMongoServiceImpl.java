package com.drstrong.health.im.service.mongo.impl;

import cn.hutool.core.collection.CollUtil;
import cn.strong.common.utils.CollectionUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.domain.mongo.ChatReadRecord;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.ReadMsgMember;
import com.drstrong.health.im.service.mongo.IChatReadRecordMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * @description: mongo相关操作实现类
 * @author: zhangzhenwu
 * @date: 2024-06-25
 */
@Service
@Slf4j
public class ChatReadRecordMongoServiceImpl implements IChatReadRecordMongoService {

    private static final String COLLECTION_IM_CHAT_READ_RECORD = "im_chat_read_record";

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public void insertChatReadRecord(ChatReadRecord chatReadRecord) {
        mongoTemplate.insert(chatReadRecord, COLLECTION_IM_CHAT_READ_RECORD);
    }

    @Override
    public ChatReadRecord getChatReadRecordByMsgId(Long msgId) {
        ChatReadRecord chatReadRecord = mongoTemplate.findOne(Query.query(
                Criteria.where("msgId").is(msgId)), ChatReadRecord.class);
        return chatReadRecord;
    }

    @Override
    public List<ChatReadRecord> getChatReadRecordByMsgIdList(List<Long> msgIdList) {
        return mongoTemplate.find(Query.query(Criteria.where("msgId").in(msgIdList)), ChatReadRecord.class);
    }

    @Override
    public List<Long> checkWhetherReadMsg(List<Long> msgIdList, Long ucUserId) {
        List<Long> msgIds = new ArrayList<>();
        if (CollectionUtils.isEmpty(msgIdList) || Objects.isNull(ucUserId)) {
            return msgIds;
        }
        List<ChatReadRecord> chatReadRecords = this.getChatReadRecordByMsgIdList(msgIdList);
        if (CollUtil.isEmpty(chatReadRecords)) {
            return msgIds;
        }
        for (ChatReadRecord record : chatReadRecords) {
            List<ReadMsgMember> allReads = new ArrayList<>();
            if (CollUtil.isNotEmpty(record.getReader())) {
                allReads.addAll(record.getReader());
            }
            if (CollUtil.isNotEmpty(record.getExtraReaders())) {
                allReads.addAll(record.getExtraReaders());
            }
            if (CollUtil.isEmpty(allReads)) {
                msgIds.add(record.getMsgId());
                continue;
            }
            // 校验当前用户是否在已读列表中
            ReadMsgMember readMsgMember = allReads.stream()
                    .filter(s -> s.getUcUserId().equals(UserUtil.getUserId()))
                    .findFirst().orElse(null);
            if (Objects.isNull(readMsgMember)) {
                msgIds.add(record.getMsgId());
            }
        }
        return msgIds;
    }

    @Override
    public void updateMsgReaderByMsgId(Long msgId, List<ReadMsgMember> reader, Boolean isSnapshotUser) {
        Query query = Query.query(Criteria.where("msgId").is(msgId));
        Update update = new Update().set(isSnapshotUser ? "reader" : "extraReaders", reader);
        mongoTemplate.upsert(query, update, ChatReadRecord.class);
    }

    @Override
    public ChatRecord getFirstChatReadRecordByTo(Long groupId) {
        String id=String.valueOf(groupId);
        Query query=new Query();
        query.addCriteria(Criteria.where("to").is(id));
        query.with(Sort.by(Sort.Direction.ASC,"timestamp"));
        query.limit(1);
        return mongoTemplate.findOne(query,ChatRecord.class);
    }
    @Override
    public ChatRecord getLatestChatReadRecordByTo(Long groupId) {
        String id = String.valueOf(groupId);
        Query query = new Query();
        query.addCriteria(Criteria.where("to").is(id));
        query.with(Sort.by(Sort.Direction.DESC, "timestamp"));
        query.limit(1);
        return mongoTemplate.findOne(query, ChatRecord.class);
    }




}

