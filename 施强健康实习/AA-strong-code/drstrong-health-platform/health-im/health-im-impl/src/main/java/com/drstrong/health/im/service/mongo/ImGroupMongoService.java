package com.drstrong.health.im.service.mongo;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.dto.MassGroupDTO;
import com.drstrong.health.im.domain.dto.MassGroupNewDTO;
import com.drstrong.health.im.domain.mongo.GroupMember;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.imapi.domain.dto.*;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @description: 所有mongo相关操作
 * @author: xushaohua
 * @date: 2021-8-16
 */
public interface ImGroupMongoService {

    /**
     * 获取群组基本信息
     * @param groupId
     * @return
     */
    ImGroup getGroupInfo(String groupId);

    /**
     * 查询群成员基本信息 包含群主
     * @param groupId
     * @return
     */
    List<GroupMember> getGroupMembersInfo(String groupId);

    /**
     * 查询是否已创建该群组，并返回该群组id
     * @param owner
     * @param patientUserId
     * @return
     */
    String getGroupIdByOwnerAndPatient(Long owner, Long patientUserId);



    /**
     * 根据 群主ID 业务ID 群聊类型 查询 group
     */
    ImGroup getGroupByOwnerAndBusinessIdAndType(Long owner, String groupBusinessId , int type);

    /**
     * 保存群聊基本信息
     * @param imGroup
     * @return
     */
    void saveGroupInfo(ImGroup imGroup);

    /**
     * 添加群成员
     * @param dto
     * @param imGroup
     */
    void addGroupMember(GroupMemberDTO dto, ImGroup imGroup);

    /**
     * 更新群名
     * @param info
     */
    void updateTeamName(ImGroup info);

    /**
     * 移除群成员
     *
     * @param groupId
     * @param userId
     * @param userType
     * @return
     */
    void removeGroupMember(String groupId, Long userId, Integer userType);

    void batchRemoveGroupMember(String groupId, List<Long> userIdList, Integer userType);

    /**
     * 更新禁言状态为禁言 或者解除禁言
     * @param groupId
     * @param userId
     * @param blockSendFlag
     */
    void updateBlockSendFlag(String groupId, Long userId, boolean blockSendFlag);

    /**
     * 更新禁言状态为禁言 或者解除禁言
     * @param groupId
     * @param userId
     * @param blockSendFlag
     */
    void initUpdateBlockSendFlag(String groupId, Long userId, boolean blockSendFlag);

    /**
     * 更新黑名单状态
     * @param groupId
     * @param userId
     * @param blockJoinFlag
     */
    void updateBlockJoinFlag(String groupId, Long userId, boolean blockJoinFlag);

    /**
     * 校验前置条件
     * @param groupId
     * @param userId
     * @param userType 1 医生 0 患者 6 医助
     * @return
     */
    CommonResponse<ImGroup> checkAddGroupMember(String groupId, Long userId, Integer userType);

    /**
     * 查询群主所有加入的群
     * @param owner
     * @return
     */
    List<ImGroup> getAllOwnerGroups(Long owner);

    /**
     * 通过businessId+groupType+BD 查询 私聊群
     *
     * @param businessId
     * @param assistantId
     * @return
     */
    List<ImGroup> getGroupsByBusinessIdAndBDid(Long businessId,Integer groupType,Long assistantId);


    /**
     * 查询群主所有加入的群组ids
     * @param owner
     * @return
     */
    Set<String> getAllOwnerGroupIds(Long owner);

    /**
     * 查询群聊id
     * @param owner
     * @param userId
     * @return
     */
    String getGroupId(Long owner, Long userId);


    /**
     * 查询最新导诊断群聊id
     * @param owner
     */
    String getPatientToPlatformGroupId(Long owner);

    /**
     * 查询owner所有的群组
     * @param owner
     * @return
     */
    List<MassGroupDTO> getMassGroupByOwnerId(Long owner);

    List<MassGroupDTO> getMassGroupByOwnerIdAndPatientIdList(List<MassGroupInfoDTO> massGroupInfoDTOList);

    /**
     * 删除医助
     * @param groupIds
     * @param assistantId
     */
    void removeAssistantOff(Set<String> groupIds, Long assistantId);

    /**
     * 逻辑新增医助 更新在群组状态为未删除
     * @param updateGroupIds
     * @param assistantId
     */
    void updateAssistantsStatusDelete(List<String> updateGroupIds, Long assistantId);

    /**
     * 新增医生助理及其信息到群组
     * @param addGroupIds
     * @param groupMember
     */
    void addAssistantsOn(List<String> addGroupIds, GroupMember groupMember);

    /**
     * 批量查询群组信息
     * @param groupIds
     * @param groupType
     * @return
     */
    List<ImGroup> getGroupInfos(List<String> groupIds, Integer groupType);

    /**
     * 根据群聊id查询患者id
     * @param groupId
     * @return
     */
    String getPatientIdByGroupId(String groupId);

    /**
     * 更新groupId
     * @param newGroupId
     * @param tempGroupId
     */
    void updateGroup(String newGroupId, String tempGroupId);

    /**
     * 删除群组
     * @param tempGroupId
     */
    void removeGroup(String tempGroupId);

    /**
     * 更新用户姓名
     * @param user
     */
    void updateEmUser(EmUserDTO user);


    /**
     * 根据群主和群组类型
     *
     * @param owner 群主id
     * @param groupType 群类型
     * @return {@link ImGroup}
     * @author lx
     * @date 2021/11/2 20:32
     */
    ImGroup getGroupByOwnerAndGroupType(Long owner, Integer groupType);

    /**
     * 根据groupId获取群信息
     *
     * @param groupId 群id
     * @return {@link ImGroup}
     * @author lx
     * @date 2021/11/2 20:32
     */
    ImGroup getGroupByGroupId(String groupId);

    /**
     * 根据groupIdList获取群信息
     *
     * @param groupIdList 群id list
     * @return {@link ImGroup}
     * @author lx
     * @date 2021/11/2 20:32
     */
    List<ImGroup> getGroupByGroupIdList(Collection<String> groupIdList);

    /**
     * 逻辑删除群聊
     *
     * @param groupId
     * @author lx
     * @date 2021/11/3 16:59
     */
    boolean logicDeleteGroup(String groupId);


    /**
     * 设置管理员
     * @param groupId
     * @param eventType
     * @param adminUcId
     */
    void setAdminByGroupId(String groupId, Integer eventType, Long adminUcId);

    /**
     * 获取群中的管理员和群主
     *
     * @param groupId
     * @return {@link List< GroupMember>}
     * @author lx
     * @date 2021/11/4 20:07
     */
    List<GroupMember> getOwnerAndAdminByGroupId(String groupId);


    /**
     * 根据groupId获取群信息，忽略逻辑删除逻辑
     *
     * @param groupId 群id
     * @return {@link ImGroup}
     * @author lx
     * @date 2021/11/2 20:32
     */
    ImGroup getGroupByGroupIdIgnoreLogicDelete(String groupId);

    /**
     * 查下群成员是否在群里
     * @param groupId
     * @param userId
     * @param identityType
     * @return
     */
    boolean getMemberJoinFlag(String groupId, Long userId, Integer identityType);

    /**
     * 更新群成员列表
     * @param groupId
     * @param newMembers
     */
    void updateGroupMembers(String groupId, List<GroupMember> newMembers);


    /**
     * 判断是否加入相同的群
     *
     * @param ucPatientId 患者用户中心id
     * @param otherId 医生用户中心id或销售用户中心id
     * @param userType 用户类型，医生or销售
     * @return {@link boolean}
     * @author lx
     * @date 2021/12/10 9:32
     */
    boolean isJoinSameDoctorPatientGroup(Long ucPatientId, Long otherId, Integer userType);

    /**
     * 获取患者医助群信息
     * @param patientId
     * @return
     */
    ImGroup getPatientDaGroupInfo(Long patientId);


    /**
     * 获取私聊群信息by groupId
     * @param owner
     * @param groupId
     * @return
     */
    ImGroup getPrivateGroupByGroupId(Long owner, String groupId);

    /**
     * 真.根据groupId获取私聊群信息
     *
     * @param groupId 组id
     * @return {@link ImGroup}
     */
    ImGroup getPrivateGroupByGroupIdReal(String groupId);

    /**
     * 根据群类型查询
     * @param groupType
     * @return
     */
    List<ImGroup> getGroupByTypeAndCreateTime(Integer groupType, Date createTime);


    /**
     * 处理历史数据，更新groupBusinessId
     * @param groupId
     * @param groupBusinessId
     */
    boolean updatePrivateGroupBusinessId(String groupId, String groupBusinessId, String groupName, String description);


    /**
     * 获取所有历史私聊群
     * @param
     * @return
     */
    List<ImGroup> getAllHistoryPrivateGroup();

    /**
     * 获取所有私聊群
     * @param
     * @return
     */
    List<ImGroup> getAllPrivateGroup();

    /**
     * 批量获取私聊群
     * @param ucUserIds
     * @return
     */
    List<MassGroupNewDTO> batchGetPrivateGroupByOwnerId(List<Long> ucUserIds);

    List<MassGroupNewDTO> batchGetPatientGuideByOwnerId(List<Long> ucUserIds);

    List<MassGroupNewDTO> batchGetPrivateGroupByBusinessId(Long ucDoctorId);

    List<MassGroupNewDTO> getPrivateGroupByOwnerId(Long ucPatientId, Long ucDoctorId);

    List<ImGroup> getGroupInfoByUcUserIds(BatchQueryGroupDTO queryGroupDTO);

    ImGroup getUcDoctorIdByPrivateGroupId(String groupId);

    List<ImGroup> getPrivateGroupDirtyData();

    boolean updateGroupBusinessIdByGroupId(String groupId, String groupBusinessId);

    /**
     * 逻辑删除群聊
     *
     * @param groupId
     * @author
     * @date
     */
    boolean logicDeletePrivateGroup(String groupId, Long owner, String groupBusinessId);


    /**
     * 更新 owner
     * @param newOwner 新的Owner
     */
    void updateOwner(String groupId,Long newOwner);

    /**
     * 更新 groupId
     * @param newGroupId 新的groupId
     */
    void updateGroupId(String groupId,String newGroupId);
    /**
     * 根据患者用户中心id查询所有群聊
     * @param ucPatientIds
     * @return
     */
    List<ImGroup> getPatientGroupByUcPatientIds(Set<Long> ucPatientIds);


    /**
     * groupId
     * @param groupId
     * @param ucUserId
     * @param userName
     * @param identityType
     */
    void updateGroupMemberName(String groupId, Long ucUserId, String userName, Integer identityType);

    /**
     * 批量查询医生私聊群
     *
     * @param ownerIds
     * @return
     */
    List<ImGroup> batchGetDoctorDaGroup(List<Long> ownerIds);

    /**
     * 批量查询群聊
     *
     * @param queryGroups
     * @return
     */
    List<ImGroup> batchQueryGroup(List<BatchQueryGroupDTO> queryGroups);


    String getGroupId(String groupId);

    /**
     * 根据groupIdList获取群信息
     *
     * @param groupIds 群id list
     * @return {@link ImGroup}
     */
    List<ImGroup> getGroupByGroupIds(Collection<String> groupIds);

    /**
     * 根据groupIdList获取群信息
     * 只查基本信息
     *
     * @param groupIds 群id list
     * @return {@link ImGroup}
     */
    List<ImGroup> getSimpleGroupInfos(Collection<String> groupIds);

    List<ImGroup> getGroupByBatchQueryGroupDTOs(List<BatchQueryGroupDTO> queryGroupDTOS);

    List<ImGroup> getLatestGuideGroupList();

}
