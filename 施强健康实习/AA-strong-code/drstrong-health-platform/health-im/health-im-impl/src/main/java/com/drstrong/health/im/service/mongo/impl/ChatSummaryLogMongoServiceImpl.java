package com.drstrong.health.im.service.mongo.impl;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.im.domain.mongo.ChatSummaryLog;
import com.drstrong.health.im.service.mongo.IChatSummaryLogMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
@Slf4j
public class ChatSummaryLogMongoServiceImpl implements IChatSummaryLogMongoService {
    private static final String COLLECTION_CHAT_SUMMARY_LOG = "im_chat_summary_log";

    @Resource
    private MongoTemplate mongoTemplate;

    @Override
    public void save(ChatSummaryLog chatSummaryLog){
        mongoTemplate.save(chatSummaryLog,COLLECTION_CHAT_SUMMARY_LOG);
        log.info("save ChatSummaryLog :{}",chatSummaryLog);
    }

    @Override
    public PageResult<ChatSummaryLog> pageByChatSummaryId(String chatSummaryId, int pageSize, int currPage){
        Query query = Query.query(
                Criteria.where("chatSummaryId").in(chatSummaryId)
        );
        long count = mongoTemplate.count(query, COLLECTION_CHAT_SUMMARY_LOG);
        query.with(Sort.by(Sort.Order.desc("createdAt"))).skip((long) (currPage - 1) * pageSize).limit(pageSize);
        List<ChatSummaryLog> chatSummaries = mongoTemplate.find(query,ChatSummaryLog.class);
        return new PageResult<>(chatSummaries, (int) count, pageSize, currPage);
    }
}
