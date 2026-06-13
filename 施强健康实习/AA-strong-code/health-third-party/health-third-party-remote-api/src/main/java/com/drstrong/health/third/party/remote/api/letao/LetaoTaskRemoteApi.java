package com.drstrong.health.third.party.remote.api.letao;

import cn.strong.letao.work.order.model.request.task.SelectTaskListReq;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import com.drstrong.health.third.party.model.letao.response.LetaoPropertiesResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/10 17:48
 */
@Api(tags = "乐桃API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/letao/api/task")
public interface LetaoTaskRemoteApi {

    @ApiOperation(value = "创建待办/日程", notes = "创建任务", httpMethod = "POST")
    @PostMapping("/create")
    Result<Long> create(@RequestBody TaskCreateEventRequest taskCreateEventReq);

    @ApiOperation(value = "完成待办/日程", notes = "完成任务", httpMethod = "POST")
    @PostMapping("/complete")
    Result<Boolean> complete(@RequestBody TaskDealEventRequest taskDealEventRequest);

    @ApiOperation(value = "处理待办/日程", notes = "处理任务", httpMethod = "POST")
    @PostMapping("/deal")
    Result<Boolean> deal(@RequestBody TaskDealEventRequest taskDealEventRequest);

    @ApiOperation(value = "失效待办/日程", notes = "失效任务", httpMethod = "POST")
    @PostMapping("/invalid")
    Result<Boolean> invalid(@RequestBody TaskDealEventRequest taskDealEventRequest);

    @ApiOperation(value = "通过BizId获取任务ID", notes = "通过BizId获取任务ID", httpMethod = "POST")
    @PostMapping("/queryTaskIdByBizId")
    Result<Long> queryTaskIdByBizId(@RequestParam("bizId") String bizId);

    @ApiOperation(value = "获取乐桃配置", notes = "获取乐桃配置", httpMethod = "POST")
    @GetMapping("/queryLetaoProperties")
    Result<LetaoPropertiesResponse> queryLetaoProperties();

    @ApiOperation(value = "查询任务列表", notes = "查询任务列表", httpMethod = "POST")
    @GetMapping("/queryTaskList")
    Result<List<SelectTaskResp>> queryTaskList(@RequestBody SelectTaskListReq selectTaskListReq);
}
