package com.drstrong.health.cure.controller;


import com.drstrong.health.cure.service.ILeTaoService;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * <p>
 * 乐桃 前端控制器
 * </p>
 *
 * @author xck
 */

@RestController
@RequestMapping("/cure/letao/task")
@Api(tags = "问诊")
public class LeTaoTaskController {

    @Autowired
    private ILeTaoService leTaoService;


    @PostMapping("/create")
    public void create(@RequestBody TaskCreateEventRequest request) {

        leTaoService.sendLeTaoTaskRemote(request);
    }

    @PostMapping("/invalid")
    public void invalid(@RequestBody TaskDealEventRequest request) {
        leTaoService.invalidLeTaoTaskRemote(request);
    }

    @PostMapping("/query")
    public Long query(@RequestParam("bizId") String bizId) {
        return leTaoService.queryLeTaoTaskId(bizId);
    }

    @PostMapping("/invalidTaskRemoteByBizId")
    public void invalidTaskRemoteByBizId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("reserveDate") Date reserveDate, @RequestParam("operatorId") Long operatorId, @RequestParam("reserveDateDetail") Integer reserveDateDetail) {
        leTaoService.invalidTaskRemoteByUcDoctorIdAndDate(ucDoctorId, reserveDate, operatorId, reserveDateDetail);
    }
}
