package com.drstrong.health.assistant.controller.inner;

import com.drstrong.health.assistant.service.IPatientWorkOrderService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.common.dto.doctorassistant.PatientAddRelationDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.workOrder.business.HospitalFollowupCreateMqMsg;
import com.drstrong.health.common.response.doctorassistant.AssistantPatientIfCreateResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @ClassName InnerHospitalWorkOrderController
 * @Description
 * @Author xuchenkang
 * @Date 2024/9/3 15:17
 */
@RestController
@RequestMapping("/inner/doctor-assistant")
@Slf4j
public class InnerHospitalWorkOrderController {

    @Resource
    private IWorkOrderService workOrderService;

    /**
     * 随访任务工单-健管工单创建
     */

    @PostMapping("/followup/work/order/createFollowupWorkOrder")
    public Result<String> createFollowupWorkOrder(@RequestBody HospitalFollowupCreateMqMsg mqMsg){
        log.info("随访任务工单-健管工单创建mqMsg:{}", mqMsg);
        return Result.success(workOrderService.createFollowupWorkOrder(mqMsg));
    }
}
