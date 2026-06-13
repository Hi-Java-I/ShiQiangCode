package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.core.task.annotation.TaskAuth;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskQueryRequest;
import cn.strong.letao.work.task.facade.WorkTaskTreeFacade;
import cn.strong.letao.work.task.pojo.TaskTree;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @ClassName: WorkTaskTreeController
 * @Description:
 * @Author: yaofeng
 * @create: 2023-04-03 14:57
 **/
@RestController
@RequestMapping("/api/task/tree/query/")
@Validated
public class WorkTaskTreeController {

    @Autowired
    private WorkTaskTreeFacade facade;

    @RequestMapping("getTree")
    @ApiOperation("根据id查询任务树")
    public Result<List<TaskTree>> getTaskChildrenTree(@NotNull(message = "任务id不能为空")Long taskId, @ApiIgnore @TaskAuth TaskAuthInfo auth){
       return Result.ok(facade.getTaskChildrenTree(taskId,auth));
    }

    @ApiOperation("值日值周列表")
    @RequestMapping("dutyWeekList")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<TaskTree>> getTaskChildrenByParentId(@RequestBody TaskQueryRequest req, @TaskAuth TaskAuthInfo auth){
        return Result.ok(facade.getTaskChildrenByParentId(req,auth));
    }

}
