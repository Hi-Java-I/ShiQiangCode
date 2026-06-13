package com.drstrong.health.im.service.mongo.impl;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.ChatSummary;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.service.mongo.IChatSummaryMongoService;
import com.drstrong.health.imapi.domain.model.GuideResultChatSummary;
import com.drstrong.health.imapi.domain.vo.ChatSummaryUpdateVO;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ChatSummaryMongoServiceImpl implements IChatSummaryMongoService {
    private static final String COLLECTION_CHAT_SUMMARY = "im_chat_summary";

    @Resource
    private MongoTemplate mongoTemplate;

    @Resource
    private IChatRecordMongoService chatRecordMongoService;

    @Override
    public void save(ChatSummary chatSummary){
        chatSummary.setCreatedAt(new Date().getTime());
        chatSummary.setChangeAt(new Date().getTime());
        ChatSummary c = mongoTemplate.save(chatSummary,COLLECTION_CHAT_SUMMARY);
        log.info("save ChatSummary :{}",c);
    }
    @Override
    public ChatSummary getById(String id){
        return mongoTemplate.findOne(Query.query(Criteria.where("_id").is(new ObjectId(id))), ChatSummary.class);
    }

    @Override
    public void updateChatSummaryImage(ChatSummary chatSummary, List<String> imageList) {
        Query query = Query.query(Criteria.where("_id").is(new ObjectId(chatSummary.get_id())));
        GuideResultChatSummary guideResultChatSummary = JSON.parseObject(chatSummary.getContents(), GuideResultChatSummary.class);
        guideResultChatSummary.setImageList(imageList);
        Update update = new Update().set("contents", JSON.toJSONString(guideResultChatSummary))
                .set("changeByIdentityType", UserUtil.getRole())
                .set("changeBy", UserUtil.getUserId())
                .set("changeAt", new Date().getTime());
        mongoTemplate.updateFirst(query, update, ChatSummary.class);
    }

    @Override
    public void updateContents(ChatSummaryUpdateVO updateDTO, String groupId) {
        // 获取环信群聊基本信息，主要是为了主键List
        List<ChatRecord> records = chatRecordMongoService.listByMsgIds(
                updateDTO.getMsgIdList(),
                Arrays.asList(MsgTypeEnum.COMMON.getBusinessType(), MsgTypeEnum.TXT.getBusinessType(), MsgTypeEnum.IMG.getBusinessType(), MsgTypeEnum.AUDIO.getBusinessType(), MsgTypeEnum.VIDEO.getBusinessType()),
                groupId);
        Query query = Query.query(Criteria.where("_id").is(new ObjectId(updateDTO.getChatSummaryId())));
        Update update = new Update().set("contents", updateDTO.getContents())
                .set("changeByIdentityType", updateDTO.getChangeByIdentityType())
                .set("changeBy", updateDTO.getChangeBy())
                .set("changeAt", new Date().getTime())
                .set("recordIdList", records.stream().map(ChatRecord::get_id).collect(Collectors.toList()))
                .set("msgIdList", records.stream().map(ChatRecord::getMsgId).collect(Collectors.toList()))
                .set("cdrId", updateDTO.getCdrId());
        UpdateResult result = mongoTemplate.updateFirst(query, update, ChatSummary.class);
        log.info("updateContents UpdateResult:{} ,ChatSummaryUpdateDTO:{} ", result, updateDTO);
    }

    @Override
    public void updateWorkOrderIds(String chatSummaryId, List<Long> workOrderIds) {
        Query query = Query.query(Criteria.where("_id").is(new ObjectId(chatSummaryId)));
        Update update = new Update().set("workOrderIds", workOrderIds);
        mongoTemplate.updateFirst(query, update, ChatSummary.class);
    }

    @Override
    public List<ChatSummary> listByGroupId(String groupId){
        Query query = Query.query(Criteria.where("groupId").is(groupId)
                .and("deleteFlag").is(Boolean.FALSE));
        return mongoTemplate.find(query,ChatSummary.class);
    }

    @Override
    public PageResult<ChatSummary> page(int pageSize, int currPage){
        Query query = Query.query(Criteria.where("deleteFlag").is(Boolean.FALSE));
        long count = mongoTemplate.count(query, COLLECTION_CHAT_SUMMARY);
        query.with(Sort.by(Sort.Order.desc("createdAt"))).skip((long) (currPage - 1) * pageSize).limit(pageSize);
        List<ChatSummary> chatSummaries = mongoTemplate.find(query,ChatSummary.class);
        return new PageResult<>(chatSummaries, (int) count, pageSize, currPage);
    }

    @Override
    public PageResult<ChatSummary> page(int pageSize, int currPage, List<String> groupIds) {
        Query query = Query.query(Criteria.where("deleteFlag").is(Boolean.FALSE).and("groupId").in(groupIds));
        long count = mongoTemplate.count(query, COLLECTION_CHAT_SUMMARY);
        query.with(Sort.by(Sort.Order.desc("createdAt"))).skip((long) (currPage - 1) * pageSize).limit(pageSize);
        List<ChatSummary> chatSummaries = mongoTemplate.find(query,ChatSummary.class);
        return new PageResult<>(chatSummaries, (int) count, pageSize, currPage);
    }

    @Override
    public void updatePushStatus(String chatSummaryId, Integer pushStatus, List<String> pushGroupId){
        Query query = Query.query(Criteria.where("_id").is(new ObjectId(chatSummaryId)));
        Update update = new Update().set("pushStatus",pushStatus)
                .addToSet("pushGroupId").each(pushGroupId);
        UpdateResult result =  mongoTemplate.updateFirst(query,update,ChatSummary.class);
        log.info("updatePushStatus UpdateResult:{} ,chatSummaryId:{} ",result,chatSummaryId);
    }

    @Override
    public List<ChatSummary> getChatSummaryByWorkOrderId(Long workOrderId) {
        Query query = Query.query(Criteria.where("workOrderIds").in(workOrderId));
        return mongoTemplate.find(query, ChatSummary.class);
    }


}
