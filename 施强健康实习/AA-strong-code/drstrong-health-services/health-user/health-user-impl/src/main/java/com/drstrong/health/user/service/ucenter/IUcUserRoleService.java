package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.UcUserRoleEntity;

import java.util.List;

/**
 * <p>
 * 用户与角色对应关系 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-31
 */
public interface IUcUserRoleService extends IService<UcUserRoleEntity> {

    /**
     * 清空用户表数据
     */
    void realDelAll();

    void initUcUserRole(boolean isRefresh);

    List<Long> selectUcUserIdByRoleId(Long roleId);

    Long selectUcUserRoleIdByUid(Long createdBy);
}
