package com.naiterui.ehp.bs.emr.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.drstrong.health.common.response.cure.ReserveSourceRelationResponse;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.naiterui.ehp.bs.emr.vo.scale.CureReserveOrderVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;

@FeignClient(name = ServiceNameConstants.CURE)
public interface CureConsultFeignClient {

    @PostMapping("/treatment-service-fee-setting-log/inner/insert")
    @ApiOperation(value = "插入诊疗服务费设置记录", httpMethod = "POST")
    Result<Void> insert(@RequestBody @Valid TreatmentServiceFeeSettingLogAddRequest request);


    @PostMapping("/treatment-service-fee-setting-log/inner/selectByCureId")
    @ApiOperation(value = "通过问诊ID查询", httpMethod = "POST")
    Result<TreatmentServiceFeeSettingLogResponse> selectByCureId(@RequestBody @Valid TreatmentServiceFeeSettingLogRequest request);

    @GetMapping("/cure/consult/inner/selectCureByUcPatientIdUcDoctorId")
    @ApiOperation(value = "selectCureByUcPatientIdUcDoctorId", httpMethod = "GET")
    Result<CureConsultVO> selectCureByUcPatientIdUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("consultStatus")Integer consultStatus);

    @PostMapping("/treatment-service-fee-setting-log/inner/queryTreatmentServiceFeeSettingLogs")
    @ApiOperation(value = "通过参数查询", httpMethod = "POST")
    Result<List<TreatmentServiceFeeSettingLogResponse>> queryTreatmentServiceFeeSettingLogs(@RequestBody @Valid TreatmentServiceFeeSettingLogRequest request);

    @GetMapping("/cure/reserve/getCureReserveByBusinessSourceId")
    @ApiOperation(value = "根据业务id查询复诊预约单信息",httpMethod = "GET")
    CommonResponse<CureReserveOrderVO> getCureReserveByBusinessSourceId(@RequestParam(value = "businessSourceId") String businessSourceId);

    @PostMapping("/cure/inner/saveReserve")
    @ApiOperation(value = "保存复诊预约记录(支持预保存)", httpMethod = "POST")
    Result<CureReserveInfoResponse> saveReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest);

    @PostMapping("cure/inner/updateReserve")
    @ApiOperation(value = "更新复诊预约记录", httpMethod = "POST")
    Result<CureReserveInfoResponse> updateReserve(@RequestBody @Valid UpdateCureReserveInfoRequest updateCureReserveInfoRequest);

    @PostMapping("/cure/inner/invalidAndCreatReserve")
    @ApiOperation(value = "失效并新增复诊预约记录", httpMethod = "POST")
    Result<CureReserveInfoResponse> invalidAndCreatReserve(@RequestBody @Valid InvalidAndCreatReserveRequest invalidAndCreatReserveRequest);

    @PostMapping("/cure/inner/updateReserveAll")
    @ApiOperation(value = "编辑复诊预约记录 包含相关业务", httpMethod = "POST")
    Result<CureReserveInfoResponse> updateReserveAll(@RequestBody @Valid UpdateCureReserveInfoRequest request);

    @GetMapping("/cure/inner/getCureReserveByBusinessTypeAndId")
    @ApiOperation(value = "根据业务信息查询复诊预约单", httpMethod = "GET")
    Result<CureReserveDTO> getCureReserveByBusinessTypeAndId(@RequestParam("businessType") Integer businessType, @RequestParam("businessId") String businessId);

    @GetMapping("/cure/inner/checkIfCombinedDate")
    @ApiOperation(value = "校验是否当天存在待就诊或待确认预约单", httpMethod = "GET")
    Result<Boolean> checkIfCombinedDate(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("reserveDate") Date reserveDate);

    @PostMapping("/cure/inner/writeOffAndCancelCureReserve")
    @ApiOperation(value = "先核销再取消预约单逻辑", httpMethod = "POST")
    Result<Boolean> writeOffAndCancelCureReserve(@RequestBody CureReserveWriteOffAndCancelRequest request);

    @PostMapping(value = "/cure/inner/listByReserveIdListOrSnList")
    Result<List<CureReserveDTO>> listByReserveIdListOrSnList(@RequestBody CureReserveOrderCommonRequest cureReserveOrderCommonRequest);

    @PostMapping("/cure/reservation/list/reserve-source-relation")
    @ApiOperation(value = "批量查询预约单来源表", httpMethod = "POST")
    Result<List<ReserveSourceRelationResponse>> listReserveSourceRelation(@RequestBody List<String> businessIds);

    @GetMapping("/cure/inner/getCureReserveByUcPatientIdAndUcDoctorId")
    @ApiOperation(value = "根据医生和患者ucUserId查询待确定和待就诊的预约单", httpMethod = "GET")
    Result<List<CureReserveInfoResponse>> getCureReserveByUcPatientIdAndUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @GetMapping("/cure/inner/getCureReserveListByCreateAndDoctorPatient")
    @ApiOperation(value = "根据开始、结束时间、医生、患者查询所有预约单", httpMethod = "GET")
    Result<List<CureReserveInfoResponse>> getCureReserveListByCreateAndDoctorPatient(@RequestBody List<CureReserveOrderRequireRequest> request);

    @PostMapping("/cure/inner/hospital/appointment/getOfficeMedicalRecord")
    Result<List<HospitalMedicalRecordResponse>> getOfficeMedicalRecord(@RequestBody HospitalMedicalRecordRequest req,@RequestParam("hospitalId") Long hospitalId);



    @PostMapping("/cure/inner/hospital/appointment/officeMedicalRecord")
    @ApiOperation(value = "根据患者信息查病历", httpMethod = "POST")
    Result<List<HospitalMedicalRecordResponse>> getHospitalOfficeMedicalRecord(@RequestBody HospitalPatientMedicalRequest req);

    @GetMapping("/cure/inner/doctor-fee-config/get")
    @ApiOperation("获取医生诊疗费配置")
    Result<DoctorConsultationFeeConfigVo> getFeeConfig(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/cure/inner/selectCureRecently")
    @ApiOperation(value = "查询最近一次的预约单信息", httpMethod = "GET")
    Result<CureReserveInfoResponse> selectCureRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);
}
