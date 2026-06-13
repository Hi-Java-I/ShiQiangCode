package com.drstrong.health.im.api;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ChatSummaryTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.dto.MassGroupDTO;
import com.drstrong.health.im.domain.dto.MassGroupNewDTO;
import com.drstrong.health.im.domain.mongo.ChatSummary;
import com.drstrong.health.im.service.IChatSummaryService;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.im.service.IGroupService;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description: 对内部服务提供IM群组相关api接口
 * @author: xushaohua
 * @date: 2021-8-10
 */
@Api(tags = "服务间rpc接口-群组管理")
@RequestMapping("/im/inner/group")
@RestController
@Slf4j
public class ImGroupApi {

    @Autowired
    private IGroupService groupService;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private IChatSummaryService chatSummaryService;

    /**
     * 创建公有群聊
     *
     * @param groupDTO
     * @return
     */
    @PostMapping("/create")
    @ApiOperation(value = "创建群聊", httpMethod = "POST")
    public CommonResponse<CreateGroupVO> createPublicGroup(@RequestBody @Valid CreateGroupDTO groupDTO) {
        // 创建群聊
        CommonResponse<CreateGroupVO> response = groupService.createPublicGroup(groupDTO);

        /*// 发送文本消息： 创建成功后医生默认发送欢迎语句给患者
        if (response.isSuccess()) {
            List<GroupMemberDTO> patients = groupDTO.getGroupMembers().stream()
                    .filter(i -> i.getIdentityType() == 0).collect(Collectors.toList());
            String ucPatientId = patients.get(0).getUserId().toString();
            String groupId = response.getData().getGroupId();

            messageService.doctorSendHelloText(groupDTO.getOwner(), groupId);
            // 再发送一条透传消息 让医生端感知
            CmdMessageDTO dto = new CmdMessageDTO();
            Map<String, Object> data = new HashMap<>();
            data.put("ucPatientId", ucPatientId);
            dto.setChatType(Constant.EM_CHAT_TYPE.USER);
            dto.setTo(groupDTO.getOwner().toString());
            dto.setToType(UserTypeEnum.DOCTOR);
            dto.setData(data);
            dto.setAction(MsgTypeEnum.AFTER_SCAN_TO_DOCTOR.getBusinessType());
            // dto.setFrom(response.getData().getPatientId());
            // dto.setFromType(UserTypeEnum.PATIENT);
            messageService.sendCmdMessage(dto);
        }*/

        // 发送自定义消息： 创建成功后医生默认发送欢迎语句给患者
        if (response.isSuccess()) {
            List<GroupMemberDTO> patients = groupDTO.getGroupMembers().stream()
                    .filter(i -> i.getIdentityType() == 0).collect(Collectors.toList());
            String ucPatientId = patients.get(0).getUserId().toString();
            String groupId = response.getData().getGroupId();
            String doctorName = groupDTO.getOwnerInfo().getUsername();

//            messageService.doctorSendHello(groupDTO.getOwner(), groupId, ucPatientId, doctorName);
//            messageService.adminSendHello(groupDTO.getOwner(), groupId, ucPatientId, doctorName);
            // 再发送一条透传消息 让医生端感知  v问诊优化本来可以去掉发送cmd消息通知医生，客户端不愿意改代码就暂时保留
            CmdMessageDTO dto = new CmdMessageDTO();
            Map<String, Object> data = new HashMap<>();
            data.put("ucPatientId", ucPatientId);
            data.put("groupId",groupId);
            dto.setChatType(Constant.EM_CHAT_TYPE.USER);
            dto.setTo(groupDTO.getOwner().toString());
            dto.setToType(UserTypeEnum.DOCTOR);
            dto.setData(data);
            dto.setAction(ObjectUtil.isNull(groupDTO.getSendMsgType()) ? MsgTypeEnum.AFTER_SCAN_TO_DOCTOR.getBusinessType() : groupDTO.getSendMsgType());
            // dto.setFrom(response.getData().getPatientId());
            // dto.setFromType(UserTypeEnum.PATIENT);
            messageService.sendCmdMessage(dto);
        }

        return response;
    }

    /**
     * 私聊群指 患者+BD+医助理 三方群聊
     * 此接口 提供 患者端，销售端，医助端 发起群聊
     * @param groupDTO
     * @return
     */
    @PostMapping("/creat-private-group")
    @ApiOperation(value = "创建私聊群", httpMethod = "POST")
    public CommonResponse<CreatPrivateGroupVO> createPrivateGroup(@RequestBody CreatePrivateGroupDTO groupDTO) {
        return groupService.createPrivateGroup(groupDTO);
    }


    @GetMapping("/get-private-group")
    @ApiOperation(value = "获取私聊群", httpMethod = "POST")
    public CommonResponse<PrivateGroupVO> getPrivateGroup(@RequestParam("patientId") Long patientId,@RequestParam("doctorId") Long doctorId) {
        if (patientId == null){
            return CommonResponse.fail("patientId 不得为空");
        }
        if (doctorId == null){
            return CommonResponse.fail("doctorId 不得为空");
        }
        return groupService.getPrivateGroup(patientId,doctorId);
    }

    @GetMapping("/private-group-info")
    @ApiOperation(value = "获取私聊群", httpMethod = "GET")
    public CommonResponse<PrivateChatGroupInfoVO> getPrivateChatGroupInfo(@RequestParam("groupId") String groupId, @RequestParam("patientId") Long patientId) {
        return groupService.getPrivateChatGroupInfo(groupId, patientId);
    }

    @GetMapping("/get-private-group-info-by-group-id")
    @ApiOperation(value = "根据groupId获取私聊群", httpMethod = "GET")
    public CommonResponse<PrivateChatGroupInfoVO> getPrivateGroupByGroupIdReal(@RequestParam("groupId") String groupId) {
        return groupService.getPrivateGroupByGroupIdReal(groupId);
    }

    @GetMapping("/private-group-member-info")
    @ApiOperation(value = "获取私聊群成员信息", httpMethod = "GET")
    public CommonResponse<PrivateGroupMemberInfoVO> getPrivateChatGroupMemberInfo(@RequestParam("groupId") String groupId) {
        return CommonResponse.success(groupService.getGroupInfo(groupId));
    }


    /**
     * 医助私聊患者：创建或加入医助和患者的群，没有则创建，不在群里则加入，在群里则直接返回groupId
     *
     * @param groupDTO
     * @return
     */
    @PostMapping("/workOrder/joinAndGetDaMemberInfo")
    @ApiOperation(value = "创建或加入医助和患者的群聊，并返回群组信息", httpMethod = "POST")
    public CommonResponse<PatientDaGroupVO> joinAndGetDaMemberInfo(@RequestBody @Valid JoinGetDaGroupDTO groupDTO) {
        return groupService.joinAndGetDaMemberInfo(groupDTO);
    }

    /**
     * 医助私聊患者：创建或加入医助和患者的群，没有则创建，不在群里则加入，在群里则直接返回groupId
     *
     * @param groupDTO
     * @return
     */
    @PostMapping("/workOrder/joinAndGetDaMemberInfoNew")
    @ApiOperation(value = "创建或加入医助和患者的群聊，并返回群组信息", httpMethod = "POST")
    public CommonResponse<PatientDaGroupVO> joinAndGetDaMemberInfoNew(@RequestBody @Valid JoinGetDaGroupDTO groupDTO) {
        return groupService.joinAndGetDaMemberInfoNew(groupDTO);
    }

    /**
     * 添加群成员
     *
     * @param groupMemberDTO
     * @return
     */
    @PostMapping("/member/add")
    @ApiOperation(value = "添加群成员", httpMethod = "POST")
    public CommonResponse<Void> addGroupMember(@RequestBody @Valid GroupMemberDTO groupMemberDTO) {

        return groupService.addGroupMember(groupMemberDTO);
    }

    /**
     * 移除群成员
     *
     * @param groupId
     * @param userId
     * @return
     */
    @PostMapping("/member/remove")
    @ApiOperation(value = "移除群成员", httpMethod = "POST")
    @ApiImplicitParams(
            {@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "long", paramType = "body"),
                    @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<Void> removeGroupMember(@RequestParam("groupId") String groupId,
                                                  @RequestParam("userId") Long userId, @RequestParam("type") UserTypeEnum type) {

        return groupService.removeGroupMember(groupId, userId, type);
    }

    /**
     * 添加群禁言
     *
     * @param userId
     * @param groupId
     * @return
     */
    @PostMapping("/block/add-user")
    @ApiOperation(value = "添加群禁言", httpMethod = "POST")
    @ApiImplicitParams(
            {@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "long", paramType = "body"),
                    @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<Void> blockUserSendMsgToGroup(@RequestParam("userId") Long userId,
                                                        @RequestParam("groupId") String groupId) {

        // 暂时写死禁言患者
        return groupService.blockUserSendMsgToGroup(userId, UserTypeEnum.PATIENT, groupId, null);
    }

    /**
     * 解除群禁言
     *
     * @param userId
     * @param groupId
     * @return
     */
    @PostMapping("/block/remove-user")
    @ApiOperation(value = "解除群禁言", httpMethod = "POST")
    @ApiImplicitParams(
            {@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "long", paramType = "body"),
                    @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<Void> unblockUserSendMsgToGroup(@RequestParam("userId") Long userId,
                                                          @RequestParam("groupId") String groupId) {

        // 暂时写死禁言患者
        return groupService.unblockUserSendMsgToGroup(userId, UserTypeEnum.PATIENT, groupId);
    }

    /**
     * 批量解除群禁言
     *
     * @param dto
     * @return
     */
    @PostMapping("/block/batch-remove-user")
    @ApiOperation(value = "批量解除群禁言", httpMethod = "POST")
    public CommonResponse<List<BatchUnblockSendFailVO>> batchUnblockUserSendMsgToGroup(@RequestBody @Valid BatchUnblockSendDTO dto) {

        return groupService.batchUnblockUserSendMsgToGroup(dto);
    }

    /**
     * 获取医患群聊id
     *
     * @param owner
     * @param userId
     * @return
     */
    @GetMapping("/get-group-id")
    @ApiOperation(value = "根据群主和患者id查询群聊id", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "owner", value = "群主id", required = true, dataType = "long", paramType = "body"),
            @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<String> getGroupIdByOwnerAndPatientId(@RequestParam("owner") Long owner,
                                                                @RequestParam("userId") Long userId) {
        return groupService.getGroupIdByOwnerAndPatientId(owner, userId);
    }

    /**
     * 根据患者ucPatientId查询患者医助群聊id
     *
     * @param ucPatientId
     * @return
     */
    @GetMapping("/getPatientDaGroupId")
    @ApiOperation(value = "根据患者ucPatientId查询患者医助群聊id", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "ucPatientId", value = "患者ucPatientId", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<String> getPatientDaGroupId(@RequestParam("ucPatientId") Long ucPatientId) {
        return groupService.getPatientDaGroupId(ucPatientId);
    }

    /**
     * 批量获取医患群聊id
     *
     * @param ucIds
     * @return
     */
    @PostMapping("/batch/group-ids")
    @ApiOperation(value = "根据群主和患者id查询群聊id", httpMethod = "GET")
    public CommonResponse<List<GroupIdsVO>> batchGetGroupIds(@RequestBody List<BatchGroupIdsDTO> ucIds) {
        return groupService.batchGetGroupIds(ucIds);
    }

    /**
     * 医生开启健康管家 添加医生助理到群聊
     *
     * @param dto
     * @return
     */
    @PostMapping("/assistant/on")
    @ApiOperation(value = "医生开启医助", httpMethod = "POST")
    public CommonResponse<List<AssistantFailVO>> addAssistantOn(@RequestBody @Valid AssistantDTO dto) {

        return groupService.addAssistantOn(dto);
    }

    /**
     * 移除医患群、私聊群 BD
     *
     * @param doctorId
     * @param assistantId
     * @return
     */
    @PostMapping("/assistant/remove-from-group")
    @ApiOperation(value = "移除医患群 BD", httpMethod = "POST")
    @ApiImplicitParams(
            {@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "body"),
                    @ApiImplicitParam(name = "assistantId", value = "医助id", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<List<RemoveAssistantFailVO>> removeAssistantFromGroup(@RequestParam("doctorId") Long doctorId,
                                                                          @RequestParam("assistantId") Long assistantId) {

        CommonResponse<List<RemoveAssistantFailVO>>  commonResponse = groupService.removeAssistantOff(doctorId, assistantId);
        return commonResponse;
    }

    /**
     * 移除医患群 BD
     *
     * @param doctorId
     * @param assistantId
     * @return
     */
    @PostMapping("/assistant/remove-from-group-and-private-group")
    @ApiOperation(value = "移除医患群、私聊群 BD", httpMethod = "POST")
    @ApiImplicitParams(
            {@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "body"),
                    @ApiImplicitParam(name = "assistantId", value = "医助id", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<List<RemoveAssistantFailVO>> removeAssistantFromGroupAndPrivateGroup(@RequestParam("doctorId") Long doctorId,
                                                                          @RequestParam("assistantId") Long assistantId) {

        CommonResponse<List<RemoveAssistantFailVO>>  commonResponse = groupService.removeAssistantOff(doctorId, assistantId);
        groupService.removePrivateAssistantOff(doctorId, assistantId);
        return commonResponse;
    }


    /**
     * 医生换绑医生助理
     *
     * @param dto
     * @return
     */
    @PostMapping("/assistant/change")
    @ApiOperation(value = "医生换绑医助", httpMethod = "POST")
    @ApiImplicitParams(
            {@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "long", paramType = "body"),
                    @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<Void> changeAssistant(@RequestBody @Valid ChangeAssistantDTO dto) {
        log.error("changeAssistant ChangeAssistantDTO:{}",dto);

        return groupService.changeAssistant(dto);
    }


    /**
     * 根据groupId找patientId
     *
     * @return patientId
     */
    @GetMapping("/patient-id")
    @ApiOperation(value = "根据groupId查询patientId", httpMethod = "GET")
    public CommonResponse<Long> getPatientIdByGroupId(@RequestParam("groupId") String groupId) {
        return groupService.getPatientIdByGroupId(groupId);
    }

    /**
     * 获取群成员信息
     *
     * @param groupId
     * @return
     */
    @GetMapping("/members/info")
    @ApiOperation(value = "获取群成员包括群主的基本信息", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string",
            paramType = "query"), @ApiImplicitParam(name = "userId", value = "用户id", required = true,
            dataType = "long", paramType = "query")})
    public CommonResponse<GroupMemberVO> getGroupMembersInfo(@RequestParam("groupId") String groupId,
                                                             @RequestParam("userId") Long userId,
                                                             @RequestParam(value = "identityType", required = false) Integer identityType) {
        return groupService.getGroupMembersInfo(groupId, userId, identityType);
    }

    /**
     * 加入群组，并获取进入工单的群成员信息
     *
     * @param joinGroupDTO
     * @return
     */
    @PostMapping("/workOrder/joinAndGetMemberInfo")
    @ApiOperation(value = "加入群组，并获取进入工单的群成员信息", httpMethod = "GET")
    public CommonResponse<WorkOrderGroupInfoVO> joinAndGetMemberInfo(@RequestBody @Valid DaJoinGroupDTO joinGroupDTO) {
        return groupService.joinAndGetMemberInfo(joinGroupDTO);
    }

    /**
     * 退出群聊
     *
     * @param daGroupsChangeDTO
     * @return
     */
    @PostMapping("/workOrder/removeGroups")
    public CommonResponse<Void> removeGroups(@RequestBody @Valid DaGroupsChangeDTO daGroupsChangeDTO){
        return groupService.removeGroups(daGroupsChangeDTO);
    }

    /**
     * 加入群组
     *
     * @param daGroupsChangeDTO
     * @return
     */
    @PostMapping("/workOrder/joinGroups")
    @ApiOperation(value = "加入群组", httpMethod = "GET")
    public CommonResponse<Void> joinGroups(@RequestBody @Valid DaGroupsChangeDTO daGroupsChangeDTO) {
        return groupService.joinGroups(daGroupsChangeDTO);
    }

    /**
     * 获取医生团队群成员信息
     *
     * @param groupId
     * @return
     */
    @GetMapping("/members/doctorTeamInfo")
    @ApiOperation(value = "获取医生团队群成员信息", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string",
            paramType = "query"), @ApiImplicitParam(name = "userId", value = "用户id", required = true,
            dataType = "long", paramType = "query")})
    public CommonResponse<DoctorTeamMemberVO> getDoctorTeamGroupMembersInfo(@RequestParam("groupId") String groupId,
                                                                            @RequestParam("userId") Long userId,
                                                                            @RequestParam("identityType") Integer identityType) {
        return groupService.getDoctorTeamGroupMembersInfo(groupId, userId, identityType);
    }

    /**
     * 查询成员是否在群里
     *
     * @param groupId
     * @return
     */
    @GetMapping("/members/joinFlag")
    @ApiOperation(value = "查询成员是否在群里", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string",
            paramType = "query"), @ApiImplicitParam(name = "userId", value = "用户id", required = true,
            dataType = "long", paramType = "query")})
    public CommonResponse<Boolean> getGroupMemberJoin(@RequestParam("groupId") String groupId,
                                                      @RequestParam("userId") Long userId,
                                                      @RequestParam(value = "identityType", required = false) Integer identityType) {
        if (identityType == null) {
            identityType = GroupMemberContant.DOCTOR;
        }
        CommonResponse<Map<String, Object>> response = groupService.getJoinGroupTime(userId, groupId, identityType);
        return response.isSuccess() ? CommonResponse.success(true) : CommonResponse.success(false);
    }


     /*@PostMapping("/block/user_join")
    @ApiOperation(value = "加入群黑名单",httpMethod = "POST")
    public CommonResponse<Void> blockUserJoinGroup(Long userId, String groupId){

        return groupService.blockUserJoinGroup(userId, groupId);
    }

    @PostMapping("/unblock/user_join")
    @ApiOperation(value = "移出黑名单",httpMethod = "POST")
    public CommonResponse<Void> unblockUserJoinGroupAndReturnGroup(Long userId, String groupId){

        return groupService.unblockUserJoinGroupAndReturnGroup(userId, groupId);
    }*/

    /*****************************医生团队 begin*****************************/
    /**
     * 创建医生团队群
     *
     * @param groupOwnerDTO
     * @return {@link CommonResponse< GroupVO>}
     * @author lx
     * @date 2021/11/2 20:00
     */
    @PostMapping(value = "/create-group")
    CommonResponse<GroupVO> createGroup(@RequestBody @Valid GroupOwnerDTO groupOwnerDTO){
        return groupService.createGroup(groupOwnerDTO);
    }


    @PostMapping(value = "/update-group-name")
    CommonResponse<Void> updateGroupName(@RequestParam("teamName") String teamName, @RequestParam("groupId") String groupId){
        return groupService.updateGroupName(teamName, groupId);
    }

    /**
     * 申请加入群
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< JoinGroupApplyRecordVO>}
     * @author lx
     * @date 2021/11/2 17:00
     */
    @PostMapping(value = "/apply-join-group")
    CommonResponse<JoinGroupApplyRecordVO> applyJoinGroup(@RequestBody @Valid GroupOperateRecordDTO groupOperateRecordDTO){
        return groupService.applyJoinGroup(groupOperateRecordDTO);
    }

    /**
     * 批量处理医生加入医生团队群操作
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/simpleJoinDoctorTeam")
    public CommonResponse<String> simpleJoinDoctorTeam(@RequestBody @Valid SimpleJoinDoctorTeamDTO request) {
        return groupService.simpleJoinDoctorTeam(request);
    }

    /**
     * 处理入群申请
     *
     * @param noticeId 通知id
     * @param result 处理结果 2同意,3拒绝
     * @param noticeHeadUrl 处理人头像url
     * @return {@link CommonResponse< AgreeGroupMemberJoinVO>}
     * @author lx
     * @date 2021/11/2 16:54
     */
    @PostMapping(value = "/handle-apply-join-group")
    CommonResponse<AgreeGroupMemberJoinVO> handleApply(@RequestParam("noticeId") Integer noticeId,
                                                       @RequestParam("result") Integer result,
                                                       @RequestParam("noticeHeadUrl") String noticeHeadUrl){
        return groupService.handleApply(noticeId, result, noticeHeadUrl);
    }


    /**
     * 设置管理
     * @param groupAdminSetDTO
     * @return
     */
    @PostMapping(value = "/set-admin")
    CommonResponse setAdmin(@RequestBody GroupAdminSetDTO groupAdminSetDTO){
        return groupService.setAdmin(groupAdminSetDTO);
    }

    /**
     * 群成员主动退群
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/2 17:00
     */
    @PostMapping(value = "/exit-group")
    CommonResponse<Void> exitGroup(@RequestBody @Valid GroupOperateRecordDTO groupOperateRecordDTO){
        return groupService.exitGroup(groupOperateRecordDTO);
    }

    /**
     * 群主主动解散群
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/2 17:01
     */
    @PostMapping(value = "/dismiss-group")
    CommonResponse<Void> dismissGroup(@RequestBody @Valid GroupOperateRecordDTO groupOperateRecordDTO){
        return groupService.dismissGroup(groupOperateRecordDTO);
    }

    /**
     * 移除群成员
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/2 17:05
     */
    @PostMapping(value = "/remove-group-member")
    CommonResponse<Void> deleteGroupMember(@RequestBody @Valid GroupOperateRecordDTO groupOperateRecordDTO){
        return groupService.deleteGroupMember(groupOperateRecordDTO);
    }

    /**
     * 直接进群，不需要审批，兼容老版本客户端
     *
     * @param groupMemberDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/12 16:07
     */
    @PostMapping(value = "/join-group-without-agree")
    CommonResponse<Void> joinGroupWithoutAgree(@RequestBody @Valid GroupMemberDTO groupMemberDTO){
        return groupService.joinGroupWithoutAgree(groupMemberDTO);
    }
    /*****************************医生团队 end*****************************/

    /**
     * 根据医生ID获取所有医患群聊信息
     * @param doctorId
     * @return
     */
    @GetMapping("/get-group-by-doctor-id")
    @ApiOperation(value = "根据群主id查询所有群聊简易信息", httpMethod = "GET")
    @ApiImplicitParams(@ApiImplicitParam(name = "doctorId", value = "群主id,即医生用户中心id", required = true, dataType = "long", paramType = "body"))
    public CommonResponse<List<MassGroupInfoVO>> getMassGroupByOwnerId(@RequestParam("doctorId") Long doctorId) {
        List<MassGroupDTO> result = groupService.getMassGroupByOwnerId(doctorId);
        return CommonResponse.success(result.stream().map(x -> BeanUtil.toBean(x, MassGroupInfoVO.class)).collect(Collectors.toList()));
    }

    /**
     * 根据医生ID和患者ID集合获取所有医患群聊信息
     * @param massGroupInfoDTOList
     * @return
     */
    @GetMapping("/get-group-by-member-id")
    @ApiOperation(value = "根据群主id查询所有群聊简易信息", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "群主id,即医生用户中心id", required = true, dataType = "long", paramType = "body"),
            @ApiImplicitParam(name = "patientId", value = "患者用户中心id", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<List<MassGroupInfoVO>> getMassGroupByOwnerIdAndPatientIdList(@RequestBody List<MassGroupInfoDTO> massGroupInfoDTOList) {
        List<MassGroupDTO> result = groupService.getMassGroupByOwnerIdAndPatientIdList(massGroupInfoDTOList);
        return CommonResponse.success(result.stream().map(x -> BeanUtil.toBean(x, MassGroupInfoVO.class)).collect(Collectors.toList()));
    }

    /**
     * 获取所有群成员信息list
     * @param groupId
     * @return
     */
    @GetMapping("/getAllGroupMembers")
    @ApiOperation(value = "获取所有群成员信息list", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string", paramType = "query")})
    public CommonResponse<AllGroupMemberVO> getAllGroupMembers(@RequestParam("groupId") String groupId) {
        return groupService.getAllGroupMembers(groupId);
    }

    /**
     * 根据患者用户中心ID批量获取所有私聊信息
     * @param ucUserIds
     * @return
     */
    @PostMapping("/batch/get-private-by-ucUserId")
    @ApiOperation(value = "根据患者用户中心ID批量获取所有私聊信息", httpMethod = "POST")
    public CommonResponse<List<MassGroupInfoVO>> batchGetPrivateGroupByOwnerId(@RequestBody List<Long> ucUserIds) {
        List<MassGroupNewDTO> result = groupService.batchGetPrivateGroupByOwnerId(ucUserIds);
        return CommonResponse.success(result.stream().map(x -> BeanUtil.toBean(x, MassGroupInfoVO.class)).collect(Collectors.toList()));
    }

    @PostMapping("/get-private-by-ucPatientIdUcDoctorId")
    @ApiOperation(value = "根据用户中心ID获取私聊信息", httpMethod = "POST")
    CommonResponse<MassGroupInfoVO> getPrivateGroupByOwnerId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        MassGroupNewDTO result = groupService.getPrivateGroupByOwnerId(ucPatientId, ucDoctorId);
        return CommonResponse.success(BeanUtil.toBean(result, MassGroupInfoVO.class));
    }

    /**
     * 根据医生用户中心ID获取所有私聊信息
     * @param ucDoctorId
     * @return
     */
    @PostMapping("/batch/get-private-by-ucDoctorId")
    @ApiOperation(value = "根据医生用户中心ID获取所有私聊信息", httpMethod = "POST")
    public CommonResponse<List<MassGroupInfoVO>> batchGetPrivateGroupByBusinessId(@RequestParam("ucDoctorId") Long ucDoctorId) {
        List<MassGroupNewDTO> result = groupService.batchGetPrivateGroupByBusinessId(ucDoctorId);
        return CommonResponse.success(result.stream().map(x -> BeanUtil.toBean(x, MassGroupInfoVO.class)).collect(Collectors.toList()));
    }

    /**
     * 根据groupIdList找patient信息
     *
     * @return patientId
     */
    @PostMapping("/batch/group-ids-by-groups")
    @ApiOperation(value = "根据groupId查询patientId", httpMethod = "POST")
    public CommonResponse<List<GroupIdsVO>> getPatientInfoByGroupList(@RequestBody List<String> groupIdList) {
        return groupService.getPatientInfoByGroupList(groupIdList);
    }

    /**
     * 根据医患id获取群聊信息
     * @param ucUserIds
     * @return
     */
    @PostMapping("/get-group-by-ucUserIds")
    @ApiOperation(value = "根据医患用户中心id获取群聊信息", httpMethod = "POST")
    public CommonResponse<List<WorkOrderGroupInfoDTO>> getWorkOrderGroupInfoByUcUserIds(@RequestBody List<BatchQueryGroupDTO> ucUserIds) {
        return groupService.getWorkOrderGroupInfoByUcUserIds(ucUserIds);
    }

    /**
     * 获取患者群聊/私聊群id
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/getPatientGroupByUcUserId")
    @ApiOperation(value = "根据医患用户中心id获取群聊信息", httpMethod = "GET")
    public CommonResponse<PatientGroupChatIdDTO> getPatientGroupChatId(@RequestParam("ucPatientId") Long ucPatientId,
                                                                       @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId) {
        return groupService.getPatientGroupIdByUcPatientIdAndUcDoctorId(ucPatientId, ucDoctorId, null);
    }

    /**
     * 根据私聊群id获取医生用户中心id
     * @param groupId
     * @return
     */
    @GetMapping("/get-ucDoctorId-by-privateGroupId")
    @ApiOperation(value = "根据私聊群id获取医生用户中心id", httpMethod = "GET")
    public CommonResponse<Long> getUcDoctorIdByPrivateGroupId(@RequestParam("groupId") String groupId) {
        return groupService.getUcDoctorIdByPrivateGroupId(groupId);
    }

    /**
     * 根据群id获取群基本信息
     *
     * @param groupId 群id
     * @return <{@link GroupBaseInfoVO}>
     */
    @GetMapping("/common/get-base-info-by-id")
    GroupBaseInfoVO getGroupBaseInfoByGroupId(@RequestParam("groupId") String groupId){
        return groupService.getGroupBaseInfoByGroupId(groupId);
    }


    /**
     * 根据群主、群类型、groupBusinessId获取群信息
     *
     * @param owner           群主id
     * @param groupBusinessId 群业务id：医患群为ucPatientId、医生团队群为teamId、2患者和医助群聊为医生ucDoctorId、3患者的导诊群为-1
     * @param groupType       群类型：0医患群、1医生团队群、2患者和医助群聊、3患者的导诊群
     * @return {@link GroupBaseInfoVO}
     */
    @GetMapping("/common/get-base-info-by-business-info")
    GroupBaseInfoVO getGroupBaseInfoByBusinessInfo(@RequestParam("owner") Long owner,
                                                   @RequestParam("groupBusinessId") String groupBusinessId,
                                                   @RequestParam("groupType") Integer groupType){
        return groupService.getGroupBaseInfoByBusinessInfo(owner, groupBusinessId, groupType);
    }

    /**
     * 创建群
     *
     * @param commonCreateGroupDTO
     * @return {@link GroupVO}
     */
    @PostMapping("/common/create")
    GroupVO commonCreateGroup(@RequestBody @Valid CommonCreateGroupDTO commonCreateGroupDTO){
        return groupService.commonCreateGroup(commonCreateGroupDTO);
    }

    /**
     * 查询成员是否在群中
     *
     * @param ucUserId 用户id
     * @param userType 用户类型 {@link UserTypeEnum}
     * @param groupId  群id
     * @return {@link CommonResponse}<{@link Void}>
     */
    @GetMapping("/common/is-in-group")
    CommonResponse<Void> isInGroup(@RequestParam("ucUserId") Long ucUserId,
                                   @RequestParam("userType") Integer userType,
                                   @RequestParam("groupId") String groupId){
        return groupService.isInGroup(ucUserId, userType, groupId);
    }

    /**
     * 获取患者群聊/私聊群/导诊群id
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/getPatientGroupChatIdByUcIdAndGroupType")
    @ApiOperation(value = "获取患者群聊/私聊群/导诊群id", httpMethod = "GET")
    public CommonResponse<PatientGroupChatIdDTO> getPatientGroupChatIdByUcIdAndGroupType(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId,
                                                                                         @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                                                         @RequestParam(value = "groupType", required = false) Integer groupType) {
        return groupService.getPatientGroupIdByUcPatientIdAndUcDoctorId(ucPatientId, ucDoctorId, groupType);
    }

    /**
     * 强制将所有群成员T出群聊，并修改owner
     * 1、将所有群成员T出，并逻辑删除（环信也删除）
     * 2、owner加个负号确保无法搜查出来
     */
    @PostMapping("/member/force-remove")
    @ApiOperation(value = "强制将所有群成员T出群聊，并修改owner", httpMethod = "POST")
    public CommonResponse<Void> forceRemove(@RequestParam("groupId") String groupId) {
        return groupService.forceRemove(groupId);
    }



    /**
     * 获取患者所有类型群聊id
     * @param ucPatientIds
     * @return
     */
    @PostMapping("/getPatientGroupByUcPatientIds")
    @ApiOperation(value = "获取患者所有类型群聊id", httpMethod = "POST")
    public CommonResponse<List<GroupBaseInfoVO>> getPatientGroupByUcPatientIds(@RequestBody Set<Long> ucPatientIds) {
        return groupService.getPatientGroupByUcPatientIds(ucPatientIds);
    }


    /**
     * 更新群成员姓名
     * @param groupMemberDTOList
     * @return
     */
    @PostMapping("/common/updateUserName")
    @ApiOperation(value = "更新群成员姓名", httpMethod = "POST")
    public CommonResponse<Void> updateGroupMemberUserName(@RequestBody List<GroupMemberDTO> groupMemberDTOList) {
        return groupService.updateGroupMemberUserName(groupMemberDTOList);
    }

    @PostMapping("/joinAndGetDoctorDaGroup")
    @ApiOperation(value = "创建或加入医生私聊群", httpMethod = "POST")
    public CommonResponse<DoctorDaGroupVO> joinAndGetDoctorDaGroup(@RequestBody DoctorDaGroupDTO dto) {
        return groupService.joinAndGetDoctorDaGroup(dto);
    }


    @GetMapping("/getDoctorDaGroupId")
    @ApiOperation(value = "获取医生私聊群", httpMethod = "GET")
    public CommonResponse<String> getDoctorDaGroupId(@RequestParam("ucDoctorId") Long ucDoctorId) {
        return groupService.getDoctorDaGroupId(ucDoctorId);
    }

    @GetMapping("/getDoctorDaGroupInfo")
    @ApiOperation(value = "通过医生ucId获取医生私聊群信息", httpMethod = "GET")
    public CommonResponse<DoctorDaGroupVO> getDoctorDaGroupInfo(@RequestParam("ucDoctorId") Long ucDoctorId) {
        return groupService.getDoctorDaGroupInfoByUcDoctorId(ucDoctorId);
    }


    @PostMapping("/getDoctorDaGroupIdMap")
    @ApiOperation(value = "批量获取医生私聊群", httpMethod = "GET")
    public CommonResponse<Map<Long, String>> getBatchDoctorDaGroupId(@RequestBody List<Long> ucDoctorIds) {
        return groupService.getBatchDoctorDaGroupId(ucDoctorIds);
    }

    @PostMapping("/batchGetDoctorDaGroupId")
    @ApiOperation(value = "批量获取、加入医生私聊群，返回私聊群id", httpMethod = "POST")
    public CommonResponse<Map<Long, String>> batchGetDoctorDaGroupId(@RequestBody BatchDoctorDaGroupDTO dto) {
        return groupService.batchGetDoctorDaGroupId(dto);
    }


    @PostMapping("/batchGetPatientDaGroup")
    @ApiOperation(value = "批量获取、加入患者私聊群，返回私聊群id", httpMethod = "POST")
    public CommonResponse<List<SimpleGroupVO>> batchGetPatientDaGroup(@RequestBody @Valid List<PatientDaGroupDTO> dtoList) {
        return groupService.batchGetPatientDaGroup(dtoList);
    }

    @PostMapping(value = "/filterMemberInGroups")
    CommonResponse<FilterMemberInGroupsVO> filterMemberInGroups(@RequestBody @Valid FilterGroupMembersDTO filterGroupMembersDTO) {
        return groupService.filterMemberInGroups(filterGroupMembersDTO);
    }

    @PostMapping("/customizeGroupWithdrawal")
    public CommonResponse<Void> customizeGroupWithdrawal(@RequestBody CustomizeGroupWithdrawalDTO customizeGroupWithdrawalDTO) {
        return groupService.customizeGroupWithdrawal(customizeGroupWithdrawalDTO);
    }

    @PostMapping("/batch/queryWorkOrderGroupInfos")
    @ApiOperation(value = "根据医患用户中心id获取群聊信息", httpMethod = "POST")
    public CommonResponse<List<WorkOrderGroupInfoDTO>> batchQueryWorkOrderGroupInfos(@RequestBody List<BatchQueryGroupDTO> batchQueryGroupDTOS) {
        return groupService.batchQueryWorkOrderGroupInfos(batchQueryGroupDTOS);
    }

    @PostMapping("/createAIChatSummary")
    @ApiOperation(value = "生成导诊结果沟通小结", httpMethod = "POST")
    public CommonResponse<String> createAIChatSummary(@RequestBody CreateChatSummaryVO createDTO) {
        createDTO.setType(ObjectUtil.isNull(createDTO.getType()) ? ChatSummaryTypeEnum.GUIDE_RESULT_TYPE.getCode() : createDTO.getType());
        // 满足任意一个智能助手类型
        boolean isIntelligentAssistantType = CollUtil.containsAny(
                CollUtil.newArrayList(
                        ChatSummaryTypeEnum.PRESCRIPTION_WAIT_BUY.getCode(),
                        ChatSummaryTypeEnum.CHAT_FOLLOWUP_TASK.getCode(),
                        ChatSummaryTypeEnum.CHAT_FOLLOWUP_REMIND.getCode(),
                        ChatSummaryTypeEnum.CHAT_PATIENT_PRIVATE.getCode(),
                        ChatSummaryTypeEnum.CHAT_FOLLOWUP_DATE_DISAGREE.getCode(),
                        ChatSummaryTypeEnum.CHAT_SUPPLEMENT_MEDICAL.getCode()
                ),
                Collections.singleton(createDTO.getType())
        );

        int identityType = isIntelligentAssistantType
                ? AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getValue()
                : AccountTypeEnum.SYSTEM.getValue();
        createDTO.setCreateByIdentityType(identityType);
        createDTO.setChangeByIdentityType(identityType);
        createDTO.setCreateBy(0L);
        createDTO.setChangeBy(0L);
        return CommonResponse.success(chatSummaryService.createChatSummary(createDTO));
    }

    @GetMapping("/getGroupMembers")
    @ApiOperation(value = "获取群成员信息", httpMethod = "GET")
    public CommonResponse<GroupMemberVO> getGroupMembersByGroup(@RequestParam("groupId") String groupId) {
        return groupService.getGroupMembersByGroup(groupId);
    }

    /**
     * 获取最近三月的导诊群信息(数据修复使用)
     *
     * @return
     */
    @GetMapping("/getLatestGuideGroupList")
    public CommonResponse<Map<Long, String>> getLatestGuideGroupList() {
        return CommonResponse.success(groupService.getLatestGuideGroupList());
    }


    @PostMapping("/batchGroupIdsByUcDoctorIdAndUcPatientId")
    @ApiOperation(value = "批量获取医患下三方群和私聊群", httpMethod = "POST")
    public CommonResponse<List<PatientDoctorGroupIdDTO>> batchGroupIds(@RequestBody List<BatchGroupIdsDTO> queryGroupDTOS) {
        return groupService.batchGroupIds(queryGroupDTOS);
    }

    @PostMapping("/chatSummary/updateWorkOrderIds")
    @ApiOperation(value = "修改小结工单id", httpMethod = "POST")
    public CommonResponse<Void> updateChatSummaryWorkOrderIds(@RequestBody ChatSummaryUpdateVO chatSummaryUpdateVO) {
        chatSummaryService.updateWorkOrderIds(chatSummaryUpdateVO);
        return CommonResponse.success();
    }
}
