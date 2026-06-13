package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.response.WorkOrderRuleConfigVO;
import com.drstrong.health.assistant.service.IWorkOrderRuleConfigService;
import com.drstrong.health.common.model.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description WorkOrderRuleConfigServiceController
 * @since 2024/11/21
 */
@RestController
@RequestMapping("/inner/workOrder/rule")
public class WorkOrderRuleConfigController {

    @Resource
    private IWorkOrderRuleConfigService iWorkOrderRuleConfigService;

    @GetMapping("/getRuleListByBusinessType")
    public Result<List<WorkOrderRuleConfigVO>> getRuleListByBusinessType(@RequestParam("businessType") Integer businessType) {
        List<WorkOrderRuleConfigVO> result = iWorkOrderRuleConfigService.getRuleListByBusinessType(businessType);
        return Result.success(result);
    }
}
