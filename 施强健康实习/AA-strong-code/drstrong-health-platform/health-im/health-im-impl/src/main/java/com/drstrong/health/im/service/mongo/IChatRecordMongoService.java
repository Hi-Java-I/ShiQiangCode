package com.drstrong.health.im.service.mongo;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.im.UpdateRecommendInfoMsg;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.im.ImMsgInspectionRequest;
import com.drstrong.health.common.request.im.QueryImMsgRequest;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.im.domain.dto.ChatRecordCountDTO;
import com.drstrong.health.im.domain.dto.GroupChatRecordDTO;
import com.drstrong.health.im.domain.dto.PartGroupChatDTO;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.imapi.domain.dto.*;
import org.springframework.data.mongodb.core.query.Query;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @description: 所有mongo相关操作
 * @author: xushaohua
 * @date: 2021-8-16
 */
public interface IChatRecordMongoService {

    /**
     * 分页获取聊天记录
     *
     * @param dto
     * @param joinTime
     * @return
     */
    PageResult<ChatRecordVO> getChatRecord(GroupChatRecordDTO dto, Date joinTime, Integer groupType);

    /**
     * 批量查询最近一条消息
     *
     * @param groupIds
     * @return
     */
    List<ChatRecord> listLatestChatRecord(List<String> groupIds);

    /**
     * 患者群聊最后一条消息
     * @param groupIds
     * @return
     */
    List<ChatRecord> patientListLatestChatRecord(List<String> groupIds);

    List<ChatRecord> listLatestChatRecordNoAdmin(List<String> groupIds, LocalDateTime dateTime);

    /**
     * 将处方消息改为作废状态
     *
     * @param msgId
     */
    CommonResponse<Void> recommendInvalid(Long msgId);

    /**
     * 将订单状态改为失效
     *
     * @param orderInvalidDTO
     * @return
     */
    CommonResponse<Void> orderInvalid(OrderInvalidDTO orderInvalidDTO);


    /**
     * 更新卡片消息
     * @param messageDadaDTO
     * @return
     */
    CommonResponse<Void> updateOfflineCaseMessageData(MessageDadaDTO messageDadaDTO);

    /**
     * 根据群组id查询医生在某时间之后是否发言
     *
     * @param groupId
     * @param owner
     * @param timeSeconds
     * @return
     */
    Boolean getMessageFromDoctor(String groupId, Long owner, Long timeSeconds);


    /**
     * 获取某个时间到当前,某人向该群发送的消息列表【只筛选了msgType字段】
     *
     * @param groupId
     * @param from
     * @param timestamp
     * @return {@link List< ChatRecord>}
     * @author lx
     * @date 2021/12/15 11:36
     */
    List<ChatRecord> listGroupMessagesWithTimestamp(String groupId, Long from, Long timestamp);

    /**
     * 某个时间段某人发送消息列表【只筛选了msgType字段】
     *
     * @param groupId
     * @param from
     * @param startTime
     * @param endTime
     * @return {@link List< ChatRecord>}
     * @author lx
     * @date 2021/12/15 11:36
     */
    List<ChatRecord> listGroupMessagesWithTime(String groupId, Long from, Long startTime, Long endTime);

    List<ChatRecord> listGroupsMessagesWithTime(List<String> groupIdList, String from, Long startTime, Long endTime, List<Integer> msgTypeList,List<Integer> notMsgTypeList);

    List<ChatRecord> listGroupsMessagesByImChatRecordRequest(ImChatRecordRequest request);

    /**
     * 分页获取聊天记录
     *
     * @param page
     * @param pageSize
     * @param lastMsgId
     * @param from
     * @param to
     * @return
     */
    PageResult<ChatRecordVO> getUserChatRecord(Integer page, Integer pageSize, String lastMsgId, String from, String to);


    /**
     * 根据To ,timestamp查询
     * @param toList
     * @param timestamp
     * @return
     */
    List<ChatRecordCountDTO> listGroupByToGeTimestamp(Set<String> toList, Long timestamp);


    /**
     * 通过msgId查询
     *
     * @param msgIds
     * @param msgTypes
     * @param to
     * @return
     */
    List<ChatRecord> listByMsgIds(Collection<Long> msgIds,Collection<Integer> msgTypes,String to);

    List<ChatRecord> listByMsgIds(Collection<Long> msgIds);

    ChatRecord getByMsgId(Long msgId);

    List<ChatRecordVO> listVOByMsgIds(Collection<Long> msgIds);

    ChatRecord getEmUserIdAndGroupIdByMsgId(Long msgId);

    /**
     * 获取群最近几条聊天记录
     *
     * @param dto     dto
     * @return {@link List}<{@link ChatRecord}>
     */
    List<ChatRecord> getGroupLastLimitChatRecords(GroupLastLimitChatRecordDTO dto);

    List<ChatRecordVO> getPartRecordByIdAndTime(PartGroupChatDTO dto);

    /**
     * 某个时间段某人发送消息列表
     *
     * @param groupId
     * @param from
     * @param startTime
     * @param endTime
     * @return {@link List< ChatRecord>}
     * @author lx
     * @date 2021/12/15 11:36
     */
    List<ChatRecord> listGroupMessagesWithTime(String groupId, String from, Long startTime, Long endTime , List<Integer> msgTypeList);



    Boolean getMessageFromBDOrDA(String groupId, Long timestamp);


    Boolean updateToByGroupId(String groupId, String newGroupId);


    /**
     * 更新评价结果
     *
     * @param dto
     */
    ChatRecord updateEvaluation(EvaluationDTO dto);


    /**
     * 某角色时间段内是否聊天
     * @param groupIds
     * @param userType
     * @param startTime
     * @param endTime
     * @return
     */
    List<ChatRecord> listMsgByGroupIdsAndUserType(Collection<String> groupIds, Integer userType, Long startTime, Long endTime , List<Integer> msgTypeList,List<Integer> notMsgTypeList);

    CommonResponse<Void> doctorSurveySelected(Long msgId, String illnessName);

    CommonResponse<Void> satisfactionEvaluationInvalid(Long msgId);

    CommonResponse<Void> operateSuggestJoinGroup(Long msgId);

    ChatRecord getRecentChatRecord(List<String> groupIdList, String from, List<Integer> msgTypeList, List<Integer> notMsgTypeList);

    List<ChatRecord> getEveryGroupRecentChatRecord(List<String> groupIdList, List<Integer> msgTypeList, List<Integer> notMsgTypeList, Long timeStamp);

    CommonResponse<Void> updateReversedConfirmStatus(Long msgId, Integer reserveState);

    CommonResponse<Integer> updateRecomBuyFlag(String groupId, List<Long> recomIds);

    ChatRecord getLastMsgRecord(Long ucUserId, Integer userType);

    List<ChatRecord> getChatRecordsByTimestampAndTo(Set<String> groupIdList, Long baseTime);

    Long getMsgIndex(String groupId, Long msgId);

    void updateSummaryContentInHistory(String chatSummaryId, String contents, String groupId);

    List<ChatRecord> getChatRecordsByGroupIdAndMsgType(String groupId, Integer msgType, Integer msgNum);

    List<ChatRecordVO> getNonAdminMsgAndTime(List<String> adminRoleList,Long startTime, Long endTime, String groupId);

    List<ImMsgRecordVO> getChatRecordsByGroupIdAndTime(ImMsgInspectionRequest request);

    ChatRecord getChatByGroupIdAndUserIdAndMsgId(Long msgId, String groupId, Long ucUserId, Integer userType);

    void updateAIGuideReply(Long msgId);

    List<ChatRecordVO> listVOByMsgIdsAndMsgType(Collection<Long> msgIds, Integer msgType);

    void updateMsgAiByMsgId(Long msgId, Integer aiCanReply);

    void updatePreAuditMsgByMsgId(ImPreAuditMsgDTO imPreAuditMsgDTO);

    List<ChatRecordVO> getRecentGroupChatRecord(String groupId);

    List<ChatRecordVO> listGroupMessagesWithTimeV2(String groupId, String from, Long startTime, Long endTime , List<Integer> msgTypeList);

    void updateRecallByMsgIds(List<Long> msgIds);



    /**
     * 更新处方消息体状态字段
     *
     * @author liuqiuyi
     * @date 2025/8/23 11:32
     */
    void updateWaitAuditRecommendMsg(String groupId, UpdateRecommendInfoMsg updateRecommendInfoMsg,Integer msgType);

    PageResult<ChatRecordVO> conditionQueryImMsg(QueryImMsgRequest request);


    /**
     * 通用更新方法  根据查询条件  更新实体类中的值
     *
     * @param chatRecord
     * @param query
     * @return
     */
    boolean commonUpdate(ChatRecord chatRecord, Query query);

    /**
     * 保存或更新  如果id存在 则保存  否则 根据id更新整个文档所有字段
     *
     * @param chatRecord
     */
    void saveOrUpdateById(ChatRecord chatRecord);
}
