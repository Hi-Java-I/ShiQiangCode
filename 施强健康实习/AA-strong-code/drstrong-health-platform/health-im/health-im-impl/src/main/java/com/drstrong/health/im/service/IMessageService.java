package com.drstrong.health.im.service;

import com.drstrong.health.common.dto.im.AdminMsgSendMonitoringDTO;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.ImMsgDelaySendMqMsg;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.im.ImMsgReadRequest;
import com.drstrong.health.common.request.im.QueryImMsgRequest;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.common.request.im.ImMsgInspectionRequest;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.common.vo.im.NormalMessageVO;
import com.drstrong.health.im.domain.dto.GroupChatRecordDTO;
import com.drstrong.health.im.domain.dto.PartGroupChatDTO;
import com.drstrong.health.im.domain.vo.ChatRecordDataVO;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.model.FilterNoResponseEntity;
import com.drstrong.health.imapi.domain.vo.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @description: 发送消息service
 * @author: xushaohua
 * @date: 2021-8-10
 */
public interface IMessageService {

    /**
     * 发送自定义消息
     *
     * @param customMessageDTO
     * @return
     */
    CommonResponse<MsgVO> sendCustomMessage(CustomMessageDTO customMessageDTO, String emFromUserId);

    CommonResponse<MsgVO> sendCustomMessageAndExt(CustomMessageDTO customMessageDTO, String emFromUserId);

    /**
     * 获取聊天记录
     *
     * @param userId
     * @param identityType
     * @param groupChatRecordDTO
     * @return
     */
    CommonResponse<PageResult<ChatRecordVO>> getGroupChatRecord(Long userId, Integer identityType, GroupChatRecordDTO groupChatRecordDTO);

    /**
     * 获取聊天记录,无需校验是否入群
     *
     * @param userId
     * @param identityType
     * @param groupChatRecordDTO
     * @return
     */
    CommonResponse<PageResult<ChatRecordVO>> getGroupChatRecordNoCheckJoin(Long userId, Integer identityType, GroupChatRecordDTO groupChatRecordDTO);


    /**
     * 发送自定义消息
     *
     * @param customMessagePatientDoctorDTO
     * @return
     */
    CommonResponse<MsgVO> sendCustomMessageWithPatientDoctor(CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO);

    CommonResponse<MsgVO> sendCustomMessageAndExtWithPatientDoctor(CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO);

    /**
     * 创建医患群聊成功后默认医生发送一条消息给患者
     *  @param owner
     * @param groupId
     * @param ucPatientId
     * @param doctorName
     */
    void doctorSendHello(Long owner, String groupId, String ucPatientId, String doctorName);

    /**
     * 创建医患群聊成功后默认系统发送一条消息给患者
     * 患者扫码流程优化新增
     *  @param owner
     * @param groupId
     * @param ucPatientId
     * @param doctorName
     */
    void adminSendHello(Long owner, String groupId, String ucPatientId, String doctorName);

    /**
     * 将处方消息改为作废状态
     *
     * @param recommendInvalidDTO
     * @return
     */
    CommonResponse<Void> recommendInvalid(RecommendInvalidDTO recommendInvalidDTO);

    /**
     * 将订单状态改为失效
     *
     * @param orderInvalidDTO
     * @return
     */
    CommonResponse<Void> orderInvalid(OrderInvalidDTO orderInvalidDTO);

    /**
     * 更新线下病历消息内容
     * @param messageDadaDTO
     * @return
     */
    CommonResponse<Void> updateOfflineCaseMessageData(MessageDadaDTO messageDadaDTO);

    /**
     * 根据群组id查询医生在某时间之后是否发言
     *
     * @param groupId
     * @param timeSeconds
     * @return
     */
    CommonResponse<Boolean> doctorStartCure(String groupId, Long timeSeconds);


    /**
     * 发送透传消息
     *
     * @param cmdMessageDTO
     * @return
     */
    CommonResponse<MsgVO> sendCmdMessage(CmdMessageDTO cmdMessageDTO);

    /**
     * 发送透传消息
     * 批量处理 只支持 多个接收人  不支持多个发送人
     * to 用英文逗号分割
     *
     * @param cmdMessageDTO
     * @return
     */
    CommonResponse<MsgVO> sendCmdMessages(CmdMessageDTO cmdMessageDTO);

    /**
     * 以管理员身份向用户发送文本消息
     *
     * @param userType 用户类型，0患者，1医生，6医助
     * @param ucUserId 非环信id
     * @param content
     * @return
     */
    CommonResponse<MsgVO> sendTextMessageToUserByAdmin(Integer userType, Long ucUserId, String content);

    /**
     * 向群中发送文本信息
     *
     * @param from 注册环信时的id，非用户中心id
     * @param groupId
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/5/11 13:59
     */
    CommonResponse<MsgVO> sendTextMessageToGroup(String from, String groupId, String content);

    /**
     * 向群中发送图片信息
     *
     * @param fromUserType    发送人用户类型 {@link com.drstrong.health.common.enums.UserTypeEnum}
     * @param fromUcUserId    发送人用户中心id
     * @param groupId         群组id
     * @param imgUrl          img url
     * @return {@link CommonResponse}<{@link MsgVO}>
     */
    CommonResponse<MsgVO> sendImageMessageToGroup(Integer fromUserType, String fromUcUserId, String groupId, String imgUrl);

    /**
     * 向群中发送文本信息（群发用）
     *
     * @param from 注册环信时的id，非用户中心id
     * @param groupId
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/5/11 13:59
     */
    CommonResponse<MsgVO> batchSendTextMessageToGroup(String from, String groupId, String content, Map<String, Object> extension);

    /**
     * 向群中发送图片信息（群发用）
     *
     * @param fromUserType    发送人用户类型 {@link com.drstrong.health.common.enums.UserTypeEnum}
     * @param fromUcUserId    发送人用户中心id
     * @param groupId         群组id
     * @param imgUrl          img url
     * @return {@link CommonResponse}<{@link MsgVO}>
     */
    CommonResponse<MsgVO> batchSendImageMessageToGroup(Integer fromUserType, String fromUcUserId, String groupId, String imgUrl, Map<String, Object> extension);

    /**
     * 向群中发送语音信息
     *
     * @param fromUserType    发送人用户类型 {@link com.drstrong.health.common.enums.UserTypeEnum}
     * @param fromUcUserId    发送人用户中心id
     * @param groupIds         群组id
     * @param fileUrl          url
     * @param content          内容
     * @param msgTypeEnum      消息类型
     * @return
     */
    CommonResponse<List<BatchMsgVO>> batchSendMessageToGroups(Integer fromUserType, String fromUcUserId, Set<String> groupIds, String content, MsgTypeEnum msgTypeEnum, Map<String, Object> extension);

    /**
     * 以管理员身份向群组【群id】发送文本消息
     *
     * @param groupId
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/5/11 11:40
     */
    CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByAdmin(String groupId, String content);

    /**
     * 以管理员身份向医患群组【医生和患者id】发送文本消息
     * 根据医生和患者id可以确定一个医患群
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/5/11 11:40
     */
    CommonResponse<MsgVO> sendTextMessageToGroupWithPdByAdmin(Long ucDoctorId, Long ucPatientId, String content);

    /**
     * 以管理员身份向医助发送文本消息
     *
     * @param ucUserId 非环信id
     * @param content
     * @return
     */
    CommonResponse<MsgVO> sendTextMessageToAssistantByAdmin(Long ucUserId, String content);

    /**
     * 分页获取单聊历史记录
     *
     * @param page
     * @param pageSize
     * @param from 消息发送者
     * @param lastMsgId 最新一条消息id
     * @return {@link CommonResponse< PageResult< ChatRecordVO>>}
     * @author lx
     * @date 2021/11/12 15:18
     */
    CommonResponse<PageResult<ChatRecordVO>> getUserChatRecord(Integer page, Integer pageSize, String from, String lastMsgId);

    /**
     * 以管理员身份给用户发送自定义消息
     *
     * @param userType
     * @param ucUserId
     * @param msgType
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/1/18 9:46
     */
    CommonResponse<MsgVO> sendCustomMessageToUserByAdmin(Integer userType, Long ucUserId, String msgType, Map<String, Object> content);

    /**
     * 以管理员身份给群组发送自定义消息
     *
     * @param groupId
     * @param msgType
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/1/18 9:49
     */
    CommonResponse<MsgVO> sendCustomMessageToGroupByAdmin(String groupId, String msgType, Map<String, Object> content);

    CommonResponse<MsgVO> sendCustomMessageAndExtToGroupByAdmin(String groupId, String msgType, Map<String, Object> bodyMap, Map<String, Object> extMap);

    /**
     * 以管理员身份给医患群组发送自定义消息
     * 根据医生和患者id可以确定一个医患群
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param msgType
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/5/11 11:49
     */
    CommonResponse<MsgVO> sendCustomMessageToGroupWithPdByAdmin(Long ucDoctorId, Long ucPatientId, String msgType, Map<String, Object> content);

    /**
     * 以管理员身份给最新导诊群发送系统消息
     */
    CommonResponse<MsgVO> sendCustomMessageToPatientToPlatformGroupWithPdByAdmin(Long ucPatientId, String msgType, Map<String, Object> content);

    /**
     * 医生在指定时间段是否发送过消息
     *
     * @param groupId
     * @param startTime
     * @param endTime
     * @return {@link CommonResponse< Boolean>}
     * @author lx
     * @date 2022/1/20 19:08
     */
    CommonResponse<Boolean> doctorIsSendMsgWithTime(String groupId, Long startTime, Long endTime);

    void doctorSendHelloText(Long owner, String groupId);


    List<ChatRecordVO> getByMsgId(List<Long> msgIdList);

    ChatRecordVO getChatRecordByMsgId(Long msgId);


    /**
     * 以医助身份向群组【群id】发送文本消息
     *
     * @param groupId 群组id
     * @param content 内容
     * @return {@link CommonResponse}<{@link MsgVO}>
     */
    CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByDoctorAssistant(String groupId, String content);


    /**
     * 以医助身份向医患群组【医生和患者id】发送文本消息
     * 根据医生和患者id可以确定一个医患群
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param content     内容
     * @return {@link CommonResponse}<{@link MsgVO}>
     */
    CommonResponse<MsgVO> sendTextMessageToGroupWithPdByDoctorAssistant(Long ucDoctorId, Long ucPatientId, String content);


    /**
     * 以医助身份给群组发送自定义消息
     *
     * @param groupId 群组id
     * @param msgType msg类型
     * @param content 内容
     * @return {@link CommonResponse}<{@link MsgVO}>
     */
    CommonResponse<MsgVO> sendCustomMessageToGroupByDoctorAssistant(String groupId, String msgType, Map<String, Object> content);

    CommonResponse<MsgVO> sendCustomMessageAndExtToGroupByDoctorAssistant(String groupId, String msgType, Map<String, Object> bodyMap, Map<String, Object> extMap);

    List<NormalMessageVO> getGroupLastLimitChatRecords(GroupLastLimitChatRecordDTO dto);

    /**
     * 根据群组id和时间段获取聊天记录
     * @param partGroupChatDTO
     * @return
     */
    ChatRecordDataVO getGroupChatByIdAndDate(PartGroupChatDTO partGroupChatDTO);

    /**
     * 群发消息
     * @param batchSendMsgDTO
     * @return
     */
    CommonResponse<Void> batchSendMsg(BatchSendMsgDTO batchSendMsgDTO);

    boolean batchSendMsgJob();

    CommonResponse<Void> insertBatchSendRecord(Long ucUserId,
                                               Integer groupType,
                                               Integer sendType,
                                               Integer sendNum,
                                               String contacts,
                                               String content,
                                               String imgUrl,
                                               String requestSerialNum);

    CommonResponse<List<BatchSendMsgInfoVO>> getBatchSendRecordByUcUserId(Long ucUserId);

    CommonResponse<Integer> getBatchSendingRecordByUniqueId(String requestSerialNum);

    CommonResponse<BatchSendMsgInfoVO> getBatchSendDetailById(Long batchSendId, Long ucUserId);

    CommonResponse<Boolean> bdWhetherReplyMessage(String groupId, Long bdUcId, Long startTime, Long endTime);


    CommonResponse<Boolean> getMessageFromBDOrDA(String groupId);

    /**
     * 消息已读
     * @param groupIds
     * @return
     */
    CommonResponse<String> read(List<String> groupIds);

    /**
     * 更改评价消息结果 全病程5.3后废弃
     *
     * @param dto
     * @return
     */
    CommonResponse<Void> updateEvaluation(EvaluationDTO dto);

    /**
     * 更改评价消息结果
     *
     * @param dto
     * @return
     */
    CommonResponse<UpdateEvaluationVO> updateEvaluationNew(EvaluationDTO dto);


    CommonResponse<Boolean> getMessageFromBDOrDA(String groupId, Long timestamp);

    /**
     * 时间段内某角色是否群内聊天
     * @param groupIds
     * @param
     * @param userType
     * @param startTime
     * @param endTime
     * @return
     */
    CommonResponse<Boolean> whetherUsersChatInGroups(List<String> groupIds, Long ucUserId, Integer userType, Long startTime, Long endTime, List<Integer> msgTypeList);

    /**
     * 时间段内某角色是否群内聊天
     * @param groupIds
     * @param
     * @param userType
     * @param startTime
     * @param endTime
     * @return
     */
    List<ChatRecordDTO> whetherUsersChatInGroupsInfos(List<String> groupIds, Long ucUserId, Integer userType, Long startTime, Long endTime, List<Integer> msgTypeList,List<Integer> notMsgTypeList);

    /**
     * 时间段内某角色是否群内聊天V2
     */
    List<ChatRecordDTO> whetherUsersChatInGroupsInfosV2(ImChatRecordRequest request);

    ChatRecordDTO getRecentCommunicateMsg(List<String> groupIdList, Long ucUserId, Integer userType, List<Integer> msgTypeList, List<Integer> notMsgTypeList);

    CommonResponse<Void> doctorSurveySelected(DoctorSurveySelectedDTO doctorSurveySelectedDTO);

    CommonResponse<Void> satisfactionEvaluationInvalid(Long msgId);

    CommonResponse<Void> operateSuggestJoinGroup(Long msgId);

    List<ChatRecordDTO> getEveryGroupRecentCommunicateMsgList(List<String> groupIdList, List<Integer> msgTypeList, List<Integer> notMsgTypeList);

    CommonResponse<List<BatchMsgVO>> batchSendMessage(BatchSendMessageDTO dto);

    CommonResponse<Void> updateReversedConfirmStatus(Long msgId, Integer reserveState);

    CommonResponse<Integer> updateRecomBuyFlag(Long ucDoctorId, Long ucPatientId, List<Long> recomIds);

    CommonResponse<Boolean> getMessageFromBDOrDAForDoctorWork(String groupId);

    /**
     * 批量异步发送消息
     *
     * @param dto
     * @return
     */
    CommonResponse<String> batchAsyncSendMessage(BatchSendMessageDTO dto);

    /**
     * 批量异步发送消息
     *
     * @param request
     * @return
     */
    CommonResponse<List<BatchSendMsgRecordVO>> getBatchSendMsgRecord(QueryBatchSendMsgDTO request);

    ImCommonConfigVO getImCommonConfig();

    /**
     * 更新消息已读人
     *
     * @param readChatDTO
     * @return
     */
    void updateMsgReader(ReadChatDTO readChatDTO);

    ChatReadRecordVO initChatReadRecord(ReadChatDTO readChatDTO);

    void batchUpdateMsgReader(BatchUpdateMsgReaderDTO batchUpdateMsgReaderDTO);

    Boolean checkMsgRead(Long msgId, Long ucUserId, Integer identityType);

    void handleCacheMsgReadRecord(Long msgId);

    ChatRecordDTO getLastMsgRecord(Long ucUserId, Integer userType);

    CommonResponse<MsgVO> sendNoDisturbingTextMessageToGroupWithGroupIdByAdmin(SendNoDisturbingMsgDTO sendNoDisturbingMsgDTO);

    void sendSignForTipMsg(ImMsgDelaySendMqMsg imMsgDelaySendMqMsg);


    Boolean checkMsgReadByGroupId(Long groupId);

    List<GroupAndChatVo> getGroupAndChatByCondition(Long doctorId, Long patientId, Long beginDate, Long endDate);

    List<FilterNoResponseEntity> filterNoResponseAndGetEffectiveChatRecords(List<FilterNoResponseEntity> request);


    List<GroupAndChatVo> getGroupAndChatByCondition(Long doctorId, Long patientId, Long beginDate, Long endDate, Integer type);

    Long getMsgIndex(String groupId, Long msgId);


    Boolean checkMsgReadByGroupIdUcUser(Long groupId);
    List<GroupBaseInfoVO> checkMultiGroupReadStatus(CheckMultiGroupReadDTO request);



    /**
     * 获取IM消息的撤回配置
     * @return
     */
    List<ImMessageRecallVO> getMessageRecallSettings();

    List<ImImgMsgInfoVO> getGroupImgMsgUrlsByGroupId(String groupId);

    CommonResponse<Void> sendDelayMsgByAdmin(AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO);

    void monitoringGroupMsg(AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO, LocalDateTime nowTime, List<String> groupIdList);

    /**
     * 发送定向消息
     *
     * @param directedMessageDTO
     * @return
     */
    CommonResponse<MsgVO> sendDirectedMessage(DirectedMessageDTO directedMessageDTO);

    LocalDateTime checkDisturb(AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO, LocalDateTime now);

    List<ImMsgRecordVO> getChatRecordByGroupIdAndUcUserId(ImMsgInspectionRequest request);

    CommonResponse<MsgVO> sendCustomMessageToGroupWithGroupIdByAIAssistant(String from, String groupId, String msgType, Map<String, Object> content);

    ChatRecordDTO getMsgRecordById(Long msgId, String groupId, Long ucUserId, Integer userType);

    CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByAIAssistant(String groupId, String content);

    void updateAIGuideReply(Long msgId);

    /**
     * 批量获取im消息AI展示标识
     *
     * @param msgIds
     * @return
     */
    Map<Long, Integer> batchGetMsgShowAi(List<Long> msgIds);


    void updateMsgAiByMsgId(ImMsgAiDTO imMsgAiDTO);

    /**
     * 根据消息id批量获取im消息
     * @param msgIds
     * @return
     */
    List<ImMsgRecordVO> getChatRecordByMsgIds(List<Long> msgIds);


    /**
     * 修改处方im审核消息
     *
     * @param imPreAuditMsgDTO
     */
    void updatePreAuditMsgByMsgId(ImPreAuditMsgDTO imPreAuditMsgDTO);


    List<ChatRecordVO> getRecentGroupChatRecord(Long doctorUcId, Long patientUcId);

    /**
     * 查询消息是否已读
     *
     * @param imMsgReadRequest
     * @return
     */
    Boolean getMsgHasItBeenRead(ImMsgReadRequest imMsgReadRequest);

    /**
     * 批量更新消息撤回状态
     *
     * @param msgIds
     */
    void updateRecallByMsgIds(List<Long> msgIds);

    /**
     * 查询消息
     *
     * @param request
     * @return
     */
    PageResult<ChatRecordVO> conditionQueryImMsg(QueryImMsgRequest request);
}
