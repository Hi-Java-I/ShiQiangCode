package com.naiterui.ehp.bs.recommend.controller.prescription;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.CommunicatePatientsRequest;
import com.drstrong.health.common.request.CompleteBackLogRequest;
import com.drstrong.health.common.request.PrescriptionBacklogReq;
import com.drstrong.health.common.response.CommunicatePatientsResponse;
import com.drstrong.health.common.response.doctorassistant.PrescriptionBacklogInfoVO;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.recommend.service.WorkbenchPrescriptionBacklogService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description WorkbenchPrescriptionBacklogController
 * @since 2025/5/6
 */
@RestController
@RequestMapping("/workbench")
public class WorkbenchPrescriptionBacklogController {

    @Resource
    private WorkbenchPrescriptionBacklogService workbenchPrescriptionBacklogService;

    @PostMapping("/prescription/backlog/list")
    @ApiOperation("医生工作台【续方/预病历】待办信息")
    public Result<List<PrescriptionBacklogInfoVO>> getPrescriptionBacklogList(@RequestBody PrescriptionBacklogReq prescriptionBacklogReq) {
        prescriptionBacklogReq.setDoctorUcId(UserUtil.getUserId());
        return Result.success(workbenchPrescriptionBacklogService.getPrescriptionBacklogList(prescriptionBacklogReq));
    }

    @PostMapping("/prescription/backlog/page")
    @ApiOperation("医生工作台【续方/预病历】待办信息")
    public Result<PageResult<PrescriptionBacklogInfoVO>> pageQueryPrescriptionBacklog(@RequestBody PrescriptionBacklogReq prescriptionBacklogReq) {
        prescriptionBacklogReq.setDoctorUcId(UserUtil.getUserId());
        return Result.success(workbenchPrescriptionBacklogService.pageQueryPrescriptionBacklog(prescriptionBacklogReq));
    }

    @PostMapping("/communicate-patients")
    @ApiOperation("沟通患者按钮")
    public Result<CommunicatePatientsResponse> communicatePatients(@RequestBody CommunicatePatientsRequest request) {
        return Result.success(workbenchPrescriptionBacklogService.communicatePatients(request));
    }

    @PostMapping("/backlog/complete")
    @ApiOperation("完成续方待办并更新续方状态")
    public Result<Void> completeBacklog(@RequestBody CompleteBackLogRequest request) {
        workbenchPrescriptionBacklogService.completeBacklog(request);
       return Result.success();
    }

    @GetMapping("/quick/reply")
    @ApiOperation("快捷回复")
    public Result<List<String>> quickReply() {
        return Result.success(workbenchPrescriptionBacklogService.quickReply());
    }
}
