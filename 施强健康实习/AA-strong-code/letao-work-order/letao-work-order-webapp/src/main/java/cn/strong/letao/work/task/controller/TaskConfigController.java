package cn.strong.letao.work.task.controller;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.AppLockKeys;
import cn.strong.letao.work.order.core.task.annotation.TaskAuth;
import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.TaskTypeConfigRequest;
import cn.strong.letao.work.order.model.request.task.TaskTypeQueryRequest;
import cn.strong.letao.work.order.model.response.task.TaskTypeConfigResp;
import cn.strong.letao.work.task.service.ITaskTypeConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Api(tags = "任务类型查询处理")
@RestController
@RequestMapping("/api/task-config")
public class TaskConfigController {

    @Resource
    private ITaskTypeConfigService taskTypeConfigService;

    @ApiOperation("任务类型配置树获取")
    @PostMapping("/list")
    public Result<List<TaskTypeConfigResp>> configList(@Validated @RequestBody TaskTypeQueryRequest request, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        request.setOrgRootId(headerMessage.getTaskAuthInfo().getOrgRootId());
        List<TaskTypeConfigResp> typeConfigList = taskTypeConfigService.getTypeConfigList(request);

        if (Objects.isNull(request.getHasQueryDefault())) {
            request.setHasQueryDefault(Boolean.TRUE);
        }

        if (BooleanUtil.isTrue(request.getHasQueryDefault()) && CollectionUtils.isEmpty(typeConfigList)) {
            request.setOrgRootId(0L);
            typeConfigList = taskTypeConfigService.getTypeConfigList(request);
        }

        return Result.ok(typeConfigList);
    }

    @Dlock(prefix = AppLockKeys.TASK_CONFIG_CREATE_LOCK, name = "#request.orgRootId + ':' + #request.appId")
    @ApiOperation("后台类型配置创建")
    @PostMapping("/create")
    public Result<TaskTypeConfigResp> create(@Validated @RequestBody TaskTypeConfigRequest request) {
        TaskTypeConfigResp typeTreeByTagType = taskTypeConfigService.create(request);
        return Result.ok(typeTreeByTagType);
    }

    @ApiOperation("后台类型配置初始化")
    @PostMapping("/init")
    public Result<Boolean> init(@Validated @RequestParam("orgRootId") Long orgRootId) {
        Boolean insert = taskTypeConfigService.init(orgRootId);
        return Result.ok(insert);
    }

    @ApiOperation("给中台提供后台类型配置初始化回调地址")
    @PostMapping("/app-init")
    public Result<Boolean> appInit(@RequestParam("orgRootId") Long orgRootId, @RequestParam("appId") String appId) {
        boolean result = taskTypeConfigService.appInit(orgRootId, appId);
        return Result.ok(result);
    }
}
