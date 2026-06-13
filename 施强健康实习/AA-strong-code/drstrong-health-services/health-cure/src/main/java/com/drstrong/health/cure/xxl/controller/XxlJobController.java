package com.drstrong.health.cure.xxl.controller;

import com.drstrong.health.cure.dto.InvalidCureBacklogDTO;
import com.drstrong.health.cure.xxl.job.CureReserveJob;
import com.xxl.job.core.biz.model.ReturnT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/8/18 13:39
 * @ClassName: XxlJobController
 * @Description : 定时任务Controller
 */
@RestController
@RequestMapping("/inner/timeTask/cure")
@Slf4j
public class XxlJobController {

    @Resource
    private CureReserveJob cureReserveJob;

    @PostMapping("/invalidCureReservePatientBacklog")
    public ReturnT<String> invalidCureReservePatientBacklog(@RequestBody InvalidCureBacklogDTO dto) {
        return cureReserveJob.invalidCureReservePatientBacklog(dto);
    }

    @PostMapping("/invalidCureRemindPatientBacklog")
    public ReturnT<String> invalidCureRemindPatientBacklog(@RequestBody InvalidCureBacklogDTO dto) {
        return cureReserveJob.invalidCureRemindPatientBacklog(dto);
    }
}
