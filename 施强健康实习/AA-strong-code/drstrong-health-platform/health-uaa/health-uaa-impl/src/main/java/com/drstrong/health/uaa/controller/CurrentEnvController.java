package com.drstrong.health.uaa.controller;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.sleuth.utils.TraceUtil;
import com.drstrong.health.uaa.domain.CurrentEnv;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/6/20 9:37
 */
@ApiIgnore
@RestController
@RequestMapping("/uaa/current/env")
@Slf4j
public class CurrentEnvController {

    @RequestMapping("/get")
    public Result<CurrentEnv> currentEnvGet() {
        return Result.success(new CurrentEnv(DateUtil.date(), TraceUtil.getTargetEnv()));
    }
}
