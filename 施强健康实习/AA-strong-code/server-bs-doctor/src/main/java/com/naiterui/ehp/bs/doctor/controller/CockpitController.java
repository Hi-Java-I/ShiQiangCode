package com.naiterui.ehp.bs.doctor.controller;

import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.doctor.constants.CockpitConstants;
import com.naiterui.ehp.bs.doctor.request.cockpit.DynamicCockpit;
import com.naiterui.ehp.bs.doctor.request.cockpit.DynamicCockpitRequest;
import com.naiterui.ehp.bs.doctor.request.cockpit.StaticCockpit;
import com.naiterui.ehp.bs.doctor.request.cockpit.StaticCockpitRequest;
import com.naiterui.ehp.bs.doctor.service.Cockpit.CockpitService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 *驾驶舱Controller
 * @author Gao Linhua
 */
@Api(value = "驾驶舱相关业务",tags = "CockpitApi")
@RestController
@RequestMapping("cockpit")
public class CockpitController {
    @Resource
    private CockpitService cockpitService;

    @ApiOperation(value = "根据平台ID获得静态驾驶舱配置", notes = "根据平台ID获得静态驾驶舱配置", httpMethod = "GET")
    @GetMapping("/static/get")
    public Result<StaticCockpit> getStaticConfig(@RequestParam("paltformId") Long paltformId){
        return Result.ok(cockpitService.getStaticConfig(paltformId, CockpitConstants.STATICCOCKPIT));
    }
    @ApiOperation(value = "根据平台ID获得动态驾驶舱配置", notes = "根据平台ID获得动态驾驶舱配置", httpMethod = "GET")
    @GetMapping("/dynamic/get")
    public Result<DynamicCockpit>  getDynamicConfig(@RequestParam("paltformId") Long paltformId){
        return Result.ok(cockpitService.getDynamicConfig(paltformId, CockpitConstants.DYNAMICCOCKPIT));
    }

    @ApiOperation(value = "修改/新增静态驾驶舱配置", notes = "修改静态驾驶舱配置", httpMethod = "POST")
    @PostMapping("/static/save")
    public Result<Void> editStaticConfig(@RequestBody StaticCockpitRequest cockpit){
        cockpitService.editStaticConfig(cockpit,CockpitConstants.STATICCOCKPIT);
        return Result.ok();
    }

    @ApiOperation(value = "修改/新增动态驾驶舱配置", notes = "修改动态驾驶舱配置", httpMethod = "POST")
    @PostMapping("/dynamic/save")
    public Result<Void> editDynamicConfig(@RequestBody DynamicCockpitRequest cockpit){
        cockpitService.editDynamicConfig(cockpit, CockpitConstants.DYNAMICCOCKPIT);
        return Result.ok();
    }

}
