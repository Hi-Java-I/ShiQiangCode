package com.drstrong.health.order.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.recommend.WesternMedicationDrugCycleDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanOnlineReq;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanReq;
import com.drstrong.health.common.request.prescription.QuerySimpleByInstanceIdRequest;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.drstrong.health.common.vo.recom.WesternMedicationDrugCycleVO;
import com.drstrong.health.order.model.dto.MedicationDiagnosisDTO;
import com.drstrong.health.order.model.old.DrMedicationRecomDiagnosis;
import com.drstrong.health.order.model.old.PrescriptionInstanceRelation;
import com.drstrong.health.order.model.old.RecommendInfoVO;
import com.drstrong.health.order.model.vo.MedicationRecomInfoVO;
import com.drstrong.health.order.model.vo.OrderMedicationRecomDrugCycleVO;
import com.naiterui.ehp.bp.bo.b2c.mall.HealthPrescriptionVO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomDetailBO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.apache.ibatis.annotations.Param;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@FeignClient(name = ServiceNameConstants.RECOMMEND)
public interface IRecommendFeignClient {

    @RequestMapping(value = "/inner/health/prescription/getHealthPrescription", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    Result<List<HealthPrescriptionVO>> getHealthPrescription(@RequestParam("recomIds") Set<Long> recomIds);

    @RequestMapping(value = "/inner/recommend/list", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    List<MedicationRecomBO> getRecomList(@RequestParam("recomIds") String recomIds);

    @RequestMapping(value = "/inner/recommend/diagnosis/findByRecommendId", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    List<DiagnosisBO> findByRecommendId(@RequestParam("recommendId") Long recommendId);

    @RequestMapping(value = "/inner/recommend/recomdetail", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    List<MedicationRecomDetailBO> getRecomDetailList(@RequestParam("recomIds") String recomIds);

    @RequestMapping(value = "/inner/recommend/getRecomInfo", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    MedicationRecomInfoVO getRecomInfo(@RequestParam("recomId") Long recomId);

    @RequestMapping(value = "/inner/main/prescription/queryConsultIdByInstanceSn", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    Result<Map<String, Long>> queryConsultIdByInstanceId(@RequestBody List<String> instanceSnList);

    @ApiOperation(value = "获取处方状态", httpMethod = "POST")
    @RequestMapping(value = "/inner/main/prescription/getByInstantIds", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    Result<Map<Long, PrescriptionSimpleInstanceBO>> getByInstantIds(@RequestBody List<Long> instanceIdList);

    @RequestMapping(value = "/inner/main/prescription/query-by-instantId", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiOperation(value = "获取处方状态（包含中西药处方、健康用品）", httpMethod = "POST")
    Result<List<PrescriptionSimpleInstanceBO>> getByInstantIds(@RequestBody QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest);

    @PostMapping("/inner/main/prescription/querySimpleByParentSn")
    @ApiOperation(value = "根据父处方编号获取处方实例", httpMethod = "POST")
    Result<Map<String, List<PrescriptionSimpleInstanceBO>>> querySimpleByParentSn(@RequestBody List<String> parentSn);

    @PostMapping("/inner/main/prescription/queryAllUnionPrescriptionByInstantIds")
    @ApiOperation(value = "根据处方实例id查询数据", httpMethod = "POST")
    Result<Map<String, List<PrescriptionSimpleInstanceBO>>> queryAllUnionPrescriptionByInstantIds(@RequestBody List<Long> instantIds);

    /**
     * 订单妥投通知
     */
    @RequestMapping(value = "/inner/assist/order/complete", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseVO<Void> orderCompleteNotify(@RequestParam("orderId") Long orderId, @RequestParam("orderSN") String orderSN, @RequestParam("recomIds") String recomIds);

    /**
     * 通过处方编号批量查询
     *
     * @param prescriptionSnList
     * @return
     */
    @PostMapping(value = "/inner/chinese/prescription/getMapByPrescriptionSnList", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiOperation(value = "获取中药处方扩展信息List", httpMethod = "POST")
    Map<String, ChinesePrescriptionInfoVO> getMapByPrescriptionSnList(@RequestBody List<String> prescriptionSnList);


    @GetMapping("/inner/calculation/specialDataConfiguration/getBusinessByScene")
    Result<List<String>> getBusinessByScene(@RequestParam("businessScene") String businessScene);

    @PostMapping("/inner/calculation/recommend/getRecommendInfoByBusinessIds")
    Result<Map<Long, RecommendInfoVO>> getRecommendInfoByBusinessIds(@RequestBody List<Long> businessIds);

    @GetMapping("/inner/recommend/prescription/queryByInstanceSn")
    Result<PrescriptionInstanceRelation> queryByInstanceSn(@RequestParam("instanceSn") String instanceSn);

    @ApiOperation("根据处方号查询诊断")
    @PostMapping("/inner/diagnosis/listDiagnosisBySerialNumber")
    Result<List<DrMedicationRecomDiagnosis>> listDiagnosisBySerialNumber(@RequestBody MedicationDiagnosisDTO medicationDiagnosisDTO);

    @ApiOperation("根据处方号查询诊断")
    @PostMapping("/inner/postsale/medication/getMedicationDrugCycleBySerialNumbers")
    Result<List<OrderMedicationRecomDrugCycleVO>> getMedicationDrugCycleBySerialNumbers(@RequestBody List<String> serialNumbers);

    @ApiOperation("西药，查询prescription_instance_medication_policy，根据serial_number+source_code+sku_code获取周期")
    @PostMapping("/inner/postsale/medication//getWesternMedicationDrugCycle")
    Result<List<WesternMedicationDrugCycleVO>> getWesternMedicationDrugCycle(@RequestBody List<WesternMedicationDrugCycleDTO> cycleDTOList);

    @ApiOperation("处理线上药品签收 更新用药周期计划 @Since 心身临观")
    @PostMapping(value = "/inner/medicationCyclePlan/onlineSign", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Result<Void> onlineSignMedicationCyclePlan(@RequestBody List<MedicationCyclePlanReq> reqs);

    @ApiOperation("线上处方周期计划-购买阶段更新 @Since 心身临观")
    @PostMapping(value = "/inner/medicationCyclePlan/onlinePurchase", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Result<Void> handleOnlineMedicationCyclePlanPurchase(@RequestBody List<MedicationCyclePlanOnlineReq> reqs);

}
