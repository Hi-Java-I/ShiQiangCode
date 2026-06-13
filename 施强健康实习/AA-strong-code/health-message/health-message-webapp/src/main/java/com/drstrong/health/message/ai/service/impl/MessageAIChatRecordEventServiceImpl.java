package com.drstrong.health.message.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.MessageAIChatRecordEventMqMsg;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.message.ai.constant.AIConstants;
import com.drstrong.health.message.ai.service.IMessageAIChatRecordEventService;
import com.drstrong.health.message.dao.mongo.MessageAIChatRecordEventRepository;
import com.drstrong.health.message.entity.mongo.MessageAIChatRecordEvent;
import com.drstrong.health.message.enums.MsgSourceTypeEnum;
import com.drstrong.health.message.model.request.MessageAIChatRecordEventRequest;
import com.drstrong.health.message.remote.ImRemotePlus;
import com.drstrong.health.message.service.handle.MqMessageHandler;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Optional;


@Slf4j
@Service
public class MessageAIChatRecordEventServiceImpl implements IMessageAIChatRecordEventService {

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MessageAIChatRecordEventRepository aiChatRecordEventRepository;

    @Resource
    private MongoTemplate mongoTemplate;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Value("${ai.msg.burial.point.topic}")
    private String aiMsgBurialPointTopic;

    @Override
    public void aiMsgBurialPointMq(MessageAIChatRecordEventRequest request) {
        log.info("Ai消息埋点记录参数,param:{}", JSONUtil.toJsonStr(request));
        checkParam(request);
        MessageAIChatRecordEventMqMsg messageAIChatRecordEventMqMsg = BeanUtil.copyProperties(request, MessageAIChatRecordEventMqMsg.class);
        messageAIChatRecordEventMqMsg.setQuote(ObjectUtil.isNotNull(request.getQuote()) ? request.getQuote() : AIConstants.AI_MSG_QUOTE);
        fillMessageAIChatRecordEventMqMsg(messageAIChatRecordEventMqMsg, request);
        log.info("Ai消息埋点mq参数,messageAIChatRecordEventMqMsg:{}", JSONUtil.toJsonStr(messageAIChatRecordEventMqMsg));
        mqMessageHandler.sendMsg(aiMsgBurialPointTopic, null, messageAIChatRecordEventMqMsg);
    }

    private void checkParam(MessageAIChatRecordEventRequest request) {
        if (ObjectUtil.isNull(request)) {
            throw new BusinessException("参数不能为空");
        }
        if (ObjectUtil.hasNull(request.getMsgId(), request.getMsgSourceType())) {
            throw new BusinessException("参数不能为空");
        }
        MsgSourceTypeEnum msgSourceType = MsgSourceTypeEnum.getMsgSourceTypeByType(request.getMsgSourceType());
        if (ObjectUtil.isNull(msgSourceType)) {
            throw new BusinessException("消息来源类型参数异常");
        }
    }

    @Override
    public void aiMsgBurialPointEvent(MessageAIChatRecordEventMqMsg recordEventMqMsg) {
        if (ObjectUtil.isNull(recordEventMqMsg)) {
            log.warn("埋点参数是空");
            return;
        }
        String msgId = recordEventMqMsg.getMsgId();
        Integer msgSourceType = recordEventMqMsg.getMsgSourceType();
        MessageAIChatRecordEvent aiChatRecordEvent = aiChatRecordEventRepository.findByMsgIdAndMsgSourceType(msgId, msgSourceType);
        Integer aiStyle = recordEventMqMsg.getAiStyle();
        if (ObjectUtil.isNull(aiChatRecordEvent)) {
            aiChatRecordEvent = buildMessageAIChatRecordEvent(recordEventMqMsg);
            log.info("初始化ai消息埋点记录,{}", JSONUtil.toJsonStr(aiChatRecordEvent));
            aiChatRecordEventRepository.save(aiChatRecordEvent);
        } else {
            MessageAIChatRecordEvent param = new MessageAIChatRecordEvent();
            param.setId(aiChatRecordEvent.getId());
            if (ObjectUtil.isNotNull(aiStyle) && ObjectUtil.equals(recordEventMqMsg.getQuote(), 0)) {
                List<Integer> aiStyleChanges = aiChatRecordEvent.getAiStyleChanges();
                if (CollUtil.isNotEmpty(aiStyleChanges)) {
                    aiStyleChanges.add(aiStyle);
                    param.setAiStyleChanges(aiStyleChanges);
                    param.setRefreshCnt(Optional.ofNullable(aiChatRecordEvent.getRefreshCnt()).orElse(0) + 1);
                } else {
                    param.setAiStyleChanges(Collections.singletonList(aiStyle));
                }
            }
            if (StrUtil.isEmpty(aiChatRecordEvent.getAiFirstRefreshContent())
                    && ObjectUtil.notEqual(recordEventMqMsg.getQuote(), 1) && StrUtil.isNotEmpty(recordEventMqMsg.getQuoteAiContent())) {
                param.setAiFirstRefreshContent(recordEventMqMsg.getQuoteAiContent());
            }
            if (StrUtil.isNotEmpty(recordEventMqMsg.getAnswerContent()) && ObjectUtil.equals(recordEventMqMsg.getQuote(), 1)) {
                List<String> answerContents = aiChatRecordEvent.getAnswerContents();
                if (CollUtil.isEmpty(answerContents)) {
                    answerContents = Collections.singletonList(recordEventMqMsg.getAnswerContent());
                } else {
                    answerContents.add(recordEventMqMsg.getAnswerContent());
                }
                param.setAnswerContents(answerContents);
                param.setFinalReplyTime(DateUtil.getCurrentDate());
            }
            if (ObjectUtil.equals(recordEventMqMsg.getQuote(), 1)) {
                if (ObjectUtil.notEqual(aiChatRecordEvent.getQuote(), 1)) {
                    param.setQuote(1);
                }
                if (StrUtil.isEmpty(recordEventMqMsg.getAnswerContent())) {
                    param.setQuoteAiReplyTime(DateUtil.getCurrentDate());
                }
                if (StrUtil.isNotEmpty(recordEventMqMsg.getQuoteAiContent())) {
                    param.setQuoteAiContent(recordEventMqMsg.getQuoteAiContent());
                }
            }
            List<String> modifyQuestionRecords = aiChatRecordEvent.getModifyQuestionRecords();
            if (StrUtil.isNotEmpty(recordEventMqMsg.getModifyQuestion())) {
                if (CollUtil.isNotEmpty(modifyQuestionRecords)) {
                    modifyQuestionRecords.add(recordEventMqMsg.getModifyQuestion());
                } else {
                    modifyQuestionRecords = Collections.singletonList(recordEventMqMsg.getModifyQuestion());
                }
                param.setModifyQuestionRecords(modifyQuestionRecords);
            }
            updateAiChatRecordEvent(param);
        }
    }

    private void updateAiChatRecordEvent(MessageAIChatRecordEvent param) {
        Criteria criteria = Criteria.where("_id").is(param.getId());
        Update update = new Update();
        if (CollUtil.isNotEmpty(param.getAiStyleChanges())) {
            update.set("aiStyleChanges", param.getAiStyleChanges());
        }
        if (ObjectUtil.isNotNull(param.getRefreshCnt())) {
            update.set("refreshCnt", param.getRefreshCnt());
        }
        if (ObjectUtil.isNotNull(param.getAiVersionType())) {
            update.set("aiVersionType", param.getAiVersionType());
        }
        if (ObjectUtil.isNotNull(param.getFinalReplyTime())) {
            update.set("finalReplyTime", param.getFinalReplyTime());
        }
        if (ObjectUtil.isNotNull(param.getAiReplyTime())) {
            update.set("aiReplyTime", param.getAiReplyTime());
        }
        if (ObjectUtil.isNotNull(param.getQuoteAiReplyTime())) {
            update.set("quoteAiReplyTime", param.getQuoteAiReplyTime());
        }
        if (StrUtil.isNotEmpty(param.getQuoteAiContent())) {
            update.set("quoteAiContent", param.getQuoteAiContent());
        }
        if (CollUtil.isNotEmpty(param.getAnswerContents())) {
            update.set("answerContents", param.getAnswerContents());
        }
        if (CollUtil.isNotEmpty(param.getModifyQuestionRecords())) {
            update.set("modifyQuestionRecords", param.getModifyQuestionRecords());
        }
        if (ObjectUtil.isNotNull(param.getQuote())) {
            update.set("quote", param.getQuote());
        }
        update.set("updateAt", DateUtil.getCurrentDate());
        UpdateResult updateResult = mongoTemplate.updateFirst(Query.query(criteria), update, MessageAIChatRecordEvent.class);
        log.info("updateMessageAIChatRecordById result: msgId:{}, modifiedCount:{}", param.getMsgId(), updateResult.getModifiedCount());
    }

    private MessageAIChatRecordEvent buildMessageAIChatRecordEvent(MessageAIChatRecordEventMqMsg recordEventMqMsg) {
        MessageAIChatRecordEvent aiChatRecordEvent = new MessageAIChatRecordEvent();
        aiChatRecordEvent.setMsgId(recordEventMqMsg.getMsgId());
        aiChatRecordEvent.setMsgSourceType(recordEventMqMsg.getMsgSourceType());
        aiChatRecordEvent.setAiStyleChanges(Collections.singletonList(recordEventMqMsg.getAiStyle()));
        aiChatRecordEvent.setRefreshCnt(0);
        aiChatRecordEvent.setQuote(0);
        aiChatRecordEvent.setAccountType(recordEventMqMsg.getRole());
        aiChatRecordEvent.setAiVersionType(recordEventMqMsg.getAiVersionType());
        aiChatRecordEvent.setUcUserId(recordEventMqMsg.getUcUserId());
        aiChatRecordEvent.setUcPatientId(recordEventMqMsg.getUcPatientId());
        aiChatRecordEvent.setUcDoctorId(recordEventMqMsg.getUcDoctorId());
        aiChatRecordEvent.setQuestion(recordEventMqMsg.getQuestion());
        aiChatRecordEvent.setAnswerContents(StrUtil.isNotEmpty(recordEventMqMsg.getAnswerContent()) ? Collections.singletonList(recordEventMqMsg.getAnswerContent()) : Collections.emptyList());
        aiChatRecordEvent.setCreateAt(DateUtil.getCurrentDate());
        aiChatRecordEvent.setCreateBy(recordEventMqMsg.getUcUserId());
        aiChatRecordEvent.setUpdateAt(DateUtil.getCurrentDate());
        aiChatRecordEvent.setUpdateBy(0L);
        aiChatRecordEvent.setDelFlag(0);
        aiChatRecordEvent.setAiFirstRefreshContent(recordEventMqMsg.getQuoteAiContent());
        aiChatRecordEvent.setAiReplyTime(DateUtil.getCurrentDate());
        return aiChatRecordEvent;
    }

    private void fillMessageAIChatRecordEventMqMsg(MessageAIChatRecordEventMqMsg mqMsg, MessageAIChatRecordEventRequest request) {
        if (StrUtil.isNotEmpty(request.getGroupId())) {
            GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByGroupId(request.getGroupId());
            if (ObjectUtil.isNull(groupBaseInfoVO)) {
                log.error("群聊信息为空,groupId:{}", groupBaseInfoVO.getGroupId());
                return;
            }
            if (ObjectUtil.equals(groupBaseInfoVO.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
                mqMsg.setUcDoctorId(groupBaseInfoVO.getOwner());
                mqMsg.setUcPatientId(Long.valueOf(groupBaseInfoVO.getGroupBusinessId()));
                mqMsg.setMsgSourceType(groupBaseInfoVO.getGroupType());
            } else if (ObjectUtil.equals(groupBaseInfoVO.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
                mqMsg.setUcPatientId(groupBaseInfoVO.getOwner());
                mqMsg.setUcDoctorId(Long.valueOf(groupBaseInfoVO.getGroupBusinessId()));
                mqMsg.setMsgSourceType(groupBaseInfoVO.getGroupType());
            }
        }
        if (ObjectUtil.isNotNull(request.getAiVersionType())) {
            mqMsg.setAiVersionType(request.getAiVersionType());
        } else {
            mqMsg.setAiVersionType(AIConstants.NEW_DEFAULT_AI_VERSION_TYPE);
        }
        if (StrUtil.isNotEmpty(request.getEnv())) {
            mqMsg.setEnv(request.getEnv());
            mqMsg.setTargetEnv(request.getEnv());
        }
    }
}
