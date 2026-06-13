package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.core.task.annotation.TaskAuth;
import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.ProcessorPageRequest;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessRespDto;
import cn.strong.letao.work.order.model.response.task.TaskRespDto;
import cn.strong.letao.work.task.facade.WorkTaskQueryFacade;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.constraints.NotNull;

/**
 * @ClassName: WorkOrderQueryController
 * @Description:
 * @Author: yaofeng
 * @create: 2023-03-29 16:52
 **/
@RestController
@RequestMapping("/api/task/query/")
@Validated
public class WorkTaskQueryController {

    @Autowired
    private WorkTaskQueryFacade workOrderQueryFacade;

    @GetMapping("/queryById")
    @ApiOperation("根据id查询任务")
    public Result<TaskRespDto> queryById(@NotNull(message = "id不能为空") Long id, @ApiIgnore @TaskAuth TaskAuthInfo info){
        return Result.ok(workOrderQueryFacade.queryById(id,info));
    }

    @PostMapping("/queryProcessPageById")
    @ApiOperation("根据id查询过程")
    public Result<Page<WorkOrderProcessRespDto>> queryProcessPageById(@RequestBody ProcessorPageRequest request, @ApiIgnore @TaskAuth HeaderMessage headerMessage){
        return Result.ok(workOrderQueryFacade.queryTaskProcessPageByWorkId(request));
    }

}

