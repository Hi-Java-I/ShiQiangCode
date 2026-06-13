package com.drstrong.health.cure.controller.task;

import com.drstrong.health.cure.service.ICureConsultTaskService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inner/timedTask/cureConsult")
@Slf4j
public class CureConsultTaskController {

    @Autowired
    ICureConsultTaskService cureConsultTaskService;

    @PostMapping("/repairUnClose")
    @ApiOperation(value = "关闭未正常关闭的问诊", httpMethod = "POST")
    public String repairUnClose(@RequestParam(value = "consultIds", required = false) String consultIds,
                              @RequestParam(value = "beforeDays", required = false) Integer beforeDays) {

        return cureConsultTaskService.repairUnClose(consultIds, beforeDays);
    }

}
