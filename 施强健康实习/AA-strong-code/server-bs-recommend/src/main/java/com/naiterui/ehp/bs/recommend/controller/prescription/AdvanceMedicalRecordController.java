package com.naiterui.ehp.bs.recommend.controller.prescription;


import com.drstrong.health.common.enums.AdvanceMedicalRecordStateEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.PendingProcessingAmrVO;
import com.drstrong.health.common.vo.prescription.AdvanceMedicalRecordDetailVO;
import com.naiterui.ehp.bs.recommend.dto.*;
import com.naiterui.ehp.bs.recommend.service.IAdvanceMedicalRecordService;
import com.naiterui.ehp.bs.recommend.vo.ShareMedicationRecommendationVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * <p>
 * 预病历表 前端控制器
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-04-29
 */
@RestController
@RequestMapping("/advanceMedicalRecord")
public class AdvanceMedicalRecordController {

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @ApiOperation("【BD端】-新建预病历")
    @PostMapping("/save")
    public Result<Void> saveAdvanceMedicalRecord(@RequestBody @Valid AdvanceMedicalRecordDTO medicalRecordDTO) {
        SaveAdvanceMedicalRecordDTO saveAdvanceMedicalRecordDTO = advanceMedicalRecordService.saveAdvanceMedicalRecord(medicalRecordDTO);
        // 如果是自动审核预病历，需要异步自动开方
        if (Boolean.TRUE.equals(saveAdvanceMedicalRecordDTO.getAutoAdvanceMedicalRecord())) {
            advanceMedicalRecordService.sendAutoAdvanceMedicalRecordMq(saveAdvanceMedicalRecordDTO);
        }
        return Result.success();
    }

    @ApiOperation("【医生端】-取消预病历")
    @PostMapping("/cancel")
    public Result<PendingProcessingAmrVO> cancelAdvanceMedicalRecord(@RequestBody AdvanceMedicalRecordDTO medicalRecordDTO) {
        return Result.success(advanceMedicalRecordService.updateAdvanceMedicalRecordStateById(medicalRecordDTO.getAdvanceMedicalRecordId(), AdvanceMedicalRecordStateEnum.REJECT.getValue()));
    }

    @ApiOperation("【销售端】-预病历详情")
    @GetMapping("/getById")
    public Result<AdvanceMedicalRecordDetailVO> getAdvanceMedicalRecordInfo(@RequestParam("id") Long id) {
        return Result.success(advanceMedicalRecordService.getAdvanceMedicalRecordInfoById(id));
    }

    @ApiOperation("【医生端】-新建用药建议")
    @PostMapping("/saveMedicationRecommendation")
    public Result<Long> saveMedicationRecommendation(@RequestBody AdvanceMedicationRecommendationDTO medicationRecommendationDTO) {
        medicationRecommendationDTO.setUcUserId(UserUtil.getUserId());
        return Result.success(advanceMedicalRecordService.saveMedicationRecommendation(medicationRecommendationDTO));
    }

    @ApiOperation("【医生端】-分享用药建议")
    @PostMapping("/shareMedicationRecommendation")
    public Result<ShareMedicationRecommendationVO> shareMedicationRecommendation(@RequestBody ShareMedicationRecommendationDTO medicationRecommendationDTO) {
        medicationRecommendationDTO.setUcUserId(UserUtil.getUserId());
        return Result.success(advanceMedicalRecordService.shareMedicationRecommendation(medicationRecommendationDTO));
    }

    @ApiOperation("【医生端】-判断用药建议是否认领")
    @GetMapping("/checkMedicationRecommendationClaimed")
    public Result<Boolean> checkMedicationRecommendationClaimed(@RequestParam("medicationRecommendationId") Long medicationRecommendationId) {
        return Result.success(advanceMedicalRecordService.checkMedicationRecommendationClaimed(medicationRecommendationId));
    }

    @ApiOperation("【医助端】-分享用药建议")
    @PostMapping("/shareMedicationRecommendation-bd")
    public Result<ShareMedicationRecommendationVO> shareMedicationRecommendationBD(@RequestBody ShareMedicationRecommendationDTO medicationRecommendationDTO) {
        return Result.success(advanceMedicalRecordService.shareMedicationRecommendation(medicationRecommendationDTO));
    }

    @ApiOperation("【患者端】-新建量表测评预病历")
    @PostMapping("/saveScaleCenterAdvanceMedicalRecord")
    public Result<Void> saveScaleCenterAdvanceMedicalRecord(@RequestBody ScaleCenterAdvanceMedicalRecordDTO dto) {
        advanceMedicalRecordService.saveScaleCenterAdvanceMedicalRecord(dto);
        return Result.success();
    }
}

