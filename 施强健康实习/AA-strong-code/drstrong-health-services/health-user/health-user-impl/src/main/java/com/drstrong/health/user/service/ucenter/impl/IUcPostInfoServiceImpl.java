package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.uaa.dto.request.login.BatchLogoutRequest;
import com.drstrong.health.user.dao.UcPostInfoDao;
import com.drstrong.health.user.dao.UcRolePermissionDao;
import com.drstrong.health.user.dto.request.PermissionParam;
import com.drstrong.health.user.entity.UcPostInfoEntity;
import com.drstrong.health.user.entity.UcRolePermissionEntity;
import com.drstrong.health.user.service.ucenter.*;
import com.drstrong.health.user.vo.UcPostInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 岗位 实现类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/11/1
 */
@Service
public class IUcPostInfoServiceImpl extends ServiceImpl<UcPostInfoDao, UcPostInfoEntity> implements IUcPostInfoService {

    @Autowired
    private UcRolePermissionDao ucRolePermissionDao;

    @Autowired
    private IUserLoginService userLoginService;

    @Override
    public PageResult<UcPostInfoVO> getPostList(Integer pageNo, Integer pageSize) {
        Ensure.that(pageNo).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(pageSize).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Page<UcPostInfoEntity> page = new Page<>(pageNo, pageSize);
        IPage<UcPostInfoEntity> postList = baseMapper.getPostList(page);
        List<UcPostInfoVO> postInfoList = postList.getRecords().stream().map(x -> BeanUtil.toBean(x, UcPostInfoVO.class)).collect(Collectors.toList());
        postInfoList.stream().map(postInfo -> {
            postInfo.setPermissionIdList(ucRolePermissionDao.getPermissionId(postInfo.getRoleId()));
            return postInfo;
        }).collect(Collectors.toList());
        return new PageResult<>(postInfoList, (int) postList.getTotal(), pageSize, pageNo);
    }

    @Override
    public void savePermission(PermissionParam permissionParam) {
        Integer roleId = permissionParam.getRoleId();
        QueryWrapper<UcRolePermissionEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_id", permissionParam.getRoleId());
        List<UcRolePermissionEntity> ucRolePermissionEntities = ucRolePermissionDao.selectList(queryWrapper);
        if (CollUtil.isNotEmpty(ucRolePermissionEntities)) {
            ucRolePermissionDao.deleteByRoleId(roleId);
        }
        if (permissionParam.getPermissionIdList().size() > 0) {
            ucRolePermissionDao.save(roleId, permissionParam.getPermissionIdList());
        }

        userLoginService.batchLogoutByRoleId(roleId);
    }
}
