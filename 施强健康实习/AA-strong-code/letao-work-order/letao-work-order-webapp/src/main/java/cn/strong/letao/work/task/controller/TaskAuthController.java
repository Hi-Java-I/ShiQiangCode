package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.org.client.annotation.CurrentOrgUser;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;

/**
 * @author szz
 * @date 2023/5/18 10:52
 */
@Api(tags = "任务处理-前端调用")
@RestController
@RequestMapping(value = "/auth/task")
public class TaskAuthController {

    @Resource
    private TaskFacade taskFacade;

    @ApiOperation("将日程设置为已读")
    @PostMapping("/schedule/read")
    public Result<Boolean> scheduleRead(@RequestParam("taskId") Long taskId, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        return Result.ok(taskFacade.scheduleRead(taskId, baseUserInfo));
    }

    @ApiOperation("将日程设置为未读")
    @PostMapping("/schedule/unread")
    public Result<Boolean> scheduleUnRead(@RequestParam("taskId") Long taskId, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        return Result.ok(taskFacade.scheduleUnRead(taskId, baseUserInfo));
    }

    @CurrentOrgUser
    @ApiOperation("将日程设置为已完成")
    @PostMapping("/schedule/finish")
    public Result<Boolean> scheduleFinish(@RequestParam("taskId") Long taskId, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        return Result.ok(taskFacade.scheduleFinish(taskId, baseUserInfo));
    }

}