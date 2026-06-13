package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.core.task.annotation.TaskAuth;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.task.facade.WorkTaskUpdateFacade;
import cn.strong.letao.work.order.model.request.update.UpdateWorkInfoReq;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @ClassName: WorkOrderUpdateController
 * @Description:
 * @Author: yaofeng
 * @create: 2023-03-27 11:35
 **/
@RestController
@RequestMapping("/api/task/update/")
@Api(tags = "工单更新接口")
public class WorkOrderUpdateController {

    @Autowired
    private WorkTaskUpdateFacade facade;

    @ApiOperation("更新标题")
    @RequestMapping("title")
    public Result updateTitle(@RequestBody UpdateWorkInfoReq data, @ApiIgnore @TaskAuth TaskAuthInfo auth){
        return facade.updateTitle(data,auth);
    }

    @ApiOperation("更新优先级")
    @RequestMapping("priority")
    public Result updatePriority(@RequestBody UpdateWorkInfoReq data, @ApiIgnore @TaskAuth TaskAuthInfo auth){
        return facade.updatePriority(data,auth);
    }

    @ApiOperation("更新时间")
    @RequestMapping("dateTime")
    public Result updateDateTime(@RequestBody UpdateWorkInfoReq data, @ApiIgnore @TaskAuth TaskAuthInfo auth){
        return facade.updateDateTime(data,auth);
    }

    @ApiOperation("更新备注/附件")
    @RequestMapping("remark")
    public Result updateRemark(@RequestBody UpdateWorkInfoReq data, @ApiIgnore @TaskAuth TaskAuthInfo auth){
        return facade.updateRemark(data,auth);
    }

    @ApiOperation("更新父任务")
    @RequestMapping("parent")
    public Result updateParent(@RequestBody UpdateWorkInfoReq data, @ApiIgnore @TaskAuth TaskAuthInfo auth){
        return facade.updateParent(data,auth);
    }

    @ApiOperation("整体更新")
    @RequestMapping("whole")
    public Result updateWhole(@RequestBody UpdateWorkInfoReq data, @ApiIgnore @TaskAuth TaskAuthInfo auth){
        return facade.updateWhole(data,auth);
    }
}
