package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.SunshineIncomeLabelRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.DoctorLabelResultService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author zhangzhenwu
 * @date 2023/11/09
 */
@RequestMapping("inner/doctor/label")
@RestController
public class InnerLabelController {

    @Resource
    private DoctorLabelResultService labelResultService;

    @GetMapping("/getByUcDoctorIdAndLabelId")
    public Result<Boolean> getByUcDoctorIdAndLabelId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("labelId") String labelId) {
        return Result.success(labelResultService.existByUcDoctorIdAndLabelId(ucDoctorId, labelId));
    }

    @PostMapping("/getByDoctorIdsAndLabelId")
    public Result<Map<Long, Boolean>> getByDoctorIdsAndLabelId(@RequestBody SunshineIncomeLabelRequest request) {
        return Result.success(labelResultService.existByDoctorIdsAndLabelId(request));
    }
}
