package com.drstrong.health.im.service;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.dto.MassGroupDTO;
import com.drstrong.health.im.domain.dto.MassGroupNewDTO;
import com.drstrong.health.im.domain.vo.WaitForReplyInfoVO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.domain.vo.GroupInfoVO;
import com.drstrong.health.imapi.domain.vo.PrivateGroupMemberInfoVO;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @description: 群组service
 * @author: xushaohua
 * @date: 2021-8-5
 */
public interface IGroupService {

    /**
     * 创建公共群聊
     * @param createGroupDTO
     * @return
     */
    CommonResponse<CreateGroupVO> createPublicGroup(CreateGroupDTO createGroupDTO);

    /**
     * 私聊群指 患者+BD+医助理 三方群聊
     * 此接口 提供 患者端，销售端，医助端 发起群聊
     * @param createGroupDTO
     * @return
     */
    CommonResponse<CreatPrivateGroupVO> createPrivateGroup(CreatePrivateGroupDTO createGroupDTO);

    /**
     * 通过患者ID（群主ID）+医生ID（groupBusinessId）获取群组ID
     */
    CommonResponse<PrivateGroupVO> getPrivateGroup(Long patientId,Long doctorId);

    /**
     * 创建或加入医助和患者的群 ： 没有则创建，不在群里则加入，在群里则直接返回groupId
     *
     * @param groupDTO
     * @return
     */
    CommonResponse<PatientDaGroupVO> joinAndGetDaMemberInfo(JoinGetDaGroupDTO groupDTO);

    /**
     * 创建或加入医助和患者的群 ： 没有则创建，不在群里则加入，在群里则直接返回groupId
     *
     * @param groupDTO
     * @return
     */
    CommonResponse<PatientDaGroupVO> joinAndGetDaMemberInfoNew(JoinGetDaGroupDTO groupDTO);

    /**
     * 获取进入工单的群成员信息
     *
     * @param joinGroupDTO
     * @return
     */
    CommonResponse<WorkOrderGroupInfoVO> joinAndGetMemberInfo(DaJoinGroupDTO joinGroupDTO);

    /**
     * 加入群组
     *
     * @param daGroupsChangeDTO
     * @return
     */
    CommonResponse<Void> joinGroups(DaGroupsChangeDTO daGroupsChangeDTO);

    /**
     * 创建公共群聊
     * @param createGroupDTO
     * @return
     */
    CommonResponse<CreateGroupVO> initCreateGroup(CreateGroupDTO createGroupDTO);

    /**
     * 注销群  初始化用
     * @param groupId
     * @return
     */
    CommonResponse initDestroyGroup(String groupId);

    /**
     * 注销群
     * @param groupId
     * @return
     */
    CommonResponse destroyGroup(String groupId);

    /**
     * 添加群成员
     * @param groupMemberDTO
     * @return
     */
    CommonResponse<Void> addGroupMember(GroupMemberDTO groupMemberDTO);

    /**
     * 移除群成员
     * @param groupId
     * @param userId
     * @param type
     * @return
     */
    CommonResponse<Void> removeGroupMember(String groupId, Long userId, UserTypeEnum type);

    /**
     * 添加群禁言
     * @param userId 被禁言的用户的用户名
     * @param groupId
     * @param duration  禁言多长时间，为null则永久禁言
     * @return 成功或错误
     */
    CommonResponse initBlockUserSendMsgToGroup(Long userId, UserTypeEnum type, String groupId, Duration duration);

    /**
     * 添加群禁言
     * @param userId 被禁言的用户的用户名
     * @param groupId
     * @param duration  禁言多长时间，为null则永久禁言
     * @return 成功或错误
     */
    CommonResponse blockUserSendMsgToGroup(Long userId, UserTypeEnum type, String groupId, Duration duration);

    /**
     * 解除群禁言
     * @param userId 被禁言的用户的用户名
     * @param groupId
     * @return 成功或错误
     */
    CommonResponse unblockUserSendMsgToGroup(Long userId, UserTypeEnum type, String groupId);

    /**
     * 阻止进群 即API中的加入黑名单
     * 1 只能将在群聊的成员加入黑名单
     * 2 加入黑名单时移除群聊并加入list中
     * 3 移除黑名单后并不会重新加入群聊 如需重新加入 需要再调加入群聊接口
     * @param userId 被阻止的用户的用户名
     * @param groupId  群id
     * @return 成功或错误
     */
    CommonResponse blockUserJoinGroup(Long userId, UserTypeEnum type, String groupId);

    /**
     * 解除阻止进群  移出黑名单 并加回群聊
     * @param userId 被阻止的用户的用户名
     * @param groupId  群id
     * @return 成功或错误
     */
    CommonResponse unblockUserJoinGroupAndReturnGroup(Long userId, String groupId, UserTypeEnum type);

    /**
     * 查询用户加入群聊时间  仅适用于医生创建的群组 （患者或者医助创建的请勿调用该接口）
     * @param userId
     * @param groupId
     * @param identityType
     * @return
     */
    CommonResponse<Map<String, Object>> getJoinGroupTime(Long userId, String groupId, Integer identityType);

    /**
     * 查询用户加入群聊时间,兼容 BD 管理层查询的逻辑
     *
     * @author liuqiuyi
     * @date 2025/9/18 15:17
     */
    CommonResponse<Map<String, Object>> getJoinGroupTimeWithBdManagement(Long userId, String groupId, Integer identityType);

    /**
     * 查询groupId
     * @param owner
     * @param userId
     * @return
     */
    CommonResponse<String> getGroupIdByOwnerAndPatientId(Long owner, Long userId);


    /**
     * 查询groupId
     *
     * @param owner
     * @return
     */
    CommonResponse<String> getPatientToPlatformGroupIdByOwner(Long owner);

    /**
     * 根据医生ID查询所属所有群聊
     * @param owner
     * @return
     */
    List<MassGroupDTO> getMassGroupByOwnerId(Long owner);

    /**
     * 医生开启医助 将医助添加到医生的所有群聊
     * @param dto
     * @return
     */
    CommonResponse<List<AssistantFailVO>> addAssistantOn(AssistantDTO dto);

    /**
     * 异常情况有2种  ①同一个人有多条记录  ②是有多个有效医生助理
     * 第一个问题需要解决
     * 第二个问题：无法解决 不能随便改值  需要和环信同步
     * @param groups
     * @return
     */
    void checkAndRepair(List<ImGroup> groups);

    /**
     * 医生关闭医助 将医助移出医生的所有群聊
     * @param doctorId
     * @param assistantId
     * @return
     */
    CommonResponse<List<RemoveAssistantFailVO>> removeAssistantOff(Long doctorId, Long assistantId);

    CommonResponse<Set<String>> removePrivateAssistantOff(Long doctorId, Long assistantId);

    /**
     * 医生换绑医助
     * @param dto
     * @return
     */
    CommonResponse<Void> changeAssistant(ChangeAssistantDTO dto);

    /**
     * 批量解除禁言
     * @param dto
     * @return
     */
    CommonResponse<List<BatchUnblockSendFailVO>> batchUnblockUserSendMsgToGroup(BatchUnblockSendDTO dto);

    /**
     * 上传会话快照记录
     *
     * @param groupInfoDTO
     * @param userId
     * @return
     */
    CommonResponse<String> uploadSessionSnapshot(SessionSnapshotsDTO groupInfoDTO, Long userId);

    /**
     * 批量获取群组及成员基本信息
     * @param groupIds
     * @param dto
     * @param userId
     * @return
     */
    CommonResponse<List<GroupInfoVO>> getGroupInfos(List<String> groupIds, GroupInfoDTO dto, Long userId);

    /**
     * 批量获取群组及成员基本信息  医生和销售端用 不返回最新一条消息
     * @param groupInfoDTO
     * @param userId
     * @return
     */
    CommonResponse<List<GroupInfoVO>> getGroupInfosNew(GroupInfoDTO groupInfoDTO, Long userId);

    /**
     * 查询参与的群聊列表
     * @return
     * @param userId
     */
    CommonResponse<List<String>> getGroupList(Long userId, UserTypeEnum type);

    /**
     * 获取群成员基本信息
     * @param groupId
     * @param userId
     * @param identityType
     * @return
     */
    CommonResponse<GroupMemberVO> getGroupMembersInfo(String groupId, Long userId, Integer identityType);

    /**
     * 根据群聊id找patientId
     * @param groupId
     * @return
     */
    CommonResponse<Long> getPatientIdByGroupId(String groupId);

    /**
     * 根据患者ucPatientId查询患者医助群聊id
     *
     * @param ucPatientId
     * @return
     */
    CommonResponse<String> getPatientDaGroupId(Long ucPatientId);

    /**
     * 批量获取群聊id
     * @param ucIds
     * @return
     */
    CommonResponse<List<GroupIdsVO>> batchGetGroupIds(List<BatchGroupIdsDTO> ucIds);

    /*****************************医生团队 begin*****************************/

    /**
     * 获取医生团队群成员信息
     *
     * @param groupId
     * @param userId
     * @param identityType
     * @return
     */
    CommonResponse<DoctorTeamMemberVO> getDoctorTeamGroupMembersInfo(String groupId, Long userId, Integer identityType);

    /**
     * 创建医生团队群
     *
     * @param groupOwnerDTO
     * @return {@link CommonResponse< GroupVO>}
     * @author lx
     * @date 2021/11/2 20:00
     */
    CommonResponse<GroupVO> createGroup(GroupOwnerDTO groupOwnerDTO);

    /**
     * 更新群名
     * @param teamName
     * @param groupId
     * @return
     */
    CommonResponse<Void> updateGroupName(String teamName, String groupId);
    /**
     * 申请加入群
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< JoinGroupApplyRecordVO>}
     * @author lx
     * @date 2021/11/2 17:00
     */
    CommonResponse<JoinGroupApplyRecordVO> applyJoinGroup(GroupOperateRecordDTO groupOperateRecordDTO);

    /**
     * 批量处理医生加入医生团队群操作
     */
    CommonResponse<String> simpleJoinDoctorTeam(SimpleJoinDoctorTeamDTO request);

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
    CommonResponse<AgreeGroupMemberJoinVO> handleApply(Integer noticeId, Integer result, String noticeHeadUrl);


    /**
     * 设置管理
     * @param groupAdminSetDTO
     * @return
     */
    CommonResponse setAdmin(GroupAdminSetDTO groupAdminSetDTO);
    /**
     * 群成员主动退群
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/2 17:00
     */
    CommonResponse<Void> exitGroup(GroupOperateRecordDTO groupOperateRecordDTO);
    /**
     * 群主主动解散群
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/2 17:01
     */
    CommonResponse<Void> dismissGroup(GroupOperateRecordDTO groupOperateRecordDTO);
    /**
     * 移除群成员
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/2 17:05
     */
    CommonResponse<Void> deleteGroupMember(GroupOperateRecordDTO groupOperateRecordDTO);

    /**
     * 直接进群，不需要审批，兼容老版本客户端
     *
     * @param groupMemberDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/12 16:07
     */
    CommonResponse<Void> joinGroupWithoutAgree(GroupMemberDTO groupMemberDTO);
    /*****************************医生团队 end*****************************/

    List<MassGroupDTO> getMassGroupByOwnerIdAndPatientIdList(List<MassGroupInfoDTO> massGroupInfoDTOList);

    /**
     * 获取群成员信息
     *
     * @param groupId
     * @return
     */
    CommonResponse<GroupMemberVO> getGroupMembers(String groupId);

    CommonResponse<GroupMemberVO> getGroupMembersByGroup(String groupId);


    /**
     * 获取群成员信息
     *
     * @param groupId
     * @return
     */
    CommonResponse<PrivateChatGroupInfoVO> getPrivateChatGroupInfo(String groupId, Long patientId);

    /**
     * 真.根据groupId获取私聊群信息
     *
     * @param groupId 组id
     * @return {@link CommonResponse}<{@link PrivateChatGroupInfoVO}>
     */
    CommonResponse<PrivateChatGroupInfoVO> getPrivateGroupByGroupIdReal(String groupId);


    /**
     * 定时任务清除私聊群BD
     * @return
     */
    Integer privateGroupRemoveJob(Long param);

    PrivateGroupMemberInfoVO getGroupInfo(String groupId);

    CommonResponse<GroupInfoVO> getChatGroupType(String groupId);

    CommonResponse<AllGroupMemberVO> getAllGroupMembers(String groupId);

    List<MassGroupNewDTO> batchGetPrivateGroupByOwnerId(List<Long> ucUserIds);

    List<MassGroupNewDTO> batchGetPrivateGroupByBusinessId(Long ucDoctorId);

    CommonResponse<List<GroupIdsVO>> getPatientInfoByGroupList(List<String> groupIdList);

    MassGroupNewDTO getPrivateGroupByOwnerId(Long ucPatientId, Long ucDoctorId);

    /**
     * 医患用户中心id获取群聊信息
     * @param ucUserIds
     * @return
     */
    CommonResponse<List<WorkOrderGroupInfoDTO>> getWorkOrderGroupInfoByUcUserIds(List<BatchQueryGroupDTO> queryGroupDTOS);

    /**
     * 获取患者群聊/私聊群id
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    CommonResponse<PatientGroupChatIdDTO> getPatientGroupIdByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId, Integer groupType);

    CommonResponse<Long> getUcDoctorIdByPrivateGroupId(String groupId);

    GroupBaseInfoVO getGroupBaseInfoByGroupId(String groupId);

    /**
     * 根据群主、群类型、groupBusinessId获取群信息
     *
     * @param owner           群主id
     * @param groupBusinessId 群业务id：医患群为ucPatientId、医生团队群为teamId、2患者和医助群聊为医生ucDoctorId、3患者的导诊群为-1
     * @param groupType       群类型：0医患群、1医生团队群、2患者和医助群聊、3患者的导诊群
     * @return {@link GroupBaseInfoVO}
     */
    GroupBaseInfoVO getGroupBaseInfoByBusinessInfo(Long owner, String groupBusinessId, Integer groupType);

    /**
     * 查询成员是否在群中
     *
     * @param ucUserId 用户id
     * @param userType 用户类型 {@link UserTypeEnum}
     * @param groupId  群id
     * @return {@link CommonResponse}<{@link Void}>
     */
    CommonResponse<Void> isInGroup(Long ucUserId, Integer userType, String groupId);

    CommonResponse<List<GroupInfoVO>> getGroupInfosNewForDoctor(GroupInfoDTO groupInfoDTO, Long userId, Integer role);

    GroupVO commonCreateGroup(CommonCreateGroupDTO commonCreateGroupDTO);

    /**
     * 通过患者用户中心id获取所有群聊信息
     * @param ucPatientIds
     * @return
     */
    CommonResponse<List<GroupBaseInfoVO>> getPatientGroupByUcPatientIds(Set<Long> ucPatientIds);

    CommonResponse<Void> forceRemove(@RequestParam("groupId") String groupId);


    /**
     * 修改群成员姓名
     * @param groupMemberDTOList
     * @return
     */
    CommonResponse<Void> updateGroupMemberUserName(List<GroupMemberDTO> groupMemberDTOList);

    /**
     * 加入医生-医助私聊群
     * @param dto
     * @return
     */
    CommonResponse<DoctorDaGroupVO> joinAndGetDoctorDaGroup(DoctorDaGroupDTO dto);

    /**
     * 获取医生私聊群Id
     * @param ucDoctorId
     * @return
     */
    CommonResponse<String> getDoctorDaGroupId(Long ucDoctorId);

    /**
     * 通过医生UCID获取医生私聊群信息
     * @param ucDoctorId
     * @return
     */
    CommonResponse<DoctorDaGroupVO> getDoctorDaGroupInfoByUcDoctorId(Long ucDoctorId);

    /**
     * 批量获取医生私聊群Id
     * @param ucDoctorIds
     * @return
     */
    CommonResponse<Map<Long, String>> getBatchDoctorDaGroupId(List<Long> ucDoctorIds);


    /**
     * 批量获取、加入医生私聊群，返回私聊群id
     *
     * @param dto
     * @return
     */
    CommonResponse<Map<Long, String>> batchGetDoctorDaGroupId(BatchDoctorDaGroupDTO dto);

    /**
     * 批量加入/获取患者私聊群
     * @param dtoList
     * @return
     */
    CommonResponse<List<SimpleGroupVO>> batchGetPatientDaGroup( List<PatientDaGroupDTO> dtoList);


    String getGroupId(String groupId);

    CommonResponse<FilterMemberInGroupsVO> filterMemberInGroups(FilterGroupMembersDTO filterGroupMembersDTO);

    CommonResponse<Void> removeGroups(DaGroupsChangeDTO daGroupsChangeDTO);

    CommonResponse<Void> customizeGroupWithdrawal(CustomizeGroupWithdrawalDTO customizeGroupWithdrawalDTO);

    CommonResponse<List<WorkOrderGroupInfoDTO>> batchQueryWorkOrderGroupInfos(List<BatchQueryGroupDTO> queryGroupDTOS);

    Map<Long,String> getLatestGuideGroupList();

    CommonResponse<List<GroupVO>> getGroupIdsByDoctorAndPatientIds(Long ucDoctorId, Long ucPatientId);

    CommonResponse<List<PatientDoctorGroupIdDTO>> batchGroupIds(List<BatchGroupIdsDTO> queryGroupDTOS);

    CommonResponse<List<WaitForReplyInfoVO>> getWaitForReplyList(GroupInfoDTO groupInfoDTO, Long userId);
}
