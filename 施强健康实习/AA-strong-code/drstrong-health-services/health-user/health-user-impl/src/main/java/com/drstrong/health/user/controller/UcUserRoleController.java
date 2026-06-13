package com.drstrong.health.user.controller;

import java.util.Arrays;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.service.ucenter.IUcUserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.drstrong.health.user.entity.UcUserRoleEntity;


/**
 * @author Mars
 * @description
 * @date 2021-08-31 21:12:32
 */
@RestController
@RequestMapping("/user/ucuserrole")
public class UcUserRoleController {

    @Autowired
    private IUcUserRoleService ucUserRoleService;

    /**
     * 信息
     */
    @RequestMapping("/info/{id}")
    public Result<UcUserRoleEntity> info(@PathVariable("id") Long id){
		UcUserRoleEntity ucUserRole = ucUserRoleService.getById(id);

        return Result.success(ucUserRole);
    }

    /**
     * 保存
     */
    @RequestMapping("/save")
    public Result<Void> save(@RequestBody UcUserRoleEntity ucUserRole){
		ucUserRoleService.save(ucUserRole);

        return Result.success();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public Result<Void> update(@RequestBody UcUserRoleEntity ucUserRole){
		ucUserRoleService.updateById(ucUserRole);

        return Result.success();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public Result<Void> delete(@RequestBody Long[] ids){
		ucUserRoleService.removeByIds(Arrays.asList(ids));

        return Result.success();
    }

}
