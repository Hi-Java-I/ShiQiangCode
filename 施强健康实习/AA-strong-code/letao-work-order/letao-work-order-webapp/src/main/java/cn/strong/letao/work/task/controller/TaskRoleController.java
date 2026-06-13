package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.task.TaskRoleEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskAuth;
import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.task.service.ITaskRoleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/task-role")
public class TaskRoleController {
    @Resource
    private ITaskRoleService taskRoleService;

    @GetMapping("/myRole")
    public Result<List<TaskRoleEnum>> myRole(Long taskId, @TaskAuth HeaderMessage headerMessage) {
        TaskAuthInfo userInfo = headerMessage.getTaskAuthInfo();
        List<TaskRoleEnum> taskRoleEnums = taskRoleService.myTaskRole(userInfo.getOperatorId(), userInfo.getOrgRootId(), userInfo.getSystemId(), taskId);
        return Result.ok(taskRoleEnums);
    }
    @GetMapping("/taskRoleUser")
    public Result<Map<Integer, List<Long>>> taskRoleUser(Long taskId, @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskRoleService.getAllRoleUserIdsMap(taskId));
    }
}
