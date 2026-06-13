package com.drstrong.health.im.manager.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.constants.EmApiPathConstant;
import com.drstrong.health.im.domain.em.DirectedMessageResponse;
import com.drstrong.health.im.domain.message.DirectedMessage;
import com.drstrong.health.im.manager.ImMessageManager;
import com.drstrong.health.im.util.AudioFileUtil;
import com.drstrong.health.im.util.EmUtils;
import com.drstrong.health.imapi.domain.vo.BatchMsgVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.easemob.im.server.EMException;
import com.easemob.im.server.EMService;
import com.easemob.im.server.api.message.send.message.MessageSend;
import com.easemob.im.server.model.EMKeyValue;
import com.easemob.im.server.model.EMMessage;
import com.easemob.im.server.model.EMSentMessageIds;
import com.easemob.im.shaded.reactor.core.publisher.Mono;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ImMessageManagerImpl implements ImMessageManager {
    @Autowired
    EMService emService;

    @Resource
    private EmUtils emUtils;

    @Resource
    private RestTemplate restTemplate;

    @Override
    public CommonResponse<MsgVO> sendTextMessageToGroup(String from, String groupId, String content) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        EMSentMessageIds ids = emService.message().sendMsg()
                .fromUser(from)
                .toGroup(groupId)
                .text(msg -> msg.text(content))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendTextMessageToGroup success,from：[{}] to：[{}], cost:{}ms content：{} "
                            , from, groupId, (System.currentTimeMillis() - begin), content);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(groupId);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setFail().setMsg(e.getMessage());
                    log.error("sendTextMessageToGroup fail, from：[{}] groupId：[{}], cost:{}ms content：{}"
                            , from, groupId, (System.currentTimeMillis() - begin), content, e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendTextMessageToUser(String from, String username, String content) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        EMSentMessageIds ids = emService.message().sendMsg()
                .fromUser(from)
                .toUser(username)
                .text(msg -> msg.text(content))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendTextMessageToUser success,from：[{}] to：[{}], cost:{}ms content：{} "
                            , from, username, (System.currentTimeMillis() - begin), content);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(username);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setFail().setMsg(e.getMessage());
                    log.error("sendTextMessageToUser fail, from：[{}] to：[{}], cost:{}ms content：{}"
                            , from, username, (System.currentTimeMillis() - begin), content, e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendImageMessageToGroup(String from, String groupId, String imgUrl) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        emService.message().sendMsg()
                .fromUser(from)
                .toGroup(groupId)
                .image(emImageMessage -> {
                    URI uri = null;
                    try {
                        uri = new URI(imgUrl);
                    } catch (URISyntaxException e) {
                        log.error("sendImageMessageToGroup，图片路径转URI异常，imgUrl={}", imgUrl, e);
                    }
                    emImageMessage.uri(uri);
                })
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendImageMessageToGroup success,from：[{}] to：[{}], cost:{}ms imgUrl：{} "
                            , from, groupId, (System.currentTimeMillis() - begin), imgUrl);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(groupId);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setFail().setMsg(e.getMessage());
                    log.error("sendImageMessageToGroup fail, from：[{}] groupId：[{}], cost:{}ms imgUrl：{}"
                            , from, groupId, (System.currentTimeMillis() - begin), imgUrl, e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageToGroup(String from, String groupId, String customEvent, Set<EMKeyValue> emKeyValueSet) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        EMSentMessageIds ids = emService.message().sendMsg()
                .fromUser(from)
                .toGroup(groupId)
                .custom(custom -> custom.customEvent(customEvent).customExtensions(emKeyValueSet))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendCustomMessageToGroup success,from：[{}] to：[{}] businessMsgType：[{}], cost:{}ms content：{} "
                            , from, groupId, customEvent, (System.currentTimeMillis() - begin), emKeyValueSet);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(groupId);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("sendCustomMessageToGroup fail,from：[{}] to：[{}], cost:{}ms caused by:"
                            , from, groupId, (System.currentTimeMillis() - begin), e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageAndExtToGroup(String from, String groupId, String customEvent, Set<EMKeyValue> bodyEMKeyValue, Set<EMKeyValue> extEMKeyValue) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        EMSentMessageIds ids = emService.message().sendMsg()
                .fromUser(from)
                .toGroup(groupId)
                .custom(custom -> custom.customEvent(customEvent).customExtensions(bodyEMKeyValue))
                .extension(ext -> ext.addAll(extEMKeyValue))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendCustomMessageToGroup success,from：[{}] to：[{}] businessMsgType：[{}], cost:{}ms body：{} ext：{} "
                            , from, groupId, customEvent, (System.currentTimeMillis() - begin), bodyEMKeyValue, extEMKeyValue);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(groupId);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("sendCustomMessageToGroup fail,from：[{}] to：[{}], cost:{}ms caused by:"
                            , from, groupId, (System.currentTimeMillis() - begin), e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageToUser(String from, String userId, String customEvent, Set<EMKeyValue> emKeyValueSet) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        EMSentMessageIds ids = emService.message().sendMsg()
                .fromUser(from)
                .toUser(userId)
                .custom(custom -> custom.customEvent(customEvent).customExtensions(emKeyValueSet))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendCustomMessageToUser success,from：[{}] to：[{}] businessMsgType：[{}], cost:{}ms content：{} "
                            , from, userId, customEvent, (System.currentTimeMillis() - begin), emKeyValueSet);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(userId);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("sendCustomMessageToUser fail,from：[{}] to：[{}], cost:{}ms caused by:"
                            , from, userId, (System.currentTimeMillis() - begin), e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageAndExtToUser(String from, String userId, String customEvent, Set<EMKeyValue> emKeyValueSet, Set<EMKeyValue> extEMKeyValue) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        EMSentMessageIds ids = emService.message().sendMsg()
                .fromUser(from)
                .toUser(userId)
                .custom(custom -> custom.customEvent(customEvent).customExtensions(emKeyValueSet))
                .extension(ext -> ext.addAll(extEMKeyValue))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendCustomMessageToUser success,from：[{}] to：[{}] businessMsgType：[{}], cost:{}ms content：{} "
                            , from, userId, customEvent, (System.currentTimeMillis() - begin), emKeyValueSet);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(userId);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("sendCustomMessageToUser fail,from：[{}] to：[{}], cost:{}ms caused by:"
                            , from, userId, (System.currentTimeMillis() - begin), e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<EMSentMessageIds> sendMessage(String from, String toType, Set<String> tos, EMMessage message, Set<EMKeyValue> extensions) {
        long begin = System.currentTimeMillis();
        CommonResponse<EMSentMessageIds> responseVO = CommonResponse.success();
        EMSentMessageIds ids = emService.message()
                .sendMsg(from, toType, tos, message, extensions)
                .doOnSuccess(eMSentMessageIds -> {
                    responseVO.setData(eMSentMessageIds);
                    log.info("sendMessage success,from：{} to：{}, cost:{}ms", from, tos, (System.currentTimeMillis() - begin));
                })
                .doOnError(e -> {
                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("sendMessage fail,from：{} to：{}, cost:{}ms caused by:"
                            , from, tos, (System.currentTimeMillis() - begin), e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return responseVO;
    }

    @Override
    public CommonResponse<MsgVO> sendCmdMessageToGroup(String from, String groupId, String action, Set<EMKeyValue> paramSet, Set<EMKeyValue> extensionSet) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        emService.message()
                .sendMsg()
                .fromUser(from)
                .toGroup(groupId)
                .command(emCommandMessage -> emCommandMessage.action(action).params(paramSet))
                .extension(mySet -> mySet.addAll(extensionSet))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendCmdMessageToGroup success,from：[{}] to：[{}] action：[{}], cost:{}ms content：{}, extensionSet: {}"
                            , from, groupId, action, (System.currentTimeMillis() - begin), getEmKeyValue(paramSet), getEmKeyValue(extensionSet));
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(groupId);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("sendCmdMessageToGroup fail,from：[{}] to：[{}], cost:{}ms caused by:"
                            , from, groupId, (System.currentTimeMillis() - begin), e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendCmdMessageToGroups(String from, Set<String> groupIds, String action, Set<EMKeyValue> paramSet, Set<EMKeyValue> extensionSet) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        emService.message()
                .sendMsg()
                .fromUser(from)
                .toGroups(groupIds)
                .command(emCommandMessage -> emCommandMessage.action(action).params(paramSet))
                .extension(mySet -> mySet.addAll(extensionSet))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendCmdMessageToGroups success,from：[{}] to：[{}] action：[{}], cost:{}ms content：{}, extensionSet: {}"
                            , from, groupIds, action, (System.currentTimeMillis() - begin), getEmKeyValue(paramSet), getEmKeyValue(extensionSet));
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageIds
                        List<String> msgIds = new ArrayList<>(messageIdsByEntityId.values());
                        result.setData(new MsgVO(msgIds));
                    }
                })
                .doOnError(e -> {
                    result.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("sendCmdMessageToGroups fail,from：[{}] to：[{}], cost:{}ms caused by:"
                            , from, groupIds, (System.currentTimeMillis() - begin), e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendCmdMessageToUser(String from, String username, String action, Set<EMKeyValue> paramSet, Set<EMKeyValue> extensionSet) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        emService.message()
                .sendMsg()
                .fromUser(from)
                .toUser(username)
                .command(emCommandMessage -> emCommandMessage.action(action).params(paramSet))
                .extension(mySet -> mySet.addAll(extensionSet))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendCmdMessageToUser success,from：[{}] to：[{}] action：[{}], cost:{}ms content：{}, extensionSet: {}"
                            , from, username, action, (System.currentTimeMillis() - begin), getEmKeyValue(paramSet), getEmKeyValue(extensionSet));
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(username);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("sendCmdMessageToUser fail,from：[{}] to：[{}], cost:{}ms caused by:"
                            , from, username, (System.currentTimeMillis() - begin), e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendCmdMessageToUsers(String from, Set<String> usernames, String action, Set<EMKeyValue> paramSet, Set<EMKeyValue> extensionSet) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        emService.message()
                .sendMsg()
                .fromUser(from)
                .toUsers(usernames)
                .command(emCommandMessage -> emCommandMessage.action(action).params(paramSet))
                .extension(mySet -> mySet.addAll(extensionSet))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("sendCmdMessageToUsers success,from：[{}] to：[{}] action：[{}], cost:{}ms content：{}, extensionSet: {}"
                            , from, usernames, action, (System.currentTimeMillis() - begin), getEmKeyValue(paramSet), getEmKeyValue(extensionSet));
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageIds
                        List<String> msgIds = new ArrayList<>(messageIdsByEntityId.values());
                        result.setData(new MsgVO(msgIds));
                    }
                })
                .doOnError(e -> {
                    result.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("sendCmdMessageToUsers fail,from：[{}] to：[{}], cost:{}ms caused by:"
                            , from, usernames, (System.currentTimeMillis() - begin), e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> batchSendTextMessageToGroup(String from, String groupId, String content, Map<String, Object> extension) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        // 获取扩展消息内容，群发标识
        Set<EMKeyValue> extensionSet = EMKeyValue.of(extension);
        EMSentMessageIds ids = emService.message().sendMsg()
                .fromUser(from)
                .toGroup(groupId)
                .text(msg -> msg.text(content))
                .extension(mySet -> mySet.addAll(extensionSet))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("batchSendTextMessageToGroup success,from：[{}] to：[{}], cost:{}ms content：{} "
                            , from, groupId, (System.currentTimeMillis() - begin), content);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(groupId);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setFail().setMsg(e.getMessage());
                    log.error("batchSendTextMessageToGroup fail, from：[{}] groupId：[{}], cost:{}ms content：{}"
                            , from, groupId, (System.currentTimeMillis() - begin), content, e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> batchSendImageMessageToGroup(String from, String groupId, String imgUrl, Map<String, Object> extension) {
        long begin = System.currentTimeMillis();
        CommonResponse<MsgVO> result = CommonResponse.success();
        // 获取扩展消息内容，群发标识
        Set<EMKeyValue> extensionSet = EMKeyValue.of(extension);
        emService.message().sendMsg()
                .fromUser(from)
                .toGroup(groupId)
                .image(emImageMessage -> {
                    URI uri = null;
                    try {
                        uri = new URI(imgUrl);
                    } catch (URISyntaxException e) {
                        log.error("batchSendImageMessageToGroup，图片路径转URI异常，imgUrl={}", imgUrl, e);
                    }
                    emImageMessage.uri(uri);
                })
                .extension(mySet -> mySet.addAll(extensionSet))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("batchSendImageMessageToGroup success,from：[{}] to：[{}], cost:{}ms imgUrl：{} "
                            , from, groupId, (System.currentTimeMillis() - begin), imgUrl);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get(groupId);
                        result.setData(new MsgVO(msgId));
                    }
                })
                .doOnError(e -> {
                    result.setFail().setMsg(e.getMessage());
                    log.error("batchSendImageMessageToGroup fail, from：[{}] groupId：[{}], cost:{}ms imgUrl：{}"
                            , from, groupId, (System.currentTimeMillis() - begin), imgUrl, e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<List<BatchMsgVO>> batchSendMessageToGroups(String emUserId, Set<String> groupIds, String content, MsgTypeEnum msgTypeEnum, Map<String, Object> extension) {
        long begin = System.currentTimeMillis();
        CommonResponse<List<BatchMsgVO>> result = CommonResponse.success();
        // 获取扩展消息内容，群发标识
        Set<EMKeyValue> extensionSet = EMKeyValue.of(extension);
        MessageSend.MessageSpec messageSpec = emService.message().sendMsg()
                .fromUser(emUserId)
                .toGroups(groupIds);
        MessageSend.SendSpec sendSpec;
        switch (msgTypeEnum) {
            case TXT:
                sendSpec = messageSpec.text(msg -> msg.text(content));
                break;
            case IMG:
                sendSpec = messageSpec.image(emImageMessage -> {
                    URI uri = null;
                    try {
                        uri = new URI(content);
                    } catch (URISyntaxException e) {
                        log.error("batchSendMessageToGroups，图片路径转URI异常，fileUrl={}", content, e);
                    }
                    emImageMessage.uri(uri);
                });
                break;
            case AUDIO:
                sendSpec = messageSpec.voice(emVoiceMessage -> {
                    URI uri = null;
                    try {
                        uri = new URI(content);
                    } catch (URISyntaxException e) {
                        log.error("batchSendMessageToGroups，语音路径转URI异常，fileUrl={}", content, e);
                    }
                    emVoiceMessage.uri(uri);
                    emVoiceMessage.duration((int) AudioFileUtil.getVoiceDuration(content));
                });
                break;
            default:
                throw new BusinessException("不支持的群发消息类型");
        }
        sendSpec.extension(mySet -> mySet.addAll(extensionSet))
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    log.info("batchSendMessageToGroups success,from：[{}] to：[{}], cost:{}ms fileUrl：{} "
                            , emUserId, groupIds, (System.currentTimeMillis() - begin), content);
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        List<BatchMsgVO> list = messageIdsByEntityId.entrySet().stream()
                                .map(entry -> new BatchMsgVO(entry.getKey(), entry.getValue()))
                                .collect(Collectors.toList());
                        result.setData(list);
                    } else {
                        log.error("批量发送群聊消息，获取消息ID为null");
                    }
                })
                .doOnError(e -> {
                    result.setFail().setMsg(e.getMessage());
                    log.error("batchSendMessageToGroups fail, from：[{}] groupIds：[{}], cost:{}ms fileUrl：{}"
                            , emUserId, groupIds, (System.currentTimeMillis() - begin), content, e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendDirectedMessageToGroup(DirectedMessage directedMessage) {
        String urlStr = emUtils.getEmUrl(EmApiPathConstant.DIRECTED_MESSAGE_URL);
        String token = emUtils.getAdminToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        HttpEntity<String> entity = new HttpEntity<>(JSONObject.toJSONString(directedMessage), headers);
        CommonResponse<MsgVO> result = CommonResponse.success();
        try {
            ResponseEntity<DirectedMessageResponse> response = restTemplate.postForEntity(urlStr, entity, DirectedMessageResponse.class);
            log.info("定向消息返回体,response:{}", JSONObject.toJSONString(response));
            if (response.getStatusCode().is2xxSuccessful()) {
                result.setData(new MsgVO(response.getBody().getData().get(directedMessage.getTo().get(0))));
                return result;
            } else {
                throw new RuntimeException("定向消息发送失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("发送消息时发生错误", e);
        }
    }

    private String getEmKeyValue(Set<EMKeyValue> emKeyValues) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        if (emKeyValues != null) {
            for (EMKeyValue emKeyValue : emKeyValues) {
                sb.append("{key=").append(emKeyValue.key()).append(", type=").append(emKeyValue.type());
                if (emKeyValue.type() == EMKeyValue.Type.INT) {
                    sb.append(",value=").append(emKeyValue.asInt());
                }
                if (emKeyValue.type() == EMKeyValue.Type.STRING) {
                    sb.append(",value=").append(emKeyValue.asString());
                }
                sb.append("}, ");
            }
        }
        return sb.append("]").toString();
    }
}
