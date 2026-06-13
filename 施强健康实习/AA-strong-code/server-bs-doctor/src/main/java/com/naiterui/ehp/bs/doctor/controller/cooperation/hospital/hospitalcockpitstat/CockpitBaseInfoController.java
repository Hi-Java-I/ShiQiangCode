package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital.hospitalcockpitstat;

import cn.strong.common.base.Result;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.BaseInfoBO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.BaseInfoFacade;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CockpitCommonRequest;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/22
 * Time: 15:32
 * @author Administrator
 */
@Slf4j
@Controller
@RequestMapping("/cockpitstat/baseInfo")
@Validated
public class CockpitBaseInfoController {

    @Resource
    private BaseInfoFacade baseInfoFacade;

    @ApiOperation("根据条件获取合作医院名称/科室/医生名称")
    @PostMapping("/getBaseInfo")
    @ResponseBody
    public Result<BaseInfoBO> getBaseInfo(@RequestBody CockpitCommonRequest cockpitCommonRequest){
        return Result.ok(baseInfoFacade.getBaseInfoBO(cockpitCommonRequest));
    }
}
