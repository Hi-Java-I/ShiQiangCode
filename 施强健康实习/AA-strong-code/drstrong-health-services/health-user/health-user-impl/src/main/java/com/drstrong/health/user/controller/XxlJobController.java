package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.request.activity.ActivityInnerWomenReachMsgRequest;
import com.drstrong.health.user.service.activity.IActivityProjectRecordService;
import com.drstrong.health.user.service.scale.center.IScaleCenterService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName ActivityProjectInnerController
 * @Description
 * @Author xuchenkang
 * @Date 2025/8/27 10:00
 */
@RestController
@RequestMapping("/inner/timedTask/user")
public class XxlJobController {

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @Resource
    private IScaleCenterService scaleCenterService;

    /**
     * 生成随访任务工单定时任务
     *
     * @param
     * @return
     */
    @PostMapping("/sendWomenReachMsg")
    @ApiOperation(value = "发送女性协会-触达项目短信", notes = "发送女性协会-触达项目短信", httpMethod = "POST")
    Result<Void> sendWomenReachMsg(@RequestBody ActivityInnerWomenReachMsgRequest msgRequest) {
        activityProjectRecordService.dealSendWomenReachMsg(msgRequest);
        return Result.success();
    }

    /**
     * 生成随访任务工单定时任务
     *
     * @param
     * @return
     */
    @PostMapping("/sendWomenReachMsgRight")
    @ApiOperation(value = "发送女性协会-触达项目短信立刻发放", notes = "发送女性协会-触达项目短信立刻发放", httpMethod = "POST")
    Result<Void> sendWomenReachMsgRight(@RequestBody ActivityInnerWomenReachMsgRequest msgRequest) {
        activityProjectRecordService.sendWomenReachMsgRight(msgRequest);
        return Result.success();
    }

    /**
     * 修改量表中心各个量表使用人数，递增1-5人（每天2:30跑）
     *
     * @param scaleCenterIdList 量表
     * @return
     */
    @PostMapping("/updateScaleUsageCountEveryDay")
    @ApiOperation(value = "修改量表中心各个量表使用人数", httpMethod = "POST")
    Result<Void> updateScaleUsageCountEveryDay(@RequestBody(required = false) List<Long> scaleCenterIdList) {
        scaleCenterService.updateScaleUsageCountEveryDay(scaleCenterIdList);
        return Result.success();
    }
}
