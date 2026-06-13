package com.naiterui.ehp.bs.recommend.controller.prescription;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.AdvanceConsultationSummaryVO;
import com.naiterui.ehp.bs.recommend.service.IAdvanceConsultationSummaryService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * <p>
 * 预问诊表 前端控制器
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-04-29
 */
@RestController
@RequestMapping("/advanceConsultationSummary")
public class AdvanceConsultationSummaryController {

    @Resource
    private IAdvanceConsultationSummaryService advanceConsultationSummaryService;

    @ApiOperation("查询上一次治疗方案的用药状态、用药清单")
    @GetMapping("/queryLastTreatmentPlanForAdvanceConsultationSummary")
    public Result<AdvanceConsultationSummaryVO> queryLastTreatmentPlanForAdvanceConsultationSummary(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                                                    @RequestParam(value = "ucPatientId", required = false) Long ucPatientId) {
        return Result.success(advanceConsultationSummaryService.queryLastTreatmentPlanForAdvanceConsultationSummary(ucDoctorId, ucPatientId));
    }
}

