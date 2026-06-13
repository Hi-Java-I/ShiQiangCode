package com.drstrong.health.im.manager;

import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.message.DirectedMessage;
import com.drstrong.health.imapi.domain.vo.BatchMsgVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.easemob.im.server.model.EMKeyValue;
import com.easemob.im.server.model.EMMessage;
import com.easemob.im.server.model.EMSentMessageIds;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author xushaohua
 * @desc 发送消息Manager
 * @date 2021-8-10
 */
public interface ImMessageManager {
    /**
     * 发送文本消息到群组
     *
     * @param from    发送者
     * @param groupId 接收者群组
     * @param content 文本消息内容
     * @return 环信消息id
     */
    CommonResponse<MsgVO> sendTextMessageToGroup(String from, String groupId, String content);

    /**
     * 发送文本消息到用户
     *
     * @param from    发送者
     * @param username 接收者
     * @param content 文本消息内容
     * @return 环信消息id
     */
    CommonResponse<MsgVO> sendTextMessageToUser(String from, String username, String content);


    /**
     * 发送图片消息到群组
     *
     * @param from    发送者环信id
     * @param groupId 接收者群组
     * @param imgUrl 内容
     * @return {@link CommonResponse}<{@link MsgVO}>
     */
    CommonResponse<MsgVO> sendImageMessageToGroup(String from, String groupId, String imgUrl);

    /**
     * 发送自定义消息到群组
     *
     * @param from          发送者
     * @param groupId       接收者群组
     * @param customEvent   业务消息类型
     * @param emKeyValueSet 自定义消息内容
     * @return
     */
    CommonResponse<MsgVO> sendCustomMessageToGroup(String from, String groupId,
                                                   String customEvent, Set<EMKeyValue> emKeyValueSet);

    /**
     * 发送自定义消息，包含ext
     */
    CommonResponse<MsgVO> sendCustomMessageAndExtToGroup(String from, String groupId, String customEvent,
                                                         Set<EMKeyValue> bodyEMKeyValue, Set<EMKeyValue> extEMKeyValue);

    /**
     * 发送自定义消息到用户
     *
     * @param from          发送者
     * @param userId        接收者群组
     * @param customEvent   业务消息类型
     * @param emKeyValueSet 自定义消息内容
     * @return
     */
    CommonResponse<MsgVO> sendCustomMessageToUser(String from, String userId,
                                                  String customEvent, Set<EMKeyValue> emKeyValueSet);

    CommonResponse<MsgVO> sendCustomMessageAndExtToUser(String from, String userId, String customEvent,
                                                        Set<EMKeyValue> emKeyValueSet, Set<EMKeyValue> extEMKeyValue);

    /**
     * 发送消息
     *
     * @param from       发送者用户名
     * @param toType     目标类型，可以是 `users`, `chatgroups`, `chatrooms`
     * @param tos        目标id列表
     * @param message    要发送的消息
     * @param extensions 要发送的扩展，可以为空
     * @return 成功返回结果map，key是消息接收者id (用户id或者群组id)，value是messageId，例：{156043414929409=906695934061052464}
     */
    CommonResponse<EMSentMessageIds> sendMessage(String from, String toType,
                                                 Set<String> tos, EMMessage message, Set<EMKeyValue> extensions);


    /**
     * 发送透传消息到群组
     * @param from
     * @param groupId
     * @param action
     * @param paramSet
     * @param extensionSet
     * @return
     */
    CommonResponse<MsgVO> sendCmdMessageToGroup(String from,
                                                String groupId,
                                                String action,
                                                Set<EMKeyValue> paramSet,
                                                Set<EMKeyValue> extensionSet);

    /**
     * 发送透传消息到群组
     * @param from
     * @param groupIds
     * @param action
     * @param paramSet
     * @param extensionSet
     * @return
     */
    CommonResponse<MsgVO> sendCmdMessageToGroups(String from,
                                                Set<String> groupIds,
                                                String action,
                                                Set<EMKeyValue> paramSet,
                                                Set<EMKeyValue> extensionSet);

    /**
     * 发送透传消息到用户
     * @param from
     * @param username
     * @param action
     * @param paramSet
     * @param extensionSet
     * @return
     */
    CommonResponse<MsgVO> sendCmdMessageToUser(String from,
                                               String username,
                                               String action,
                                               Set<EMKeyValue> paramSet,
                                               Set<EMKeyValue> extensionSet);

    /**
     * 发送透传消息到用户 批量
     * @param from
     * @param usernames
     * @param action
     * @param paramSet
     * @param extensionSet
     * @return
     */
    CommonResponse<MsgVO> sendCmdMessageToUsers(String from,
                                               Set<String> usernames,
                                               String action,
                                               Set<EMKeyValue> paramSet,
                                               Set<EMKeyValue> extensionSet);

    /**
     * 发送文本消息到群组(群发)
     * @param from
     * @param groupId
     * @param content
     * @param extension
     * @return
     */
    CommonResponse<MsgVO> batchSendTextMessageToGroup(String from,
                                                      String groupId,
                                                      String content,
                                                      Map<String, Object> extension);

    /**
     * 发送图片消息到群组(群发)
     * @param emUserId
     * @param groupId
     * @param imgUrl
     * @param extension
     * @return
     */
    CommonResponse<MsgVO> batchSendImageMessageToGroup(String emUserId,
                                                       String groupId,
                                                       String imgUrl,
                                                       Map<String, Object> extension);

    /**
     * 批量发送文本、图片、语音消息
     * @param emUserId
     * @param groupIds
     * @param content
     * @param msgTypeEnum
     * @param extension
     * @return
     */
    CommonResponse<List<BatchMsgVO>> batchSendMessageToGroups(String emUserId,
                                                                   Set<String> groupIds,
                                                                   String content,
                                                                   MsgTypeEnum msgTypeEnum,
                                                                   Map<String, Object> extension);

    /**
     * 发送定向消息
     *
     * @param directedMessage
     * @return
     */
    CommonResponse<MsgVO> sendDirectedMessageToGroup(DirectedMessage directedMessage);

}
