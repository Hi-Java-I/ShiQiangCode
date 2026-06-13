package com.naiterui.ehp.bs.recommend.controller.combination;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.CombinationRecommendDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.dto.RepairVirtualCombinationDTO;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionV2Service;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionVirtualService;
import com.naiterui.ehp.bs.recommend.util.CombinationUtil;
import com.naiterui.ehp.bs.recommend.util.PageUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/6/25 17:22
 * @ClassName: CombinationPrescriptionV2Controller
 * @Description : 推荐方Controller
 */
@Api(tags = "推荐方主体相关controller")
@RestController
@RequestMapping("/combination/main/v2")
@Slf4j
public class CombinationPrescriptionV2Controller {

    @Resource
    private ICombinationPrescriptionV2Service combinationPrescriptionV2Service;

    @Resource
    private CombinationUtil combinationUtil;

    @Resource
    private ICombinationPrescriptionVirtualService combinationPrescriptionVirtualService;

    @ApiOperation("【医生端】开方推荐药品列表")
    @PostMapping("/recommended/list")
    public Result<List<PrescriptionRecommendedVO>> recommendedListV2(@RequestBody @Valid PrescriptionRecommendedReq prescriptionRecommendedReq) {
        combinationUtil.checkCombinationReqToDoctor(prescriptionRecommendedReq);
        return Result.success(combinationPrescriptionV2Service.combinationRecommendedList(prescriptionRecommendedReq));
    }

    @ApiOperation("空中药房—推荐方列表")
    @PostMapping("/air-pharmacy/combination-prescription/page")
    public Result<PageResult<PrescriptionRecommendedVO>> queryCombinationPageForAirPharmacy(@RequestBody PrescriptionRecommendedReq prescriptionRecommendedReq) {
        if (ObjectUtil.isNull(prescriptionRecommendedReq)) {
            return Result.success(PageUtil.newPageResult(PageUtil.newPage(Lists.newArrayList(), prescriptionRecommendedReq)));
        }
        combinationUtil.checkCombinationReqToDoctor(prescriptionRecommendedReq);
        return Result.success(PageUtil.newPageResult(combinationPrescriptionV2Service.queryCombinationPageForAirPharmacy(prescriptionRecommendedReq)));
    }

    @ApiOperation("【医生端】获取推荐药品详情(协定方/推荐处方/活动套餐/健康药品/单药品)v2")
    @GetMapping("/recommendedPrescriptionDetail")
    public Result<CombinationRecommendDetailVO> recommendedPrescriptionDetailV2(@RequestParam("businessType") Integer businessType,
                                                                                @RequestParam("combinationSn") String combinationSn,
                                                                                @RequestParam(value = "checkCombinationFlag", required = false, defaultValue = "false") Boolean checkCombinationFlag) {
        Long ucDoctorId = UserUtil.getUserId();
        return Result.success(combinationPrescriptionV2Service.combinationRecommendedDetail(businessType, combinationSn, checkCombinationFlag, ucDoctorId));
    }

    @ApiOperation("空中药房—搜索查询推荐方")
    @PostMapping("/air-pharmacy/searchCombinationPrescriptionPage")
    public ResponseVO<PageResult<PrescriptionRecommendedVO>> searchCombinationPrescriptionPageByAirPharmacy(@RequestBody PrescriptionRecommendedReq prescriptionRecommendedReq) {
        if (ObjectUtil.isNull(prescriptionRecommendedReq.getCurrentRoleId())) {
            prescriptionRecommendedReq.setCurrentRoleId(UserUtil.getRole());
        }
        return PublicService.returnResponseVO(PageUtil.newPageResult(combinationPrescriptionV2Service.searchCombinationPrescriptionPageByAirPharmacy(prescriptionRecommendedReq)));
    }

    @ApiOperation("修复保存虚拟推荐方")
    @PostMapping("/repairSaveVirtualCombination")
    public Result<Void> repairSaveVirtualCombination(@RequestBody RepairVirtualCombinationDTO dto) {
        combinationPrescriptionVirtualService.repairVirtualCombination(dto);
        return Result.success();
    }
}
