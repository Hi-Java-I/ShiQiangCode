package com.naiterui.ehp.bs.recommend.controller.prescription;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.request.prescription.QueryAgreementRequest;
import com.drstrong.health.common.response.prescription.AgreementPrescriptionResponse;
import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionBusinessRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 处方业务关联表 前端控制器
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-12-15
 */
@RestController
@Slf4j
@RequestMapping("/inner/prescription-business-relation")
public class InnerPrescriptionBusinessRelationController {

    @Resource
    private IPrescriptionBusinessRelationService IPrescriptionBusinessRelationService;

    @Resource
    private IPrescriptionService prescriptionService;

    @ApiOperation("保存处方关联表")
    @PostMapping("/saveList")
    public ResponseVO<Void> saveList(@RequestBody List<PrescriptionBusinessRelationRequest> relationRequests) {
        log.info("invoke saveList request:{}", relationRequests);
        IPrescriptionBusinessRelationService.saveList(relationRequests);
        return PublicService.returnResponseVO();
    }

    @ApiOperation("通过BusinessCode更新")
    @PostMapping("/updateByBusinessCode")
    public ResponseVO<Void> updateByBusinessCode(@RequestBody List<PrescriptionBusinessRelationRequest> relationRequests) {
        log.info("invoke updateByBusinessCode request:{}", relationRequests);
        IPrescriptionBusinessRelationService.updateByBusinessCode(relationRequests);
        return PublicService.returnResponseVO();
    }

    @ApiOperation("通过BusinessCode删除")
    @PostMapping("/deleteByBusinessCode")
    public ResponseVO<Void> deleteByBusinessCode(@RequestParam("businessCode") String businessCode) {
        log.info("invoke deleteByBusinessCode request:{}", businessCode);
        IPrescriptionBusinessRelationService.deleteByBusinessCode(businessCode);
        return PublicService.returnResponseVO();
    }


    @ApiOperation("查询处方关联表")
    @PostMapping("/selectByPrescriptionBusinessRelationRequest")
    public ResponseVO<List<PrescriptionBusinessRelationResponse>> selectByPrescriptionBusinessRelationRequest(@RequestBody PrescriptionBusinessRelationRequest relationRequests) {
        log.info("invoke selectByPrescriptionBusinessRelationRequest request:{}", relationRequests);
        return PublicService.returnResponseVO(IPrescriptionBusinessRelationService.selectByPrescriptionBusinessRelationRequest(relationRequests));
    }

    @ApiOperation(value = "【内部调用】-处方模板使用校验")
    @PostMapping("/queryByAgreementRequest")
    public Result<List<AgreementPrescriptionResponse>> queryByAgreementRequest(@RequestBody QueryAgreementRequest queryAgreementRequest) {
        return Result.success(prescriptionService.queryByAgreementRequest(queryAgreementRequest));
    }

}
