package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.request.ai.track.AiTrackVO;
import com.drstrong.health.assistant.service.AiTrackService;
import com.drstrong.health.common.model.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/ai/track")
public class AITrackController {


    @Resource
    private AiTrackService aiTrackService;

    @GetMapping("/list")
    public Result<List<AiTrackVO>> list(@RequestParam("workOrderId") Long workOrderId) {
        List<AiTrackVO> list = aiTrackService.list(workOrderId);
        return Result.success(list);
    }
}
