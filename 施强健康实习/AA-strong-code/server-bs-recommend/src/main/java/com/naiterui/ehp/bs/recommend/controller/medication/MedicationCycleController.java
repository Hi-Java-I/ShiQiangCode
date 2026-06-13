package com.naiterui.ehp.bs.recommend.controller.medication;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleInfoDTO;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleQueryDTO;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.recommend.bean.MedicationCyclePlan;
import com.naiterui.ehp.bs.recommend.service.IMedicationCyclePlanService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author: wuheng
 * @decription:
 * @date: 2025/3/19 13:41
 */
@Api(tags = Tags.MEDICATION_CYCLE)
@RequestMapping("/medication/cycle")
@RestController
public class MedicationCycleController {


    @Resource
    private IMedicationCyclePlanService medicationCyclePlanService;

    @PostMapping("/list")
    @ApiOperation(value = "获取医患用药周期", notes = "获取医患用药周期", httpMethod = "POST")
    public Result<List<MedicationCycleInfoDTO>> queryMedicationCycleByConditon(@RequestBody MedicationCycleQueryDTO medicationCycleQueryDTO) {
        List<MedicationCyclePlan> medicationCyclePlans = medicationCyclePlanService.getMedicationCycleByConditon(medicationCycleQueryDTO.getUcPatientId(), medicationCycleQueryDTO.getUcDoctorId(), medicationCycleQueryDTO.getSkuCodes(),
                medicationCycleQueryDTO.getSkuNames(), medicationCycleQueryDTO.getMedicationCycleStatus(), medicationCycleQueryDTO.getPrescriptionOnline(),
                medicationCycleQueryDTO.getJoinTime(), medicationCycleQueryDTO.getProjectEndTime());
        return Result.success(BeanUtil.copyToList(medicationCyclePlans, MedicationCycleInfoDTO.class));
    }

    @PostMapping("/condition/list")
    @ApiOperation(value = "获取医患用药周期", notes = "获取医患用药周期", httpMethod = "POST")
    public Result<List<MedicationCycleInfoDTO>> queryMedicationCycleByConditonList(@RequestBody MedicationCycleQueryDTO medicationCycleQueryDTO) {
        return Result.success(medicationCyclePlanService.queryMedicationCycleByConditonList(medicationCycleQueryDTO));
    }
}
