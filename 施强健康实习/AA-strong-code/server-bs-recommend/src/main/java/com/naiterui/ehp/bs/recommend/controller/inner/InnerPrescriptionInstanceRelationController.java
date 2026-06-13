package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.dto.cure.RevisitRemindInfoAndPatientInfoDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.PrescriptionInstanceRequest;
import com.drstrong.health.common.response.prescription.ParentPreInstanceRelationResponse;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.order.model.old.prescription.request.QueryRecommendDetailRequest;
import com.naiterui.ehp.bp.bo.recommend.vo.RecommendIdAndSnVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.facade.PrescriptionInstanceRelationFacade;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2024/9/3 11:13
 */
@Api(tags = "处方实例关联关系 内部接口")
@RestController
@Slf4j
@RequestMapping("/inner/recommend/prescription-instance-relation")
public class InnerPrescriptionInstanceRelationController {

    @Resource
    PrescriptionInstanceRelationFacade prescriptionInstanceRelationFacade;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @PostMapping("/list-by-parentSn")
    public Result<List<PrescriptionInstanceRelationResponse>> listByParentSn(@RequestBody Set<String> parentInstanceSnList) {
        List<PrescriptionInstanceRelationResponse> instanceRelationResponseList = prescriptionInstanceRelationFacade.listByParentSn(parentInstanceSnList);
        return Result.success(instanceRelationResponseList);
    }

    @PostMapping("/list-by-instanceSn")
    public Result<List<PrescriptionInstanceRelationResponse>> listByInstanceSnList(@RequestBody Set<String> instanceSnList) {
        List<PrescriptionInstanceRelationResponse> instanceRelationResponseList = prescriptionInstanceRelationFacade.listByInstanceSnList(instanceSnList);
        return Result.success(instanceRelationResponseList);
    }

    @PostMapping("/query-recommend-id-and-sn")
    public Result<List<RecommendIdAndSnVO>> queryRecommendIdAndSn(@RequestBody QueryRecommendDetailRequest queryRecommendDetailRequest) {
        List<RecommendIdAndSnVO> recommendIdAndSnVOS = prescriptionInstanceRelationFacade.queryRecommendIdAndSn(queryRecommendDetailRequest);
        return Result.success(recommendIdAndSnVOS);
    }

    @PostMapping("/queryParentPrescriptionInstance/list")
    public Result<List<ParentPreInstanceRelationResponse>> queryParentPrescriptionInstance(@RequestBody PrescriptionInstanceRequest request) {
        return Result.success(prescriptionInstanceRelationFacade.queryParentPrescriptionInstance(request));
    }

    @PostMapping("/updateDataForPatientImproveInformation")
    @ApiOperation("用药建议——患者完善信息更新处方信息")
    public Result<Void> updateDataForPatientImproveInformation(@RequestBody RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO) {
        prescriptionInstanceRelationService.updateDataForPatientImproveInformation(revisitRemindInfoAndPatientInfoDTO);
        return Result.success();
    }

    @PostMapping("/advanceRecommendation/preSaveReserveInfo")
    @ApiOperation("用药建议——预保存预约单")
    public Result<Void> preSaveReserveInfoForAdvice(@RequestParam("parentSn") String parentSn) {
        prescriptionInstanceRelationService.preSaveReserveInfoForAdvice(parentSn);
        return Result.success();
    }


    @PostMapping("/closeFollowupByInstanceSnList")
    public Result<Void> closeFollowupByInstanceSnList(@RequestBody Set<String> instanceSnList) {
        prescriptionInstanceRelationFacade.closeFollowupByInstanceSnList(instanceSnList);
        return Result.success();
    }

    @ApiOperation("校验是否存在治疗方案（排除健康辅助方）")
    @GetMapping("/checkExistByTreatment")
    @ResponseBody
    public ResponseVO<Boolean> checkExistByTreatment(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                     @RequestParam("ucPatientId") Long ucPatientId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescriptionInstanceRelationService.checkExistByTreatment(ucDoctorId, ucPatientId));
    }

    @ApiOperation("查询就诊人ID 根据instanceSn")
    @GetMapping("/profileIdByInstanceSn")
    @ResponseBody
    public ResponseVO<Long> profileIdByInstanceSn(@RequestParam("instanceSn") String instanceSn) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescriptionInstanceRelationService.profileIdByInstanceSn(instanceSn));
    }
}
