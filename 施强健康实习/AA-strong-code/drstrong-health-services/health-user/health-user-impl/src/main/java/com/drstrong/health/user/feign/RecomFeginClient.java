package com.drstrong.health.user.feign;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleInfoDTO;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleQueryDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.vo.AmrRelationPrescriptionVO;
import com.drstrong.health.common.vo.ConvertDiagnosisDataVO;
import com.drstrong.health.common.vo.combination.CheckPrescriptionOrSkuInfoVO;
import com.drstrong.health.common.vo.prescription.SimpleAdvanceMedicalRecordInfoVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * @author guoyongxiang
 * @date 2019-06-28 15:26
 * @since 1.0.0
 */
@FeignClient(name = ServiceNameConstants.RECOMMEND)
public interface RecomFeginClient {

    /**
     * 修改电子签名通知手机号
     *
     * @param doctorId
     * @param phone
     * @return
     */
    @PostMapping("inner/dr/recom/esign/phone/modify")
    void esignPhoneModify(@RequestParam("doctorId") Long doctorId, @RequestParam("phone") String phone);

    /**
     * 获取用药周期
     * @param medicationCycleQueryDTO
     * @return
     */
    @PostMapping("/medication/cycle/list")
    @ApiOperation(value = "获取医患用药周期", notes = "获取医患用药周期", httpMethod = "POST")
    Result<List<MedicationCycleInfoDTO>> queryMedicationCycleByConditon(@RequestBody MedicationCycleQueryDTO medicationCycleQueryDTO);


    /**
     * 获取处方信息
     * @param serialNumbers
     * @return
     */
    @GetMapping("/recom/getRecommendBySerialNumbers")
    @ApiOperation(value = "获取处方信息", notes = "获取处方信息", httpMethod = "GET")
    Result<List<MedicationRecommendDTO>> getRecommendBySerialNumbers(@RequestParam("serialNumbers") List<String> serialNumbers);

    /**
     * 获取用药周期-- 根据创建时间查数据
     * @param medicationCycleQueryDTO
     * @return
     */
    @PostMapping("/medication/cycle/condition/list")
    @ApiOperation(value = "获取医患用药周期", notes = "获取医患用药周期", httpMethod = "POST")
    Result<List<MedicationCycleInfoDTO>> queryMedicationCycleByConditonList(@RequestBody MedicationCycleQueryDTO medicationCycleQueryDTO);

    @PostMapping("/inner/accompany/patientReceivePrescription")
    @ApiOperation(value = "认领处方", notes = "认领处方", httpMethod = "POST")
    Result<Void> patientReceivePrescription(@RequestBody PatientCommonHandleReq req);

    @ApiOperation(value = "合并预病历", httpMethod = "POST")
    @PostMapping("/inner/recommend/margeAdvanceMedicalRecord")
    Result<Void> margeAdvanceMedicalRecord(@RequestBody List<Long> accompanyPatientsRecordIds);

    @ApiOperation(value = "获取预病历关联的处方sn", httpMethod = "POST")
    @PostMapping("/inner/recommend/getPrescriptionSnListByAccompanyPatientsRecordIds")
    Result<List<AmrRelationPrescriptionVO>> getPrescriptionSnListByAccompanyPatientsRecordIds(@RequestBody List<Long> accompanyPatientsRecordIds);

    @PostMapping("/inner/recommend/prescription/queryParentByInstanceSns")
    @ApiOperation(value = "查询父处方信息", httpMethod = "POST")
    Result<List<PrescriptionInstanceRelationResponse>> queryParentByInstanceSns(@RequestBody Set<String> instanceSns);

    @PostMapping("/inner/recommend/prescription-instance-relation/list-by-instanceSn")
    @ApiOperation(value = "查询处方实例关系信息", httpMethod = "POST")
    Result<List<PrescriptionInstanceRelationResponse>> listByInstanceSnList(@RequestBody Set<String> instanceSnList);

    @PostMapping("/inner/recommend/prescription/batchQueryParentSnTime")
    @ApiOperation(value = "查询处方的父处方开方时间", httpMethod = "POST")
    Result<Map<String, Long>> batchQueryParentSnTime(@RequestBody Set<String> instanceSns);

    @PostMapping("/inner/main/prescription/getPrescriptionInfoOrSkuInfoMap")
    @ApiOperation(value = "查询code对应的sku信息或者协定方信息（效率快，参数少）", httpMethod = "POST")
    Result<Map<String, CheckPrescriptionOrSkuInfoVO>> getPrescriptionInfoOrSkuInfoMap(@RequestBody List<String> codeList);

    @PostMapping("/inner/accompany/getAdvanceByScaleResultIds")
    @ApiOperation(value = "根据量表结果ID获取预病历信息", httpMethod = "POST")
    Result<List<SimpleAdvanceMedicalRecordInfoVO>> getAdvanceByScaleResultIds(@RequestBody List<Long> scaleResultIds);

    /**
     * true上架，false下架
     *
     * @param combinationIdList
     * @return
     */
    @PostMapping("/inner/main/prescription/checkCombinationStatus")
    @ApiOperation(value = "校验推荐方状态及其药品状态", httpMethod = "POST")
    Result<Boolean> checkCombinationStatus(@RequestBody List<Long> combinationIdList);

    @ApiOperation(value = "转换诊断or证型数据", httpMethod = "GET")
    @GetMapping("/inner/diagnosis/convertDiagnosisData")
    Result<Map<String, DiagnosisVO>> convertDiagnosisData(@RequestBody ConvertDiagnosisDataVO convertDiagnosisDataVO);
}
