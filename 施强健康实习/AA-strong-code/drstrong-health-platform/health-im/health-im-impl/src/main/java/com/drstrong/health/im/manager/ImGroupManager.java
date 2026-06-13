package com.drstrong.health.im.manager;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.domain.dto.CreateGroupDTO;
import com.drstrong.health.imapi.domain.vo.CreateGroupVO;

import java.time.Duration;
import java.util.List;

/**
 * @author xushaohua
 * @desc 群组管理Manager
 * @date 2021-8-5
 */
public interface ImGroupManager {

    /**
     * 创建公共群聊 批量初始化用
     *
     * @param createGroupDTO
     * @return
     */
    CommonResponse<CreateGroupVO> initCreatePublicGroup(CreateGroupDTO createGroupDTO);

    /**
     * 创建公共群聊
     *
     * @param createGroupDTO
     * @return
     */
    CommonResponse<CreateGroupVO> createPublicGroup(CreateGroupDTO createGroupDTO);

    /**
     * 创建私有群聊
     *
     * @param createGroupDTO
     * @return
     */
    CommonResponse<CreateGroupVO> createPrivateGroup(CreateGroupDTO createGroupDTO);

    /**
     * 添加群成员
     *
     * @param groupId
     * @param userId
     * @param type 0: 患者   1 医生  6 医助
     * @return
     */
    CommonResponse<Void> addGroupMember(String groupId, String userId, UserTypeEnum type);

    /**
     * 移除群成员
     *
     * @param groupId
     * @param userId
     * @return
     */
    CommonResponse<Void> removeGroupMember(String groupId, String userId, UserTypeEnum type);

    /**
     * 获取群全部成员  限制了 limit 20个  不包含群主
     *
     * @param groupId
     * @return
     */
    CommonResponse<List<String>> listAllGroupMembers(String groupId);

    /**
     * 获取用户加入的所有群聊
     *
     * @param userId
     * @return
     */
    CommonResponse listGroupsUserJoined(String userId, UserTypeEnum type);

    /**
     * 获取群详情
     *
     * @param groupId
     * @return
     */
    CommonResponse getGroupDetail(String groupId);

    /**
     * 注销群  初始化用
     *
     * @param groupId
     * @return
     */
    CommonResponse initDestroyGroup(String groupId);

    /**
     * 注销群
     *
     * @param groupId
     * @return
     */
    CommonResponse destroyGroup(String groupId);

    /**
     * 升级群成员为群管理员
     *
     * @param groupId
     * @param userId  被升级的群成员的用户名
     * @return
     */
    CommonResponse addGroupAdmin(String groupId, String userId, UserTypeEnum type);

    /**
     * 降级群管理员为群成员
     *
     * @param groupId
     * @param userId  被降级的群管理员的用户名
     * @return
     */
    CommonResponse removeGroupAdmin(String groupId, String userId, UserTypeEnum type);

    //==============================================禁言及黑名单========================================================

    /**
     * 获取群禁言列表
     *
     * @param groupId
     * @return
     */
    CommonResponse getUsersBlockedSendMsgToGroup(String groupId);

    /**
     * 添加群禁言 初始化用
     *
     * @param userId   被禁言的用户的用户名
     * @param groupId
     * @param duration 禁言多长时间，为null则永久禁言
     * @return 成功或错误
     */
    CommonResponse initBlockUserSendMsgToGroup(String userId, UserTypeEnum type, String groupId, Duration duration);

    /**
     * 添加群禁言
     *
     * @param userId   被禁言的用户的用户名
     * @param groupId
     * @param duration 禁言多长时间，为null则永久禁言
     * @return 成功或错误
     */
    CommonResponse blockUserSendMsgToGroup(String userId, UserTypeEnum type, String groupId, Duration duration);

    /**
     * 解除群禁言
     *
     * @param userId  被禁言的用户的用户名
     * @param groupId
     * @return 成功或错误
     */
    CommonResponse unblockUserSendMsgToGroup(String userId, UserTypeEnum type, String groupId);

    /**
     * 获取阻止进群的用户列表  即API中的群聊黑名单列表
     *
     * @param groupId 群id
     * @return 成功或错误
     */
    CommonResponse getUsersBlockedJoinGroup(String groupId);

    /**
     * 阻止进群 即API中的加入黑名单
     * 1 只能将在群聊的成员加入黑名单
     * 2 加入黑名单时移除群聊并加入list中
     * 3 移除黑名单后并不会重新加入群聊 如需重新加入 需要再调加入群聊接口
     *
     * @param userId  被阻止的用户的用户名
     * @param groupId 群id
     * @return 成功或错误
     */
    CommonResponse blockUserJoinGroup(String userId, UserTypeEnum type, String groupId);

    /**
     * 解除阻止进群  即API中的移出群聊黑名单  并不会加回群聊
     * 若该用户不在黑名单列表也会成功 用户不存在时会失败
     *
     * @param userId  被阻止的用户的用户名
     * @param groupId 群id
     * @return 成功或错误
     */
    CommonResponse unblockUserJoinGroup(String userId, UserTypeEnum type, String groupId);

    /**
     * 解除阻止进群  移出黑名单 并加回群聊
     *
     * @param userId  被阻止的用户的用户名
     * @param groupId 群id
     * @return 成功或错误
     */
    CommonResponse unblockUserJoinGroupAndReturnGroup(String userId, String groupId, UserTypeEnum type);

}
