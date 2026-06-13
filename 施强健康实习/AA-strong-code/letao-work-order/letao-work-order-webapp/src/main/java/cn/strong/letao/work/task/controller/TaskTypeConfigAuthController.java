package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.response.task.TaskTypeConfigResp;
import cn.strong.letao.work.task.facade.TaskTypeConfigFacade;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author szz
 * @date 2023/5/18 10:52
 */
@Api(tags = "任务类型配置")
@RequestMapping(value = "/auth/task/config")
@RestController
public class TaskTypeConfigAuthController {

    @Resource
    private TaskTypeConfigFacade taskTypeConfigFacade;
    @ApiOperation("获取任务配置树")
    @GetMapping("/getConfigTree")
    @ApiImplicitParams({@ApiImplicitParam(name = "tagType", value = "任务主类别（1-待办、2-日程）", required = true, dataType = "Integer", paramType = "query"),
                        @ApiImplicitParam(name = "appId", value = "应用id (BD工作台传递自己的应用id（注意不同环境传递不同应用id）)", required = false, dataType = "String", paramType = "query")})
    public Result<List<TaskTypeConfigResp>> getConfigTree(@RequestParam("tagType") Integer tagType,
            @RequestParam(value = "appId", required = false) String appId,
            @RequestParam(value = "hasOrgApp", required = false, defaultValue = "true") Boolean hasOrgApp,
            @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
//        List<TaskTypeConfigResp> taskTypeConfigResps = taskTypeConfigFacade.getTypeTreeByTagType(tagType, appId, baseUserInfo);
        List<TaskTypeConfigResp> taskTypeConfigRespList = taskTypeConfigFacade.getConfigTreeByTagType(tagType, appId, baseUserInfo, hasOrgApp);
        return Result.ok(taskTypeConfigRespList);
    }

    @ApiOperation("获取任务配置树（根节点为全部日程）")
    @GetMapping("/getConfigTreeWithAll")
    @ApiImplicitParams({@ApiImplicitParam(name = "tagType", value = "任务主类别（1-待办、2-日程）", required = true, dataType = "Integer", paramType = "query"),
                        @ApiImplicitParam(name = "appId", value = "应用id (BD工作台传递自己的应用id（注意不同环境传递不同应用id）)", required = false, dataType = "String", paramType = "query")})
    public Result<List<TaskTypeConfigResp>> getConfigTreeWithAll(@RequestParam("tagType") Integer tagType,
            @RequestParam(value = "appId", required = false) String appId,
            @RequestParam(value = "hasOrgApp", required = false, defaultValue = "true") Boolean hasOrgApp,
            @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        TaskTypeConfigResp taskTypeConfigResp = taskTypeConfigFacade.getConfigTreeWithAll(tagType, appId, baseUserInfo, hasOrgApp);
        return Result.ok(Collections.singletonList(taskTypeConfigResp));
    }

}
