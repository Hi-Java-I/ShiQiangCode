package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.user.api.ActivityProjectOrgGroupFacade;
import com.drstrong.health.user.service.activity.IActivityProjectOrgGroupService;
import com.drstrong.health.user.vo.activity.ActivityProjectGroupDetailVO;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgGroupSimpleVO;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * @ClassName ActivityProjectOrgGroupController
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:39
 */
@RestController
@RequestMapping("/activity/org/group")
public class ActivityProjectOrgGroupController implements ActivityProjectOrgGroupFacade {

    @Autowired
    private IActivityProjectOrgGroupService activityProjectOrgGroupService;


    @Override
    @ApiOperation(value = "根据群组id查询群组", httpMethod = "GET")
    public Result<ActivityProjectOrgGroupSimpleVO> getGroupById(@RequestParam("id") Long id) {
        return Result.success(activityProjectOrgGroupService.getGroupById(id));
    }


    @Override
    @ApiOperation(value = "根据群组id查询群组状态", httpMethod = "GET")
    public Result<Integer> getGroupStatusById(@RequestParam("id") Long id) {
        ActivityProjectOrgGroupSimpleVO group = activityProjectOrgGroupService.getGroupById(id);
        if (Objects.isNull(group)||Objects.isNull(group.getGroupStatus())){
            return Result.success();
        }
        return Result.success(group.getGroupStatus());
    }

    @Override
    public Result<List<ActivityProjectOrgGroupSimpleVO>> getGroupInfoByProjectCode(String projectCode) {
        return Result.success(activityProjectOrgGroupService.getGroupInfoByProjectCode(projectCode));
    }

    @GetMapping("/getActivityGroupDetail")
    @ApiOperation(value = "查询组纳入条件、随机访问接口", httpMethod = "GET")
    public Result<ActivityProjectGroupDetailVO> getActivityGroupDetail(@RequestParam Long id) {
        ActivityProjectGroupDetailVO activityProjectGroupDetailVO=  activityProjectOrgGroupService.getActivityGroupDetail(id);
        return Result.success(activityProjectGroupDetailVO);
    }

}
