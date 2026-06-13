package com.drstrong.health.third.party.generic.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.generic.service.IGenericService;
import com.drstrong.health.third.party.model.generic.request.GenericBacklogAndMessageRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.text.ParseException;

/**
 * @Author Zan
 * @Create 2025/4/16 14:10
 * @ClassName: GenericController
 * @Description : 通用业务——controller类
 */
@RestController
@RequestMapping("/generic")
@Api(tags = {"通用业务——controller类"})
public class GenericController {

    @Resource
    private IGenericService genericService;

    @PostMapping("/addBacklogAndMessage")
    @ApiOperation("通用接口——生成待办和消息")
    public Result<Void> addBacklogAndMessage(@RequestBody GenericBacklogAndMessageRequest request) throws ParseException {
        genericService.addBacklogAndMessage(request);
        return Result.success();
    }
}
