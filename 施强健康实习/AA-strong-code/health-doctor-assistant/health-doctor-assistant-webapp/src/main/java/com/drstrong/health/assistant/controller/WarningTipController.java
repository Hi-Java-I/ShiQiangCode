package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.request.warningTip.WarningTipQueryPageRequest;
import com.drstrong.health.assistant.model.request.warningTip.WarningTipReadRequest;
import com.drstrong.health.assistant.model.response.warningTip.WarningTipVO;
import com.drstrong.health.assistant.service.IDaWarningTipService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author liping
 * @version 1.0
 * @title WarningTipController
 * @description
 * @create 2023/11/23
 */
@RestController
@RequestMapping("/warningTip")
@Api(tags = "预警提醒")
@Slf4j
public class WarningTipController {

    @Autowired
    private IDaWarningTipService daWarningTipService;

    @PostMapping("/queryPage")
    @ApiOperation("预警提醒分页查询")
    public Result<PageResult<WarningTipVO>> queryPage(@RequestBody WarningTipQueryPageRequest request) {
        return Result.success(daWarningTipService.queryPage(request));
    }

    @GetMapping("/getReadFlag")
    @ApiOperation("预警提醒红点")
    public Result<Integer> getReadFlag() {
        return Result.success(daWarningTipService.getReadFlag());
    }

    @PostMapping("/loginSendWarningTip")
    @ApiOperation("登录获取预警提示弹框")
    public Result<Void> loginSendWarningTip() {
        daWarningTipService.sendWarningTipByPulling();
        return Result.success();
    }

    @PostMapping("/readWarningTipPop")
    @ApiOperation("预警弹框点击关闭")
    public Result<Void> readWarningTipPop(@RequestBody WarningTipReadRequest request) {
        daWarningTipService.readWarningTipPop(request.getNoonFlag());
        return Result.success();
    }

}
