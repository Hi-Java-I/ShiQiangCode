package com.drstrong.health.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.entity.ImUserGroupSetting;
import com.drstrong.health.im.domain.vo.GroupSettingVO;

import java.util.List;

/**
 * <p>
 * 个人群聊设置 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2021-08-30
 */
public interface ImUserGroupSettingService extends IService<ImUserGroupSetting> {

    /**
     * 聊天置顶和取消置顶
     *
     * @param userId
     * @param identityType
     * @param groupId
     * @param top
     * @return
     */
    CommonResponse<Void> topGroupChat(Long userId, Integer identityType, String groupId, boolean top);

    /**
     * 消息免打扰设置
     *
     * @param userId
     * @param identityType
     * @param groupId
     * @param noDisturbing
     * @return
     */
    CommonResponse<Void> noDisturbing(Long userId, Integer identityType, String groupId, boolean noDisturbing);

    /**
     * 查询群聊的置顶和免打扰设置
     *
     * @param userId
     * @param identityType
     * @param groupId
     * @return
     */
    CommonResponse<GroupSettingVO> getUserChatGroupSetting(Long userId, Integer identityType, String groupId);

    /**
     * 查询置顶的群聊列表
     * @return
     * @param userId
     * @param identityType
     */
    CommonResponse<List<String>> getUserTopGroupList(Long userId, Integer identityType);

    /**
     * 查询免打扰列表
     * @return
     * @param userId
     * @param identityType
     */
    CommonResponse<List<String>> getUserNoDisturbGroupList(Long userId, Integer identityType);


    /**
     * 重置群设置，取消置顶和免打扰
     *
     * @param userId
     * @param identityType
     * @param groupId
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/17 13:48
     */
    CommonResponse<Void> resetUserGroupSetting(Long userId, Integer identityType, String groupId);
}
