package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.request.task.*;
import cn.strong.letao.work.task.facade.PersonScheduledFacade;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.org.client.annotation.CurrentOrgUser;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;

/**
 * @author szz
 * @date 2023/5/18 10:52
 */
@Api(tags = "个人日程")
@RequestMapping(value = "/auth/person-schedule")
@RestController
public class PersonScheduleController {
    @Resource
    private PersonScheduledFacade personScheduledFacade;

    @CurrentOrgUser
    @ApiOperation("创建个人日程")
    @PostMapping("/create")
    public Result<Void> create(@Validated @RequestBody PersonScheduledCreateEventReq personScheduledCreateEventReq, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        personScheduledFacade.create(personScheduledCreateEventReq, baseUserInfo);
        return Result.ok();
    }

    @ApiOperation("处理个人日程")
    @PostMapping("/deal")
    public Result<Boolean> deal(@Validated @RequestBody TaskDealEventReq taskDealEventReq, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        Boolean deal = personScheduledFacade.deal(taskDealEventReq, baseUserInfo);
        return Result.ok(deal);
    }

    @ApiOperation("完成个人日程")
    @PostMapping("/complete")
    public Result<Boolean> complete(@Validated @RequestBody TaskCompleteEventReq taskCompleteEventReq, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        Boolean complete = personScheduledFacade.complete(taskCompleteEventReq, baseUserInfo);
        return Result.ok(complete);
    }

    @CurrentOrgUser
    @ApiOperation("编辑个人日程")
    @PostMapping("/edit")
    public Result<Boolean> edit(@Validated @RequestBody PersonScheduleUpdateEventReq personScheduleUpdateEventReq, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        Boolean edit = personScheduledFacade.edit(personScheduleUpdateEventReq, baseUserInfo);
        return Result.ok(edit);
    }

    @ApiOperation("删除个人日程")
    @PostMapping("/remove")
    public Result<Boolean> remove(@Validated @RequestBody PersonScheduledDeleteEventReq personScheduledDeleteEventReq, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        Boolean delete = personScheduledFacade.delete(personScheduledDeleteEventReq, baseUserInfo);
        return Result.ok(delete);
    }

}
