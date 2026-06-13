package com.drstrong.health.imapi.api;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.im.ImMsgReadRequest;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.common.vo.im.NormalMessageVO;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.model.FilterNoResponseEntity;
import com.drstrong.health.imapi.domain.vo.BatchMsgVO;
import com.drstrong.health.imapi.domain.vo.BatchSendMsgRecordVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

@Component
@FeignClient(name = ServiceNameConstants.HEALTH_IM, path = "/im/inner")
public interface ImChatRecordApi {

    /**
     * 获取群最近几条聊天记录
     *
     * @param dto     dto
     * @return {@link List}<{@link NormalMessageVO}>
     */
    @PostMapping(value = "/messages/list-group-last-limit")
    List<NormalMessageVO> getGroupLastLimitChatRecords(GroupLastLimitChatRecordDTO dto);


    /**
     * 时间段内销售是否在私聊群中发过消息
     * @param groupId
     * @param bdUcId
     * @param startTime
     * @param endTime
     * @return
     */
    @GetMapping(value = "/messages/bd/send-message-with-time")
    @ApiOperation(value = "时间段内销售是否在私聊群中发过消息", httpMethod = "GET")
    CommonResponse<Boolean> bdWhetherReplyMessage(@RequestParam("groupId") String groupId,
                                                           @RequestParam("bdUcId") Long bdUcId,
                                                           @RequestParam("startTime") Long startTime,
                                                           @RequestParam("endTime") Long endTime);

    @GetMapping("/message/doctorAssistant/send-message-with-time")
    @ApiOperation(value = "时间段内医生助手是否在群中发过消息", httpMethod = "GET")
    public CommonResponse<Boolean> doctorAssistantWhetherReplyMessage(@RequestParam("groupIdList") List<String> groupIdList,
                                                                      @RequestParam("ucDoctorAssistant") Long ucDoctorAssistant,
                                                                      @RequestParam("startTime") Long startTime,
                                                                      @RequestParam("endTime") Long endTime);
    /**
     * 时间段内用户是否存在群里聊天
     * @param groupIds
     * @param ucUserId
     * @param userType
     * @param startTime
     * @param endTime
     * @return
     */
    @GetMapping(value = "/messages/whetherUsersChatInGroups")
    @ApiOperation(value = "时间段内用户是否存在群里聊天", httpMethod = "GET")
    CommonResponse<Boolean> whetherUsersChatInGroups(@RequestParam("groupIds")List<String> groupIds,
                                                     @RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                     @RequestParam("userType") Integer userType,
                                                     @RequestParam("startTime") Long startTime,
                                                     @RequestParam("endTime") Long endTime,
                                                     @RequestParam(value = "msgTypeList",required = false) List<Integer> msgTypeList
    );

    /**
     * 时间段内用户聊天
     * @param groupIds
     * @param ucUserId
     * @param userType
     * @param startTime
     * @param endTime
     * @return
     */
    @GetMapping(value = "/messages/whetherUsersChatInGroupsInfos")
    @ApiOperation(value = "时间段内用户是否存在群里聊天", httpMethod = "GET")
    CommonResponse<List<ChatRecordDTO>> whetherUsersChatInGroupsInfos(@RequestParam("groupIds") List<String> groupIds,
                                                                      @RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                                      @RequestParam("userType") Integer userType,
                                                                      @RequestParam("startTime") Long startTime,
                                                                      @RequestParam("endTime") Long endTime,
                                                                      @RequestParam(value = "msgTypeList", required = false) List<Integer> msgTypeList,
                                                                      @RequestParam(value = "notMsgTypeList", required = false) List<Integer> notMsgTypeList
    );


    @GetMapping("/messages/whetherUsersChatInGroupsInfosV2")
    @ApiOperation(value = "时间段内群聊天V2", httpMethod = "GET")
    CommonResponse<List<ChatRecordDTO>> whetherUsersChatInGroupsInfosV2(@RequestBody ImChatRecordRequest request);

    @GetMapping(value = "/messages/getRecentCommunicateMsg")
    @ApiOperation(value = "通过用户id查询最后一条消息", httpMethod = "GET")
    CommonResponse<ChatRecordDTO> getRecentCommunicateMsg(@RequestParam("groupIdList") List<String> groupIdList,
                                                          @RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                          @RequestParam("userType") Integer userType,
                                                          @RequestParam(value = "msgTypeList", required = false) List<Integer> msgTypeList,
                                                          @RequestParam(value = "notMsgTypeList", required = false) List<Integer> notMsgTypeList);

    @GetMapping(value = "/messages/getEveryGroupRecentCommunicateMsgList")
    @ApiOperation(value = "查询每个群聊中的最后一条消息", httpMethod = "GET")
    CommonResponse<List<ChatRecordDTO>> getEveryGroupRecentCommunicateMsgList(@RequestParam("groupIdList") List<String> groupIdList,
                                                                              @RequestParam(value = "msgTypeList", required = false) List<Integer> msgTypeList,
                                                                              @RequestParam(value = "notMsgTypeList", required = false) List<Integer> notMsgTypeList);

    @GetMapping("/messages/getMessageFromBDOrDA")
    @ApiOperation(value = "是否有销售或者医助发送信息", httpMethod = "GET")
    CommonResponse<Boolean> getMessageFromBDOrDA(@RequestParam("groupId")String groupId, @RequestParam("timestamp")Long timestamp);


    /**
     * 批量发送消息
     * @param dto
     * @return
     */
    @PostMapping("/messages/batch/sendMessage")
    @ApiOperation(value = "批量发送消息", httpMethod = "POST")
    @Deprecated
    CommonResponse<List<BatchMsgVO>> batchSendMessage(@RequestBody @Valid BatchSendMessageDTO dto);


    /**
     * 异步批量发送消息
     *
     * @param dto
     * @return
     */
    @PostMapping("/messages/batch/asyncSendMessage")
    @ApiOperation(value = "异步批量发送消息", httpMethod = "POST")
    CommonResponse<String> batchAsyncSendMessage(@RequestBody @Valid BatchSendMessageDTO dto);


    /**
     * 查询批量发送消息记录
     *
     * @param request
     * @return
     */
    @PostMapping("/messages/getBatchSendMsgRecord")
    @ApiOperation(value = "查询批量发送消息明细", httpMethod = "POST")
    CommonResponse<List<BatchSendMsgRecordVO>> getBatchSendMsgRecord(@RequestBody @Valid QueryBatchSendMsgDTO request);

    /**
     * 查询用户最后发送消息的时间
     * @param ucUserId
     * @param userType
     * @return
     */
    @GetMapping(value = "/messages/getLastMsgRecord")
    @ApiOperation(value = "查询用户最后发送消息的时间", httpMethod = "GET")
    CommonResponse<ChatRecordDTO> getLastMsgRecord(@RequestParam("ucUserId") Long ucUserId,
                                                   @RequestParam("userType") Integer userType);


    @PostMapping(value = "/messages/filterNoResponse")
    @ApiOperation(value = "过滤出指定时间内未回复的数据", httpMethod = "POST")
    CommonResponse<List<FilterNoResponseEntity>> filterNoResponseAndGetEffectiveChatRecords(@RequestBody List<FilterNoResponseEntity> request);

    @GetMapping(value = "/messages/getMsgRecordById")
    @ApiOperation(value = "查询群聊记录", httpMethod = "GET")
    CommonResponse<ChatRecordDTO> getMsgRecordById(@RequestParam("msgId") Long msgId,
                                                   @RequestParam(value = "groupId", required = false) String groupId,
                                                   @RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                   @RequestParam(value = "identityType", required = false) Integer identityType);


    @PostMapping(value = "/messages/updateMsgAiByMsgId")
    @ApiOperation(value = "修改im消息ai展示", httpMethod = "POST")
    CommonResponse<Void> updateMsgAiByMsgId(@RequestBody ImMsgAiDTO imMsgAiDTO);


    @PostMapping(value = "/messages/getChatRecordByMsgIds")
    @ApiOperation(value = "批量获取im消息", httpMethod = "POST")
    CommonResponse<List<ImMsgRecordVO>> getChatRecordsByMsgIds(@RequestBody List<Long> msgIds);

    @PostMapping(value = "/messages/updatePreAuditMsgByMsgId")
    @ApiOperation(value = "修改处方im审核消息", httpMethod = "POST")
    CommonResponse<Void> updatePreAuditMsgByMsgId(@RequestBody ImPreAuditMsgDTO imPreAuditMsgDTO);

    @PostMapping(value = "/messages/getMsgHasItBeenRead")
    @ApiOperation(value = "查询消息是否已读", httpMethod = "POST")
    CommonResponse<Boolean> getMsgHasItBeenRead(@RequestBody ImMsgReadRequest imMsgReadRequest);

    @PostMapping(value = "/messages/updateRecallByMsgIds")
    @ApiOperation(value = "批量撤回消息", httpMethod = "POST")
    CommonResponse<Void> updateRecallByMsgIds(@RequestBody List<Long> msgIds);
}
