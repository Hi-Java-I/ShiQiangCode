package com.drstrong.health.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.domain.entity.ImUserGroupSetting;
import com.drstrong.health.im.domain.vo.GroupSettingVO;
import com.drstrong.health.im.mapper.ImUserGroupSettingMapper;
import com.drstrong.health.im.service.ImUserGroupSettingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 个人群聊设置 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2021-08-30
 */
@Service
public class ImUserGroupSettingServiceImpl extends ServiceImpl<ImUserGroupSettingMapper, ImUserGroupSetting>
        implements ImUserGroupSettingService {

    @Value("${assistant.topGroupMaxSize}")
    private Integer topGroupMaxSize;

    @Override
    public CommonResponse<Void> topGroupChat(Long userId, Integer identityType, String groupId, boolean top) {
        //BD置顶数量topGroupMaxSize限制为50
        if (top && Objects.equals(identityType, GroupMemberContant.ASSISTANT)) {
            int topGroupCount = getTopGroupCount(userId, identityType);
            if (topGroupCount >= topGroupMaxSize) {
                return CommonResponse.fail("超过最大置顶聊天数");
            }
        }

        // 查询是否存在记录
        int count = this.count(Wrappers.<ImUserGroupSetting>lambdaQuery()
                .eq(ImUserGroupSetting::getDeleteFlag, false)
                .eq(ImUserGroupSetting::getUserId, userId)
                .eq(ImUserGroupSetting::getIdentityType, identityType)
                .eq(ImUserGroupSetting::getGroupId, Long.valueOf(groupId)));
        // 存在时
        if (count > 0) {
            // 更新数据 置顶：设置置顶状态为true，设置置顶时间为当前时间    取消置顶：设置状态为false，设置置顶时间为默认2099年
            LambdaUpdateWrapper<ImUserGroupSetting> update = Wrappers.<ImUserGroupSetting>lambdaUpdate()
                    .eq(ImUserGroupSetting::getUserId, userId)
                    .eq(ImUserGroupSetting::getIdentityType, identityType)
                    .eq(ImUserGroupSetting::getGroupId, Long.valueOf(groupId))
                    .eq(ImUserGroupSetting::getDeleteFlag, false)
                    .set(ImUserGroupSetting::getTopFlag, top)
                    .set(ImUserGroupSetting::getTopTime, top ? new Date() : CommonConstant.DEFAULT_DATE);
            this.update(update);
        } else {
            // 不存在时插入一条数据
            ImUserGroupSetting setting = new ImUserGroupSetting()
                    .setUserId(Long.valueOf(userId)).setGroupId(groupId).setIdentityType(identityType)
                    .setTopFlag(top).setTopTime(top ? new Date() : CommonConstant.DEFAULT_DATE).setNoDisturbing(false);
            this.save(setting);
        }
        return CommonResponse.success();
    }

    /**
     * 获取已置顶聊天数
     * @param userId
     * @param identityType
     * @return
     */
    private int getTopGroupCount(Long userId, Integer identityType) {
        int topGroupCount = this.count(Wrappers.<ImUserGroupSetting>lambdaQuery()
                .eq(ImUserGroupSetting::getDeleteFlag, false)
                .eq(ImUserGroupSetting::getUserId, userId)
                .eq(ImUserGroupSetting::getIdentityType, identityType)
                .eq(ImUserGroupSetting::getTopFlag, true));
        return topGroupCount;
    }

    @Override
    public CommonResponse<Void> noDisturbing(Long userId, Integer identityType, String groupId, boolean noDisturbing) {
        int count = this.count(Wrappers.<ImUserGroupSetting>lambdaQuery()
                .eq(ImUserGroupSetting::getDeleteFlag, false)
                .eq(ImUserGroupSetting::getIdentityType, identityType)
                .eq(ImUserGroupSetting::getUserId, userId)
                .eq(ImUserGroupSetting::getGroupId, Long.valueOf(groupId)));
        // 存在时
        if (count > 0) {
            // 更新状态
            this.update(Wrappers.<ImUserGroupSetting>lambdaUpdate()
                    .eq(ImUserGroupSetting::getUserId, userId)
                    .eq(ImUserGroupSetting::getIdentityType, identityType)
                    .eq(ImUserGroupSetting::getGroupId, Long.valueOf(groupId))
                    .set(ImUserGroupSetting::getNoDisturbing, noDisturbing));
        } else {
            // 不存在时插入一条数据
            ImUserGroupSetting setting = new ImUserGroupSetting()
                    .setUserId(Long.valueOf(userId)).setGroupId(groupId).setIdentityType(identityType)
                    .setNoDisturbing(noDisturbing).setTopFlag(false).setTopTime(CommonConstant.DEFAULT_DATE);
            this.save(setting);
        }
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<GroupSettingVO> getUserChatGroupSetting(Long userId, Integer identityType, String groupId) {
        if (userId == null) {
            return CommonResponse.success(new GroupSettingVO());
        }
        if (identityType == null) {
            identityType = GroupMemberContant.DOCTOR;
        }
        ImUserGroupSetting setting = this.getOne(Wrappers.<ImUserGroupSetting>lambdaQuery()
                .eq(ImUserGroupSetting::getDeleteFlag, false)
                .eq(ImUserGroupSetting::getIdentityType, identityType)
                .eq(ImUserGroupSetting::getUserId, userId)
                .eq(ImUserGroupSetting::getGroupId, Long.valueOf(groupId))
                .select(ImUserGroupSetting::getTopFlag, ImUserGroupSetting::getNoDisturbing));
        GroupSettingVO vo = new GroupSettingVO();
        // 未查询到记录说明没有置顶消息 没有设置免打扰
        vo.setTop(setting != null ? setting.getTopFlag() : false);
        vo.setTop(setting != null ? setting.getTopFlag() : false);
        vo.setNoDisturbing(setting != null ? setting.getNoDisturbing() : false);
        return CommonResponse.success(vo);
    }

    @Override
    public CommonResponse<List<String>> getUserTopGroupList(Long userId, Integer identityType) {
        if (userId == null) {
            return CommonResponse.success(new ArrayList<>());
        }
        if (identityType == null) {
            identityType = GroupMemberContant.DOCTOR;
        }
        LambdaQueryWrapper<ImUserGroupSetting> query = Wrappers.<ImUserGroupSetting>lambdaQuery()
                .eq(ImUserGroupSetting::getDeleteFlag, false)
                .eq(ImUserGroupSetting::getIdentityType, identityType)
                .eq(ImUserGroupSetting::getUserId, userId)
                .eq(ImUserGroupSetting::getTopFlag, true)
                .select(ImUserGroupSetting::getGroupId)
                .orderByAsc(ImUserGroupSetting::getTopTime);
        return getGroupIdListCommonResponse(query);
    }

    @Override
    public CommonResponse<List<String>> getUserNoDisturbGroupList(Long userId, Integer identityType) {
        if (userId == null) {
            return CommonResponse.success(new ArrayList<>());
        }
        if (identityType == null) {
            identityType = GroupMemberContant.DOCTOR;
        }
        LambdaQueryWrapper<ImUserGroupSetting> query = Wrappers.<ImUserGroupSetting>lambdaQuery()
                .eq(ImUserGroupSetting::getDeleteFlag, false)
                .eq(ImUserGroupSetting::getIdentityType, identityType)
                .eq(ImUserGroupSetting::getUserId, userId)
                .eq(ImUserGroupSetting::getNoDisturbing, true)
                .select(ImUserGroupSetting::getGroupId);
        return getGroupIdListCommonResponse(query);
    }

    private CommonResponse<List<String>> getGroupIdListCommonResponse(LambdaQueryWrapper<ImUserGroupSetting> query) {
        List<ImUserGroupSetting> list = this.list(query);
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success(new ArrayList<>());
        }
        List<String> groupIds = list.stream().map(ImUserGroupSetting::getGroupId).collect(Collectors.toList());
        return CommonResponse.success(groupIds);
    }

    @Override
    public CommonResponse<Void> resetUserGroupSetting(Long userId, Integer identityType, String groupId) {
        LambdaUpdateWrapper<ImUserGroupSetting> update = Wrappers.<ImUserGroupSetting>lambdaUpdate()
                .eq(ImUserGroupSetting::getUserId, userId)
                .eq(ImUserGroupSetting::getIdentityType, identityType)
                .eq(ImUserGroupSetting::getGroupId, Long.valueOf(groupId))
                .eq(ImUserGroupSetting::getDeleteFlag, false)
                .set(ImUserGroupSetting::getNoDisturbing, false)
                .set(ImUserGroupSetting::getTopFlag, false)
                .set(ImUserGroupSetting::getTopTime, CommonConstant.DEFAULT_DATE);
        this.update(update);
        return CommonResponse.success();
    }
}
