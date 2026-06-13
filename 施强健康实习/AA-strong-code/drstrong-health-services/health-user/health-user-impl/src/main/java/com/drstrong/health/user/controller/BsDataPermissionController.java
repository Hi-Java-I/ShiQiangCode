package com.drstrong.health.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.BsDataPermissionFacade;
import com.drstrong.health.user.dto.BsDataPermissionDTO;
import com.drstrong.health.user.entity.BsDataPermissionEntity;
import com.drstrong.health.user.service.bs.IBsDataPermissionService;
import com.drstrong.health.user.vo.BsDataPermissionVO;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RequestMapping("/user/assistant-data-permission")
@RestController
public class BsDataPermissionController implements BsDataPermissionFacade {
    @Resource
    private IBsDataPermissionService bsDataPermissionService;

    @Override
    public Result<BsDataPermissionVO> selectByErpId(String erpId) {
        BsDataPermissionVO result = BeanUtil.toBean(bsDataPermissionService.selectByErpId(erpId), BsDataPermissionVO.class);
        return Result.success(result);
    }

    @Override
    public Result<BsDataPermissionVO> selectByErpIdAndRoleId(String erpId, Integer roleId) {
        BsDataPermissionVO result = BeanUtil.toBean(bsDataPermissionService.selectByErpIdAndRoleId(erpId, roleId), BsDataPermissionVO.class);
        return Result.success(result);
    }

    @Override
    public Result<Void> save(BsDataPermissionDTO bsDataPermissionDTO) {
        bsDataPermissionService.saveBsDataPermission(BeanUtil.toBean(bsDataPermissionDTO, BsDataPermissionEntity.class));
        return Result.success();
    }
}
