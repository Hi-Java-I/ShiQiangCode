package com.drstrong.health.uaa.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.uaa.domain.UcUserRole;
import com.drstrong.health.uaa.mapper.UcUserRoleMapper;
import com.drstrong.health.uaa.service.IUcUserRoleService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户与角色对应关系 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-30
 */
@Service
public class UcUserRoleServiceImpl extends ServiceImpl<UcUserRoleMapper, UcUserRole> implements IUcUserRoleService {
    @Override
    public Boolean exists(Long ucUserId, Long roleId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(roleId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        return getBaseMapper().exists(ucUserId, roleId) > 0;
    }

    @Override
    public void bindRole(Long ucUserId, Long roleId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(roleId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        if (Boolean.FALSE.equals(exists(ucUserId, roleId))) {
            UcUserRole ucUserRole = UcUserRole.initByUcUserIdAndRoleId(ucUserId, roleId);

            LambdaUpdateWrapper<UcUserRole> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(UcUserRole::getUserId, ucUserId);
            updateWrapper.eq(UcUserRole::getRoleId, roleId);
            saveOrUpdate(ucUserRole, updateWrapper);
        }

    }
}
