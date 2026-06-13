package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.request.WorkOrderUserTagDTO;
import com.drstrong.health.assistant.model.response.WorkOrderUserTagVO;
import com.drstrong.health.assistant.service.IWorkOrderUserTagService;
import com.drstrong.health.common.model.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description WorkOrderUserTagController
 * @since 2024/11/21
 */
@RestController
@RequestMapping("/inner/workOrder/tag")
public class WorkOrderUserTagController {

    @Resource
    private IWorkOrderUserTagService iWorkOrderUserTagService;

    @GetMapping("/getByUserId")
    public Result<WorkOrderUserTagVO> getWorkOrderUserTagByUserId(@RequestParam("businessType") Integer businessType, @RequestParam("ucUserId") Long ucUserId) {
        WorkOrderUserTagVO result = iWorkOrderUserTagService.getWorkOrderUserTagByUserId(businessType, ucUserId);
        return Result.success(result);
    }

    @PostMapping("/updateUserTag")
    public Result<Void> updateUserTag(@RequestBody WorkOrderUserTagDTO workOrderUserTagDTO) {
        iWorkOrderUserTagService.updateUserTag(workOrderUserTagDTO);
        return Result.success();
    }
}
