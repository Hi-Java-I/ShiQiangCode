package com.drstrong.health.assistant.controller.docking;

import com.drstrong.health.assistant.model.response.WorkOrderAllocateInfoVO;
import com.drstrong.health.assistant.service.IWorkOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liping
 * @since 2022/10/11
 */
@Slf4j
@RestController
@RequestMapping("/allocate")
@Api(tags = "工单分配")
public class AllocateController {

    @Autowired
    IWorkOrderService workOrderService;

    @PostMapping("/queryAllocateInfo")
    @ApiOperation(value = "查询工单分配信息")
    public WorkOrderAllocateInfoVO queryAllocateInfo(){
        return workOrderService.queryAllocateInfo();
    }

    @PostMapping("/allocateNotice")
    @ApiOperation(value = "工单分配成功以后通知")
    public void allocateNotice(@RequestBody List<String> erpIdList){
        workOrderService.allocateNotice(erpIdList);
    }

}
