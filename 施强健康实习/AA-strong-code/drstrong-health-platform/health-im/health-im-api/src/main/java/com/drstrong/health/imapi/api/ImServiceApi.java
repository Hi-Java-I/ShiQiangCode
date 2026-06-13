package com.drstrong.health.imapi.api;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.im.AdminMsgSendMonitoringDTO;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@Component
@FeignClient(name = ServiceNameConstants.HEALTH_IM, path = "/im/inner")
public interface ImServiceApi {

    //=========================================发送消息=================================================================

    /**
     * 发送自定义消息：主要用于调用者发送消息时，明确知道环信群组id的情况
     *
     * @param customMessageDTO
     * @return 消息id
     */
    @PostMapping(value = "/messages/send-msg-with-group")
    CommonResponse<MsgVO> sendCustomMessageWithGroup(@RequestBody @Valid CustomMessageDTO customMessageDTO);

    @PostMapping(value = "/messages/send-msg-and-ext-with-group")
    CommonResponse<MsgVO> sendCustomMessageAndExtWithGroup(@RequestBody @Valid CustomMessageDTO customMessageDTO);

    /**
     * 发送自定义消息：主要用于调用者发送消息时，不知道群组id，但是知道医生和患者的id的情况
     *
     * @param customMessageDTO
     * @return 消息id
     */
    @PostMapping(value = "/messages/send-msg-with-pd")
    CommonResponse<MsgVO> sendCustomMessageWithPatientDoctor(@RequestBody @Valid CustomMessagePatientDoctorDTO customMessageDTO);

    @PostMapping(value = "/messages/send-msg-and-ext-with-pd")
    CommonResponse<MsgVO> sendCustomMessageAndExtWithPatientDoctor(@RequestBody @Valid CustomMessagePatientDoctorDTO customMessageDTO);

    /**
     * 发送透传消息
     *
     * @param cmdMessageDTO
     * @return
     */
    @RequestMapping(value = "/messages/send-cmd-msg", method = RequestMethod.POST)
    @ApiOperation(value = "发送透传消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendCmdMessage(@RequestBody CmdMessageDTO cmdMessageDTO);

    /**
     * 发送透传消息
     *
     * @param cmdMessageDTO
     * @return
     */
    @RequestMapping(value = "/messages/send-cmd-msg/batch", method = RequestMethod.POST)
    @ApiOperation(value = "发送透传消息 批量", httpMethod = "POST")
    CommonResponse<MsgVO> sendCmdMessageBatch(@RequestBody CmdMessageDTO cmdMessageDTO);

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
    @RequestMapping(value = "/messages/send-custom-msg-to-user-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群组发送自定义消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendCustomMessageToUserByAdmin(@RequestParam("userType") Integer userType,
                                                         @RequestParam("ucUserId") Long ucUserId,
                                                         @RequestParam("msgType") String msgType,
                                                         @RequestBody Map<String, Object> content);


    @RequestMapping(value = "/messages/send-custom-msg-to-patient-to-platform-group-pd-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给导诊群组发送自定义消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendCustomMessageToPatientToPlatformGroupWithPdByAdmin(
            @RequestParam("ucPatientId") Long ucPatientId,
            @RequestParam("msgType") String msgType,
            @RequestBody Map<String, Object> content);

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
    @RequestMapping(value = "/messages/send-custom-msg-to-group-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群组发送自定义消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendCustomMessageToGroupByAdmin(@RequestParam("groupId") String groupId,
                                                          @RequestParam("msgType") String msgType,
                                                          @RequestBody Map<String, Object> content);

    @RequestMapping(value = "/messages/send-custom-msg-and-ext-to-group-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群组发送自定义消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendCustomMessageAndExtToGroupByAdmin(@RequestBody CustomMessageAndExtDTO customMessageAndExtDTO);


    @RequestMapping(value = "/messages/send-custom-msg-to-group-pd-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给医患群组发送自定义消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendCustomMessageToGroupWithPdByAdmin(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                @RequestParam("ucPatientId") Long ucPatientId,
                                                                @RequestParam("msgType") String msgType,
                                                                @RequestBody Map<String, Object> content);

    /**
     * 向群中发送文本信息
     *
     * @param from    注册环信时的id，非用户中心id
     * @param groupId
     * @param content
     * @return {@link CommonResponse< MsgVO>}
     * @author lx
     * @date 2022/5/11 14:03
     */
    @RequestMapping(value = "/messages/send-text-msg-to-group", method = RequestMethod.POST)
    @ApiOperation(value = "向群中发送文本信息", httpMethod = "POST")
    CommonResponse<MsgVO> sendTextMessageToGroup(@RequestParam("from") String from,
                                                 @RequestParam("groupId") String groupId,
                                                 @RequestParam("content") String content);

    /**
     * 向群中发送图片信息
     *
     * @param fromUserType 发送人用户类型 {@link com.drstrong.health.common.enums.UserTypeEnum}
     * @param fromUcUserId 发送人用户中心id
     * @param groupId      群组id
     * @param imgUrl       img url
     * @return {@link CommonResponse}<{@link MsgVO}>
     */
    @RequestMapping(value = "/send-image-msg-to-group", method = RequestMethod.POST)
    CommonResponse<MsgVO> sendImageMessageToGroup(@RequestParam("fromUserType") Integer fromUserType,
                                                  @RequestParam("fromUcUserId") String fromUcUserId,
                                                  @RequestParam("groupId") String groupId,
                                                  @RequestParam("imgUrl") String imgUrl);

    @RequestMapping(value = "/messages/send-text-msg-to-group-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份向群组【群id】发送文本消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByAdmin(@RequestParam("groupId") String groupId,
                                                                   @RequestParam("content") String content);

    @RequestMapping(value = "/messages/send-no-disturbing-text-msg-to-group-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份向群组【群id】发送【免打扰】文本消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendNoDisturbingTextMessageToGroupWithGroupIdByAdmin(@RequestBody SendNoDisturbingMsgDTO sendNoDisturbingMsgDTO);

    @RequestMapping(value = "/messages/send-text-msg-to-group-pd-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份向医患群组【医生和患者id】发送文本消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendTextMessageToGroupWithPdByAdmin(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                              @RequestParam("ucPatientId") Long ucPatientId,
                                                              @RequestParam("content") String content);

    @RequestMapping(value = "/messages/send-text-msg-to-group-by-da", method = RequestMethod.POST)
    @ApiOperation(value = "以医助身份向群组【群id】发送文本消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByDoctorAssistant(@RequestParam("groupId") String groupId,
                                                                             @RequestParam("content") String content);


    @RequestMapping(value = "/messages/send-text-msg-to-group-by-ai", method = RequestMethod.POST)
    @ApiOperation(value = "以AI医助身份向群组【群id】发送文本消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByAIAssistant(@RequestParam("groupId") String groupId,
                                                                         @RequestParam("content") String content);

    @RequestMapping(value = "/messages/send-custom-msg-to-group-by-ai", method = RequestMethod.POST)
    @ApiOperation(value = "以AI医助身份向群组【群id】发送自定义消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendCustomMessageToGroupWithGroupIdByAIAssistant(@RequestParam(value = "from", required = false) String from,
                                                                           @RequestParam("groupId") String groupId,
                                                                           @RequestParam("msgType") String msgType,
                                                                           @RequestBody Map<String, Object> content);

    @RequestMapping(value = "/messages/send-text-msg-to-group-pd-by-da", method = RequestMethod.POST)
    @ApiOperation(value = "以医助身份向医患群组【医生和患者id】发送文本消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendTextMessageToGroupWithPdByDoctorAssistant(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                        @RequestParam("ucPatientId") Long ucPatientId,
                                                                        @RequestParam("content") String content);

    @RequestMapping(value = "/messages/send-custom-msg-to-group-by-da", method = RequestMethod.POST)
    @ApiOperation(value = "以医助身份给群组发送自定义消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendCustomMessageToGroupByDoctorAssistant(@RequestParam("groupId") String groupId,
                                                                    @RequestParam("msgType") String msgType,
                                                                    @RequestBody Map<String, Object> content);

    @RequestMapping(value = "/messages/send-custom-msg-and-ext-to-group-by-da", method = RequestMethod.POST)
    @ApiOperation(value = "以医助身份给群组发送自定义消息（额外信息）", httpMethod = "POST")
    CommonResponse<MsgVO> sendCustomMessageAndExtToGroupByDoctorAssistant(@RequestBody CustomMessageAndExtDTO customMessageAndExtDTO);


    /**
     * 将处方消息改为作废状态
     *
     * @param recommendInvalidDTO
     * @return
     */
    @PostMapping(value = "/messages/recommend/invalid")
    CommonResponse<Void> recommendInvalid(@RequestBody @Valid RecommendInvalidDTO recommendInvalidDTO);

    /**
     * 将订单状态改为失效
     *
     * @param orderInvalidDTO
     * @return
     */
    @PostMapping(value = "/messages/order/invalid")
    CommonResponse<Void> orderInvalid(@RequestBody @Valid OrderInvalidDTO orderInvalidDTO);


    /**
     * 更新病历卡片消息内容
     *
     * @param messageDadaDTO
     * @return
     */
    @PostMapping(value = "/messages/offline-case/update")
    CommonResponse<Void> updateMessageData(@RequestBody @Valid MessageDadaDTO messageDadaDTO);

    /**
     * 根据群组id查询医生在某时间之后是否发言
     *
     * @param groupId
     * @param timestamp
     * @return
     */
    @GetMapping(value = "/messages/doctor/is-cure-start")
    CommonResponse<Boolean> doctorStartCure(@RequestParam("groupId") String groupId,
                                            @RequestParam("timestamp") Long timestamp);

    /**
     * 医生在指定时间段是否发往群组中送过消息
     *
     * @param groupId   群组id
     * @param startTime 开始时间时间戳
     * @param endTime   结束时间时间戳
     * @return
     */
    @RequestMapping(value = "/messages/doctor/is-cure-start/with-time", method = RequestMethod.GET)
    @ApiOperation(value = "医生在指定时间段是否发往群组中送过消息", httpMethod = "GET")
    CommonResponse<Boolean> doctorIsSendMsgWithTime(@RequestParam("groupId") String groupId,
                                                    @RequestParam("startTime") Long startTime,
                                                    @RequestParam("endTime") Long endTime);

    @PostMapping("/messages/sendDirectedMessage")
    @ApiOperation(value = "发送定向消息", httpMethod = "POST")
    CommonResponse<MsgVO> sendDirectedMessage(@RequestBody @Valid DirectedMessageDTO directedMessageDTO);

    //===========================================用户=================================================================

    /**
     * 注册环信用户
     *
     * @param user
     * @return
     */
    @PostMapping(value = "/chat-users/register")
    CommonResponse<Void> registerEmUser(@RequestBody EmUserDTO user);

    /**
     * 修改用户姓名
     *
     * @param user
     * @return
     */
    @RequestMapping(value = "/chat-users/update-name", method = RequestMethod.POST)
    @ApiOperation(value = "修改环信用户姓名", httpMethod = "POST")
    public CommonResponse updateEmUser(@RequestBody @Valid EmUserDTO user);

    /**
     * 删除一个用户
     *
     * @param userId
     * @return
     */
    @PostMapping(value = "/chat-users/delete/{userId}")
    CommonResponse<Void> deleteUser(@PathVariable("userId") String userId);

    /**
     * 根据groupId获取患者的在线状态
     *
     * @param groupId
     * @return
     */
    @GetMapping(value = "/chat-users/status/{groupId}")
    CommonResponse<EmUserVO> getPatientOnlineInfoWithGroupId(@PathVariable("groupId") String groupId);

    /**
     * 设置环信用户昵称
     *
     * @param user
     * @return
     */
    @GetMapping(value = "/chat-users/update")
    CommonResponse<EmUserVO> setEmUserNickname(@RequestBody EmUserDTO user);

    //===========================================群组=================================================================

    /**
     * 创建公有群聊
     *
     * @param groupDTO
     * @return
     */
    @PostMapping("/group/create")
    CommonResponse<CreateGroupVO> createPublicGroup(@RequestBody @Valid CreateGroupDTO groupDTO);

    /**
     * 创建或加入医助和患者的群 ： 没有则创建，不在群里则加入，在群里则直接返回groupId
     *
     * @param groupDTO
     * @return
     */
    @PostMapping("/group/workOrder/joinAndGetDaMemberInfo")
    @ApiOperation(value = "创建或加入医助和患者的群聊，并返回群组信息", httpMethod = "POST")
    CommonResponse<PatientDaGroupVO> joinAndGetDaMemberInfo(@RequestBody @Valid JoinGetDaGroupDTO groupDTO);


    /**
     * 创建或加入医助和患者的群 ： 没有则创建，不在群里则加入，在群里则直接返回groupId
     *
     * @param groupDTO
     * @return
     */
    @PostMapping("/group/workOrder/joinAndGetDaMemberInfoNew")
    @ApiOperation(value = "创建或加入医助和患者的群聊，并返回群组信息", httpMethod = "POST")
    CommonResponse<PatientDaGroupVO> joinAndGetDaMemberInfoNew(@RequestBody @Valid JoinGetDaGroupDTO groupDTO);

    /**
     * 加入群组，并获取进入工单的群成员信息
     *
     * @param joinGroupDTO
     * @return
     */
    @PostMapping("/group/workOrder/joinAndGetMemberInfo")
    @ApiOperation(value = "加入群组，并获取进入工单的群成员信息", httpMethod = "GET")
    CommonResponse<WorkOrderGroupInfoVO> joinAndGetMemberInfo(@RequestBody @Valid DaJoinGroupDTO joinGroupDTO);

    /**
     * 加入群组
     *
     * @param daGroupsChangeDTO
     * @return
     */
    @PostMapping("/group/workOrder/joinGroups")
    @ApiOperation(value = "加入群组", httpMethod = "GET")
    CommonResponse<Void> joinGroups(@RequestBody @Valid DaGroupsChangeDTO daGroupsChangeDTO);


    /**
     * 获取进入工单的群成员信息
     *
     * @param groupId
     * @return
     */
    @GetMapping("/group/workOrderMembers/info")
    CommonResponse<WorkOrderGroupInfoVO> getWorkOrderMembers(@RequestParam("groupId") String groupId);

    /**
     * 添加群成员
     *
     * @param groupMemberDTO
     * @return
     */
    @PostMapping("/group/member/add")
    CommonResponse<Void> addGroupMember(@RequestBody @Valid GroupMemberDTO groupMemberDTO);

    /**
     * 退出群聊
     *
     * @param daGroupsChangeDTO
     * @return
     */
    @PostMapping("/group/workOrder/removeGroups")
    CommonResponse<Void> removeGroups(@RequestBody DaGroupsChangeDTO daGroupsChangeDTO);

    /**
     * 移除群成员
     *
     * @param groupId
     * @param userId
     * @return
     */
    @PostMapping("/group/member/remove")
    CommonResponse<Void> removeGroupMember(@RequestParam("groupId") String groupId,
                                           @RequestParam("userId") Long userId,
                                           @RequestParam("type") UserTypeEnum type);

    /**
     * 强制将所有群成员T出群聊，并修改owner
     * 1、将所有群成员T出，并逻辑删除（环信也删除）
     * 2、owner加个负号确保无法搜查出来
     */
    @PostMapping("/group/member/force-remove")
    @ApiOperation(value = "强制将所有群成员T出群聊，并修改owner", httpMethod = "POST")
    public CommonResponse<Void> forceRemove(@RequestParam("groupId") String groupId);

    /**
     * 添加群禁言
     *
     * @param userId
     * @param groupId
     * @return
     */
    @PostMapping("/group/block/add-user")
    CommonResponse<Void> blockUserSendMsgToGroup(@RequestParam("userId") Long userId,
                                                 @RequestParam("groupId") String groupId);

    /**
     * 解除群禁言
     *
     * @param userId
     * @param groupId
     * @return
     */
    @PostMapping("/group/block/remove-user")
    CommonResponse<Void> unblockUserSendMsgToGroup(@RequestParam("userId") Long userId,
                                                   @RequestParam("groupId") String groupId);

    /**
     * 批量解除群禁言
     *
     * @param dto
     * @return
     */
    @PostMapping("/group/block/batch-remove-user")
    CommonResponse<List<BatchUnblockSendFailVO>> batchUnblockUserSendMsgToGroup(@RequestBody @Valid BatchUnblockSendDTO dto);

    /**
     * 获取医患群聊id
     *
     * @param owner
     * @param userId
     * @return
     */
    @GetMapping("/group/get-group-id")
    CommonResponse<String> getGroupIdByOwnerAndPatientId(@RequestParam("owner") Long owner,
                                                         @RequestParam("userId") Long userId);

    /**
     * 根据患者ucPatientId查询患者医助群聊id
     *
     * @param ucPatientId
     * @return
     */
    @GetMapping("/group/getPatientDaGroupId")
    CommonResponse<String> getPatientDaGroupId(@RequestParam("ucPatientId") Long ucPatientId);

    /**
     * 医生开启健康管家 添加医生助理到群聊
     *
     * @param dto
     * @return
     */
    @PostMapping("/group/assistant/on")
    CommonResponse<List<AssistantFailVO>> addAssistantOn(@RequestBody @Valid AssistantDTO dto);

    /**
     * 移除医患群 BD
     *
     * @param doctorId
     * @param assistantId
     * @return
     */
    @PostMapping("/group/assistant/remove-from-group")
    CommonResponse<List<RemoveAssistantFailVO>> removeAssistantFromGroup(@RequestParam("doctorId") Long doctorId,
                                                                         @RequestParam("assistantId") Long assistantId);

    /**
     * 移除医患群、私聊群 BD
     *
     * @param doctorId
     * @param assistantId
     * @return
     */
    @PostMapping("/group/assistant/remove-from-group-and-private-group")
    CommonResponse<List<RemoveAssistantFailVO>> removeAssistantFromGroupAndPrivateGroup(@RequestParam("doctorId") Long doctorId,
                                                                                        @RequestParam("assistantId") Long assistantId);


    /**
     * 医生换绑医生助理
     *
     * @param dto
     * @return
     */
    @PostMapping("/group/assistant/change")
    CommonResponse<Void> changeAssistant(@RequestBody @Valid ChangeAssistantDTO dto);

    /**
     * 根据groupId找patientId
     *
     * @return
     */
    @GetMapping("/group/patient-id")
    CommonResponse<Long> getPatientIdByGroupId(@RequestParam("groupId") String groupId);

    /**
     * 批量获取医患群聊id
     *
     * @param ucIds
     * @return
     */
    @PostMapping("/group/batch/group-ids")
    CommonResponse<List<GroupIdsVO>> batchGetGroupIds(@RequestBody List<BatchGroupIdsDTO> ucIds);

    /**
     * 获取群成员信息
     *
     * @param groupId
     * @return
     */
    @GetMapping("/group/members/info")
    @ApiOperation(value = "获取群成员包括群主的基本信息", httpMethod = "GET")
    CommonResponse<GroupMemberVO> getGroupMembersInfo(@RequestParam("groupId") String groupId,
                                                      @RequestParam("userId") Long userId,
                                                      @RequestParam(value = "identityType", required = false) Integer identityType);

    /**
     * 查询成员是否在群里
     *
     * @param groupId
     * @return
     */
    @GetMapping("/group/members/joinFlag")
    CommonResponse<Boolean> getGroupMemberJoin(@RequestParam("groupId") String groupId, @RequestParam("userId") Long userId,
                                               @RequestParam(value = "identityType", required = false) Integer identityType);

    /**
     * 获取医生团队群成员信息
     *
     * @param groupId
     * @return
     */
    @GetMapping("/group/members/doctorTeamInfo")
    @ApiOperation(value = "获取医生团队群成员信息", httpMethod = "GET")
    CommonResponse<DoctorTeamMemberVO> getDoctorTeamGroupMembersInfo(@RequestParam("groupId") String groupId,
                                                                     @RequestParam("userId") Long userId,
                                                                     @RequestParam("identityType") Integer identityType);

    /**
     * 根据医生ID获取所有医患群聊信息
     *
     * @param doctorId
     * @return
     */
    @GetMapping("/group/get-group-by-doctor-id")
    @ApiOperation(value = "根据群主id查询所有群聊简易信息", httpMethod = "GET")
    CommonResponse<List<MassGroupInfoVO>> getMassGroupByOwnerId(@RequestParam("doctorId") Long doctorId);

    @GetMapping("/group/get-group-by-member-id")
    @ApiOperation(value = "根据群主id查询所有群聊简易信息", httpMethod = "GET")
    CommonResponse<List<MassGroupInfoVO>> getMassGroupByOwnerIdAndPatientIdList(@RequestBody List<MassGroupInfoDTO> massGroupInfoDTOList);

    /**
     * 创建私聊群
     *
     * @param groupDTO
     * @return
     */
    @PostMapping("/group/creat-private-group")
    @ApiOperation(value = "创建私聊群", httpMethod = "POST")
    CommonResponse<CreatPrivateGroupVO> createPrivateGroup(@RequestBody @Valid CreatePrivateGroupDTO groupDTO);

    /**
     * 查询 私聊群
     *
     * @param patientId 患者Id
     * @param doctorId  医生Id
     * @return
     */
    @GetMapping("/group/get-private-group")
    @ApiOperation(value = "获取私聊群", httpMethod = "POST")
    CommonResponse<PrivateGroupVO> getPrivateGroup(@RequestParam("patientId") Long patientId, @RequestParam("doctorId") Long doctorId);

    /**
     * 私聊群信息
     *
     * @param groupId
     * @param patientId
     * @return
     */
    @GetMapping("/group/private-group-info")
    @ApiOperation(value = "获取私聊群", httpMethod = "GET")
    CommonResponse<PrivateChatGroupInfoVO> getPrivateChatGroupInfo(@RequestParam("groupId") String groupId, @RequestParam("patientId") Long patientId);

    @GetMapping("/group/get-private-group-info-by-group-id")
    @ApiOperation(value = "根据groupId获取私聊群", httpMethod = "GET")
    CommonResponse<PrivateChatGroupInfoVO> getPrivateGroupByGroupIdReal(@RequestParam("groupId") String groupId);


    @GetMapping("/group/private-group-member-info")
    @ApiOperation(value = "获取私聊群成员信息", httpMethod = "GET")
    CommonResponse<PrivateGroupMemberInfoVO> getPrivateChatGroupMemberInfo(@RequestParam("groupId") String groupId);

    @GetMapping("/getGroupType")
    @ApiOperation(value = "获取群类型", httpMethod = "GET")
    CommonResponse<PrivateGroupMemberInfoVO> getChatGroupType(@RequestParam("groupId") String groupId);

    @GetMapping("/chat-summary/get")
    @ApiOperation(value = "查询沟通小结", httpMethod = "GET")
    CommonResponse<ChatSummaryInfoVO> getChatSummary(@RequestParam("chatSummaryId") String chatSummaryId);

    @GetMapping("/chat-summary/page")
    @ApiOperation(value = "列表页-沟通小结", httpMethod = "GET")
    CommonResponse<PageResult<ChatSummaryInfoVO>> getChatSummaryPage(@RequestParam("pageSize") int pageSize, @RequestParam("currPage") int currPage);

    @GetMapping("/chat-summary/page-with-param")
    @ApiOperation(value = "获取某个医患私聊群下的沟通小结分页列表", httpMethod = "GET")
    CommonResponse<PageResult<ChatSummaryInfoVO>> pageChatSummaryWithParam(@RequestParam("pageSize") int pageSize,
                                                                           @RequestParam("currPage") int currPage,
                                                                           @RequestParam("ucDoctorId") Long ucDoctorId,
                                                                           @RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/chat-summary/page-log")
    @ApiOperation(value = "分页查询-聊天小结-操作记录", httpMethod = "GET")
    CommonResponse<PageResult<ChatSummaryLogVO>> getChatSummaryLog(@RequestParam("chatSummaryId") String chatSummaryId, @RequestParam("pageSize") int pageSize, @RequestParam("currPage") int currPage);

    @PostMapping("/group/batch/get-private-by-ucUserId")
    @ApiOperation(value = "根据患者用户中心ID批量获取所有私聊信息", httpMethod = "POST")
    CommonResponse<List<MassGroupInfoVO>> batchGetPrivateGroupByOwnerId(@RequestBody List<Long> ucUserIds);

    @PostMapping("/group/get-private-by-ucPatientIdUcDoctorId")
    @ApiOperation(value = "根据用户中心ID获取私聊信息", httpMethod = "POST")
    CommonResponse<MassGroupInfoVO> getPrivateGroupByOwnerId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/group/batch/get-private-by-ucDoctorId")
    @ApiOperation(value = "根据医生用户中心ID获取所有私聊信息", httpMethod = "POST")
    CommonResponse<List<MassGroupInfoVO>> batchGetPrivateGroupByBusinessId(@RequestParam("ucDoctorId") Long ucDoctorId);

    @GetMapping("/group/getAllGroupMembers")
    @ApiOperation(value = "获取所有群成员信息list", httpMethod = "GET")
    CommonResponse<AllGroupMemberVO> getAllGroupMembers(@RequestParam("groupId") String groupId);

    @PostMapping("/group/batch/group-ids-by-groups")
    @ApiOperation(value = "根据groupId查询patientId", httpMethod = "POST")
    CommonResponse<List<GroupIdsVO>> getPatientInfoByGroupList(@RequestBody List<String> groupIdList);

    @PostMapping(value = "/messages/batch/sendMsg")
    @ApiOperation(value = "入库并群发消息", httpMethod = "POST")
    CommonResponse<Void> batchSendMsg(@RequestBody BatchSendMsgDTO batchSendMsgDTO);

    @PostMapping("/messages/insertBatchSendRecord")
    @ApiOperation(value = "插入发送记录", httpMethod = "POST")
    CommonResponse<Void> insertBatchSendRecord(@RequestParam("groupId") Long ucUserId,
                                               @RequestParam("groupType") Integer groupType,
                                               @RequestParam("sendType") Integer sendType,
                                               @RequestParam("sendNum") Integer sendNum,
                                               @RequestParam("contacts") String contacts,
                                               @RequestParam("content") String content,
                                               @RequestParam("imgUrl") String imgUrl,
                                               @RequestParam("requestSerialNum") String requestSerialNum);

    @GetMapping("/messages/getBatchSendRecordByUcUserId")
    @ApiOperation(value = "根据发送人用户中心id查询发送记录", httpMethod = "GET")
    CommonResponse<List<BatchSendMsgInfoVO>> getBatchSendRecordByUcUserId(@RequestParam("groupId") Long ucUserId);

    @GetMapping("/messages/getBatchSendingRecordByUniqueId")
    @ApiOperation(value = "根据发送唯一标识查询已发送记录条数", httpMethod = "GET")
    CommonResponse<Integer> getBatchSendingRecordByUniqueId(@RequestParam("requestSerialNum") String requestSerialNum);

    @GetMapping("/messages/getBatchSendDetailById")
    @ApiOperation(value = "根据群发记录id查询发送详情", httpMethod = "GET")
    CommonResponse<BatchSendMsgInfoVO> getBatchSendDetailById(@RequestParam("batchSendId") Long batchSendId,
                                                              @RequestParam("ucUserId") Long ucUserId);

    @GetMapping("/group/getPatientGroupByUcUserId")
    @ApiOperation(value = "通过医患用户中心id获取群聊信息", httpMethod = "GET")
    CommonResponse<PatientGroupChatIdDTO> getPatientGroupChatId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @GetMapping("/group/get-ucDoctorId-by-privateGroupId")
    @ApiOperation(value = "根据私聊群id获取医生用户中心id", httpMethod = "Get")
    CommonResponse<Long> getUcDoctorIdByPrivateGroupId(@RequestParam("groupId") String groupId);

    @PostMapping({"/group/get-group-by-ucUserIds"})
    @ApiOperation(value = "通过医患用户中心id获取群聊信息", httpMethod = "POST")
    CommonResponse<List<WorkOrderGroupInfoDTO>> getWorkOrderGroupInfoByUcUserIds(@RequestBody List<BatchQueryGroupDTO> ucUserIds);

    @PostMapping({"/messages/getMessageFromBDOrDA"})
    @ApiOperation(value = "根据私聊群id查询过去24小时(可配置)是否有销售或者医助发送信息", httpMethod = "POST")
    CommonResponse<Boolean> getMessageFromBDOrDA(@RequestParam("groupId") String groupId);

    @PostMapping({"/messages/getMessageFromBDOrDAForDoctorWork"})
    @ApiOperation(value = "为医生私聊提供，私聊延时时间内是否存在bd或da回复消息", httpMethod = "POST")
    CommonResponse<Boolean> getMessageFromBDOrDAForDoctorWork(@RequestParam("groupId") String groupId);


    @GetMapping("/group/getPatientGroupChatIdByUcIdAndGroupType")
    @ApiOperation(value = "通过医患用户中心id获取群聊信息", httpMethod = "GET")
    CommonResponse<PatientGroupChatIdDTO> getPatientGroupChatIdByGroupType(@RequestParam(value = "ucPatientId",required = false) Long ucPatientId, @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId, @RequestParam(value = "groupType", required = false) Integer groupType);


    /**
     * 更新(随访卡片/满意度卡片)消息
     * 废弃
     * @param evaluationDTO
     * @return
     */
    @PostMapping(value = "/messages/update/evaluation")
    CommonResponse<Void> efficacyEvaluation(@RequestBody @Valid EvaluationDTO evaluationDTO);

    @RequestMapping(value = "/messages/update/evaluation/new", method = RequestMethod.POST)
    @ApiOperation(value = "更改评价消息结果", httpMethod = "POST")
    CommonResponse<UpdateEvaluationVO> updateEvaluationNew(@RequestBody @Valid EvaluationDTO dto);

    @RequestMapping(value = "/messages/update/aiGuide/reply", method = RequestMethod.GET)
    CommonResponse<Void> updateAIGuideReply(@RequestParam("msgId") Long msgId);

    @PostMapping(value = "/messages/doctorSurvey/selected")
    @ApiOperation(value = "将卡片消息中的疾病名称改为已选择状态", httpMethod = "POST")
    CommonResponse<Void> doctorSurveySelected(@RequestBody @Valid DoctorSurveySelectedDTO doctorSurveySelectedDTO);

    @PostMapping(value = "/messages/satisfactionEvaluation/invalid")
    @ApiOperation(value = "将满意度评价卡片改为已失效状态", httpMethod = "POST")
    CommonResponse<Void> satisfactionEvaluationInvalid(@RequestParam("msgId") Long msgId);

    @PostMapping(value = "/messages/activity/operateSuggestJoinGroup")
    @ApiOperation(value = "将系统消息改为已操作状态", httpMethod = "POST")
    CommonResponse<Void> operateSuggestJoinGroup(@RequestParam("msgId") Long msgId);

    @RequestMapping(value = "/messages/cure/updateReversedConfirmStatus", method = RequestMethod.POST)
    @ApiOperation(value = "将复诊预约单状态更改", httpMethod = "POST")
    CommonResponse<Void> updateReversedConfirmStatus(@RequestParam("msgId") Long msgId, @RequestParam("reserveState") Integer reserveState);

    @RequestMapping(value = "/messages/recom/updateBuyFlag", method = RequestMethod.POST)
    @ApiOperation(value = "将购买状态修改为已购买", httpMethod = "POST")
    CommonResponse<Integer> updateRecomBuyFlag(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("recomIds")List<Long> recomIds);

    /**
     * 修改消息已读状态
     *
     * @param request
     * @return
     */
    @PostMapping("/messages/updateMsg/reader")
    @ApiOperation(value = "修改消息已读状态", httpMethod = "POST")
    CommonResponse<Void> updateMsgReader(@RequestBody ReadChatDTO request);

    /**
     * 初始化保存消息已读记录
     *
     * @param request
     * @return
     */
    @PostMapping("/messages/initChatReadRecord")
    @ApiOperation(value = "初始化保存消息已读记录", httpMethod = "POST")
    CommonResponse<ChatReadRecordVO> initChatReadRecord(@RequestBody ReadChatDTO request);

    @GetMapping(value = "/messages/checkMsgRead")
    @ApiOperation(value = "判断消息是否已读", httpMethod = "GET")
    CommonResponse<Boolean> checkMsgRead(@RequestParam("msgId") Long msgId, @RequestParam("ucUserId") Long ucUserId, @RequestParam("identityType") Integer identityType);

    /**
     * 处理缓存已读记录
     *
     * @param request
     * @return
     */
    @PostMapping("/messages/handleCacheMsgReadRecord")
    @ApiOperation(value = "处理缓存已读记录", httpMethod = "POST")
    CommonResponse<Void> handleCacheMsgReadRecord(@RequestBody ReadChatDTO request);

    @GetMapping("/chat-summary/get-by-workOrderId")
    @ApiOperation(value = "根据工单ID查询沟通小结", httpMethod = "GET")
    CommonResponse<List<ChatSummaryInfoVO>> getChatSummaryByWorkOrderId(@RequestParam("workOrderId") Long workOrderId);


    @PostMapping({"/group/batch/queryWorkOrderGroupInfos"})
    @ApiOperation(value = "通过医患用户中心id获取群聊信息", httpMethod = "POST")
    CommonResponse<List<WorkOrderGroupInfoDTO>> batchQueryWorkOrderGroupInfos(@RequestBody List<BatchQueryGroupDTO> queryGroupDTOS);

    @RequestMapping(value = "/messages/send-delay-msg-by-admin", method = RequestMethod.POST)
    @ApiOperation(value = "以管理员身份给群聊发送延迟消息", httpMethod = "POST")
    CommonResponse<Void> sendDelayMsgByAdmin(@RequestBody @Valid AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO);

    @PostMapping("/group/createAIChatSummary")
    @ApiOperation(value = "生成导诊结果沟通小结", httpMethod = "POST")
    CommonResponse<String> createAIChatSummary(CreateChatSummaryVO createDTO);

    @PostMapping("/group/batchGroupIdsByUcDoctorIdAndUcPatientId")
    @ApiOperation(value = "批量获取医患下三方群和私聊群", httpMethod = "GET")
    CommonResponse<List<PatientDoctorGroupIdDTO>> batchGroupIds(@RequestBody List<BatchGroupIdsDTO> queryGroupDTOS);

    @PostMapping("/group/chatSummary/updateWorkOrderIds")
    @ApiOperation(value = "修改小结工单id", httpMethod = "POST")
    CommonResponse<Void> updateChatSummaryWorkOrderIds(ChatSummaryUpdateVO chatSummaryUpdateVO);
}
