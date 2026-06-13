package com.drstrong.health.user.service.bs.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.user.dao.BsDataPermissionDao;
import com.drstrong.health.user.entity.BsDataPermissionEntity;
import com.drstrong.health.user.entity.BsUserInfoEntity;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;
import com.drstrong.health.user.service.bs.IBsDataPermissionService;
import com.drstrong.health.user.service.bs.IBsUserInfoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 销售端数据权限表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-04
 */
@Service
public class BsDataPermissionServiceImpl extends ServiceImpl<BsDataPermissionDao, BsDataPermissionEntity> implements IBsDataPermissionService {
    @Resource
    private IBsUserInfoService bsUserInfoService;


    @Override
    public BsDataPermissionEntity selectByErpId(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowParameterException("erpId不能为空！");
        return getBaseMapper().selectByErpId(erpId);
    }

    @Override
    public BsDataPermissionEntity selectByErpIdAndRoleId(String erpId, Integer roleId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowParameterException("erpId不能为空！");
        Ensure.that(erpId).isNotNullOrEmpty().orThrowParameterException("roleId不能为空！");
        return getBaseMapper().selectByErpIdAndRoleId(erpId, roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveBsDataPermission(BsDataPermissionEntity bsDataPermissionEntity) {
        Ensure.that(bsDataPermissionEntity).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(bsDataPermissionEntity.getErpId()).isNotNullOrEmpty().orThrowParameterException("erpId不能为空");

        BsUserInfoEntity bsUserInfoEntity = bsUserInfoService.selectByErpId(bsDataPermissionEntity.getErpId());
        if (AccountStatusEnum.isAssistantDisable(bsUserInfoEntity.getAccountStatus())) {
            throw new BusinessException(ServerErrorCodeEnum.ACCOUNT_DISABLED);
        }

        BsDataPermissionEntity permissionInDb = selectByErpId(bsDataPermissionEntity.getErpId());
        if (null != permissionInDb) {
            removeById(permissionInDb.getId());
        }
        return save(bsDataPermissionEntity);
    }

    @Override
    public Integer removeById(Long id) {
        Ensure.that(id).isNotNull().orThrowParameterException("id参数不能为空！");
        return getBaseMapper().removeById(id);
    }
}
