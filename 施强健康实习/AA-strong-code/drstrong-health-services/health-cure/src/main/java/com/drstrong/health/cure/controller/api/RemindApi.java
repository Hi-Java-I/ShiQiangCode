package com.drstrong.health.cure.controller.api;

import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.remind.RemindDTO;
import com.drstrong.health.cure.service.IEvRemindService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@Api(tags = "问诊内部服务调用")
@RequestMapping("/cure/inner/remind")
public class RemindApi {

    @Autowired
    private IEvRemindService evRemindService;


    @PostMapping("/addIncomeRemind")
    @ApiOperation(value = "添加医生收益更新提醒", httpMethod = "POST")
    public CommonResponse<Boolean> addIncomeRemind(@RequestBody List<RemindDTO> remindDTOS) {
        log.info("添加医生收益更新提醒,param:{}", JSONArray.toJSON(remindDTOS));
        return evRemindService.addIncomeRemind(remindDTOS);
    }

    @GetMapping("/getIncomeRemind")
    @ApiOperation(value = "获取医生收益更新提醒", httpMethod = "GET")
    public CommonResponse<Integer> getIncomeRemind(@RequestParam("ucDoctorId") Long ucDoctorId) {
        log.info("获取医生收益更新提醒,ucDoctorId:{}", ucDoctorId);
        return evRemindService.getIncomeRemind(ucDoctorId);
    }
}
