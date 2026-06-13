package cn.strong.letao.work.order.service.statistics;

import cn.strong.model.auth.BaseUserInfo;

import java.util.Set;

/**
 * 工单用户服务接口
 *
 * @author Mars
 * @date 2022/9/24 15:29
 */
public interface WorkOrderUserService {

    /**
     * 获取该用户管理的部门ID列表
     * @param userInfo 用户信息
     * @return 该用户管理的部门ID列表
     */
    Set<Long> getUserControlDeptIds(BaseUserInfo userInfo);

    /**
     * 获取该用户所属的岗位角色编码，找不到时返回默认角色编码
     * @param userInfo 用户信息
     * @return 该用户所属的岗位角色编码
     */
    Integer getErpRoleByLoginName(BaseUserInfo userInfo);

    /**
     * 获取该用户管理的部门ID列表
     * @param userId 用户id
     * @param loginName 登录名
     * @return 该用户管理的部门ID列表
     */
    Set<Long> getUserControlDeptIds(Long userId, String loginName);
}
