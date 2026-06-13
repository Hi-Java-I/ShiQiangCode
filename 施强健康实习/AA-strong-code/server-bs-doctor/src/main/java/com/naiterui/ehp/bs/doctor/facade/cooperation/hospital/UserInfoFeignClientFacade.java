package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import cn.strong.common.base.Result;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import cn.strong.user.account.common.model.request.BatchGetUserInfoRequest;
import cn.strong.user.remote.dubbo.api.UserManagerRemoteService;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.*;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/24
 * Time: 9:24
 * @author Administrator
 */
@Component
public class UserInfoFeignClientFacade {

    @Resource
    private UserManagerRemoteService userManagerRemoteService;

    /**
     * 根据用户id列表批量获取用户信息列表
     *
     * @param userIds 用户ID列表
     * @return 用户信息列表
     */
    public List<CommonUserInfo> batchGetUserInfoByUserIds(Set<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        BatchGetUserInfoRequest batchGetUserInfoRequest = new BatchGetUserInfoRequest();
        batchGetUserInfoRequest.setUserIds(new ArrayList<>(userIds));
        Result<List<CommonUserInfo>> userInfoListResult = userManagerRemoteService.batchGetUserInfo(batchGetUserInfoRequest);
        return userInfoListResult.getData();
    }

    /**
     * 根据用户id列表批量获取用户ID与用户姓名的映射
     * @param userIds 用户ID列表
     * @return 用户ID与用户姓名的映射
     */
    public Map<Long, String> batchGetUserNameByUserIds(Set<Long> userIds) {
        return CollectionUtils.toMap(batchGetUserInfoByUserIds(userIds), CommonUserInfo::getUserId, CommonUserInfo::getUsername);
    }
}
