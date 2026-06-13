package com.drstrong.health.datasync.controller.ehp;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.datasync.service.ehp.CureConsultService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Set;

/**
 * <p>
 * 问诊 前端控制器
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-08
 */
@RestController
@RequestMapping("/cureConsult")
public class CureConsultController {
    @Resource
    CureConsultService cureConsultService;

    @PostMapping("/data-init")
    @Deprecated
    @ApiOperation(value = "医生默认全局诊费初始化,开关关闭，一次性接口，电话咨询上线后可以删除")
    public Result<Void> init(@RequestBody Set<Long> doctorIds) {
//        cureConsultService.initGloabFeeConfig(doctorIds);
        return Result.success();
    }
}

