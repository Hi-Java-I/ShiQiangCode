package cn.strong.letao.work.order.service.statistics.impl;

import cn.strong.common.base.Result;
import cn.strong.letao.org.center.remote.api.ErpQueryRemoteApi;
import cn.strong.letao.user.center.model.response.ErpRoleResponse;
import cn.strong.letao.user.center.remote.api.ErpRemoteApi;
import cn.strong.letao.work.order.config.UserDeptListConfig;
import cn.strong.letao.work.order.service.statistics.WorkOrderUserService;
import cn.strong.model.auth.BaseUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 工单用户服务接口实现
 *
 * @author Mars
 * @date 2022/9/24 15:37
 */
@Service
@Slf4j
public class WorkOrderUserServiceImpl implements WorkOrderUserService {

    @DubboReference
    private ErpRemoteApi erpRemoteApi;
    @DubboReference
    private ErpQueryRemoteApi erpQueryRemoteApi;

    @Value("${letao.erp.main:}")
    private Integer erpMain;

    @Resource
    private UserDeptListConfig userDeptListConfig;

    @Override
    public Set<Long> getUserControlDeptIds(BaseUserInfo userInfo) {
        // 优先从用户可以查看的部门ID列表个性化配置中获取
        Map<Long, Set<Long>> userIdAndDeptIdMap = userDeptListConfig.getUserIdAndDeptIdsMap();
        if (Objects.nonNull(userIdAndDeptIdMap) && userIdAndDeptIdMap.containsKey(userInfo.getUserId())) {
            return userIdAndDeptIdMap.get(userInfo.getUserId());
        }

        // 调用ERP查询接口
        Result<Set<Long>> response = erpQueryRemoteApi.getErpManageDeptByLoginName(userInfo.getLoginName(), erpMain);
        if (Boolean.TRUE.equals(response.getSuccess()) && response.getData() != null) {
            return response.getData();
        }
        return Collections.emptySet();
    }

    @Override
    public Integer getErpRoleByLoginName(BaseUserInfo userInfo) {
        // 调用ERP查询接口
        Result<ErpRoleResponse> response = erpRemoteApi.getErpRoleByLoginName(userInfo.getLoginName());
        if (Boolean.TRUE.equals(response.getSuccess()) && response.getData() != null) {
            ErpRoleResponse erpRoleResponse = response.getData();
            return erpRoleResponse.getRoleCode();
        }

        return null;
    }

    @Override
    public Set<Long> getUserControlDeptIds(Long userId, String loginName) {
        // 优先从用户可以查看的部门ID列表个性化配置中获取
        Map<Long, Set<Long>> userIdAndDeptIdMap = userDeptListConfig.getUserIdAndDeptIdsMap();
        if (Objects.nonNull(userIdAndDeptIdMap) && userIdAndDeptIdMap.containsKey(userId)) {
            return userIdAndDeptIdMap.get(userId);
        }

        // 调用ERP查询接口
        Result<Set<Long>> response = erpQueryRemoteApi.getErpManageDeptByLoginName(loginName, erpMain);
        if (Boolean.TRUE.equals(response.getSuccess()) && response.getData() != null) {
            return response.getData();
        }
        return Collections.emptySet();
    }

}
