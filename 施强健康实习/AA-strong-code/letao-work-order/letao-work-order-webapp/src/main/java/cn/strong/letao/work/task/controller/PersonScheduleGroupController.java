package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.common.utils.Asserts;
import cn.strong.letao.work.order.model.request.task.PersonScheduleGroupRequest;
import cn.strong.letao.work.order.model.response.task.PersonScheduleGroupResponse;
import cn.strong.letao.work.task.dao.PersonScheduleGroupDao;
import cn.strong.letao.work.task.facade.PersonScheduleGroupFacade;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.org.client.annotation.CurrentOrgUser;
import cn.strong.org.client.context.OrgCenterContext;
import cn.strong.org.model.domain.DefaultOrgAndRoleUser;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 个人日程分组 前端控制器
 * </p>
 *
 * @author baomidou
 * @since 2023-09-06 16:04:14
 */
@RestController
@RequestMapping("/auth/personSchedule/group")
public class PersonScheduleGroupController {

    @Resource
    private PersonScheduleGroupDao personScheduleGroupDao;

    @Resource
    private PersonScheduleGroupFacade personScheduleGroupFacade;

    @ApiOperation("分组查询")
    @GetMapping("/list")
    public Result<List<PersonScheduleGroupResponse>> getGroupList(@CurrentUser @ApiIgnore BaseUserInfo userInfo) {
        Asserts.notNull(userInfo, "获取用户信息失败");
        List<PersonScheduleGroupResponse> groupList = personScheduleGroupFacade.getGroupList(userInfo.getUserId());
        return Result.ok(groupList);
    }

    @ApiOperation("分组新增")
    @PostMapping("/add")
    @CurrentOrgUser
    public Result<Boolean> addGroup(@Valid @RequestBody PersonScheduleGroupRequest request) {
        DefaultOrgAndRoleUser defaultOrgAndRoleUser = OrgCenterContext.getRequest();
        Asserts.notNull(defaultOrgAndRoleUser, "获取用户机构信息失败");
        return Result.ok(personScheduleGroupDao.addGroup(request, defaultOrgAndRoleUser.getOrgRootId()));
    }

    @ApiOperation("分组删除")
    @DeleteMapping("/delete")
    @ApiImplicitParam(name = "id", value = "分组id", dataType = "Long", paramType = "query", required = true)
    public Result<Boolean> deleteGroup(@RequestParam Long id, @CurrentUser BaseUserInfo userInfo) {
        Asserts.notNull(userInfo, "获取用户信息失败");
        return Result.ok(personScheduleGroupDao.deleteGroup(id, userInfo.getUserId()));
    }

    @ApiOperation("分组修改")
    @PostMapping("/edit")
    public Result<Boolean> editGroup(@Valid @RequestBody PersonScheduleGroupRequest request, @CurrentUser @ApiIgnore BaseUserInfo userInfo) {
        Asserts.notNull(userInfo, "获取用户信息失败");
        Asserts.notNull(request.getId(), "编辑分组时，分组id不能为空");
        return Result.ok(personScheduleGroupDao.editGroup(request, userInfo.getUserId()));
    }


}
