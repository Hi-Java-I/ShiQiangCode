package com.drstrong.health.message.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ImMsgAiMqMsg;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.common.vo.recom.PatientDiagnosisInfoVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.imapi.domain.dto.ImMsgAiDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.message.ai.*;
import com.drstrong.health.message.ai.constant.AIConstants;
import com.drstrong.health.message.ai.dto.AIParam;
import com.drstrong.health.message.ai.dto.AIRequest;
import com.drstrong.health.message.ai.dto.AIResult;
import com.drstrong.health.message.ai.properties.AIProperties;
import com.drstrong.health.message.ai.service.AIService;
import com.drstrong.health.message.ai.cache.AICacheManager;
import com.drstrong.health.message.ai.service.IMessageAIChatRecordEventService;
import com.drstrong.health.message.ai.service.IMessageAIChatRecordService;
import com.drstrong.health.message.ai.util.AIRequestUtils;
import com.drstrong.health.message.dao.mongo.MessageAIChatRecordRepository;
import com.drstrong.health.message.dao.mongo.MessageAIRequestLogRepository;
import com.drstrong.health.message.entity.mongo.MessageAIChatRecord;
import com.drstrong.health.message.entity.mongo.MessageAIRequestLog;
import com.drstrong.health.message.enums.MsgSourceTypeEnum;
import com.drstrong.health.message.model.request.MessageAIChatRecordEventRequest;
import com.drstrong.health.message.remote.ImRemotePlus;
import com.drstrong.health.message.remote.RecommendRemotePlus;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.SignalType;
import reactor.core.scheduler.Schedulers;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/26
 */
@Service
@Slf4j
public class AIServiceImpl implements AIService {

    @Resource
    private AIRequestUtils aiRequestUtils;

    @Resource
    private AIProperties aiProperties;

    @Resource
    private AICacheManager aiCacheManager;

    @Resource
    private MessageAIChatRecordRepository messageAIChatRecordRepository;

    @Resource
    private MessageAIRequestLogRepository messageAIRequestLogRepository;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private IMessageAIChatRecordService iMessageAIChatRecordService;

    @Resource
    private IMessageAIChatRecordEventService aiChatRecordEventService;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    private WebClient webClient;

    @PostConstruct
    public void init() {
        String aiDomainUrl = aiProperties.getAiDomainUrl();
        if (aiDomainUrl != null && !aiDomainUrl.isEmpty()) {
            this.webClient = WebClient.builder().baseUrl(aiDomainUrl).build();
        } else {
            throw new IllegalStateException("AI domain URL is not configured!");
        }
    }


    @Override
    public AIResultResponse questionAnswer(AIResultRequest aiResultRequest) {
        // 0. get begin time
        DateTime beginTime = DateUtil.date();

        // 1. compatibility history and init data
        initData(aiResultRequest);

        // 2. check request-limit time, the default value is 15 sec, diff value is 5 sec.
        AIResultResponse limitTime = checkLimitTime(aiResultRequest);
        if (limitTime != null) {
            return limitTime;
        }

        // 3. ask AI and fill object
        AIResultResponse aiResultResponse = askStrongAI(aiResultRequest);

        // 4. store the chat-record to mongo
        saveChatRecordToMongo(aiResultRequest, aiResultResponse, beginTime, UserUtil.getRole());

        // 5. finally, set ddl in to response
        fillDDL(aiResultRequest, aiResultResponse);
        return aiResultResponse;
    }

    @Override
    @Async("asyncServiceExecutor")
    public void saveRequestToMongo(AIRequest aiRequest, String result) {
        MessageAIRequestLog messageAIRequestLog = MessageAIRequestLog.buildDefaultRequestLog(aiRequest.getUcUserId());
        messageAIRequestLog.setUui(aiRequest.getUui());
        messageAIRequestLog.setRequestLog(String.format("url:%s  requestBody:%s", aiRequest.getUrl(), JSON.toJSONString(aiRequest.getParams())));
        messageAIRequestLog.setResponseLog(result);
        messageAIRequestLogRepository.save(messageAIRequestLog);
    }

    @Override
    public AIHistoryMsgResponse msgHistory(AIHistoryRequest aiHistoryRequest) {
        Ensure.that(aiHistoryRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        AIHistoryMsgResponse result = new AIHistoryMsgResponse();
        result.setDdl(aiCacheManager.ddlAiLimit(UserUtil.getUserId(), UserUtil.getRole()));

        Page<MessageAIChatRecord> pageResult = getMessageAIChatRecordsPage(aiHistoryRequest);

        List<AIHistoryMsgDetailResponse> messageList = pageResult.getContent().stream().map(x -> BeanUtil.toBean(x, AIHistoryMsgDetailResponse.class)).collect(Collectors.toList());
        result.setMessageList(messageList);

        return result;
    }

    @Override
    public Flux<Result<AIResultResponse>> questionStreamAnswer(AIResultRequest aiResultRequest) {
        log.info("ai知识库流式问答参数param:{}", JSONUtil.toJsonStr(aiResultRequest));

        DateTime beginTime = DateUtil.date();
        // 1. compatibility history and init data
        initData(aiResultRequest);

        // 2. check request-limit time, the default value is 15 sec, diff value is 5 sec.
        AIResultResponse limitTime = checkLimitTime(aiResultRequest);
        if (limitTime != null) {
            return Flux.just(Result.success(limitTime));
        }

        // 用 StringBuilder 拼接返回的答案内容
        StringBuilder fullAnswer = new StringBuilder();

        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();
        String env = RequestContextHolderUtil.getRequest().getHeader("env");
        AIParam aiParam = buildAiParam(
                AIConstants.QUESTION_ANSWER_V3,
                aiResultRequest.getQuestion(),
                aiResultRequest.getStyle(), Boolean.TRUE, aiResultRequest.getRefresh());
        log.info("AI知识库流式问答请求中台AI参数,{}", JSONUtil.toJsonStr(aiParam));
        return webClient
                .post()
                .uri(aiProperties.getAiApiUrl())
                .bodyValue(JSON.toJSONString(aiParam,
                        SerializerFeature.SkipTransientField // 可选，用于跳过 transient 字段
                ))
                .retrieve()
                .bodyToFlux(String.class)  // 返回的是String，先按原数据流处理
                .map(responseBody -> {
                    // 将当前返回内容拼接到 fullAnswer
                    String content = cleanAnswerText(responseBody);
                    fullAnswer.append(content);
                    AIResultResponse aiResultResponse = new AIResultResponse();
                    aiResultResponse.setUui(aiResultRequest.getUui());

                    // 判断是否包含 "success" 来决定是否结束
                    if (responseBody.contains("success")) {
                        aiResultResponse.setEnd(Boolean.TRUE);
                        aiResultResponse.setResult(fullAnswer.toString()); // 赋值完整的答案内容
                    } else {
                        aiResultResponse.setEnd(Boolean.FALSE);
                        aiResultResponse.setResult(cleanAnswerText(responseBody)); // 只返回当前响应内容
                    }
                    return Result.success(aiResultResponse);
                })
                .doOnError(error -> System.err.println("Error occurred: " + error.getMessage()))  // 错误处理
                .publishOn(Schedulers.boundedElastic())  // 错误处理
                .doFinally(signalType -> {
                    MessageAIChatRecord messageAIChatRecord = null;
                    if (signalType == SignalType.ON_COMPLETE) {
                        if (BooleanUtil.isTrue(aiResultRequest.getRefresh()) && StrUtil.isNotEmpty(aiResultRequest.getUui())) {
                            log.info("刷新ai回答,更新记录, uui:{}", aiResultRequest.getUui());
                            messageAIChatRecord = messageAIChatRecordRepository.getMessageAIChatRecordByUuiAndCreateBy(aiResultRequest.getUui(), ucUserId);
                            iMessageAIChatRecordService.updateMessageAIChatRecordById(aiResultRequest.getUui(), 0L, fullAnswer.toString(), aiResultRequest.getStyle());
                        } else {
                            //保存问题和答案
                            log.info("保存ai回答内容和问题,uui:{}", aiResultRequest.getUui());
                            AIResultResponse aiResultResponse = new AIResultResponse();
                            aiResultResponse.setUui(aiResultRequest.getUui());
                            aiResultResponse.setResult(fullAnswer.toString());
                            messageAIChatRecord = saveChatRecordToMongo(aiResultRequest, aiResultResponse, beginTime, role);
                        }
                    }
                    if (ObjectUtil.isNotNull(messageAIChatRecord)) {
                        MessageAIChatRecordEventRequest recordEventRequest = buildAIChatRecordEventRequest(messageAIChatRecord.getId(), MsgSourceTypeEnum.AI_KNOWLEDGE_MSG.getType(), aiResultRequest, fullAnswer.toString(), role, ucUserId);
                        recordEventRequest.setEnv(env);
                        sendAIMsgBurialPointMq(recordEventRequest);
                    }
                });
    }

    @Override
    public Flux<Result<AIResultResponse>> groupQuestionStreamAnswer(AIResultRequest aiResultRequest) {
        log.info("im群聊流式问答参数param:{}", JSONUtil.toJsonStr(aiResultRequest));

        // 2. check request-limit time, the default value is 15 sec, diff value is 5 sec.
        AIResultResponse limitTime = checkLimitTime(aiResultRequest);
        if (limitTime != null) {
            return Flux.just(Result.success(limitTime));
        }

        // 用 StringBuilder 拼接返回的答案内容
        StringBuilder fullAnswer = new StringBuilder();
        Long ucUserId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        String env = RequestContextHolderUtil.getRequest().getHeader("env");
        AIParam aiParam = buildAiParam(
                AIConstants.QUESTION_ANSWER_V3,
                aiResultRequest.getQuestion(),
                aiResultRequest.getStyle(), Boolean.TRUE, aiResultRequest.getRefresh());

        //增加患者实名、诊断信息
        if (ObjectUtil.equals(role, AccountTypeEnum.ASSISTANT.getValue())
                && aiProperties.getAddPatientInfoBdUcIds().contains(ucUserId)) {
            PatientDiagnosisInfoVO diagnosisInfoVO = recommendRemotePlus.getLastPatientDiagnosisInfoByUcPatientId(aiResultRequest.getUcPatientId());
            if (ObjectUtil.isNotNull(diagnosisInfoVO)) {
                AIParam.Problem p = aiParam.getP();
                p.setAge(Optional.of(diagnosisInfoVO).map(d -> StrUtil.toString(d.getAge())).orElse(StrUtil.EMPTY));
                String sex = Optional.ofNullable(diagnosisInfoVO.getSex()).map(GenderEnum::getDescriptionByCode).orElse(StrUtil.EMPTY);
                p.setSex(sex);
                p.setDiagnosis(diagnosisInfoVO.getLastDiagnosis());
                p.setDiagnosis_time(diagnosisInfoVO.getLastDiagnosisTime());
            }
        }
        log.info("im群聊流式问答请求中台AI参数,{}", JSONUtil.toJsonStr(aiParam));
        return webClient
                .post()
                .uri(aiProperties.getAiApiUrl())
                .bodyValue(JSON.toJSONString(aiParam,
                        SerializerFeature.SkipTransientField // 可选，用于跳过 transient 字段
                ))
                .retrieve()
                .bodyToFlux(String.class)  // 返回的是String，先按原数据流处理
                .map(responseBody -> {
                    String content = cleanAnswerText(responseBody);
                    fullAnswer.append(content);
                    AIResultResponse aiResultResponse = new AIResultResponse();
                    aiResultResponse.setUui(aiResultRequest.getUui());
                    // 判断是否包含 "success" 来决定是否结束
                    if (responseBody.contains("success")) {
                        aiResultResponse.setEnd(Boolean.TRUE);
                        aiResultResponse.setResult(fullAnswer.toString()); // 赋值完整的答案内容
                    } else {
                        aiResultResponse.setEnd(Boolean.FALSE);
                        aiResultResponse.setResult(cleanAnswerText(responseBody)); // 只返回当前响应内容
                    }
                    return Result.success(aiResultResponse);
                })
                .doOnError(error -> log.error("Error occurred:{}", error.getMessage()))
                .publishOn(Schedulers.boundedElastic())
                .doFinally(signalType -> {
                    MessageAIChatRecordEventRequest request = buildAIChatRecordEventRequest(aiResultRequest.getUui(), aiResultRequest.getGroupType(), aiResultRequest, fullAnswer.toString(), role, ucUserId);
                    request.setEnv(env);
                    sendAIMsgBurialPointMq(request);
                });
    }

    @Override
    public void handleImMsgAi(ImMsgAiMqMsg imMsgAiMqMsg) {
        if (ObjectUtil.isNull(imMsgAiMqMsg) || ObjectUtil.isNull(imMsgAiMqMsg.getMsgId()) || StrUtil.isEmpty(imMsgAiMqMsg.getContent())) {
            log.info("修改im消息标识参数为空");
            return;
        }
        AIResponse aiResponse = new AIResponse();
        try {
            aiResponse = askStrongAIMsgCanReply(imMsgAiMqMsg.getContent());
        } catch (Exception e) {
            log.warn("远程调用人工智能平台异常,aiResponse:{}", JSONUtil.toJsonStr(aiResponse), e);
        }
        log.info("远程调用人工智能平台返回结果,aiResponse:{}", JSONUtil.toJsonStr(aiResponse));
        Integer aiCanReply = ImMsgShowAiTypeEnum.NOT_SHOW_AI_ICON.getValue();
        if (BooleanUtil.isTrue(aiResponse.getAnswer())) {
            aiCanReply = ImMsgShowAiTypeEnum.SHOW_AI_ICON.getValue();
        }
        ImMsgAiDTO imMsgAiDTO = ImMsgAiDTO.builder().msgId(imMsgAiMqMsg.getMsgId()).aiCanReply(aiCanReply).build();
        imRemotePlus.updateMsgAiByMsgId(imMsgAiDTO);
    }

    private AIResponse askStrongAIMsgCanReply(String content) {
        AIRequest aiRequest = new AIRequest();
        Map<String, Object> params = new TreeMap<>();

        AIParam aiParam = new AIParam();
        aiParam.setM(AIConstants.HEALTH_QUESTION_CLASSIFY);
        AIParam.Problem problem = new AIParam.Problem(content);
        aiParam.setP(problem);
        params.put(AIConstants.AI_DATA_NAME, JSONUtil.toJsonStr(aiParam));
        aiRequest.setUrl(aiProperties.getBaseUrl());
        aiRequest.setParams(params);
        AIResult<AIResponse> result = aiRequestUtils.execute(aiRequest, AIResponse.class);
        if (null != result.getData()) {
            return result.getData();
        }
        return new AIResponse();
    }

    private String cleanAnswerText(String answer) {
        // 去除 JSON 格式部分（从 { 到 } 的内容）
        String noJson = answer.replaceAll("\\{.*\\}$", "").trim();

        // 去除所有的引号
        return noJson.replaceAll("\"", "").trim();
    }

    @NotNull
    private Page<MessageAIChatRecord> getMessageAIChatRecordsPage(AIHistoryRequest aiHistoryRequest) {
        MessageAIChatRecord messageAIChatRecord = new MessageAIChatRecord();
        messageAIChatRecord.setUcUserId(UserUtil.getUserId());
        messageAIChatRecord.setAccountType(UserUtil.getRole());
        Example<MessageAIChatRecord> userExample = Example.of(messageAIChatRecord);
        PageRequest pageRequest = PageRequest.of(aiHistoryRequest.getPageNo() - 1, aiHistoryRequest.getPageSize(), Sort.by(Sort.Direction.DESC, "createAt"));
        return messageAIChatRecordRepository.findAll(userExample, pageRequest);
    }

    private MessageAIChatRecord saveChatRecordToMongo(AIResultRequest aiResultRequest, AIResultResponse aiResultResponse, Date beginTime, Integer role) {
        List<MessageAIChatRecord> result = Lists.newArrayList();

        MessageAIChatRecord userChatRecord = MessageAIChatRecord.buildUserDefaultChatRecord(aiResultRequest.getUcUserId(), role, beginTime);
        userChatRecord.setUui(aiResultRequest.getUui());
        userChatRecord.setContent(aiResultRequest.getQuestion());
        result.add(userChatRecord);

        MessageAIChatRecord messageAIChatRecord = MessageAIChatRecord.buildSystemDefaultChatRecord(aiResultRequest.getUcUserId(), role);
        messageAIChatRecord.setContent(aiResultResponse.getResult());
        messageAIChatRecord.setUui(aiResultResponse.getUui());
        messageAIChatRecord.setAiStyle(aiResultRequest.getStyle());
        result.add(messageAIChatRecord);

        messageAIChatRecordRepository.saveAll(result);
        return userChatRecord;
    }

    public void fillDDL(AIResultRequest aiResultRequest, AIResultResponse aiResultResponse) {
        aiResultResponse.setDdl(aiCacheManager.ddlAiLimit(aiResultRequest.getUcUserId(), UserUtil.getRole()));
        aiResultResponse.setAccountType(UserUtil.getRole());
        aiResultResponse.setCreateBy(AccountTypeEnum.SYSTEM.getLongValue());
        aiResultResponse.setCreateAt(DateUtil.date());
    }

    @Nullable
    private AIResultResponse checkLimitTime(AIResultRequest aiResultRequest) {
        if (Boolean.FALSE.equals(aiCacheManager.setIfAbsentAiLimit(aiResultRequest.getUcUserId(), UserUtil.getRole()))) {
            AIResultResponse aiResultResponse = new AIResultResponse();
            aiResultResponse.setUui(aiResultRequest.getUui());
            aiResultResponse.setResult(aiProperties.getUseFrequentCue());
            return aiResultResponse;
        }
        return null;
    }

    private AIResultResponse askStrongAI(AIResultRequest aiResultRequest) {
        AIResultResponse aiResultResponse = new AIResultResponse();
        aiResultResponse.setUui(aiResultRequest.getUui());
        AIRequest aiRequest = new AIRequest();
        aiRequest.setUcUserId(aiResultRequest.getUcUserId());
        aiRequest.setUui(aiResultRequest.getUui());
        Map<String, Object> params = new TreeMap<>();
        params.put(AIConstants.AI_DATA_NAME, buildParam(aiResultRequest.getQuestion()));
        aiRequest.setUrl(aiProperties.getBaseUrl());
        aiRequest.setParams(params);
        AIResult<AIResponse> result = aiRequestUtils.execute(aiRequest, AIResponse.class);
        if (null != result.getData()) {
            AIResponse data = result.getData();
            aiResultResponse.setResult(data.getResult());
        } else {
            aiResultResponse.setResult(result.getMessage());
        }
        return aiResultResponse;
    }

    private void initData(AIResultRequest aiResultRequest) {
        if (CharSequenceUtil.isEmpty(aiResultRequest.getUui())) {
            aiResultRequest.setUui(UUID.fastUUID().toString());
        }

        if (null == aiResultRequest.getUcUserId()) {
            log.info("获取中户中心ID：userId：{}", UserUtil.getUserId());
            aiResultRequest.setUcUserId(UserUtil.getUserId());
        }

        if (ObjectUtil.isNull(aiResultRequest.getStyle())) {
            aiResultRequest.setStyle(AIConstants.AI_STYLE_COMMON_MAJOR);
        }
    }

    private void sendAIMsgBurialPointMq(MessageAIChatRecordEventRequest record){
        aiChatRecordEventService.aiMsgBurialPointMq(record);
    }

    private MessageAIChatRecordEventRequest buildAIChatRecordEventRequest(String msgId,
                                                                          Integer msgSourceType,
                                                                          AIResultRequest aiResultRequest,
                                                                          String answer,
                                                                          Integer role, Long ucUserId){
        MessageAIChatRecordEventRequest request = new MessageAIChatRecordEventRequest();
        request.setMsgId(msgId);
        request.setMsgSourceType(msgSourceType);
        request.setAiStyle(aiResultRequest.getStyle());
        request.setRefresh(aiResultRequest.getRefresh());
        request.setQuestion(aiResultRequest.getQuestion());
        if (ObjectUtil.equals(msgSourceType, MsgSourceTypeEnum.AI_KNOWLEDGE_MSG.getType())) {
            request.setUcDoctorId(0L);
            request.setUcPatientId(0L);
        } else {
            String groupId = aiResultRequest.getGroupId();
            if (StrUtil.isNotEmpty(groupId)) {
                fillUcDoctorIdAndUcPatientId(request, groupId);
            } else {
                List<ImMsgRecordVO> chatRecords = imRemotePlus.getChatRecordsByMsgIds(Collections.singletonList(Long.valueOf(msgId)));
                if (CollUtil.isNotEmpty(chatRecords)) {
                    ImMsgRecordVO imMsgRecordVO = chatRecords.stream().findFirst().get();
                    groupId = imMsgRecordVO.getTo();
                    fillUcDoctorIdAndUcPatientId(request, groupId);
                }
            }
        }
        request.setQuoteAiContent(answer);
        request.setUcUserId(ucUserId);
        request.setRole(role);
        request.setQuote(AIConstants.AI_MSG_NOT_QUOTE);
        request.setAiVersionType(AIConstants.NEW_DEFAULT_AI_VERSION_TYPE);
        if (ObjectUtil.equals(role, AccountTypeEnum.ASSISTANT.getValue())
                && aiProperties.getAddPatientInfoBdUcIds().contains(ucUserId)) {
            request.setAiVersionType(AIConstants.ADD_PATIENT_INFO_AI_VERSION_TYPE);
        }
        request.setModifyQuestion(aiResultRequest.getModifyQuestion());
        return request;
    }

    private String buildParam(String question) {
        return JSONUtil.toJsonStr(new AIParam(question));
    }

    private AIParam buildAiParam(String mParam, String question, Integer style, Boolean streaming, Boolean refresh) {
        return new AIParam(mParam, question, style, streaming, refresh);
    }

    private void fillUcDoctorIdAndUcPatientId (MessageAIChatRecordEventRequest request, String groupId){
        GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByGroupId(groupId);
        if (ObjectUtil.isNotNull(groupBaseInfoVO)) {
            if (ObjectUtil.equals(groupBaseInfoVO.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
                request.setUcDoctorId(groupBaseInfoVO.getOwner());
                request.setUcPatientId(Long.valueOf(groupBaseInfoVO.getGroupBusinessId()));
                request.setMsgSourceType(groupBaseInfoVO.getGroupType());
            } else if (ObjectUtil.equals(groupBaseInfoVO.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
                request.setUcPatientId(groupBaseInfoVO.getOwner());
                request.setUcDoctorId(Long.valueOf(groupBaseInfoVO.getGroupBusinessId()));
                request.setMsgSourceType(groupBaseInfoVO.getGroupType());
            }
        }
    }
}
