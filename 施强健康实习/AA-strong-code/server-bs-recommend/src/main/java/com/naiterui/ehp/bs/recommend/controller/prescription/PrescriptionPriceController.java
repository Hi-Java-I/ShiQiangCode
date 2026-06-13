package com.naiterui.ehp.bs.recommend.controller.prescription;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.strong.common.utils.CollectionUtils;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.TreatmentPlanPriceRequest;
import com.drstrong.health.common.response.prescription.TreatmentPlanPriceResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.finance.remote.api.response.RecommendSkuInfoResponse;
import com.drstrong.health.finance.remote.api.response.RecommendSkuPriceResponse;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.prescription.ChinesePrescriptionInfoEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomDetailEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionSkuDetailEntity;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.prescription.IChinesePrescriptionInfoService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionRecomDetailService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author wangjian
 * @Date 2024/11/20 9:19
 */
@Api(tags = "查询协定方和推荐处方的价格")
@RestController
@RequestMapping("/prescription/price")
@Slf4j
public class PrescriptionPriceController {

    @Autowired
    private IChinesePrescriptionInfoService iChinesePrescriptionInfoService;

    @Autowired
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Autowired
    private IPrescriptionRecomDetailService prescriptionRecomDetailService;

    @Resource
    private IPrescriptionInstanceServicePolicyService instanceServicePolicyService;

    @ApiOperation("查询协定方价格")
    @PostMapping("/Chinese")
    public Result<List<RecommendSkuPriceResponse>> queryChinesePriceBySkuCode(@RequestBody  List<String> skuCodes)  {
        if (CollectionUtil.isEmpty(skuCodes)){
            return  Result.success(Collections.emptyList());
        }
        List<ChinesePrescriptionInfoEntity> list = iChinesePrescriptionInfoService.queryByPrescriptionSnList(skuCodes);
        //遍历list，把price和编号封装到另一个list中
        ArrayList<RecommendSkuPriceResponse> result = new ArrayList<>();
        if(CollectionUtil.isEmpty(list)){
            return  Result.success(Collections.emptyList());
        }
        for (ChinesePrescriptionInfoEntity entity : list) {
            RecommendSkuPriceResponse skuPriceResponse = new RecommendSkuPriceResponse();
            skuPriceResponse.setSkuCode(entity.getPrescriptionSn());
            skuPriceResponse.setSkuPrice(new BigDecimal(entity.getPrice()));
            result.add(skuPriceResponse);
        }
        return Result.success(result);
    }

    @ApiOperation("查询推荐处方价格")
    @PostMapping("/skuDetail")
    public Result<List<RecommendSkuPriceResponse>> querySkuDetailBySkuCode(@RequestBody List<String> skuCodes)  {
        if (CollectionUtil.isEmpty(skuCodes)){
            return  Result.success(Collections.emptyList());
        }

        ArrayList<RecommendSkuPriceResponse> result = new ArrayList<>();

        List<PrescriptionRecommendedDetailVO> recommendedPrice = prescriptionRecommendService.getRecommendedPrice(skuCodes);
        if (CollectionUtil.isEmpty(recommendedPrice)) {
            return Result.success(Collections.emptyList());
        }
        for (PrescriptionRecommendedDetailVO prescriptionRecommendedDetailVO : recommendedPrice) {
            BigDecimal totalPrice;
            if (Objects.isNull(prescriptionRecommendedDetailVO)) {
                totalPrice = new BigDecimal(0);
            } else {
                totalPrice = prescriptionRecommendedDetailVO.getTotalPrice();
            }
            result.add(new RecommendSkuPriceResponse().setSkuCode(prescriptionRecommendedDetailVO.getBusinessCode()).setSkuPrice(totalPrice));
        }

        return Result.success(result);
    }
    @ApiOperation("查询推荐套餐sku的信息")
    @PostMapping("/skuInfo")
    public Result<List<RecommendSkuInfoResponse>> querySkuInfoBySkuCode(@RequestBody  List<String> prescriptionSns)  {
        if (CollectionUtil.isEmpty(prescriptionSns)){
            return  Result.success(Collections.emptyList());
        }
        ArrayList<RecommendSkuInfoResponse> result = new ArrayList<>();

        List<PrescriptionRecomEntity> prescriptionRecomEntities = prescriptionRecommendService.selectListByPrescriptionSns(prescriptionSns);
        //把prescriptionRecomEntities按照id分组
        Map<Long, List<PrescriptionRecomEntity>> map = prescriptionRecomEntities.stream().collect(Collectors.groupingBy(PrescriptionRecomEntity::getId));
        if (CollectionUtil.isEmpty(prescriptionRecomEntities)) {
            return Result.success(Collections.emptyList());
        }
        //把prescriptionRecomEntities中的id取出来
        List<Long> prescriptionRecomIds = ListUtil.toList(prescriptionRecomEntities).stream().map(PrescriptionRecomEntity::getId).collect(Collectors.toList());
        List<PrescriptionRecomDetailEntity> list = prescriptionRecomDetailService.getByPrescriptionRecomIds(prescriptionRecomIds);
        if(CollectionUtil.isEmpty(prescriptionRecomEntities)){
            return Result.success(Collections.emptyList());
        }
        for (PrescriptionRecomDetailEntity p : list){
            result.add(new RecommendSkuInfoResponse().setSkuCode(p.getMedicineCode())
                    .setSkuNumber(new BigDecimal(p.getMedicineNum())).setPrescriptionSn(map.get(p.getPrescriptionRecomId()).get(0).getPrescriptionSn()));
        }

        return Result.success(result);
    }


    @ApiOperation("治疗方案价格")
    @PostMapping("/treatmentPlanPrice")
    public Result<TreatmentPlanPriceResponse> queryTreatmentPlanPrice(@RequestBody TreatmentPlanPriceRequest request) {
        return Result.success(instanceServicePolicyService.queryTreatmentPlanPrice(request));
    }

    @ApiOperation("获取诊后病程管理费列表")
    @GetMapping("/queryCourseDiseaseServiceFee")
    public Result<List<ServicePackageDetailVO>> queryCourseDiseaseServiceFee(@RequestParam("policyFee") BigDecimal policyFee, @RequestParam(value = "lastParentSn", required = false) String lastParentSn) {
        return Result.success(instanceServicePolicyService.queryCourseDiseaseServiceFee(policyFee, lastParentSn, UserUtil.getUserId()));
    }

    @ApiOperation("【BD端】获取诊后病程管理费列表")
    @GetMapping("/queryCourseDiseaseServiceFee/BD")
    public Result<List<ServicePackageDetailVO>> queryCourseDiseaseServiceFee(@RequestParam("policyFee") BigDecimal policyFee,
                                                                             @RequestParam(value = "lastParentSn", required = false) String lastParentSn,
                                                                             @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(instanceServicePolicyService.queryCourseDiseaseServiceFee(policyFee, lastParentSn, ucDoctorId));
    }
}
