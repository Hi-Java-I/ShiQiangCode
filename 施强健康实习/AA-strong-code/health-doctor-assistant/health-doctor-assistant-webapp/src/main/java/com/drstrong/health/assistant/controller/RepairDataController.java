package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.dto.RepairSubTaskDTO;
import com.drstrong.health.assistant.dto.RepairSubTaskTraceDTO;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.model.request.eventTrace.SubWorkOrderTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.WorkOrderProcessTraceEvent;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.ISmsInfoService;
import com.drstrong.health.assistant.service.WorkOrderQualityProofService;
import com.drstrong.health.assistant.service.eventTrace.SubWorkOrderTraceEventFactory;
import com.drstrong.health.assistant.service.eventTrace.WorkOrderProcessTraceEventFactory;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/7/29 17:11
 * @ClassName: RepairDataController
 * @Description : 修复数据Controller
 */
@RestController
@RequestMapping("/repair-data")
@Api("修复数据Controller")
public class RepairDataController {

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private ImFeignPro imFeignPro;

    @Resource
    private PhoneCallFeignPlus phoneCallFeignPlus;

    @Resource
    private ISmsInfoService smsInfoService;

    @Resource
    private WorkOrderQualityProofService workOrderQualityProofService;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    /**
     * 修复子工单处理痕迹埋点
     */
    @PostMapping("/repairSubTaskTrace")
    public void repairSubTaskTrace(@RequestBody RepairSubTaskTraceDTO dto) {
        eventTraceSDK.preSaveBusinessEventRecord(new WorkOrderProcessTraceEvent(),
                new WorkOrderProcessTraceEventFactory(
                        dto.getAdSubTaskRecordList(),
                        dto.getOperatorEnum(),
                        cureFeignPlus,
                        workOrderCenterFeignPlus,
                        imFeignPro,
                        phoneCallFeignPlus,
                        smsInfoService,
                        dto.getUcUserId(),
                        dto.getRoleId(),
                        dto.getLocalDateTime()));
    }

    /**
     * 修复子工单埋点
     */
    @PostMapping("/repairSubTask")
    public void repairSubTask(@RequestBody RepairSubTaskDTO dto) {
        eventTraceSDK.preSaveBusinessEventRecord(new SubWorkOrderTraceEvent(), new SubWorkOrderTraceEventFactory(
                dto.getSubWorkOrderEventTypeEnum(),
                dto.getAdSubTaskRecordList(),
                dto.getAdSubTaskRecordLogList(),
                dto.getOperatorEnum(),
                financeFeignPlus,
                workOrderCenterFeignPlus,
                workOrderQualityProofService,
                cureFeignPlus,
                imFeignPro,
                imRemotePlus,
                dto.getUcUserId(),
                dto.getRoleId()
        ));
    }
}
