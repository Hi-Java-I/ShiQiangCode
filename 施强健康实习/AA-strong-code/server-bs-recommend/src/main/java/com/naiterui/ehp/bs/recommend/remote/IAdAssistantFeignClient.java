package com.naiterui.ehp.bs.recommend.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.request.bd.BdAccompanySaveReq;
import com.drstrong.health.common.request.bd.BdAccompanyUpdateReq;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.request.prescription.AgreementSaleReq;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.vo.prescription.AgreementSaleVO;
import com.drstrong.health.user.vo.BsUserDoctorVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface IAdAssistantFeignClient {

    @ApiOperation("通过续方ID完成工单")
    @PostMapping("/inner/workOrder/completeWorkerOrderByRequireMedicationId")
    Result<Void> completeWorkerOrderByRequireMedicationId(@RequestParam("requireMedicationId") Long requireMedicationId);

    @ApiOperation("获取协定方七日内的销量")
    @PostMapping("/inner/assistant/getAgreementSaleInfo")
    List<AgreementSaleVO> getAgreementSaleInfo(@RequestBody AgreementSaleReq agreementSaleReq);

    @ApiOperation("根据医生信息查询关联BD的组织架构信息")
    @GetMapping("/inner/assistant/getAllBdAndLeaderInfoByDoctorInfo")
    Result<List<EventUser>> getAllBdAndLeaderInfoByDoctorInfo(@RequestParam(value = "doctorId") Long doctorId);

    @ApiOperation("根据id查询陪诊患者信息")
    @GetMapping("/inner/assistant/queryBdAccompanyById")
    Result<BdAccompanyQueryRes> queryBdAccompanyById(@RequestParam(value = "id") Long id);

    @ApiOperation("根据id查询陪诊患者信息")
    @GetMapping("/inner/assistant/queryBdAccompanyByIdV2")
    Result<BdAccompanyQueryRes> queryBdAccompanyByIdV2(@RequestParam(value = "id") Long id);

    @GetMapping("/inner/assistant/queryBdAccompanyByIds")
    Result<List<BdAccompanyQueryRes>> queryBdAccompanyByIds(@RequestParam(value = "ids") List<Long> ids);

    @ApiOperation("更新陪诊患者信息")
    @PostMapping("/inner/assistant/updateBdAccompany")
    Result<Void> updateBdAccompany(@RequestBody BdAccompanyUpdateReq req);

    @ApiOperation("医生端/患者端IM补充诊疗记录确认线下复诊时加入陪诊列表")
    @PostMapping("/inner/assistant/confirmVisitDateAddBdAccompany")
    Result<Void> confirmVisitDateAddBdAccompany(@RequestBody BdAccompanySaveReq bdAccompanySaveReq);

    @ApiOperation("处方认领不同手机号更新陪诊列表信息")
    @PostMapping("/inner/assistant/patientReceiveUpdateAccompany")
    Result<Void> patientReceiveUpdateAccompany(@RequestBody PatientCommonHandleReq req);

    @ApiOperation("通过处方sn查询陪诊信息")
    @GetMapping("/inner/assistant/getBdAccompanyByPrescriptionSn")
    Result<BdAccompanyQueryRes> getBdAccompanyByPrescriptionSn(@RequestParam(value = "prescriptionSn") String prescriptionSn);

    @ApiOperation("查询陪诊列表")
    @PostMapping("inner/assistant/queryList")
    Result<List<BdAccompanyQueryRes>> queryList(@RequestBody BdAccompanyQueryReq req);

    @ApiOperation("获取bd绑定医生")
    @GetMapping("/inner/assistant/queryBDBindDoctor")
    Result<List<BsUserDoctorVO>> queryBDBindDoctor(@RequestParam(value = "bdUcId") Long bdUcId);
}
