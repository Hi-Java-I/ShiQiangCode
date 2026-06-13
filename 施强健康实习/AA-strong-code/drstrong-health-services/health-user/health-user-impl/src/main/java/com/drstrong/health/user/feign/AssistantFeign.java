package com.drstrong.health.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.*;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.user.dto.request.OldOrNewPatientRequest;
import com.drstrong.health.user.vo.DiagnosisGroupVO;
import com.drstrong.health.user.vo.OldOrNewPatientVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface AssistantFeign {

    @PostMapping("/inner/assistant/findBdAccompanyOneByPhone")
    Result<BdAccompanyQueryRes> findBdAccompanyOneByPhone(@RequestBody BdAccompanyQueryReq bdAccompanyQueryReq);

    @PostMapping("/inner/assistant/scanAddBdAccompany")
    Result<Void> scanAddBdAccompany(@RequestBody BdAccompanySaveReq req);

    @PostMapping("/inner/assistant/updateBdAccompany")
    Result<Void> updateBdAccompany(@RequestBody BdAccompanyUpdateReq bdAccompanyUpdateReq);

    @PostMapping("/inner/assistant/syncRemark")
    Result<Void> syncRemark(@RequestBody BdUserRemarkUpdateRequest synergyRemark);

    @PostMapping("/inner/assistant/updateBdAccompanyExtInfoSyncStatusByIds")
    Result<Void> updateBdAccompanyExtInfoSyncStatusByIds(@RequestBody List<Long> ids);

    @GetMapping("/inner/assistant/getBdAccompanyByPrescriptionSn")
    Result<BdAccompanyQueryRes> getBdAccompanyByPrescriptionSn(@RequestParam("prescriptionSn") String prescriptionSn);

    @PostMapping("/inner/assistant/patientReceiveUpdateAccompany")
    Result<Void> patientReceiveUpdateAccompany(@RequestBody PatientCommonHandleReq req);

    @PostMapping("/inner/assistant/queryAccompanyInfo")
    Result<List<BdAccompanyQueryRes>> queryAccompanyInfo(@RequestBody BdAccompanyQueryReq req);

    @PostMapping("/inner/assistant/deleteAccompanyByIds")
    Result<Void> deleteAccompanyByIds(@RequestBody List<Long> ids);

    @PostMapping("/inner/assistant/getPatientInfoByPhone")
    Result<OldOrNewPatientVO> getPatientInfoByPhone(@RequestBody OldOrNewPatientRequest req);

    @PostMapping("/inner/assistant/updatePhone")
    Result<Void> updatePhone(@RequestBody BdAccompanyUpdateReq req);

    @GetMapping("/inner/assistant/getDiagnosisGroup")
    Result<List<DiagnosisGroupVO>> getDiagnosisGroup(@RequestParam("projectCode") String projectCode);

    @GetMapping("/inner/assistant/getDiagnosisByDiagnosisGroupCode")
    Result<List<DiagnosisVO>> getDiagnosisByDiagnosisGroupCode(@RequestParam("diagnosisGroupCode") String diagnosisGroupCode);
}
