package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.entity.DrLoginEntity;
import com.drstrong.health.user.service.doctor.IDrLoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;


/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:11:14
 */
@RestController
@RequestMapping("/user/drlogin")
public class DrLoginController {

    @Autowired
    private IDrLoginService drLoginService;

    /**
     * 信息
     */
    @RequestMapping("/info/{id}")
    public Result<DrLoginEntity> info(@PathVariable("id") Long id){
		DrLoginEntity drLoginEntity = drLoginService.getById(id);

        return Result.success(drLoginEntity);
    }

    /**
     * 保存
     */
    @RequestMapping("/save")
    public Result<Void> save(@RequestBody DrLoginEntity drLogin){
		drLoginService.save(drLogin);

        return Result.success();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public Result<Void> update(@RequestBody DrLoginEntity drLogin){
		drLoginService.updateById(drLogin);

        return Result.success();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public Result<Void> delete(@RequestBody Long[] ids){
		drLoginService.removeByIds(Arrays.asList(ids));

        return Result.success();
    }

}
