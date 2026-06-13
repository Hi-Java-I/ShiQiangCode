package com.drstrong.health.cure.feign;

import com.drstrong.health.cure.util.ScheduleUtils;
import com.drstrong.health.cure.vo.old.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 调用定时服务feign
 * @author xialiang
 * @Description
 * @date Created in 15:07 2021/9/14
 */
//@FeignClient(name = BusinessConstant.SCHEDULE_SERVICE_NAME, url = "https://schedule-dev.drstrong.cn")
//@FeignClient(name = "schedule", url = "http://127.0.0.1:8080")
//@FeignClient(name = "schedule", url = "${schedule.host.url}")
@FeignClient(name = "health-schedule")
public interface ScheduleFeign {

    @PostMapping(value = "/commonTask/add")
    ScheduleUtils.HttpVO commonTaskAdd(@RequestBody Map<String, String> params);
    @PostMapping(value = "/commonTask/cancel")
    ScheduleUtils.HttpVO commonTaskCancel(@RequestBody Map<String, String> params);
    @PostMapping(value = "/customerTask/add")
    ScheduleUtils.HttpVO customerTaskAdd(@RequestBody Map<String, String> params);
    @PostMapping(value = "/customerTask/cancel")
    ScheduleUtils.HttpVO customerTaskCancel(@RequestBody Map<String, String> params);

    /**
     * 添加定时任务
     *
     * @param invokeTime 定时任务执行时间：cron字符串
     * @param taskType 任务类型 （用来取消任务）
     * @param unionId 任务唯一标志 （用来取消任务）
     * @param callBack 回调url
     * @param paramJson 回调参数：json字符串
     * @return {@link ResponseVO< String>}
     * @author lx
     * @date 2021/12/14 14:20
     */
    @RequestMapping("/customerTask/add")
    ResponseVO<String> addCustomerTask(@RequestParam String invokeTime,
                                       @RequestParam Integer taskType,
                                       @RequestParam String unionId,
                                       @RequestParam String callBack,
                                       @RequestParam String paramJson);

    /**
     * 取消定时任务
     *
     * @param taskType 任务类型 （用来取消任务）
     * @param unionId 任务唯一标志 （用来取消任务）
     * @return {@link ResponseVO< Void>}
     * @author lx
     * @date 2021/12/14 14:22
     */
    @RequestMapping("/customerTask/cancel")
    ResponseVO<Void> cancelCustomerTask(@RequestParam Integer taskType,
                                        @RequestParam String unionId);

}
