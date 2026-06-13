package com.drstrong.health.user.controller;

import java.util.Arrays;

import com.drstrong.health.common.model.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.drstrong.health.user.entity.UcLoginInfoEntity;
import com.drstrong.health.user.service.ucenter.IUcLoginInfoService;

/**
 * @author Mars
 * @description
 * @date 2021-08-31 21:12:32
 */
@RestController
@RequestMapping("/user/uclogininfo")
public class UcLoginInfoController {
    @Autowired
    private IUcLoginInfoService ucLoginInfoService;

    /**
     * 信息
     */
    @RequestMapping("/info/{id}")
    public Result<UcLoginInfoEntity> info(@PathVariable("id") Long id){
		UcLoginInfoEntity ucLoginInfo = ucLoginInfoService.getById(id);

        return Result.success(ucLoginInfo);
    }

    /**
     * 保存
     */
    @RequestMapping("/save")
    public Result<Void> save(@RequestBody UcLoginInfoEntity ucLoginInfo){
		ucLoginInfoService.save(ucLoginInfo);

        return Result.success();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public Result<Void> update(@RequestBody UcLoginInfoEntity ucLoginInfo){
		ucLoginInfoService.updateById(ucLoginInfo);

        return Result.success();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public Result<Void> delete(@RequestBody Long[] ids){
		ucLoginInfoService.removeByIds(Arrays.asList(ids));

        return Result.success();
    }

}
