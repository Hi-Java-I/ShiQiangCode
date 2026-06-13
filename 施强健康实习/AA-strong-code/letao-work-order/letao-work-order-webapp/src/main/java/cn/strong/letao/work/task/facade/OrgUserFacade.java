package cn.strong.letao.work.task.facade;

import cn.strong.common.base.Result;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.org.center.model.response.OrgRoleResponse;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.org.center.remote.api.OrgUserFeignApi;
import cn.strong.letao.org.center.remote.api.OrgUserRemoteApi;
import cn.strong.letao.work.order.constants.CustomErrorMsg;
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.dto.DeptInfoItemDTO;
import cn.strong.letao.work.order.model.dto.OrgUserListDTO;
import cn.strong.letao.work.order.model.dto.UserInfoItemDTO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 组织用户 服务
 *
 * @author Mars
 * @date 2023/6/20 15:32
 */
@Component
@Slf4j
public class OrgUserFacade {

    @Resource
    protected OrgUserRemoteApi orgUserRemoteApi;

    @Resource
    private OrgUserFeignApi orgUserFeignApi;

    public Map<Long, OrgUserResponse> getOrgUserMap(Long orgRootId, Long... userIds) {
        return getOrgUserMap(orgRootId, Lists.newArrayList(userIds));
    }

    public Map<Long, OrgUserResponse> getOrgUserMap(Long orgRootId, List<Long> userIds) {
        List<OrgUserResponse> orgUserList = orgUserRemoteApi.roleByUserIds(orgRootId, userIds);
        if (CollectionUtils.isEmpty(orgUserList)) {
            return Collections.emptyMap();
        }

        return CollectionUtils.toMap(orgUserList, OrgUserResponse::getUserId);
    }

    public UserInfoBO getUserInfo(OrgUserResponse orgUserResponse) {
        return Optional.ofNullable(orgUserResponse)
                .map(e -> {
                    UserInfoBO userInfoBO = new UserInfoBO();
                    userInfoBO.setUserId(e.getUserId());
                    userInfoBO.setUserName(e.getUserName());
                    List<OrgRoleResponse> roleList = e.getRoleList();
                    if (CollectionUtils.isNotEmpty(roleList)) {
                        userInfoBO.setJobName(roleList.get(0).getRoleName());
                    }
                    return userInfoBO;
                })
                .orElseThrow(() -> new ParamValiateException(CustomErrorMsg.USER_INFO_FAILED));
    }

    public Set<Long> getUserIds(OrgUserListDTO orgExtraDTO) {
        if(Objects.isNull(orgExtraDTO)) {
            return Collections.emptySet();
        }
        Set<Long> orgIds = Sets.newHashSet();
        List<DeptInfoItemDTO> deptInfoItemDTOList = orgExtraDTO.getDeptInfoItemDTOList();
        if (CollectionUtils.isNotEmpty(deptInfoItemDTOList)) {
            List<Long> orgId = deptInfoItemDTOList.stream().map(DeptInfoItemDTO::getDeptId).collect(Collectors.toList());
            orgIds.addAll(orgId);
        }
        Set<Long> userIds = Sets.newHashSet();
        for (Long orgId : orgIds) {
            Result<List<Long>> orgResult = orgUserFeignApi.getUserIdsByOrgDeptId(orgId);
            List<Long> userIdsByOrgId = orgResult.getData();
            if (CollectionUtils.isNotEmpty(userIdsByOrgId)) {
                userIds.addAll(userIdsByOrgId);
            }
        }

        List<UserInfoItemDTO> userInfoItemDTOList = orgExtraDTO.getUserInfoItemDTOList();
        if (CollectionUtils.isNotEmpty(userInfoItemDTOList)) {
            userIds.addAll(CollectionUtils.convertToSet(userInfoItemDTOList, UserInfoItemDTO::getUserId));
        }
        return userIds;
    }

}
