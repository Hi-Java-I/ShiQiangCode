package com.drstrong.health.user.service.bs;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.BsDataPermissionEntity;

/**
 * <p>
 * 销售端数据权限表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-04
 */
public interface IBsDataPermissionService extends IService<BsDataPermissionEntity> {

    BsDataPermissionEntity selectByErpId(String erpId);

    BsDataPermissionEntity selectByErpIdAndRoleId(String erpId, Integer roleId);

    Boolean saveBsDataPermission(BsDataPermissionEntity bsDataPermissionEntity);

    Integer removeById(Long id);
}
