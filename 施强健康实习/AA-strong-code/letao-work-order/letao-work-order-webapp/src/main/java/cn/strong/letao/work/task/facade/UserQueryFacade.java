package cn.strong.letao.work.task.facade;

import cn.strong.common.base.Result;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.erp.query.remote.api.StructureRemoteApi;
import cn.strong.letao.org.center.remote.api.StaffRemoteApi;
import cn.strong.letao.work.order.exception.NoMatchUserByErpSnException;
import cn.strong.user.account.common.model.CommonUserInfo;
import cn.strong.user.account.common.model.request.BatchGetUserInfoRequest;
import cn.strong.user.account.common.model.request.GetUserInfoRequest;
import cn.strong.user.remote.dubbo.api.UserManagerRemoteService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/22 14:06.
 */
@Component
@Slf4j
public class UserQueryFacade {

    @DubboReference
    protected StructureRemoteApi structureRemoteApi;

    @DubboReference(version = "1.0.0", group = "strong-account")
    protected UserManagerRemoteService userManagerRemoteService;

    @Resource
    private StaffRemoteApi staffServiceApi;

    public Map<Long, String> getUserIdAndNameMap(Set<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        userIds = userIds.stream().filter(e -> null != e && e > 0L).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }

        Map<Long, String> resultMap = new HashMap<>();
        List<List<Long>> userIdPartList = Lists.partition(new ArrayList<>(userIds), 100);
        for (List<Long> userIdPart : userIdPartList) {
            Map<Long, String> userMap = getUserMap(userIdPart);
            if (!CollectionUtils.isEmpty(userMap)) {
                resultMap.putAll(userMap);
            }
        }
        return resultMap;
    }

    private Map<Long, String> getUserMap(List<Long> userIds) {
        BatchGetUserInfoRequest batchGetUserInfoRequest = new BatchGetUserInfoRequest();
        batchGetUserInfoRequest.setUserIds(userIds);
        Result<List<CommonUserInfo>> batchGetUserInfoResult = userManagerRemoteService.batchGetUserInfo(batchGetUserInfoRequest);
        if (null != batchGetUserInfoResult && batchGetUserInfoResult.getSuccess()) {
            List<CommonUserInfo> userInfoList = batchGetUserInfoResult.getData();
            return CollectionUtils.toMap(userInfoList, CommonUserInfo::getUserId, CommonUserInfo::getUsername);
        }
        return Collections.emptyMap();
    }

    /**
     * 根据员工的erp档案号查询用户信息
     *
     * @param erpStaffSn erp档案号
     * @return 用户信息
     */
    public CommonUserInfo selectUserInfoByErpStaffSn(String erpStaffSn) {
        Long userId=selectUserIdByErpStaffSn(erpStaffSn);
        if (userId == null) {
            throw new NoMatchUserByErpSnException(erpStaffSn);
        }
        return selectUserInfoById(userId);
    }

    Long selectUserIdByErpStaffSn(String erpStaffSn){
        Map<String, Long> erpMap=getErpMapByErpSnList(Collections.singletonList(erpStaffSn));
        return erpMap.get(erpStaffSn);
    }

    /**
     * 根据员工的erp档案号查询用户信息
     *
     * @param erpStaffSn       erp档案号
     * @param ignoreStatus     是否忽略账户状态
     * @param onlyNormalStatus 是否只包含正常状态的帐号. {@code true}/{@code null}: 是; 其它: 否
     * @return 用户信息
     */
    public CommonUserInfo selectUserInfoByErpStaffSn(String erpStaffSn, Boolean ignoreStatus, Boolean onlyNormalStatus) {
        String lekeNo = structureRemoteApi.getLekeNo(erpStaffSn);
        log.info("用户检索: erpStaffSn={}, ignoreStatus={}, onlyNormalStatus={}, lekeNo={}"
                , erpStaffSn, ignoreStatus, onlyNormalStatus, lekeNo
                );
        if (lekeNo == null) {
            return null;
        }
        CommonUserInfo userInfo = selectUserInfoByLoginName(lekeNo, ignoreStatus, onlyNormalStatus);
        if (userInfo == null) {
            throw new NoMatchUserByErpSnException(erpStaffSn);
        }
        return userInfo;
    }

    private CommonUserInfo getUserInfo(GetUserInfoRequest request) {
        Result<CommonUserInfo> result = userManagerRemoteService.getUserInfo(request);
        log.info("用户检索: request={}, result={}", JSON.toJSONString(request), JSON.toJSONString(result));
        if (result != null && result.getData() != null) {
            return result.getData();
        }
        return null;
    }

    public CommonUserInfo selectUserInfoById(Long userId) {
        GetUserInfoRequest request = new GetUserInfoRequest();
        request.setUserId(userId);
        return getUserInfo(request);
    }

    /**
     * 根据 loginName 获取用户信息
     *
     * @param loginName        loginName
     * @param ignoreStatus     是否忽略账户状态
     * @param onlyNormalStatus 是否只包含正常状态的帐号. {@code true}/{@code null}: 是; 其它: 否
     */
    private CommonUserInfo selectUserInfoByLoginName(String loginName, Boolean ignoreStatus, Boolean onlyNormalStatus) {
        GetUserInfoRequest request = new GetUserInfoRequest();
        request.setLoginName(loginName);
        if (null != onlyNormalStatus) {
            request.setOnlyNormalStatus(onlyNormalStatus);
        }
        if (null != ignoreStatus) {
            request.setIgnoreStatus(ignoreStatus);
        }
        return getUserInfo(request);
    }

    /**
     * 根据erp列表 查询erp对应的用户id
     */
    public Map<String, Long> getErpMapByErpSnList(List<String> erpSnList) {
        if (CollectionUtils.isEmpty(erpSnList)) {
            return Collections.emptyMap();
        }
        Map<String, Long> erpMap = staffServiceApi.mapUserIdsByStaffList(erpSnList).getData();
        erpSnList.forEach(erpSn -> {
            if (erpMap == null || erpMap.get(erpSn) == null) {
                log.info("批量查询-通过ERP档案号[" + erpSn + "]没有找到对应的用户");
            }
        });
        return erpMap;
    }

}
