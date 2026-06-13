package com.drstrong.health.assistant.controller.inner;


import com.drstrong.health.assistant.service.IBacklogService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author xushaohua
 * @since 2022-06-30
 */
@RestController
@RequestMapping("/inner/backlog")
@Api(tags = "待办表")
public class InnerBacklogController {

    @Autowired
    private IBacklogService backlogService;

    @GetMapping("/doctor/close")
    @ApiOperation(value = "完成医生待办")
    public Result<Void> closeBacklog(@RequestParam("backlogId") Long backlogId) {
         backlogService.closeBacklog(backlogId);
         return Result.success();
    }
}
