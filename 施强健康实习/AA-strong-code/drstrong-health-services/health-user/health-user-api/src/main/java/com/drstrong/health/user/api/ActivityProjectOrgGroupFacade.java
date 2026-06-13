package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgGroupSimpleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Objects;

/**
 * @ClassName ActivityProjectOrgGroupFacade
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:37
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/activity/org/group")
@Api(tags = "活动项目组管理API")
public interface ActivityProjectOrgGroupFacade {
    @GetMapping("/getGroupById")
    @ApiOperation(value = "根据群组id查询群组", httpMethod = "GET")
    Result<ActivityProjectOrgGroupSimpleVO> getGroupById(@RequestParam("id") Long id);

    @GetMapping("/getGroupStatusById")
    @ApiOperation(value = "根据群组id查询群组状态", httpMethod = "GET")
    Result<Integer> getGroupStatusById(@RequestParam("id") Long id);

    @GetMapping("/getGroupIdByProjectCode")
    @ApiOperation(value = "根据项目code查询临观组信息", httpMethod = "GET")
    Result<List<ActivityProjectOrgGroupSimpleVO>> getGroupInfoByProjectCode(@RequestParam("projectCode") String projectCode);
}
