package com.drstrong.health.user.service.ucenter.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.UcUserRoleDao;
import com.drstrong.health.user.entity.UcUserRoleEntity;
import com.drstrong.health.user.service.ucenter.IUcUserRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedList;
import java.util.List;

/**
 * <p>
 * 用户与角色对应关系 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-31
 */
@Service("ucUserRoleService")
public class UcUserRoleServiceImpl extends ServiceImpl<UcUserRoleDao, UcUserRoleEntity> implements IUcUserRoleService {


    @Override
    public void realDelAll() {
        baseMapper.deleteUcUserRole();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void initUcUserRole(boolean isRefresh) {
        if (isRefresh) {
            this.realDelAll();
            baseMapper.initUcUserRoleAfterClearData();
        } else {
            baseMapper.saveUcUserRole();
        }
    }

    @Override
    public List<Long> selectUcUserIdByRoleId(Long roleId) {
        return null != roleId ? getBaseMapper().selectUcUserIdByRoleId(roleId) : new LinkedList<>();
    }

    @Override
    public Long selectUcUserRoleIdByUid(Long createdBy) {
        UcUserRoleEntity ucUserRoleEntity = lambdaQuery()
                .eq(UcUserRoleEntity::getUserId, createdBy)
                .orderByDesc(UcUserRoleEntity::getId)
                .last("limit 1")
                .one();
        if (ucUserRoleEntity != null) {
            if (ucUserRoleEntity.getRoleId() != null) {
                return ucUserRoleEntity.getRoleId();
            }
        }
        return null;
    }

}
