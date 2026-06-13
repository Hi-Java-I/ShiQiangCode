package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcPostFacade;
import com.drstrong.health.user.dto.request.PermissionParam;
import com.drstrong.health.user.service.ucenter.IUcPermissionService;
import com.drstrong.health.user.service.ucenter.IUcPostInfoService;
import com.drstrong.health.user.vo.UcPermissionVO;
import com.drstrong.health.user.vo.UcPostInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UcUserPostController implements UcPostFacade {

    @Autowired
    private IUcPostInfoService iUcPostInfoService;

    @Autowired
    private IUcPermissionService iUcPermissionService;

    /**
     * 查询所有岗位信息
     *
     * @param pageNo   当前页
     * @param pageSize 每页显示条数
     */
    @Override
    public Result<PageResult<UcPostInfoVO>> list(@RequestParam(value = "pageNo", defaultValue = "1", required = false) Integer pageNo
            , @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize) {
        return Result.success(iUcPostInfoService.getPostList(pageNo, pageSize));
    }

    /**
     * 查询所有权限列表
     */
    @Override
    public Result<List<UcPermissionVO>> getPermission() {
        return Result.success(iUcPermissionService.getPermission());
    }

    /**
     * 保存角色权限
     * @param permissionParam 权限请求入参
     * @return
     */
    @Override
    public Result<Void> saveOrUpdate(@RequestBody PermissionParam permissionParam){
        iUcPostInfoService.savePermission(permissionParam);
        return Result.success();
    }

}
