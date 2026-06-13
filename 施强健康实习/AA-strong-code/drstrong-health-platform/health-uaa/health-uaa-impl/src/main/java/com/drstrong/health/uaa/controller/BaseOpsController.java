package com.drstrong.health.uaa.controller;

import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.sleuth.utils.TraceUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * <pre>
 *      运维设置
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/6/2 下午3:28
 * @since 1.0.0
 */
@ApiIgnore
@RestController
public class BaseOpsController {

    @GetMapping("/echo.jsp")
    public String echo() {
        return "ok";
    }

    /**
     * 前端version接口
     * @return
     */
    @GetMapping("/version")
    public Result<String> version() {
        String currentEnv = "never";
        if ("1".equalsIgnoreCase(TraceUtil.getCurrentEnv())) {
            currentEnv = "always";
        }
        return Result.success(currentEnv, ResultStatus.SUCCESS.getMessage());
    }
}
