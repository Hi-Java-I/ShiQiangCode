package com.naiterui.ehp.bs.recommend.controller.recommend;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.recommend.controller.response.DeterminingSerialNumberResponse;
import com.naiterui.ehp.bs.recommend.dto.DetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.dto.FollowupDetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.dto.InitDetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionEffectivenessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 处方有效性统计表 前端控制器
 * </p>
 *
 * @author xushaohua
 * @since 2023-09-05
 */
@Api(tags = "处方有效性")
@RestController
@RequestMapping("/recommend/prescription/effectiveness")
public class PrescriptionEffectivenessController {

    @Autowired
    private IPrescriptionEffectivenessService prescriptionEffectivenessService;

    /**
     * 判定处方有效性：当前支持BD或者健管
     *
     * @param determineEffectivenessDTO
     * @return
     */
    @PostMapping("/determineOrUpdateEffectiveness")
    @ApiOperation(value = "判定处方有效性：当前支持BD或者健管", httpMethod = "POST")
    public CommonResponse<Void> determineOrUpdateEffectiveness(@RequestBody @Valid DetermineEffectivenessDTO determineEffectivenessDTO) {

        return prescriptionEffectivenessService.determineOrUpdateEffectiveness(determineEffectivenessDTO);
    }

    @GetMapping("/getDetermineSerialNumbers")
    @ApiOperation(value = "通过处方编号查询最终会同时判定的所有处方编号", httpMethod = "GET")
    public Result<List<String>> getDetermineSerialNumbers(@RequestParam ("serialNumber") String serialNumber) {

        return Result.success(prescriptionEffectivenessService.checkAndGetDetermineSerialNumbers(serialNumber));
    }

    @GetMapping("/getDetermineSerialNumbersByFollowupId")
    @ApiOperation(value = "通过随访计划ID查询最终会同时判定的所有处方编号", httpMethod = "GET")
    public CommonResponse<DeterminingSerialNumberResponse> getDetermineSerialNumbersByFollowupId(@RequestParam ("followupPlanId") Long followupPlanId) {

        return CommonResponse.success(prescriptionEffectivenessService.getDetermineSerialNumbersByFollowupId(followupPlanId));
    }

    @PostMapping("/determineEffectivenessByFollowupId")
    @ApiOperation(value = "根据随访ID判定其关联的所有处方", httpMethod = "POST")
    public CommonResponse<Void> determineEffectivenessByFollowupId(@RequestBody @Valid FollowupDetermineEffectivenessDTO dto) {

        prescriptionEffectivenessService.determineEffectivenessByFollowupId(dto);
        return CommonResponse.success();
    }

    @GetMapping("/checkDetermineEffectiveness")
    @ApiOperation(value = "根据随访ID判定其关联的所有处方是否存在", httpMethod = "GET")
    public CommonResponse<Boolean> checkDetermineEffectiveness(@RequestParam ("followupPlanId") Long followupPlanId) {

        return CommonResponse.success(prescriptionEffectivenessService.checkDetermineEffectiveness(followupPlanId));
    }

    @PostMapping("/systemDetermining")
    @ApiOperation(value = "系统判定测试入口", httpMethod = "POST")
    public CommonResponse<Void> determineEffectivenessByFollowupId(@RequestBody DetermineEffectivenessDTO determineEffectivenessDTO) {

        prescriptionEffectivenessService.systemDetermining(determineEffectivenessDTO.getRecomId());
        return CommonResponse.success();
    }

    @PostMapping("/initSystemPrescriptionEffectiveness")
    @ApiOperation(value = "处理历史数据", httpMethod = "POST")
    public CommonResponse<Integer> initSystemPrescriptionEffectiveness(@RequestBody InitDetermineEffectivenessDTO dto) {

        return CommonResponse.success(prescriptionEffectivenessService.initSystemPrescriptionEffectiveness(dto));
    }

}
