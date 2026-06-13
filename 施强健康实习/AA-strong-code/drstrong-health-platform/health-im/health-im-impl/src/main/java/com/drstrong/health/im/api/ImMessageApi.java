package com.drstrong.health.im.api;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.dto.im.AdminMsgSendMonitoringDTO;
import com.drstrong.health.common.enums.AIAgentMsgClickEventEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.im.PrescriptionWaitBuyAiAgentMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.im.ImMsgReadRequest;
import com.drstrong.health.common.request.im.QueryImMsgRequest;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.common.vo.im.NormalMessageVO;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.model.FilterNoResponseEntity;
import com.drstrong.health.imapi.domain.vo.*;
import com.drstrong.health.imapi.domain.vo.BatchSendMsgInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.imapi.domain.vo.UpdateEvaluationVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @description: 发送消息对外提供接口类
 * @author: xushaohua
 * @date: 2021-8-10
 */
@Api(tags = "服务间rpc接口-消息")
@RequestMapping("/im/inner/messages")
@RestController
public class ImMessageApi {

    @Autowired
    private IMessageService messageService;

    /**
     * 发送自定义消息：主要用于调用者发送消息时，明确知道环信群组id的情况
     *
     * @param customMessageDTO
     * @return 消息id
     */
    @RequestMapping(value = "/send-msg-with-group", method = RequestMethod.POST)
    @ApiOperation(value = "发送自定义消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageWithGroup(@RequestBody CustomMessageDTO customMessageDTO) {
        return messageService.sendCustomMessage(customMessageDTO, null);
    }

    @RequestMapping(value = "/send-msg-and-ext-with-group", method = RequestMethod.POST)
    @ApiOperation(value = "发送自定义消息（带扩展信息）", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageAndExtWithGroup(@RequestBody CustomMessageDTO customMessageDTO) {
        return messageService.sendCustomMessageAndExt(customMessageDTO, null);
    }

    /**
     * 发送自定义消息：主要用于调用者发送消息时，不知道群组id，但是知道医生和患者的id的情况
     *
     * @param customMessagePatientDoctorDTO
     * @return 消息id
     */
    @RequestMapping(value = "/send-msg-with-pd", method = RequestMethod.POST)
    @ApiOperation(value = "发送自定义消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageWithPatientDoctor(@RequestBody CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO) {
        return messageService.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
    }

    @RequestMapping(value = "/send-msg-and-ext-with-pd", method = RequestMethod.POST)
    @ApiOperation(value = "发送自定义消息（带扩展信息）", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageAndExtWithPatientDoctor(@RequestBody CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO) {
        return messageService.sendCustomMessageAndExtWithPatientDoctor(customMessagePatientDoctorDTO);
    }

    /**
     * 将处方消息改为作废状态
     *
     * @param recommendInvalidDTO
     * @return
     */
    @RequestMapping(value = "/recommend/invalid", method = RequestMethod.POST)
    @ApiOperation(value = "将处方消息改为作废状态", httpMethod = "POST")
    public CommonResponse<Void> recommendInvalid(@RequestBody @Valid RecommendInvalidDTO recommendInvalidDTO) {
        return messageService.recommendInvalid(recommendInvalidDTO);
    }

    /**
     * 将订单状态改为失效
     *
     * @param orderInvalidDTO
     * @return
     */
    @RequestMapping(value = "/order/invalid", method = RequestMethod.POST)
    @ApiOperation(value = "将订单状态消息改为失效状态", httpMethod = "POST")
    public CommonResponse<Void> orderInvalid(@RequestBody @Valid OrderInvalidDTO orderInvalidDTO) {
        return messageService.orderInvalid(orderInvalidDTO);
    }


    /**
     * 更新线下病历卡片消息内容
     *
     * @param messageDadaDTO
     * @return
     */
    @PostMapping(value = "/offline-case/update")
    CommonResponse<Void> updateOfflineCaseMessageData(@RequestBody @Valid MessageDadaDTO messageDadaDTO){
        return messageService.updateOfflineCaseMessageData(messageDadaDTO);
    }


    /**
     * 根据群组id查询医生在某时间之后是否发言
     *
     * @param groupId
     * @param timestamp
     * @return
     */
    @RequestMapping(value = "/doctor/is-cure-start", method = RequestMethod.GET)
    @ApiOperation(value = "根据群组id查询医生一段时间内是否发言", httpMethod = "GET")
    public CommonResponse<Boolean> doctorStartCure(@RequestParam("groupId") String groupId,
                                                @RequestParam("timestamp") Long timestamp) {
        return messageService.doctorStartCure(groupId, timestamp);
    }

    /**
     * 医生在指定时间段是否发往群组中送过消息
     *
     * @param groupId 群组id
     * @param startTime 开始时间时间戳
     * @param endTime 结束时间时间戳
     * @return
     */
    @RequestMapping(value = "/doctor/is-cure-start/with-time", method = RequestMethod.GET)
    @ApiOperation(value = "医生在指定时间段是否发往群组中送过消息", httpMethod = "GET")
    public CommonResponse<Boolean> doctorIsSendMsgWithTime(@RequestParam("groupId") String groupId,
                                                           @RequestParam("startTime") Long startTime,
                                                           @RequestParam("endTime") Long endTime) {
        return messageService.doctorIsSendMsgWithTime(groupId, startTime, endTime);
    }

    /**
     * 发送透传消息
     * @param cmdMessageDTO
     * @return
     */
    @RequestMapping(value = "/send-cmd-msg", method = RequestMethod.POST)
    @ApiOperation(value = "发送透传消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCmdMessage(@RequestBody CmdMessageDTO cmdMessageDTO) {
        return messageService.sendCmdMessage(cmdMessageDTO);
    }

    /**
     * 发送透传消息
     * @param cmdMessageDTO
     * @return
     */
    @RequestMapping(value = "/send-cmd-msg/batch", method = RequestMethod.POST)
    @ApiOperation(value = "发送透传消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCmdMessageBatch(@RequestBody CmdMessageDTO cmdMessageDTO) {
        return messageService.sendCmdMessages(cmdMessageDTO);
    }

    /**
     * 以管理员身份给群组发送自定义消息
     *
     * @param userType
     * @param ucUserId
     * @param msgType
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/1/18 10:05
     */
    @RequestMapping(value = "/send-custom-msg-to-user-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群组发送自定义消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageToUserByAdmin(@RequestParam("userType") Integer userType,
                                                                @RequestParam("ucUserId") Long ucUserId,
                                                                @RequestParam("msgType") String msgType,
                                                                @RequestBody Map<String, Object> content){
        return messageService.sendCustomMessageToUserByAdmin(userType, ucUserId, msgType, content);
    }
    /**
     * 以管理员身份给群组发送自定义消息
     *
     * @param groupId
     * @param msgType
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/1/18 10:05
     */
    @RequestMapping(value = "/send-custom-msg-to-group-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群组发送自定义消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageToGroupByAdmin(@RequestParam("groupId") String groupId,
                                                                 @RequestParam("msgType") String msgType,
                                                                 @RequestBody Map<String, Object> content){
        return messageService.sendCustomMessageToGroupByAdmin(groupId, msgType, content);
    }

    @RequestMapping(value = "/send-custom-msg-and-ext-to-group-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群组发送自定义消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageAndExtToGroupByAdmin(@RequestBody CustomMessageAndExtDTO customMessageAndExtDTO){
        return messageService.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO.getGroupId(), customMessageAndExtDTO.getMsgType(), customMessageAndExtDTO.getBodyMap(), customMessageAndExtDTO.getExtMap());
    }

    @RequestMapping(value = "/send-custom-msg-to-group-pd-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给医患群组发送自定义消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageToGroupWithPdByAdmin(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                       @RequestParam("ucPatientId") Long ucPatientId,
                                                                       @RequestParam("msgType") String msgType,
                                                                       @RequestBody Map<String, Object> content){
        return messageService.sendCustomMessageToGroupWithPdByAdmin(ucDoctorId, ucPatientId, msgType, content);
    }

    @RequestMapping(value = "/send-text-msg-to-group-by-ai", method = RequestMethod.POST)
    @ApiOperation(value = "以AI医助身份向群组【群id】发送文本消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByAIAssistant(@RequestParam("groupId") String groupId,
                                                                         @RequestParam("content") String content) {
        return messageService.sendTextMessageToGroupWithGroupIdByAIAssistant(groupId, content);
    }

    @RequestMapping(value = "/send-custom-msg-to-patient-to-platform-group-pd-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给导诊群组发送自定义消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageToPatientToPlatformGroupWithPdByAdmin(
                                                                       @RequestParam("ucPatientId") Long ucPatientId,
                                                                       @RequestParam("msgType") String msgType,
                                                                       @RequestBody Map<String, Object> content){
        return messageService.sendCustomMessageToPatientToPlatformGroupWithPdByAdmin(ucPatientId, msgType, content);
    }

    @RequestMapping(value = "/send-delay-msg-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群聊发送延迟消息", httpMethod = "POST")
    public CommonResponse<Void> sendDelayMsgByAdmin(@RequestBody @Valid AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO) {
        return messageService.sendDelayMsgByAdmin(adminMsgSendMonitoringDTO);
    }

    @RequestMapping(value = "/test-delay", method = RequestMethod.POST)
    public CommonResponse<LocalDateTime> checkDisturb(@RequestBody AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO, @RequestParam("nowHour") Integer nowHour, @RequestParam("nowMinute") Integer nowMinute) {
        LocalDateTime now = LocalDateTime.now().withHour(nowHour).withMinute(nowMinute);
        return CommonResponse.success(messageService.checkDisturb(adminMsgSendMonitoringDTO, now));
    }

    /**
     * 向群中发送文本信息
     *
     * @param from 注册环信时的id，非用户中心id
     * @param groupId
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/5/11 14:03
     */
    @RequestMapping(value = "/send-text-msg-to-group", method = RequestMethod.POST)
    @ApiOperation(value = "向群中发送文本信息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendTextMessageToGroup(@RequestParam("from") String from,
                                                        @RequestParam("groupId") String groupId,
                                                        @RequestParam("content") String content){
        return messageService.sendTextMessageToGroup(from, groupId, content);
    }


    /**
     * 向群中发送图片信息
     *
     * @param fromUserType    发送人用户类型 {@link com.drstrong.health.common.enums.UserTypeEnum}
     * @param fromUcUserId    发送人用户中心id
     * @param groupId         群组id
     * @param imgUrl          img url
     * @return {@link CommonResponse}<{@link MsgVO}>
     */
    @RequestMapping(value = "/send-image-msg-to-group", method = RequestMethod.POST)
    public CommonResponse<MsgVO> sendImageMessageToGroup(@RequestParam("fromUserType") Integer fromUserType,
                                                         @RequestParam("fromUcUserId") String fromUcUserId,
                                                         @RequestParam("groupId") String groupId,
                                                         @RequestParam("imgUrl") String imgUrl){
        return messageService.sendImageMessageToGroup(fromUserType, fromUcUserId, groupId, imgUrl);
    }

    @RequestMapping(value = "/send-text-msg-to-group-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份向群组【群id】发送文本消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByAdmin(@RequestParam("groupId") String groupId,
                                                                          @RequestParam("content") String content){
        return messageService.sendTextMessageToGroupWithGroupIdByAdmin(groupId, content);
    }

    @RequestMapping(value = "/send-no-disturbing-text-msg-to-group-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份向群组【群id】发送【免打扰】文本消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendNoDisturbingTextMessageToGroupWithGroupIdByAdmin(@RequestBody SendNoDisturbingMsgDTO sendNoDisturbingMsgDTO){
        return messageService.sendNoDisturbingTextMessageToGroupWithGroupIdByAdmin(sendNoDisturbingMsgDTO);
    }

    @RequestMapping(value = "/send-text-msg-to-group-pd-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份向医患群组【医生和患者id】发送文本消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendTextMessageToGroupWithPdByAdmin(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                     @RequestParam("ucPatientId") Long ucPatientId,
                                                                     @RequestParam("content") String content){
        return messageService.sendTextMessageToGroupWithPdByAdmin(ucDoctorId, ucPatientId, content);
    }

    @RequestMapping(value = "/send-text-msg-to-group-by-da", method = RequestMethod.POST)
    @ApiOperation(value = "以医助身份向群组【群id】发送文本消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByDoctorAssistant(@RequestParam("groupId") String groupId,
                                                                                    @RequestParam("content") String content){
        return messageService.sendTextMessageToGroupWithGroupIdByDoctorAssistant(groupId, content);
    }

    @RequestMapping(value = "/send-custom-msg-to-group-by-ai", method = RequestMethod.POST)
    @ApiOperation(value = "以AI医助身份向群组【群id】发送自定义消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageToGroupWithGroupIdByAIAssistant(@RequestParam(value = "from", required = false) String from,
                                                                                  @RequestParam("groupId") String groupId,
                                                                                  @RequestParam("msgType") String msgType,
                                                                                  @RequestBody Map<String, Object> content) {
        return messageService.sendCustomMessageToGroupWithGroupIdByAIAssistant(from, groupId, msgType, content);
    }

    @RequestMapping(value = "/send-text-msg-to-group-pd-by-da", method = RequestMethod.POST)
    @ApiOperation(value = "以医助身份向医患群组【医生和患者id】发送文本消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendTextMessageToGroupWithPdByDoctorAssistant(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                               @RequestParam("ucPatientId") Long ucPatientId,
                                                                               @RequestParam("content") String content){
        return messageService.sendTextMessageToGroupWithPdByDoctorAssistant(ucDoctorId, ucPatientId, content);
    }

    @RequestMapping(value = "/send-custom-msg-to-group-by-da", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群组发送自定义消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageToGroupByDoctorAssistant(@RequestParam("groupId") String groupId,
                                                                           @RequestParam("msgType") String msgType,
                                                                           @RequestBody Map<String, Object> content){
        return messageService.sendCustomMessageToGroupByDoctorAssistant(groupId, msgType, content);
    }

    @RequestMapping(value = "/send-custom-msg-and-ext-to-group-by-da", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群组发送自定义消息（额外信息）", httpMethod = "POST")
    public CommonResponse<MsgVO> sendCustomMessageAndExtToGroupByDoctorAssistant(@RequestBody CustomMessageAndExtDTO customMessageAndExtDTO){
        return messageService.sendCustomMessageAndExtToGroupByDoctorAssistant(customMessageAndExtDTO.getGroupId(), customMessageAndExtDTO.getMsgType(), customMessageAndExtDTO.getBodyMap(), customMessageAndExtDTO.getExtMap());
    }

    /**
     * 获取群最近几条聊天记录
     *
     * @param dto     dto
     * @return {@link List}<{@link NormalMessageVO}>
     */
    @PostMapping(value = "/list-group-last-limit")
    List<NormalMessageVO> getGroupLastLimitChatRecords(@RequestBody GroupLastLimitChatRecordDTO dto){
        return messageService.getGroupLastLimitChatRecords(dto);
    }

    @PostMapping(value = "/batch/sendMsg")
    @ApiOperation(value = "入库并群发消息", httpMethod = "POST")
    public CommonResponse<Void> batchSendMsg(@RequestBody BatchSendMsgDTO batchSendMsgDTO){
        return messageService.batchSendMsg(batchSendMsgDTO);
    }

    @PostMapping(value = "/insertBatchSendRecord")
    @ApiOperation(value = "插入发送记录", httpMethod = "POST")
    public CommonResponse<Void> insertBatchSendRecord(@RequestParam("groupId") Long ucUserId,
                                                      @RequestParam("groupType") Integer groupType,
                                                      @RequestParam("sendType") Integer sendType,
                                                      @RequestParam("sendNum") Integer sendNum,
                                                      @RequestParam("contacts") String contacts,
                                                      @RequestParam(value = "content", required = false) String content,
                                                      @RequestParam(value = "imgUrl", required = false) String imgUrl,
                                                      @RequestParam("requestSerialNum") String requestSerialNum){
        return messageService.insertBatchSendRecord(ucUserId, groupType, sendType, sendNum, contacts, content, imgUrl, requestSerialNum);
    }

    @GetMapping("/getBatchSendRecordByUcUserId")
    @ApiOperation(value = "根据发送人用户中心id查询发送记录", httpMethod = "GET")
    public CommonResponse<List<BatchSendMsgInfoVO>> getBatchSendRecordByUcUserId(@RequestParam("groupId") Long ucUserId){
        return messageService.getBatchSendRecordByUcUserId(ucUserId);
    }

    @GetMapping("/getBatchSendingRecordByUniqueId")
    @ApiOperation(value = "根据发送唯一标识查询已发送记录条数", httpMethod = "GET")
    public CommonResponse<Integer> getBatchSendingRecordByUniqueId(@RequestParam("requestSerialNum") String requestSerialNum){
        return messageService.getBatchSendingRecordByUniqueId(requestSerialNum);
    }
    @GetMapping("/getBatchSendDetailById")
    @ApiOperation(value = "根据群发记录id查询发送详情", httpMethod = "GET")
    public CommonResponse<BatchSendMsgInfoVO> getBatchSendDetailById(@RequestParam("batchSendId") Long batchSendId,
                                                                     @RequestParam("ucUserId") Long ucUserId){
        return messageService.getBatchSendDetailById(batchSendId, ucUserId);
    }


    @GetMapping("/bd/send-message-with-time")
    @ApiOperation(value = "时间段内销售是否在私聊群中发过消息", httpMethod = "GET")
    public CommonResponse<Boolean> bdWhetherReplyMessage(@RequestParam("groupId") String groupId,
                                                        @RequestParam("bdUcId") Long bdUcId,
                                                        @RequestParam("startTime") Long startTime,
                                                        @RequestParam("endTime") Long endTime){

        return messageService.bdWhetherReplyMessage(groupId, bdUcId, startTime, endTime);
    }


    @PostMapping(value = "/getMessageFromBDOrDA")
    @ApiOperation(value = "根据私聊群id查询过去24小时(可配置)是否有销售或者医助发送信息", httpMethod = "POST")
    CommonResponse<Boolean> getMessageFromBDOrDA(@RequestParam("groupId") String groupId){
        return messageService.getMessageFromBDOrDA(groupId);
    }

    /**
     * 为医生私聊提供，私聊延时时间内是否存在bd或da回复消息
     *
     * @param groupId
     * @return
     */
    @PostMapping(value = "/getMessageFromBDOrDAForDoctorWork")
    @ApiOperation(value = "为医生私聊提供，私聊延时时间内是否存在bd或da回复消息", httpMethod = "POST")
    CommonResponse<Boolean> getMessageFromBDOrDAForDoctorWork(@RequestParam("groupId") String groupId){
        return messageService.getMessageFromBDOrDAForDoctorWork(groupId);
    }

    /**
     * 更改评价消息结果 废弃
     *
     * @param dto
     * @return
     */
    @RequestMapping(value = "/update/evaluation", method = RequestMethod.POST)
    @ApiOperation(value = "更改评价消息结果", httpMethod = "POST")
    public CommonResponse<Void> updateEvaluation(@RequestBody @Valid EvaluationDTO dto) {
        return messageService.updateEvaluation(dto);
    }

    /**
     * 更改评价消息结果 新
     *
     * @param dto
     * @return
     */
    @RequestMapping(value = "/update/evaluation/new", method = RequestMethod.POST)
    @ApiOperation(value = "更改评价消息结果", httpMethod = "POST")
    public CommonResponse<UpdateEvaluationVO> updateEvaluationNew(@RequestBody @Valid EvaluationDTO dto) {
        return messageService.updateEvaluationNew(dto);
    }

    @RequestMapping(value = "/update/aiGuide/reply", method = RequestMethod.GET)
    public CommonResponse<Void> updateAIGuideReply(@RequestParam("msgId") Long msgId) {
        messageService.updateAIGuideReply(msgId);
        return CommonResponse.success();
    }

    @GetMapping("/whetherUsersChatInGroups")
    @ApiOperation(value = "时间段内用户是否存在群里聊天", httpMethod = "GET")
    public CommonResponse<Boolean> whetherUsersChatInGroups(@RequestParam("groupIds")List<String> groupIds,
                                                            @RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                            @RequestParam("userType") Integer userType,
                                                            @RequestParam("startTime") Long startTime,
                                                            @RequestParam("endTime") Long endTime,
                                                            @RequestParam(value = "msgTypeList",required = false) List<Integer> msgTypeList
    ) {
        return messageService.whetherUsersChatInGroups(groupIds, ucUserId, userType, startTime, endTime,msgTypeList);
    }

    @GetMapping("/whetherUsersChatInGroupsInfos")
    @ApiOperation(value = "时间段内群聊天", httpMethod = "GET")
    public CommonResponse<List<ChatRecordDTO>> whetherUsersChatInGroupsInfos(@RequestParam("groupIds")List<String> groupIds,
                                                            @RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                            @RequestParam("userType") Integer userType,
                                                            @RequestParam("startTime") Long startTime,
                                                            @RequestParam("endTime") Long endTime,
                                                            @RequestParam(value = "msgTypeList",required = false) List<Integer> msgTypeList,
                                                            @RequestParam(value = "notMsgTypeList",required = false) List<Integer> notMsgTypeList
    ) {
        return CommonResponse.success(messageService.whetherUsersChatInGroupsInfos(groupIds, ucUserId, userType, startTime, endTime,msgTypeList,notMsgTypeList));
    }

    @GetMapping("/whetherUsersChatInGroupsInfosV2")
    @ApiOperation(value = "时间段内群聊天", httpMethod = "GET")
    public CommonResponse<List<ChatRecordDTO>> whetherUsersChatInGroupsInfosV2(@RequestBody ImChatRecordRequest request
                                                                               ) {
        return CommonResponse.success(messageService.whetherUsersChatInGroupsInfosV2(request));
    }

    @GetMapping("/getRecentCommunicateMsg")
    @ApiOperation(value = "通过用户id查询最后一条消息", httpMethod = "GET")
    public CommonResponse<ChatRecordDTO> getRecentCommunicateMsg(@RequestParam(value = "groupIdList") List<String> groupIdList,
                                                                 @RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                                 @RequestParam(value = "userType") Integer userType,
                                                                 @RequestParam(value = "msgTypeList", required = false) List<Integer> msgTypeList,
                                                                 @RequestParam(value = "notMsgTypeList", required = false) List<Integer> notMsgTypeList) {
        return CommonResponse.success(messageService.getRecentCommunicateMsg(groupIdList, ucUserId, userType, msgTypeList, notMsgTypeList));
    }

    @GetMapping("/getEveryGroupRecentCommunicateMsgList")
    @ApiOperation(value = "查询每个群聊中的最后一条消息", httpMethod = "GET")
    public CommonResponse<List<ChatRecordDTO>> getEveryGroupRecentCommunicateMsgList(@RequestParam(value = "groupIdList") List<String> groupIdList,
                                                                                     @RequestParam(value = "msgTypeList", required = false) List<Integer> msgTypeList,
                                                                                     @RequestParam(value = "notMsgTypeList", required = false) List<Integer> notMsgTypeList) {
        return CommonResponse.success(messageService.getEveryGroupRecentCommunicateMsgList(groupIdList, msgTypeList, notMsgTypeList));
    }

    @GetMapping("/getMessageFromBDOrDA")
    @ApiOperation(value = "是否有销售或者医助发送信息", httpMethod = "GET")
    public CommonResponse<Boolean> getMessageFromBDOrDA(@RequestParam("groupId")String groupId, @RequestParam("timestamp")Long timestamp){
        return messageService.getMessageFromBDOrDA(groupId,timestamp);
    }

    @RequestMapping(value = "/doctorSurvey/selected", method = RequestMethod.POST)
    @ApiOperation(value = "将卡片消息中的疾病名称改为已选择状态", httpMethod = "POST")
    public CommonResponse<Void> doctorSurveySelected(@RequestBody @Valid DoctorSurveySelectedDTO doctorSurveySelectedDTO) {
        return messageService.doctorSurveySelected(doctorSurveySelectedDTO);
    }

    @RequestMapping(value = "/satisfactionEvaluation/invalid", method = RequestMethod.POST)
    @ApiOperation(value = "将满意度评价卡片改为已失效状态", httpMethod = "POST")
    public CommonResponse<Void> satisfactionEvaluationInvalid(@RequestParam("msgId") Long msgId) {
        return messageService.satisfactionEvaluationInvalid(msgId);
    }

    @RequestMapping(value = "/activity/operateSuggestJoinGroup", method = RequestMethod.POST)
    @ApiOperation(value = "将系统消息改为已操作状态", httpMethod = "POST")
    public CommonResponse<Void> operateSuggestJoinGroup(@RequestParam("msgId") Long msgId) {
        return messageService.operateSuggestJoinGroup(msgId);
    }


    /**
     * 批量发送消息
     *
     * @param dto
     * @return
     */
    @PostMapping(value = "/batch/sendMessage")
    @Deprecated
    @ApiOperation(value = "批量发送消息", httpMethod = "POST")
    public CommonResponse<List<BatchMsgVO>> batchSendMessage(@RequestBody @Valid BatchSendMessageDTO dto) {
        return messageService.batchSendMessage(dto);
    }


    /**
     * 异步批量发送消息
     *
     * @param dto
     * @return
     */
    @PostMapping("/batch/asyncSendMessage")
    @ApiOperation(value = "异步批量发送消息", httpMethod = "POST")
    CommonResponse<String> batchAsyncSendMessage(@RequestBody BatchSendMessageDTO dto) {
        return messageService.batchAsyncSendMessage(dto);
    }

    /**
     * 查询批量发送消息明细
     *
     * @param request
     * @return
     */
    @PostMapping("/getBatchSendMsgRecord")
    @ApiOperation(value = "查询批量发送消息明细", httpMethod = "POST")
    CommonResponse<List<BatchSendMsgRecordVO>> getBatchSendMsgRecord(@RequestBody @Valid QueryBatchSendMsgDTO request) {
        return messageService.getBatchSendMsgRecord(request);
    }

    @RequestMapping(value = "/cure/updateReversedConfirmStatus", method = RequestMethod.POST)
    @ApiOperation(value = "将复诊预约单状态更改", httpMethod = "POST")
    public CommonResponse<Void> updateReversedConfirmStatus(@RequestParam("msgId") Long msgId, @RequestParam("reserveState") Integer reserveState) {
        return messageService.updateReversedConfirmStatus(msgId, reserveState);
    }

    @RequestMapping(value = "/recom/updateBuyFlag", method = RequestMethod.POST)
    @ApiOperation(value = "将购买状态修改为已购买", httpMethod = "POST")
    public CommonResponse<Integer> updateRecomBuyFlag(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("recomIds")List<Long> recomIds) {
        return messageService.updateRecomBuyFlag(ucDoctorId, ucPatientId, recomIds);
    }

    @PostMapping(value = "/updateMsg/reader")
    @ApiOperation(value = "修改消息已读状态", httpMethod = "POST")
    public CommonResponse<Void> updateMsgReader(@RequestBody ReadChatDTO request) {
        messageService.updateMsgReader(request);
        return CommonResponse.success();
    }

    @PostMapping(value = "/initChatReadRecord")
    @ApiOperation(value = "初始化消息已读记录", httpMethod = "POST")
    public CommonResponse<ChatReadRecordVO> initChatReadRecord(@RequestBody ReadChatDTO request) {
        return CommonResponse.success(messageService.initChatReadRecord(request));
    }

    @GetMapping(value = "/checkMsgRead")
    @ApiOperation(value = "判断消息是否已读", httpMethod = "GET")
    public CommonResponse<Boolean> checkMsgRead(@RequestParam("msgId") Long msgId, @RequestParam("ucUserId") Long ucUserId, @RequestParam("identityType") Integer identityType) {
        return CommonResponse.success(messageService.checkMsgRead(msgId, ucUserId, identityType));
    }

    @PostMapping(value = "/handleCacheMsgReadRecord")
    @ApiOperation(value = "处理缓存已读记录", httpMethod = "POST")
    public CommonResponse<Void> handleCacheMsgReadRecord(@RequestBody ReadChatDTO request) {
        messageService.handleCacheMsgReadRecord(request.getMsgId());
        return CommonResponse.success();
    }

    @GetMapping(value = "/getLastMsgRecord")
    @ApiOperation(value = "查询用户最后发送消息的时间", httpMethod = "GET")
    CommonResponse<ChatRecordDTO> getLastMsgRecord(@RequestParam("ucUserId") Long ucUserId,
                                                   @RequestParam("userType") Integer userType) {
        return CommonResponse.success(messageService.getLastMsgRecord(ucUserId, userType));
    }

    @PostMapping(value = "/filterNoResponse")
    @ApiOperation(value = "过滤出指定时间内未回复的数据", httpMethod = "POST")
    public CommonResponse<List<FilterNoResponseEntity>> filterNoResponseAndGetEffectiveChatRecords(@RequestBody List<FilterNoResponseEntity> request) {
        List<FilterNoResponseEntity> result = messageService.filterNoResponseAndGetEffectiveChatRecords(request);
        return CommonResponse.success(result);
    }

    @GetMapping("/checkMsgReadByGroupId")
    @ApiOperation(value = "根据群组ID判断消息是否被群主已读",httpMethod = "GET")
    public CommonResponse<Boolean> checkMsgReadByGroupId(@RequestParam("groupId") Long groupId){
        return CommonResponse.success(messageService.checkMsgReadByGroupId(groupId));
    }
    @GetMapping(value = "/getLastMsgRecordUcUser")
    @ApiOperation(value = "根据群组ID查询监管是否已读", httpMethod = "GET")
    public Boolean checkMsgReadByGroupIdUcUser(@RequestParam("groupId") Long groupId) {
        return messageService.checkMsgReadByGroupIdUcUser(groupId);
    }
    @PostMapping("/checkMultiGroupReadStatus")
    @ApiOperation(value = "判断群聊消息监管是否已读", httpMethod = "POST")
    public CommonResponse<List<GroupBaseInfoVO>> checkMultiGroupReadStatus(@RequestBody CheckMultiGroupReadDTO request) {
        return CommonResponse.success(messageService.checkMultiGroupReadStatus(request));
    }
    @PostMapping("/sendDirectedMessage")
    @ApiOperation(value = "发送定向消息", httpMethod = "POST")
    public CommonResponse<MsgVO> sendDirectedMessage(@RequestBody @Valid DirectedMessageDTO directedMessageDTO) {
        return messageService.sendDirectedMessage(directedMessageDTO);
    }


    @GetMapping(value = "/getMsgRecordById")
    @ApiOperation(value = "查询群聊记录", httpMethod = "GET")
    CommonResponse<ChatRecordDTO> getMsgRecordById(@RequestParam("msgId") Long msgId,
                                                  @RequestParam(value = "groupId", required = false) String groupId,
                                                  @RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                  @RequestParam(value = "identityType", required = false) Integer identityType) {
        return CommonResponse.success(messageService.getMsgRecordById(msgId, groupId, ucUserId, identityType));
    }
    @PostMapping("/updateMsgAiByMsgId")
    @ApiOperation(value = "修改消息AI标识", httpMethod = "POST")
    public CommonResponse<Void> updateMsgAiByMsgId(@RequestBody ImMsgAiDTO imMsgAiDTO) {
        messageService.updateMsgAiByMsgId(imMsgAiDTO);
        return CommonResponse.success();
    }

    @PostMapping("/getChatRecordByMsgIds")
    @ApiOperation(value = "批量获取im消息", httpMethod = "POST")
    public CommonResponse<List<ImMsgRecordVO>> getChatRecordByMsgIds(@RequestBody List<Long> msgIds) {
        return CommonResponse.success(messageService.getChatRecordByMsgIds(msgIds));
    }

    @PostMapping("/updatePreAuditMsgByMsgId")
    @ApiOperation(value = "修改处方im审核消息", httpMethod = "POST")
    public CommonResponse<Void> updatePreAuditMsgByMsgId(@RequestBody ImPreAuditMsgDTO imPreAuditMsgDTO) {
        messageService.updatePreAuditMsgByMsgId(imPreAuditMsgDTO);
        return CommonResponse.success();
    }

    @PostMapping("/getMsgHasItBeenRead")
    @ApiOperation(value = "查询消息是否已读", httpMethod = "POST")
    public CommonResponse<Boolean> getMsgHasItBeenRead(@RequestBody ImMsgReadRequest imMsgReadRequest) {
        return CommonResponse.success(messageService.getMsgHasItBeenRead(imMsgReadRequest));
    }

    @PostMapping("/conditionQueryImMsg")
    @ApiOperation(value = "查询消息", httpMethod = "POST")
    public CommonResponse<PageResult<ChatRecordVO>> conditionQueryImMsg(@RequestBody QueryImMsgRequest request) {
        return CommonResponse.success(messageService.conditionQueryImMsg(request));
    }

    @PostMapping("/updateRecallByMsgIds")
    @ApiOperation(value = "批量撤回消息", httpMethod = "POST")
    public CommonResponse<Void> updateRecallByMsgIds(@RequestBody List<Long> msgIds) {
        messageService.updateRecallByMsgIds(msgIds);
        return CommonResponse.success();
    }

}
