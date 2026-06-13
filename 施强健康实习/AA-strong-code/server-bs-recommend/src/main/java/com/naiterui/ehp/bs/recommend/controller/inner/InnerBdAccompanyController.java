package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.vo.prescription.AdvanceMedicalRecordDetailVO;
import com.drstrong.health.common.vo.prescription.SimpleAdvanceMedicalRecordInfoVO;
import com.naiterui.ehp.bs.recommend.service.IAdvanceMedicalRecordService;
import com.naiterui.ehp.bs.recommend.service.IAmrRelationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/inner/accompany")
public class InnerBdAccompanyController {
    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    /**
     * 根据陪诊Id获取预病历信息
     *
     * @param accompanyPatientsRecordIds
     * @return
     */
    @PostMapping("/getByAccompanyPatientsRecordIds")
    public Result<List<SimpleAdvanceMedicalRecordInfoVO>> getByAccompanyPatientsRecordIds(@RequestBody List<Long> accompanyPatientsRecordIds) {
        List<SimpleAdvanceMedicalRecordInfoVO> byAccompanyPatientsRecordIds = advanceMedicalRecordService.getByAccompanyPatientsRecordIds(accompanyPatientsRecordIds);
        return Result.success(byAccompanyPatientsRecordIds);
    }

    /**
     * 根据量表结果ID获取预病历信息
     *
     * @param advanceScaleResultIds
     * @return
     */
    @PostMapping("/getAdvanceByScaleResultIds")
    public Result<List<SimpleAdvanceMedicalRecordInfoVO>> getAdvanceByScaleResultIds(@RequestBody List<Long> advanceScaleResultIds) {
        List<SimpleAdvanceMedicalRecordInfoVO> byAccompanyPatientsRecordIds = advanceMedicalRecordService.getAdvanceByScaleResultIds(advanceScaleResultIds);
        return Result.success(byAccompanyPatientsRecordIds);
    }

    /**
     * 根据陪诊id获取预病历数量
     *
     * @param accompanyPatientsRecordIds
     * @return
     */
    @PostMapping("/countByAccompanyPatientsRecordIds")
    public Result<List<SimpleAdvanceMedicalRecordInfoVO>> countByAccompanyPatientsRecordIds(@RequestBody List<Long> accompanyPatientsRecordIds) {
        return Result.success(advanceMedicalRecordService.countByAccompanyPatientsRecordIds(accompanyPatientsRecordIds));
    }

    /**
     * 获取医生开具处方数量
     *
     * @param req
     * @return
     */
    @PostMapping("/getDoctorRecomCount")
    public Result<Integer> getDoctorRecomCount(@RequestBody BdAccompanyQueryReq req) {
        return Result.success(prescriptionInstanceRelationService.getDoctorRecomCount(req));
    }

    /**
     * 获取患者未付款处方
     *
     * @param accompanyPatientsRecordIds
     * @return
     */
    @PostMapping("/getPatientNoPayRecordIds")
    public Result<List<SimpleAdvanceMedicalRecordInfoVO>> getPatientNoPayRecordIds(@RequestBody List<Long> accompanyPatientsRecordIds) {
        return Result.success(advanceMedicalRecordService.getPatientNoPayRecordIds(accompanyPatientsRecordIds));
    }

    /**
     * 处方认领
     *
     * @param req
     * @return
     */
    @PostMapping("/patientReceivePrescription")
    public Result<Void> patientReceivePrescription(@RequestBody PatientCommonHandleReq req) {
        return prescriptionInstanceRelationService.patientReceivePrescription(req);
    }

    /**
     * 根据处方sn获取陪诊id
     *
     * @param prescriptionSn
     * @return
     */
    @GetMapping("/getAccompanyIdByprescriptionSn")
    public Result<Long> getAccompanyIdByprescriptionSn(@RequestParam("prescriptionSn") String prescriptionSn) {
        return Result.success(amrRelationPrescriptionService.getAccompanyIdByprescriptionSn(prescriptionSn));
    }

    /**
     * 根据处方sn获取预病历信息
     *
     * @param prescriptionSn
     * @return
     */
    @GetMapping("/getAdvanceMedicalRecordByPrescriptionSn")
    public Result<AdvanceMedicalRecordDetailVO> getAdvanceMedicalRecordByPrescriptionSn(@RequestParam("prescriptionSn") String prescriptionSn) {
        return Result.success(amrRelationPrescriptionService.getAdvanceMedicalRecordByPrescriptionSn(prescriptionSn));
    }

    /**
     * 失效预病历
     *
     * @param id
     * @return
     */
    @PostMapping("/loseEfficacyAdvanceMedicalRecordById")
    public Result<Void> loseEfficacyAdvanceMedicalRecordById(@RequestBody Long id) {
        advanceMedicalRecordService.loseEfficacyAdvanceMedicalRecordById(id);
        return Result.success();
    }
}
