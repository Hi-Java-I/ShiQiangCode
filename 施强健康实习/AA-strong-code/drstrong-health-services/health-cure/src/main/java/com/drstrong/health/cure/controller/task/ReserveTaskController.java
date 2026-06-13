package com.drstrong.health.cure.controller.task;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.service.reserve.IReserveTaskService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/30 15:27
 */
@RestController
@RequestMapping("/inner/task/reserve")
@Slf4j
public class ReserveTaskController {
    @Resource
    private IReserveTaskService reserveTaskService;

    /**
     *
     * @param remindDateDiff 提醒时间间隔 1 代表提醒明天 2 代表后台
     * @param reserveState @com.drstrong.health.cure.enums.ReserveStateEnum
     * @param byPassCache 是否跳过缓存
     * @return
     */
    @PostMapping("/remind")
    public Result<Void> remind(@RequestParam(value = "remindDateDiff", required = false, defaultValue = "1") Integer remindDateDiff, @RequestParam(value = "reserveState", required = false, defaultValue = "3") String reserveState, @RequestParam(value = "byPassCache", required = false, defaultValue = "false") boolean byPassCache) {
        log.info("===============开始触发复诊提醒定时任务，remindDateDiff：{}========================", remindDateDiff);
        reserveTaskService.remind(remindDateDiff, reserveState, byPassCache);
        log.info("===============结束触发复诊提醒定时任务，remindDateDiff：{}========================", remindDateDiff);
        return Result.success();
    }

    /**
     *
     * @return
     */
    @PostMapping("/statistics/tomorrow")
    public Result<String> statisticsTomorrow(@RequestParam(value = "date", required = false) String date) {
        log.info("===============开始触发统计医生明日复诊预约并记录医生消息, date={}", date);
        String result = reserveTaskService.statisticsTomorrow(date);
        log.info("===============结束触发统计医生明日复诊预约并记录医生消息, date={}", date);
        return Result.success(result);
    }

    @PostMapping("/notConfirmReserveDeal")
    public Result<Void> notConfirmReserveDeal(@RequestParam(value = "startDateStr", required = false) String startDateStr,
                                              @RequestParam(value = "endDateStr", required = false) String endDateStr) {
        log.info("===============开始处理超时未确认的复诊预约单, startDateStr={}, endDateStr={}", startDateStr, endDateStr);
        reserveTaskService.notConfirmReserveDeal(startDateStr, endDateStr);
        log.info("===============结束处理超时未确认的复诊预约单, startDateStr={}, endDateStr={}", startDateStr, endDateStr);
        return Result.success();
    }

    @GetMapping("/sendOfficialAccountMessage")
    public Result<Void> notConfirmReserveDeal(@RequestParam(value = "dateStr", required = false) String dateStr,@RequestParam(value = "ucPatientId", required = false) Long ucPatientId) {
        log.info("===============开始处理门诊复诊挂号预约提醒, dateStr={},ucPatientId = {}", dateStr, ucPatientId);
        reserveTaskService.sendOfficialAccountMessage(dateStr, ucPatientId);
        log.info("===============结束处理门诊复诊挂号预约提醒, dateStr={},ucPatientId = {}", dateStr, ucPatientId);
        return Result.success();
    }

    @GetMapping("/syncCureOrderStatus")
    @ApiOperation(value = "预约挂号状态同步-5秒执行一次")
    public Result<Void> syncCureOrderStatus(@RequestParam(value = "reserveId", required = false) Long reserveId) {
        log.info("===============开始处理预约单同步, reserveId={}", reserveId);
        reserveTaskService.syncCureOrderStatus(reserveId);
        log.info("===============结束处理预约单同步, reserveId{}", reserveId);
        return Result.success();
    }
}
