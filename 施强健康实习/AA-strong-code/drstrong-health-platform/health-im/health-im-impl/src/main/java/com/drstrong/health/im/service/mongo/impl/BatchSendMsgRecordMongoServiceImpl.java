package com.drstrong.health.im.service.mongo.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.im.domain.mongo.BatchSendMsgRecord;
import com.drstrong.health.im.service.mongo.IBatchSendMsgRecordMongoService;
import com.drstrong.health.imapi.domain.dto.QueryBatchSendMsgDTO;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @description: mongo相关操作实现类
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Service
@Slf4j
public class BatchSendMsgRecordMongoServiceImpl implements IBatchSendMsgRecordMongoService {

    /**
     * mongo实体类： BatchSendMsgRecord
     */
    private static final String COLLECTION_BATCH_SEND_MSG_RECORD = "im_batch_send_msg_record";

    @Autowired
    private MongoTemplate mongoTemplate;


    @Override
    public long countByRequestSerialNum(String requestSerialNum) {
        Query query = Query.query(Criteria.where("requestSerialNum").is(requestSerialNum).and("flag").is(0));
        return mongoTemplate.count(query, COLLECTION_BATCH_SEND_MSG_RECORD);
    }

    @Override
    public long countBySerialNumAndGroupIdAndStatus(String requestSerialNum, String groupId, int sendStatus, Integer msgType) {
        Query query = Query.query(Criteria.where("requestSerialNum").is(requestSerialNum).and("msgType").is(msgType)
                .and("groupId").is(groupId).and("sendStatus").is(sendStatus).and("flag").is(0));
        return mongoTemplate.count(query, COLLECTION_BATCH_SEND_MSG_RECORD);
    }

    @Override
    public void batchSaveRecord(List<BatchSendMsgRecord> records) {
        mongoTemplate.insert(records, COLLECTION_BATCH_SEND_MSG_RECORD);
    }

    @Override
    public UpdateResult updateSendStatusBySerialNumAndGroupId(String requestSerialNum, String groupId, int sendStatus, Integer msgType, String msgId) {
        // 根据requestSerialNum 和 groupId 以及 sendStatus != sendStatus 来更新
        String changeAt = DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss");
        Query query = Query.query(Criteria.where("requestSerialNum").is(requestSerialNum)
                .and("groupId").is(groupId).and("sendStatus").ne(sendStatus).and("msgType").is(msgType));
        Update update = new Update().set("sendStatus", sendStatus).set("changeAt", changeAt).set("msgId", msgId);
        UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_BATCH_SEND_MSG_RECORD);
        return result;
    }

    @Override
    public List<BatchSendMsgRecord> getByMinCreatedAtAndNeStatusAndLimit(int sendStatus, long minTimestamp, int limitNum) {
        // 1 发送状态不等于成功  2 时间为一天前到现在  3 数量为limitNum  4 正序处理
        Query query = Query.query(Criteria
                .where("sendStatus").ne(sendStatus)
                .and("createAtTimestamp")
                .gte(minTimestamp)
                .and("flag").is(0))
                .with(Sort.by(Sort.Order.asc("_id")))
                .limit(limitNum);
        return mongoTemplate.find(query, BatchSendMsgRecord.class);
    }

    @Override
    public long countAlreadySendByRequestSerialNum(String requestSerialNum, int sendStatus) {
        Query query = Query.query(Criteria.where("requestSerialNum").is(requestSerialNum)
                .and("flag").is(0)
                .and("sendStatus").is(sendStatus));
        return mongoTemplate.count(query, COLLECTION_BATCH_SEND_MSG_RECORD);
    }

    @Override
    public List<BatchSendMsgRecord> getRecordBySerialNum(String requestSerialNum) {
        Query query = Query.query(Criteria.where("requestSerialNum").is(requestSerialNum));
        return mongoTemplate.find(query, BatchSendMsgRecord.class);
    }

    @Override
    public void updateById(String id, Integer sendStatus, String msgId) {
        Query query = Query.query(Criteria.where("_id").is(id));
        Update update = new Update().set("msgId", msgId)
                .set("sendStatus", sendStatus)
                .set("changeAt", com.drstrong.health.common.utils.DateUtil.getCurrentFormatDateTime());
        UpdateResult result = mongoTemplate.updateFirst(query, update, BatchSendMsgRecord.class);
        log.info("updateById UpdateResult:{} ,id:{}, sendStatus:{}, msgId:{} ", result,  id, sendStatus, msgId);
    }

    @Override
    public List<BatchSendMsgRecord> getBatchSendMsgRecord(QueryBatchSendMsgDTO request) {
        Criteria criteria = Criteria.where("requestSerialNum").is(request.getRequestSerialNum());
        if (ObjectUtil.isNotNull(request.getSendStatus())) {
            criteria.and("sendStatus").is(request.getSendStatus());
        }
        if (StrUtil.isNotEmpty(request.getGroupId())) {
            criteria.and("groupId").is(request.getGroupId());
        }
        if (StrUtil.isNotEmpty(request.getFromEmUserId())) {
            criteria.and("fromEmUserId").is(request.getFromEmUserId());
        }
        if (StrUtil.isNotEmpty(request.getMsgIdentifier())) {
            criteria.and("msgIdentifier").is(request.getMsgIdentifier());
        }
        if (StrUtil.isNotEmpty(request.getMsgId())) {
            criteria.and("msgId").is(request.getMsgId());
        }
        Query query = Query.query(criteria);
        query.fields().include("requestSerialNum");
        query.fields().include("fromEmUserId");
        query.fields().include("groupId");
        query.fields().include("msgContent");
        query.fields().include("msgType");
        query.fields().include("sendStatus");
        query.fields().include("msgIdentifier");
        query.fields().include("msgId");
        return mongoTemplate.find(query, BatchSendMsgRecord.class);
    }
}
