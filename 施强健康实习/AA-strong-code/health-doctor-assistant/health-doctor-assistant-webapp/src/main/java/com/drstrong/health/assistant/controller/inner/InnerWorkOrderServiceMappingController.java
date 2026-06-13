package com.drstrong.health.assistant.controller.inner;

import com.drstrong.health.assistant.service.IWorkOrderMappingService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@Slf4j
@RequestMapping("/inner/work-order-service-mapping/")
public class InnerWorkOrderServiceMappingController{

    @Resource
    private IWorkOrderMappingService workOrderMappingService;

    @ApiOperation("获取工单类型服务映射")
    @GetMapping("/byObjectAndProvider")
    public Result<Map<String, List<Integer>>> getWorkOrderListByType(){
        return Result.success(workOrderMappingService.getWorkOrderListByType());
    }

}
