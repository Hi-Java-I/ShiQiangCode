package com.drstrong.health.im.service.mongo.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.dto.survey.DoctorRelationSurveyIllInfoDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.mq.im.UpdateRecommendInfoMsg;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.im.ImMsgInspectionRequest;
import com.drstrong.health.common.request.im.QueryImMsgRequest;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.imapi.domain.dto.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.domain.dto.ChatRecordCountDTO;
import com.drstrong.health.im.domain.dto.GroupChatRecordDTO;
import com.drstrong.health.im.domain.dto.PartGroupChatDTO;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.PayLoad;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.TypedAggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @description: mongo相关操作实现类
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Service
@Slf4j
public class ChatRecordMongoServiceImpl implements IChatRecordMongoService {

    private static final String COLLECTION_IM_CHAT_RECORD = "im_chat_record";

    @Value(value = "${health.im.everyGroupRecentChatRecord.maxSize:3}")
    private Integer everyGroupRecentChatRecordMaxSize;

    @Autowired
    private MongoTemplate mongoTemplate;

    private static final List<Integer> DIRECT_USER_ROLES = Arrays.asList(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), AccountTypeEnum.ASSISTANT.getValue());

    @Override
    public PageResult<ChatRecordVO> getChatRecord(GroupChatRecordDTO dto, Date joinTime, Integer groupType) {
        Criteria criteria = Criteria.where("to").is(dto.getGroupId());
        addTimestampCriteria(dto, criteria);
        Query query = Query.query(criteria
                // 获取医患关系的历史聊天记录需要往前加一个月 即加入时可获取到前一个月的聊天记录
                //.and("timestamp").gte(joinTime.getTime() - CommonConstant.THREE_MONTH_SECONDS)
        );
        // 医患群时，可以查看全部记录 v2.1.9；   医生团队群组时，只能查看从加入群的时间开始的历史记录  v2.2.0
        if (groupType == CommonConstant.GROUP_DOCTOR_TEAM) {
            query.addCriteria(Criteria.where("timestamp").gte(joinTime.getTime()));
        }
        if (dto.getMsgId() != null) {
            query.addCriteria(Criteria.where("msg_id").lt(dto.getMsgId()));
        }
        // 发送定向消息时，健管可能不在群里，所以健管和BD不需要添加过滤条件
        // 构造 direct_users 过滤条件
        String emUserId = UserUtil.getEmUserId(UserUtil.getUserId(), UserUtil.getRole());
        Criteria directUserCriteria = new Criteria().orOperator(
                new Criteria().andOperator(
                        Criteria.where("direct_users").exists(true).ne(Collections.emptyList()),
                        Criteria.where("direct_users").in(emUserId)
                ),
                new Criteria().orOperator(
                        Criteria.where("direct_users").exists(false),
                        Criteria.where("direct_users").is(Collections.emptyList())
                )
        );

        // 判断是否需要添加 direct_users 条件
        boolean isDirectUser = DIRECT_USER_ROLES.contains(UserUtil.getRole());
        if (!isDirectUser) {
            // 普通用户：全部都加
            query.addCriteria(directUserCriteria);
        } else {
            // 健管或 BD：仅 msg_type = 22010 的消息需要加,目前只有这一种，后面可做成配置
            Criteria msgType22010WithFilter = Criteria.where("msgType").is(MsgTypeEnum.PRESCRIPTION_INSTANCE.getBusinessType()).andOperator(directUserCriteria);
            query.addCriteria(new Criteria().orOperator(
                    Criteria.where("msgType").ne(MsgTypeEnum.PRESCRIPTION_INSTANCE.getBusinessType()), // 非 22110 不加 direct_users 限制
                    msgType22010WithFilter                 // 是 22110，则加 direct_users 限制
            ));
        }
//        if (!DIRECT_USER_ROLES.contains(UserUtil.getRole())) {
//            // 过滤定向消息可见用户
//            String emUserId = UserUtil.getEmUserId(UserUtil.getUserId(), UserUtil.getRole());
//            query.addCriteria(new Criteria().orOperator(
//                    // direct_users 字段存在且非空，并且包含目标 userid
//                    new Criteria().andOperator(
//                            Criteria.where("direct_users").exists(true).ne(Collections.emptyList()),
//                            Criteria.where("direct_users").in(emUserId)
//                    ),
//                    // direct_users 字段为空或者不存在
//                    new Criteria().orOperator(
//                            Criteria.where("direct_users").exists(false),
//                            Criteria.where("direct_users").is(Collections.emptyList())
//                    )));
//        }
        long count = mongoTemplate.count(query, COLLECTION_IM_CHAT_RECORD);
        query.with(Sort.by(Sort.Order.desc("msg_id"))).skip((dto.getPage() - 1) * dto.getPageSize()).limit(dto.getPageSize());
        List<ChatRecord> records = new ArrayList<>();
        if (count != 0) {
            records = mongoTemplate.find(query, ChatRecord.class);
        }
        List<ChatRecordVO> recordVOS = chatRecordTurnVO(records);
        return new PageResult<>(recordVOS, (int) count, dto.getPageSize(), dto.getPage());
    }

    public List<ChatRecordVO> getRecentGroupChatRecord(String groupId) {
        List<ChatRecord> chatRecords = mongoTemplate.find(Query.query(Criteria.where("to").is(groupId).and("msgType").is(MsgTypeEnum.TXT.getBusinessType()))
                .with(Sort.by(Sort.Order.desc("msg_id"))).limit(10), ChatRecord.class);
        return chatRecordTurnVO(chatRecords);
    }

    private void addTimestampCriteria(GroupChatRecordDTO dto, Criteria criteria) {
        // 医助项目 加上开始和结束时间限制
        Criteria start = null;
        Criteria end = null;
        if (dto.getStartTime() != null) {
            start = Criteria.where("timestamp").gte(dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            end = Criteria.where("timestamp").lte(dto.getEndTime());
        }
        if (start != null && end != null) {
            criteria.andOperator(start, end);
        }
        if (start != null && end == null) {
            criteria.andOperator(start);
        }
        if (start == null && end != null) {
            criteria.andOperator(end);
        }
    }

    @Override
    public List<ChatRecord> listLatestChatRecord(List<String> groupIds) {
        // 获取医患关系的历史聊天记录需要往前加一个月 即加入时可获取到前一个月的聊天记录
        List<ChatRecord> records = new ArrayList<>();
        for (String groupId : groupIds) {
            List<ChatRecord> chatRecords = mongoTemplate.find(Query.query(Criteria.where("to").is(groupId)
                            .and("msgStatus").is(0)).with(Sort.by(Sort.Order.desc("msg_id"))).limit(1),
                    ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
            if (!CollectionUtils.isEmpty(chatRecords)) {
                records.add(chatRecords.get(0));
            }
        }
        return records;
    }

    @Override
    public List<ChatRecord> patientListLatestChatRecord(List<String> groupIds) {
        List<ChatRecord> records = new ArrayList<>();
        for (String groupId : groupIds) {
            ChatRecord validRecord = findPatientLatestValidRecord(groupId);
            if (validRecord != null) {
                records.add(validRecord);
            }
        }
        return records;
    }
    private ChatRecord findPatientLatestValidRecord(String groupId) {
        int skip = 0;
        while (true) {
            if (skip > 10) {
                return null;
            }
            // 按 msg_id 倒序，从最新开始取
            Query query = Query.query(Criteria.where("to").is(groupId).and("msgStatus").is(0))
                    .with(Sort.by(Sort.Order.desc("msg_id"))).skip(skip).limit(1);
            ChatRecord record = mongoTemplate.findOne(query, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
            if (record == null) {
                return null;
            }
            // 判断是否需要跳过
            if (record.getMsgType() != null && record.getMsgType() == 29005) {
                try {
                    Map<String, Object> body = record.getPayload().getBodies().get(0);
                    Map<String, String> customExts = (Map<String, String>) body.get("customExts");
                    if (customExts != null) {
                        Object businessType = customExts.get("businessType");
                        if (businessType != null && StrUtil.toString(ChatSummaryTypeEnum.PRESCRIPTION_WAIT_BUY.getCode()).equals(String.valueOf(businessType))) {
                            skip++; // 跳过这条，继续往上找
                            continue;
                        }
                    }
                } catch (Exception e) {
                   log.error("患者最后一条消息查询异常", e);
                }
            }
            return record;
        }
    }

    @Override
    public List<ChatRecord> listLatestChatRecordNoAdmin(List<String> groupIds, LocalDateTime dateTime) {
        List<ChatRecord> chatRecords = new ArrayList<>();
        for (String groupId : groupIds) {
            Query query = new Query();
            query.addCriteria(Criteria.where("to").is(groupId));
            query.addCriteria(Criteria.where("from").nin(ImAdminEnum.getAllValue()));
            if (dateTime != null) {
                long timestampMillis = dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                query.addCriteria(Criteria.where("timestamp").gte(timestampMillis));
            }
            query.with(Sort.by(Sort.Direction.DESC, "timestamp"));
            query.limit(1);

            ChatRecord record = mongoTemplate.findOne(query, ChatRecord.class);
            if (record != null) {
                chatRecords.add(record);
            }
        }
        return chatRecords;
    }




    @Override
    public CommonResponse<Void> recommendInvalid(Long msgId) {
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (record == null) {
            return CommonResponse.fail("消息不存在");
        }
        PayLoad payload = record.getPayload();

        Map<String, String> customExts = (Map<String, String>) payload.getBodies().get(0).get("customExts");
        if (customExts.get("invalid") != null) {
            customExts.put("invalid", "1");
        }
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("recommendInvalid result: msgId={}, matchedCount={}, modifiedCount={}",
                msgId, result.getMatchedCount(), result.getModifiedCount());
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> orderInvalid(OrderInvalidDTO dto) {
        List<ChatRecord> records = mongoTemplate.find(Query.query(Criteria.where("to").is(dto.getGroupId())
                .and("msgType").is(dto.getMsgType())), ChatRecord.class);
        if (CollectionUtils.isEmpty(records)) {
            return CommonResponse.fail("未查询到该消息");
        }
        List<ChatRecord> list = records.stream().filter(i -> {
            Map<String, String> customExts;
            try {
                customExts = (Map<String, String>) i.getPayload().getBodies().get(0).get("customExts");
            } catch (Exception e) {
                return false;
            }
            return dto.getConsultId().toString().equals(customExts.get("consultId"));
        }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.fail("未找到对应问诊的支付消息");
        }
        if (list.size() > 1) {
            return CommonResponse.fail("异常数据,匹配到多条");
        }
        ChatRecord chatRecord = list.get(0);
        PayLoad payload = chatRecord.getPayload();

        Map<String, String> map = (Map<String, String>) payload.getBodies().get(0).get("customExts");
        map.put("canceled", "1");

        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(chatRecord.getMsgId()))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("recommendInvalid result: msgId={}, matchedCount={}, modifiedCount={}",
                chatRecord.getMsgId(), result.getMatchedCount(), result.getModifiedCount());
        return CommonResponse.success();
    }


    @Override
    public CommonResponse<Void> updateOfflineCaseMessageData(MessageDadaDTO messageDadaDTO) {
        Long msgId = Long.valueOf(messageDadaDTO.getMsgId());
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (record == null) {
            return CommonResponse.fail("消息不存在");
        }
        if ( !MsgTypeEnum.OFFLINE_EMR.getBusinessType().equals(record.getMsgType())){
            return CommonResponse.fail("消息 id 有误");
        }

        PayLoad payload = record.getPayload();
        Map<String, Object> stringObjectMap = payload.getBodies().get(0);
        Map<String, String> customExts = (Map<String, String>) stringObjectMap.get("customExts");

        String ucPatientId = customExts.get("ucPatientId");
        String id = customExts.get("id");

        if (!Objects.equals(ucPatientId, messageDadaDTO.getUcUserId()) || !Objects.equals(id, messageDadaDTO.getCaseId())){
            return CommonResponse.fail("暂无修改权限");
        }

        customExts.clear();
        Map<String, Object> data = messageDadaDTO.getData();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            customExts.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        stringObjectMap.put("customExts", customExts);
        payload.setBodies(Arrays.asList(stringObjectMap));

        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("updateOfflineCaseMessage result: msgId={}, matchedCount={}, modifiedCount={}",
                msgId, result.getMatchedCount(), result.getModifiedCount());
        return CommonResponse.success();
    }


    @Override
    public Boolean getMessageFromDoctor(String groupId, Long owner, Long timestamp) {
        Query query = Query.query(Criteria.where("to").is(groupId).and("from").is(owner.toString())
                .and("timestamp").gte(timestamp).and("msgStatus").is(0));
        long count = mongoTemplate.count(query, ChatRecord.class);
        log.info("getMessageFromDoctor,groupId={}, ucDoctorId={}, doctor send msg count:{}", groupId, timestamp, count);
        return count > 0;
    }
    @Override
    public List<ChatRecord> listGroupMessagesWithTimestamp(String groupId, Long from, Long timestamp) {
        Query query = Query.query(Criteria.where("to").is(groupId).and("from").is(from.toString())
                .and("timestamp").gt(timestamp).and("msgStatus").is(0));
        query.fields().include("msgType");
        List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);
        log.info("listMessagesFromDoctorWithTime,groupId={}, from={}, timestamp={},chatRecords:{}", groupId, from, timestamp, chatRecords);
        return chatRecords;
    }

    @Override
    public List<ChatRecord> listGroupMessagesWithTime(String groupId, Long from, Long startTime, Long endTime) {
        Query query = Query.query(Criteria.where("to").is(groupId).and("from").is(from.toString())
                .and("timestamp").gt(startTime).lt(endTime).and("msgStatus").is(0));
        query.fields().include("msgType");
        List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);
        log.info("listMessagesFromDoctorWithTime,groupId={}, from={}, startTime={},endTime={}, chatRecords:{}", groupId, from, startTime,endTime, chatRecords);
        return chatRecords;
    }

    @Override
    public List<ChatRecord> listGroupMessagesWithTime(String groupId, String from, Long startTime, Long endTime , List<Integer> msgTypeList) {

        Criteria criteria = Criteria.where("to").is(groupId).and("from").is(from)
                .and("timestamp").gt(startTime).lt(endTime).and("msgStatus").is(0);
        if (!CollectionUtils.isEmpty(msgTypeList)){
            Criteria msgTypeCriteria = Criteria.where("msgType").in(msgTypeList);
            criteria.andOperator(msgTypeCriteria);
        }
        Query query = Query.query(criteria);
        query.fields().include("msg_id");
        List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);
        log.info("listMessagesFromDoctorWithTime,groupId={}, from={}, startTime={},endTime={}, chatRecords:{}", groupId, from, startTime,endTime, chatRecords);
        return chatRecords;
    }

    @Override
    public List<ChatRecordVO> listGroupMessagesWithTimeV2(String groupId, String from, Long startTime, Long endTime, List<Integer> msgTypeList) {
        log.info("listGroupMessagesWithTimeV2,groupId={}, from={}, startTime={},endTime={}", groupId, from, startTime, endTime);
        Criteria criteria = Criteria.where("to").is(groupId).and("from").is(from)
                .and("timestamp").gt(startTime).lt(endTime).and("msgStatus").is(0);
        if (!CollectionUtils.isEmpty(msgTypeList)) {
            Criteria msgTypeCriteria = Criteria.where("msgType").in(msgTypeList);
            criteria.andOperator(msgTypeCriteria);
        }
        Query query = Query.query(criteria);
        List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);
        return chatRecordTurnVO(chatRecords);
    }

    @Override
    public List<ChatRecord> listGroupsMessagesWithTime(List<String> groupIdList, String from, Long startTime, Long endTime, List<Integer> msgTypeList,List<Integer> notMsgTypeList) {
        Criteria criteria = Criteria.where("to").in(groupIdList).and("from").is(from)
                .and("timestamp").gte(startTime).lte(endTime).and("msgStatus").is(0);
        if (!CollectionUtils.isEmpty(msgTypeList)){
            Criteria msgTypeCriteria = Criteria.where("msgType").in(msgTypeList);
            criteria.andOperator(msgTypeCriteria);
        }
        if (!CollectionUtils.isEmpty(notMsgTypeList)){
            Criteria msgTypeCriteria = Criteria.where("msgType").nin(notMsgTypeList);
            criteria.andOperator(msgTypeCriteria);
        }
        Query query = Query.query(criteria);
        List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);
        log.info("listMessagesFromDoctorWithTime,groupId={}, from={}, startTime={},endTime={}, chatRecords:{}", groupIdList, from, startTime,endTime, chatRecords);
        return chatRecords;
    }

    @Override
    public List<ChatRecord> listGroupsMessagesByImChatRecordRequest(ImChatRecordRequest request) {
        Assert.isTrue(Objects.nonNull(request.getGroupIds()) && Objects.nonNull(request.getStartTime()) && Objects.nonNull(request.getEndTime()));
        Criteria criteria =
                Criteria.where("to").in(request.getGroupIds())
                        .and("timestamp").gte(request.getStartTime()).lte(request.getEndTime())
                        .and("msgStatus").is(0);
        if (!CollectionUtils.isEmpty(request.getMsgTypeList())){
            criteria.and("msgType").in(request.getMsgTypeList());
        }
        if (!CollectionUtils.isEmpty(request.getNotMsgTypeList())){
            criteria.and("msgType").nin(request.getNotMsgTypeList());
        }
        // 增加消息发送人类型
        if (Objects.nonNull(request.getUserType()) && Objects.isNull(request.getUcUserId())){
            String pattern = getEmUserIdPattern(request.getUserType());
            criteria.and("from").regex(pattern);
        }
        // 增加消息发送人
        if (Objects.nonNull(request.getUserType()) && Objects.nonNull(request.getUcUserId()) ){
            String emUserId = UserUtil.getEmUserId(request.getUcUserId(), request.getUserType());
            criteria.and("from").is(emUserId);
        }
        Query query = Query.query(criteria);
        log.info("listMessagesFromDoctorWithTime mongoJsonQuery:{}", query.getQueryObject().toJson());
        List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);
        log.info("listMessagesFromDoctorWithTime ImChatRecordRequest:{}", request);
        return chatRecords;
    }

    public static String getEmUserIdPattern(Integer accountType) {
        if (AccountTypeEnum.isDoctor(accountType)) {
            return "[0-9]";
        } else if (AccountTypeEnum.isPatient(accountType)) {
            return "^p[0-9]";
        } else if (AccountTypeEnum.isAssistant(accountType)) {
            return  "^a[0-9]";
        } else if (AccountTypeEnum.isDoctorAssistant(accountType)) {
            return "^z[0-9]";
        } else {
            return AccountTypeEnum.isDoctorHelper(accountType) ? "^h[0-9]" : "";
        }
    }

    @Override
    public PageResult<ChatRecordVO> getUserChatRecord(Integer page, Integer pageSize, String lastMsgId, String from, String to) {
        Query query = Query.query(Criteria.where("to").is(to).and("from").is(from).and("chat_type").is("chat"));
        if (StringUtils.isNotEmpty(lastMsgId)) {
            query.addCriteria(Criteria.where("msg_id").lt(lastMsgId));
        }
        long count = mongoTemplate.count(query, COLLECTION_IM_CHAT_RECORD);
        List<ChatRecord> records = new ArrayList<>();
        if (count != 0) {
            query.with(Sort.by(Sort.Order.desc("msg_id"))).skip((page - 1) * pageSize).limit(pageSize);
            records = mongoTemplate.find(query, ChatRecord.class);
        }
        List<ChatRecordVO> recordVOS = chatRecordTurnVO(records);
        return new PageResult<>(recordVOS, (int) count, pageSize, page);
    }

    @Override
    public Boolean getMessageFromBDOrDA(String groupId, Long timestamp) {
        String bDpattern = "^a[0-9]";
        String dApattern = "^z[0-9]";
        Criteria bdCriteria = Criteria.where("to").is(groupId)
                .and("timestamp").gte(timestamp)
                .and("msgStatus").is(0)
                .and("from").regex(bDpattern);
        Criteria daCriteria = Criteria.where("to").is(groupId)
                .and("timestamp").gte(timestamp)
                .and("msgStatus").is(0)
                .and("from").regex(dApattern);
        Criteria criteria = new Criteria();
        Query query = Query.query(criteria.orOperator(bdCriteria, daCriteria));
        long count = mongoTemplate.count(query, ChatRecord.class);
        return count > 0;
    }

    /**
     * 转VO
     *
     * @param chatRecords
     * @return {@link List< ChatRecordVO>}
     * @author lx
     * @date 2021/11/12 16:44
     */
    private  List<ChatRecordVO> chatRecordTurnVO(List<ChatRecord> chatRecords){
        List<ChatRecordVO> recordVOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(chatRecords)) {
            return recordVOS;
        }
        for (ChatRecord record : chatRecords) {
            ChatRecordVO vo = BeanMapper.map(record, ChatRecordVO.class);
            Map<String, Object> map = record.getPayload().getBodies().get(0);
            vo.setMsgId(record.getMsgId())
                    .setChatType(record.getChat_type())
                    .setExt(record.getPayload().getExt())
                    .setBodies(map);

            // 处理自定义的消息   将"customExts"中的字段往外面提一层（因为种种原因导致）
            if (map.keySet().contains("customExts")) {
                Map<String, Object> exts = (Map<String, Object>) map.get("customExts");
                map.putAll(exts);
                map.remove("customExts");
            }
            recordVOS.add(vo);
        }
        recordVOS.sort(Comparator.comparing(ChatRecordVO::getMsgId));
        return recordVOS;
    }




    // TODO 消息类型(图片，视频) 待确认  分组查询限制数量
    /** {@link com.drstrong.health.common.enums.MsgTypeEnum} */
    @Override
    public List<ChatRecordCountDTO> listGroupByToGeTimestamp(Set<String> toList, Long timestamp) {
        Criteria query = Criteria.where("to").in(toList)
                .and("timestamp").gt(timestamp)
                .and("msgType").in(Arrays.asList(20000,20001,20002,20003,20004));

        TypedAggregation<ChatRecord> agg = Aggregation.newAggregation(ChatRecord.class,
                Aggregation.match(query),
                Aggregation.group("to")
                        .count().as("count"));
        AggregationResults<ChatRecordCountDTO>  documents =  mongoTemplate.aggregate(agg, ChatRecordCountDTO.class);
        return documents.getMappedResults().stream().filter(i->i.getCount() > 0).collect(Collectors.toList());
    }

    @Override
    public List<ChatRecord> listByMsgIds(Collection<Long> msgIds, Collection<Integer> msgTypes , String to) {
        Query query = Query.query(
                Criteria.where("to").in(to)
                .and("msg_id").in(msgIds)
                .and("msgType").in(msgTypes)
        );
        return mongoTemplate.find(query,ChatRecord.class);
    }

    @Override
    public List<ChatRecord> listByMsgIds(Collection<Long> msgIds) {
        Query query = Query.query(
                Criteria.where("msg_id").in(msgIds)
        );
        return mongoTemplate.find(query,ChatRecord.class);
    }

    @Override
    public ChatRecord getByMsgId(Long msgId) {
        Query query = Query.query(
                Criteria.where("msg_id").is(msgId)
        );
        return mongoTemplate.findOne(query, ChatRecord.class);
    }

    @Override
    public List<ChatRecordVO> listVOByMsgIds(Collection<Long> msgIds) {
        Query query = Query.query(
                Criteria.where("msg_id").in(msgIds)
        );
        List<ChatRecord> records = mongoTemplate.find(query,ChatRecord.class);
        List<ChatRecordVO> recordVOS = chatRecordTurnVO(records);
        return recordVOS;
    }

    @Override
    public ChatRecord getEmUserIdAndGroupIdByMsgId(Long msgId) {
        Query query = Query.query(
                Criteria.where("msg_id").is(msgId)
        );
        query.fields().include("from");
        query.fields().include("to");
        return mongoTemplate.findOne(query, ChatRecord.class);
    }

    @Override
    public List<ChatRecord> getGroupLastLimitChatRecords(GroupLastLimitChatRecordDTO dto) {
        Query query = buildGroupLastLimitChatRecordQuery(dto);
        return mongoTemplate.find(query, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
    }

    private Query buildGroupLastLimitChatRecordQuery(GroupLastLimitChatRecordDTO groupChatRecordLimitDTO) {
        String groupId = groupChatRecordLimitDTO.getGroupId();
        Criteria criteria = Criteria.where("to").is(groupId)
                .and("msgStatus").is(0);
        Long msgId = groupChatRecordLimitDTO.getMsgId();
        if (!Objects.isNull(msgId)) {
            criteria.and("msg_id").lte(msgId);
        }
        List<Integer> msgTypeList = groupChatRecordLimitDTO.getMsgTypeList();
        if (!CollectionUtils.isEmpty(msgTypeList)) {
            criteria.and("msgType").in(msgTypeList);
        }
        return Query.query(criteria)
                .with(Sort.by(Sort.Order.desc("msg_id")))
                .limit(Objects.isNull(groupChatRecordLimitDTO.getLimit()) ? CommonConstant.DEFAULT_MSG_LIMIT : groupChatRecordLimitDTO.getLimit());
    }

    @Override
    public List<ChatRecordVO> getPartRecordByIdAndTime(PartGroupChatDTO dto) {
        Criteria criteria = Criteria.where("to").is(dto.getGroupId());
        Criteria start = Criteria.where("timestamp").gte(dto.getStartTime());
        Criteria end = Criteria.where("timestamp").lte(dto.getEndTime());
        criteria.andOperator(start, end);
        Query query = Query.query(criteria);
        query.with(Sort.by(Sort.Order.desc("msg_id")));
        List<ChatRecord> records = mongoTemplate.find(query, ChatRecord.class);
        return chatRecordTurnVO(records);
    }

    @Override
    public List<ChatRecordVO> getNonAdminMsgAndTime(List<String> adminRoleList,Long startTime, Long endTime, String groupId) {
        Criteria criteria = Criteria.where("to").is(groupId);
        Criteria from = Criteria.where("from").nin(adminRoleList);
        Criteria start = Criteria.where("timestamp").gte(startTime);
        Criteria end = Criteria.where("timestamp").lte(endTime);
        Criteria status = Criteria.where("msgStatus").is(0);
        criteria.andOperator(from, start, end, status);
        Query query = Query.query(criteria);
        query.with(Sort.by(Sort.Order.desc("msg_id")));
        List<ChatRecord> records = mongoTemplate.find(query, ChatRecord.class);
        return chatRecordTurnVO(records);
    }

    @Override
    public Boolean updateToByGroupId(String groupId, String newGroupId) {
        Criteria criteria = Criteria.where("to").is(groupId);
        Query query = Query.query(criteria);
        UpdateResult result  =  mongoTemplate.updateMulti(query
                , new Update().set("to", newGroupId), ChatRecord.class);
        log.info("updateToByGroupId result: matchedCount={}, modifiedCount={}"
                , result.getMatchedCount(), result.getModifiedCount());
        return result.getModifiedCount() > 0;
    }

    @Override
    public void updateAIGuideReply(Long msgId) {
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (record == null || !MsgTypeEnum.AI_GUIDE_MSG.getBusinessType().equals(record.getMsgType())) {
            return;
        }
        PayLoad payload = record.getPayload();
        Map<String, String> customExts = (Map<String, String>) payload.getBodies().get(0).get("customExts");
        if (CollectionUtil.isNotEmpty(customExts) && Objects.nonNull(customExts.get("replyFlag"))) {
            customExts.put("replyFlag", "true");
        }
        mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId)), new Update().set("payload", payload), ChatRecord.class);
    }


    @Override
    public ChatRecord updateEvaluation(EvaluationDTO dto) {

        Long msgId = dto.getMsgId();
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (record == null) {
            return null;
        }
        PayLoad payload = record.getPayload();
        Map<String, String> customExts = (Map<String, String>) payload.getBodies().get(0).get("customExts");
        if (customExts.get("flowResultStatus") != null && Objects.nonNull(dto.getFlowResultStatus())) {
            customExts.put("flowResultStatus", dto.getFlowResultStatus().toString());
        }
        if (customExts.get("evaluateResult") != null && Objects.nonNull(dto.getEvaluateResult())) {
            customExts.put("evaluateResult", dto.getEvaluateResult().toString());
        }
        if (StringUtils.isNotBlank(dto.getMedicationEndDate())) {
            customExts.put("medicationEndDate", dto.getMedicationEndDate());
        }
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("efficacyEvaluation result: msgId={}, matchedCount={}, modifiedCount={}",
                msgId, result.getMatchedCount(), result.getModifiedCount());

        return record;
    }

    @Override
    public List<ChatRecord> listMsgByGroupIdsAndUserType(Collection<String> groupIds, Integer userType, Long startTime, Long endTime , List<Integer> msgTypeList,List<Integer> notMsgTypeList) {
        String daPattern = "^z[0-9]";
        String bdPattern = "^a[0-9]";
        String pPattern =  "^p[0-9]";
        Criteria criteria = Criteria.where("to").in(groupIds);
        if(Objects.equals(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), userType)){
            criteria.and("from").regex(daPattern);
        }
        if(Objects.equals(AccountTypeEnum.ASSISTANT.getValue(), userType)){
            criteria.and("from").regex(bdPattern);
        }
        if(Objects.equals(AccountTypeEnum.PATIENT.getValue(), userType)){
            criteria.and("from").regex(pPattern);
        }
        Criteria timestampQ = Criteria.where("timestamp").lte(endTime).gte(startTime);
        criteria.andOperator(timestampQ);
        if (!CollectionUtils.isEmpty(msgTypeList)){
            Criteria msgTypeCriteria = Criteria.where("msgType").in(msgTypeList);
            criteria.andOperator(msgTypeCriteria);
        }
        if (!CollectionUtils.isEmpty(notMsgTypeList)){
            Criteria msgTypeCriteria = Criteria.where("msgType").nin(notMsgTypeList);
            criteria.andOperator(msgTypeCriteria);
        }
        Query query = Query.query(criteria);
        List<ChatRecord> records = mongoTemplate.find(query, ChatRecord.class);
        return records;
    }

    @Override
    public CommonResponse<Void> doctorSurveySelected(Long msgId, String illnessName) {
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (record == null) {
            return CommonResponse.fail("消息不存在");
        }
        PayLoad payload = record.getPayload();

        Map<String, String> customExts = (Map<String, String>) payload.getBodies().get(0).get("customExts");
        if (customExts.get("illInfoListStr") != null) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                List<DoctorRelationSurveyIllInfoDTO> illInfoList = objectMapper.readValue(customExts.get("illInfoListStr").toString(), new TypeReference<List<DoctorRelationSurveyIllInfoDTO>>() {});
                illInfoList.forEach(item -> {
                    if (Objects.equals(item.getIllnessName(), illnessName)) {
                        item.setSelectFlag(1);
                    }
                });
                String itemString = JSONArray.parseArray(JSON.toJSONString(illInfoList)).toString();
                customExts.put("illInfoListStr", itemString);
            } catch (Exception e) {
                log.error("将卡片消息中的疾病名称改为已选择状态处理失败");
            }
        }
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("doctorSurveySelected result: msgId={}, matchedCount={}, modifiedCount={}", msgId, result.getMatchedCount(), result.getModifiedCount());
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> satisfactionEvaluationInvalid(Long msgId) {
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (record == null) {
            return CommonResponse.fail("消息不存在");
        }
        PayLoad payload = record.getPayload();

        Map<String, String> customExts = (Map<String, String>) payload.getBodies().get(0).get("customExts");
        if (customExts.get("invalidFlag") != null) {
            customExts.put("invalidFlag", String.valueOf(YesNoEnum.YES.getValue()));
        }
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("satisfactionEvaluationInvalid result: msgId={}, matchedCount={}, modifiedCount={}", msgId, result.getMatchedCount(), result.getModifiedCount());
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> operateSuggestJoinGroup(Long msgId) {
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (record == null) {
            return CommonResponse.fail("消息不存在");
        }
        PayLoad payload = record.getPayload();
        Map<String, String> customExts = (Map<String, String>) payload.getBodies().get(0).get("customExts");
        if (customExts.get("operateFlag") != null) {
            customExts.put("operateFlag", "1");
        }
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("operateSuggestJoinGroup result: msgId={}, matchedCount={}, modifiedCount={}", msgId, result.getMatchedCount(), result.getModifiedCount());
        return CommonResponse.success();
    }

    @Override
    public ChatRecord getRecentChatRecord(List<String> groupIdList, String from, List<Integer> msgTypeList, List<Integer> notMsgTypeList) {
        Criteria criteria = Criteria.where("to").in(groupIdList).and("from").is(from)
                .and("msgStatus").is(0);
        if (!CollectionUtils.isEmpty(msgTypeList)){
            Criteria msgTypeCriteria = Criteria.where("msgType").in(msgTypeList);
            criteria.andOperator(msgTypeCriteria);
        }
        if (!CollectionUtils.isEmpty(notMsgTypeList)){
            Criteria msgTypeCriteria = Criteria.where("msgType").nin(notMsgTypeList);
            criteria.andOperator(msgTypeCriteria);
        }
        Query query = Query.query(criteria)
                .with(Sort.by(Sort.Order.desc("msg_id")))
                .limit(1);
        List<ChatRecord> list = mongoTemplate.find(query, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
        if (CollUtil.isNotEmpty(list)) {
            return list.get(0);
        } else {
            return null;
        }
    }

    @Override
    public List<ChatRecord> getEveryGroupRecentChatRecord(List<String> groupIdList, List<Integer> msgTypeList, List<Integer> notMsgTypeList, Long timeStamp) {
        if (CollectionUtil.isEmpty(groupIdList)) {
            return Lists.newArrayList();
        }
        // 初始化 Criteria
        Criteria baseCriteria = Criteria.where("msgStatus").is(0);
        if (!CollectionUtils.isEmpty(msgTypeList)) {
            baseCriteria.and("msgType").in(msgTypeList);
        }
        if (!CollectionUtils.isEmpty(notMsgTypeList)) {
            baseCriteria.and("msgType").nin(notMsgTypeList);
        }
        if (null != timeStamp) {
            baseCriteria.and("timestamp").gt(timeStamp);
        }

        // MongoDB Template 查询结果集合
        List<ChatRecord> results = new ArrayList<>();

        if (groupIdList.size() > everyGroupRecentChatRecordMaxSize) {
            // **原始逻辑处理**（使用聚合框架）
            Criteria criteria = baseCriteria.and("to").in(groupIdList);
            Aggregation aggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.group("to").max("msg_id").as("msg_id"),
                    Aggregation.lookup(COLLECTION_IM_CHAT_RECORD, "msg_id", "msg_id", "lookup_result"),
                    Aggregation.unwind("lookup_result"),
                    Aggregation.project("msg_id", "lookup_result.timestamp", "lookup_result.to")
            );
            AggregationResults<ChatRecord> documents = mongoTemplate.aggregate(
                    aggregation, COLLECTION_IM_CHAT_RECORD, ChatRecord.class);
            results = documents.getMappedResults();
        } else {
            // **优化逻辑处理**（单独查询每个 groupId）
            for (String groupId : groupIdList) {
                // 构建单独查询的 Criteria
                Criteria singleCriteria = Criteria.where("to").is(groupId).andOperator(baseCriteria);

                // 查询最大 msg_id 的记录
                Query query = new Query(singleCriteria)
                        .with(Sort.by(Sort.Direction.DESC, "msg_id"))
                        .limit(1);
                ChatRecord record = mongoTemplate.findOne(query, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
                if (record != null) {
                    results.add(record);
                }
            }
        }

        // 返回最终结果
        return results;
    }

    @Override
    public CommonResponse<Void> updateReversedConfirmStatus(Long msgId, Integer reserveState) {
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (record == null) {
            return CommonResponse.fail("消息不存在");
        }
        PayLoad payload = record.getPayload();
        Map<String, String> customExts = (Map<String, String>) payload.getBodies().get(0).get("customExts");
        if (customExts.get("reserveState") != null) {
            customExts.put("reserveState", String.valueOf(reserveState));
        }
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("updateReversedConfirmStatus result: msgId={}, matchedCount={}, modifiedCount={}",
                msgId, result.getMatchedCount(), result.getModifiedCount());
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Integer> updateRecomBuyFlag(String groupId, List<Long> recomIds) {
        // 查询to=groupId, msgType=西药审核通过 22002   中药审核通过 22001 的最后 recomIds.size 条数据
        List<Integer> msgTypes = Arrays.asList(MsgTypeEnum.WESTERN_RECOMMEND.getBusinessType(), MsgTypeEnum.CHINESE_RECOMMEND.getBusinessType());
        Query query = Query.query(Criteria.where("to").is(groupId).and("msgType").in(msgTypes))
                .with(Sort.by(Sort.Order.desc("msg_id")))
                .limit(recomIds.size());
        List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
        log.info("updateRecomBuyFlag updateRecomBuyFlag select chatRecords={}", chatRecords);
        if (CollectionUtil.isEmpty(chatRecords)) {
            return CommonResponse.success();
        }
        int count = 0;
        for (ChatRecord chatRecord : chatRecords) {
            PayLoad payload = chatRecord.getPayload();
            Map<String, String> customExts = (Map<String, String>) payload.getBodies().get(0).get("customExts");
            log.info("updateRecomBuyFlag recomIds = {}, customExts={}", recomIds, customExts);
            if (customExts.get("recommandId") != null && recomIds.contains(Long.valueOf(customExts.get("recommandId")))) {
                customExts.put("buyFlag", "1");
                UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(chatRecord.getMsgId()))
                        , new Update().set("payload", payload), ChatRecord.class);
                if (result.getModifiedCount() > 0) {
                    count++;
                }
            }
        }

        return CommonResponse.success(count);
    }

    @Override
    public ChatRecord getLastMsgRecord(Long ucUserId, Integer userType) {
        Query query = Query.query(Criteria.where("from").is(UserUtil.getEmUserId(ucUserId, userType)))
                .with(Sort.by(Sort.Order.desc("timestamp")))
                .limit(1);
        ChatRecord chatRecord = mongoTemplate.findOne(query, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
        return chatRecord;
    }

    @Override
    public List<ChatRecord> getChatRecordsByTimestampAndTo(Set<String> groupIdList, Long baseTime) {
        // 只查询基本的消息类型
        List<Integer> msgTypeList = Arrays.asList(MsgTypeEnum.TXT.getBusinessType(), MsgTypeEnum.IMG.getBusinessType()
                , MsgTypeEnum.AUDIO.getBusinessType(), MsgTypeEnum.VIDEO.getBusinessType(), MsgTypeEnum.FILE.getBusinessType());
        Criteria criteria = Criteria.where("to").in(groupIdList).and("timestamp").gt(baseTime).and("msgType").in(msgTypeList);
        Query query = Query.query(criteria);
        query.fields().include("msg_id");
        query.fields().include("msgType");
        query.fields().include("from");
        query.fields().include("to");
        query.fields().include("timestamp");
        query.with(Sort.by(Sort.Order.desc("msg_id")));
        return mongoTemplate.find(query, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
    }

    @Override
    public Long getMsgIndex(String groupId, Long msgId) {
        Criteria criteria = Criteria.where("to").is(groupId).and("msg_id").gt(msgId);
        long count = mongoTemplate.count(Query.query(criteria), COLLECTION_IM_CHAT_RECORD);
        return count + 1;
    }

    /**
     * 当小结内容修改后，需要修改聊天记录里显示的内容
     *
     * @param chatSummaryId 聊天小结是唯一的，直接去找
     * @param contents
     * @param groupId 群聊ID（通过对应to的查询，找到对应的聊天记录）
     * @see MsgTypeEnum (29005聊天小结的枚举)
     */
    @Override
    public void updateSummaryContentInHistory(String chatSummaryId, String contents, String groupId) {
        // 通过groupId和29005的枚举值进行查找该聊天记录里面的所有小结，然后将对应的小结ID的内容进行修改
        // 定义查询条件：根据 groupId 和 msgType 过滤
        Query query = new Query();
        query.addCriteria(Criteria.where("to").is(groupId).and("msgType").is(MsgTypeEnum.PUSH_CHAT_SUMMARY.getBusinessType()));
        // 获取聊天记录集合
        List<ChatRecord> records = mongoTemplate.find(query, ChatRecord.class);
        for (ChatRecord record : records) {
            for (Map<String, Object> body : record.getPayload().getBodies()) {
                Map<String, Object> customExts = (Map<String, Object>) body.get("customExts");
                if (customExts != null && chatSummaryId.equals(customExts.get("chatSummaryId"))) {
                    customExts.put("contents", contents); // 更新内容
                }
            }
            // 保存更新后的记录
            mongoTemplate.save(record);
        }
    }

    @Override
    public List<ChatRecord> getChatRecordsByGroupIdAndMsgType(String groupId, Integer msgType, Integer msgNum) {
        Criteria criteria = Criteria.where("to").is(groupId)
                .and("msgType").is(msgType)
                .and("msgStatus").ne(-1);
        Query query = Query.query(criteria);
        query.fields().include("msg_id");
        query.fields().include("msgType");
        query.fields().include("payload");
        query.fields().include("timestamp");
        query.with(Sort.by(Sort.Order.desc("msg_id"))).limit(msgNum);
        return mongoTemplate.find(query, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
    }

    /**
     * PATIENT(0, "患者"),
     *     DOCTOR(1, "医生"),
     *     ASSISTANT(6, "BD"),
     *     DOCTOR_ASSISTANT(7, "医生助手"),
     *     DOCTOR_HELPER(8, "辅助医生"),
     *     TREASURER(9, "财务人员");
     *
     *     PATIENT(1, "患者"),
     *     DOCTOR(2, "医生"),
     *     ASSISTANT(3, "BD"),
     *     DOCTOR_ASSISTANT(4, "医生助手"),
     * @param request
     * @return
     */
    @Override
    public List<ImMsgRecordVO> getChatRecordsByGroupIdAndTime(ImMsgInspectionRequest request) {
        // 获取该群里时间段的所有消息(筛选出这个人的消息记录)
        Criteria criteria = Criteria.where("to").is(request.getGroupId())
                .and("from").is(UserUtil.getEmUserId(request.getUcUserId(), AccountTypeEnum.getUserTypeByAccountType(request.getUserRole())));
        Criteria start = Criteria.where("timestamp").gte(request.getStartTime().getTime());
        Criteria end = Criteria.where("timestamp").lte(request.getEndTime().getTime());
        criteria.andOperator(start, end);
        Query query = Query.query(criteria);
        query.with(Sort.by(Sort.Order.desc("msg_id")));
        List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);
        List<ImMsgRecordVO> imMsgRecordVOList = new ArrayList<>();
        if (CollectionUtils.isEmpty(chatRecords)) {
            return imMsgRecordVOList;
        }
        for (ChatRecord record : chatRecords) {
            ImMsgRecordVO vo = BeanMapper.map(record, ImMsgRecordVO.class);
            Map<String, Object> map = record.getPayload().getBodies().get(0);
            vo.setMsgId(record.getMsgId());
            vo.setChatType(record.getChat_type());
            vo.setExt(record.getPayload().getExt());
            vo.setBodies(map);
            // 处理自定义的消息   将"customExts"中的字段往外面提一层（因为种种原因导致）
            if (map.keySet().contains("customExts")) {
                Map<String, Object> exts = (Map<String, Object>) map.get("customExts");
                map.putAll(exts);
                map.remove("customExts");
            }
            imMsgRecordVOList.add(vo);
        }
        imMsgRecordVOList.sort(Comparator.comparing(ImMsgRecordVO::getMsgId));
        return imMsgRecordVOList;
    }

    @Override
    public List<ChatRecordVO> listVOByMsgIdsAndMsgType(Collection<Long> msgIds, Integer msgType) {
        Criteria criteria = Criteria.where("msg_id").in(msgIds)
                .and("msgType").is(msgType)
                .and("msgStatus").ne(-1);

        Query query = Query.query(criteria);
        query.fields().include("msg_id");
        query.fields().include("msgType");
        query.fields().include("payload");

        List<ChatRecord> records = mongoTemplate.find(query,ChatRecord.class);
        return chatRecordTurnVO(records);
    }

    @Override
    public void updateMsgAiByMsgId(Long msgId, Integer aiCanReply) {
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (record == null) {
            return;
        }
        PayLoad payload = record.getPayload();
        Map<String, Object> map = payload.getExt();
        if (map.get("aiCanReply") != null) {
            map.put("aiCanReply", aiCanReply);
        }
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("updateMsgAiByMsgId result: msgId={}, matchedCount={}, modifiedCount={}",
                msgId, result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public ChatRecord getChatByGroupIdAndUserIdAndMsgId(Long msgId, String groupId, Long ucUserId, Integer userType) {
        Criteria criteria = Criteria.where("msg_id").is(msgId).and("msgStatus").ne(-1);
        if (Objects.nonNull(groupId)) {
            criteria.and("to").is(groupId.toString());
        }
        if (Objects.nonNull(ucUserId) && Objects.nonNull(userType)) {
            criteria.and("from").is(UserUtil.getEmUserId(ucUserId, userType));
        }
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
    }

    @Override
    public void updatePreAuditMsgByMsgId(ImPreAuditMsgDTO imPreAuditMsgDTO) {
        Long msgId = imPreAuditMsgDTO.getMsgId();
        ChatRecord record = mongoTemplate.findOne(Query.query(Criteria.where("msg_id").is(msgId)), ChatRecord.class);
        if (Objects.isNull(record)) {
            log.error("处方审核消息不存在,msgId:{}", msgId);
            return;
        }
        PayLoad payload = record.getPayload();
        Map<String, String> customExts = (Map<String, String>) payload.getBodies().get(0).get("customExts");

        if (customExts.get("auditStatus") != null) {
            customExts.put("auditStatus", StrUtil.toString(imPreAuditMsgDTO.getAuditStatus()));
        }
        if (customExts.get("reserveId") != null) {
            customExts.put("reserveId", StrUtil.toString(imPreAuditMsgDTO.getReserveId()));
        }
        if (customExts.get("childPrescriptionInstanceInfos") != null) {
            customExts.put("childPrescriptionInstanceInfos", JSONUtil.toJsonStr(imPreAuditMsgDTO.getChildPrescriptionInstanceInfos()));
        }
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("msg_id").is(msgId))
                , new Update().set("payload", payload), ChatRecord.class);
        log.info("updateMsgAiByMsgId result: msgId={}, matchedCount={}, modifiedCount={}",
                msgId, result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public void updateRecallByMsgIds(List<Long> msgIds) {
        // 更新消息为已撤回
        log.info("消息撤回,msgId{}", msgIds);
        Query query = new Query().addCriteria(Criteria.where("msg_id").in(msgIds));
        Update update = new Update().set("msgStatus", -1).set("recallTimestamp", System.currentTimeMillis());
        UpdateResult updateResult = mongoTemplate.updateMulti(query, update, ChatRecord.class);
        log.info("updateRecallByMsgId result: msgId={}, matchedCount={}, modifiedCount={}",
                msgIds, updateResult.getMatchedCount(), updateResult.getModifiedCount());
    }


    /**
     * 更新处方消息体状态字段
     *
     * @param updateRecommendInfoMsg
     * @author liuqiuyi
     * @date 2025/8/23 11:32
     */
    @Override
    public void updateWaitAuditRecommendMsg(String groupId, UpdateRecommendInfoMsg updateRecommendInfoMsg, Integer msgType) {
        // 根据联合处方编号，查询待审核处方消息（7天内，缩小查询范围提升效率）
        Criteria criteria = new Criteria().andOperator(
                Criteria.where("msgType").is(msgType),
                Criteria.where("to").is(groupId),
                Criteria.where("payload.bodies.0.customExts.parentInstanceSn").is(updateRecommendInfoMsg.getParentInstanceSn()),
                Criteria.where("createdAt").gt(LocalDateTime.now().minusDays(7)),
                Criteria.where("createdAt").lt(LocalDateTime.now())
        );
        Query query = new Query(criteria);
        // 执行查询
        ChatRecord imChatRecord = mongoTemplate.findOne(query, ChatRecord.class, "im_chat_record");
        if (Objects.isNull(imChatRecord)) {
            log.info("根据联合处方编号和消息类型未查询到数据，不更新消息体的购买状态或作废状态，参数为：{},msgType:{}", JSONUtil.toJsonStr(updateRecommendInfoMsg), msgType);
            return;
        }
        // 更新条件
        Update update = new Update();
        if (Objects.nonNull(updateRecommendInfoMsg.getStatus())) {
            update.set("payload.bodies.0.customExts.buyFlag", updateRecommendInfoMsg.getStatus().toString());
            update.set("payload.bodies.0.v2:customExts.buyFlag", updateRecommendInfoMsg.getStatus().toString());
        }
        if (Objects.nonNull(updateRecommendInfoMsg.getInvalid())) {
            update.set("payload.bodies.0.customExts.invalid", updateRecommendInfoMsg.getInvalid().toString());
            update.set("payload.bodies.0.v2:customExts.invalid", updateRecommendInfoMsg.getInvalid().toString());
        }
        UpdateResult updateResult = mongoTemplate.updateFirst(query, update, COLLECTION_IM_CHAT_RECORD);
        if (updateResult.getModifiedCount() < 1) {
            log.error("更新消息体的购买状态或作废状态失败，参数为：{},msgType:{}", JSONUtil.toJsonStr(updateRecommendInfoMsg), msgType);
        }
    }

    @Override
    public PageResult<ChatRecordVO> conditionQueryImMsg(QueryImMsgRequest request) {
        Criteria criteria = new Criteria();
        List<Criteria> criteriaList = new ArrayList<>();

        if (ObjectUtil.isNotNull(request.getGroupId())) {
            criteriaList.add(Criteria.where("to").is(request.getGroupId()));
        }
        if (ObjectUtil.isNotNull(request.getMsgId())) {
            criteriaList.add(Criteria.where("msg_id").is(request.getMsgId()));
        }
        if (ObjectUtil.isNotNull(request.getMsgType())) {
            criteriaList.add(Criteria.where("msgType").is(request.getMsgType()));
        }
        if (ObjectUtil.isNotNull(request.getFrom())) {
            criteriaList.add(Criteria.where("from").is(request.getFrom()));
        }
        if (ObjectUtil.isNotNull(request.getStartTime())) {
            criteriaList.add(Criteria.where("timestamp").gt(request.getStartTime()));
        }
        if (ObjectUtil.isNotNull(request.getEndTime())) {
            criteriaList.add(Criteria.where("timestamp").lt(request.getEndTime()));
        }
        if (ObjectUtil.isNotNull(request.getMsgStatus())) {
            criteriaList.add(Criteria.where("msgStatus").is(request.getMsgStatus()));
        }
        if (StrUtil.isNotEmpty(request.getMsgContent())) {
            criteriaList.add(Criteria.where("payload.bodies.msg")
                    .regex(".*" + Pattern.quote(request.getMsgContent()) + ".*", "i"));
        }
        if (!criteriaList.isEmpty()) {
            criteria.andOperator(criteriaList.toArray(new Criteria[0]));
        }
        Query query = new Query(criteria);
        long count = mongoTemplate.count(query, COLLECTION_IM_CHAT_RECORD);
        query.with(Sort.by(Sort.Order.desc("msg_id"))).skip((request.getPage() - 1) * request.getPageSize()).limit(request.getPageSize());
        List<ChatRecord> records = new ArrayList<>();
        if (count != 0) {
            records = mongoTemplate.find(query, ChatRecord.class);
        }
        List<ChatRecordVO> recordVOS = chatRecordTurnVO(records);
        return new PageResult<>(recordVOS, (int) count, request.getPageSize(), request.getPage());
    }

    @Override
    public boolean commonUpdate(ChatRecord chatRecord, Query query) {
        Update update = buildUpdateFromEntity(chatRecord);
        if (update.getUpdateObject().keySet().isEmpty()) {
            return false;
        }

        UpdateResult result = mongoTemplate.updateFirst(query, update, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
        log.info("commonUpdate result: matchedCount={}, modifiedCount={}", result.getMatchedCount(), result.getModifiedCount());

        return result.getModifiedCount() > 0;

    }

    /**
     * 保存或更新  如果id存在 则保存  否则 根据id更新整个文档所有字段
     */
    @Override
    public void saveOrUpdateById(ChatRecord chatRecord) {
        ChatRecord save = mongoTemplate.save(chatRecord, COLLECTION_IM_CHAT_RECORD);
        log.info("saveOrUpdateById result: {}", save);
    }

    /**
     * 根据实体类动态构建Update对象
     * 只更新实体类中不为空的字段
     */
    private Update buildUpdateFromEntity(ChatRecord entity) {
        Update update = new Update();

        try {
            Field[] fields = entity.getClass().getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                Object value = field.get(entity);

                // 忽略空值、ID字段和特定字段
                if (value == null || "_id".equals(field.getName()) || "sendTime".equals(field.getName()) || "msgId".equals(field.getName())) {
                    continue;
                }

                update.set(field.getName(), value);
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("构建更新字段失败", e);
        }

        return update;
    }

}

