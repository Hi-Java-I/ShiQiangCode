package com.drstrong.health.order.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.AgreementSaleReq;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.vo.prescription.AgreementSaleVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface IAdAssistantFeignClient {

    @ApiOperation("根据医生信息查询关联BD的组织架构信息")
    @GetMapping("/inner/assistant/getAllBdAndLeaderInfoByDoctorInfo")
    Result<List<EventUser>> getAllBdAndLeaderInfoByDoctorInfo(@RequestParam(value = "doctorId") Long doctorId);

    @ApiOperation("根据患者ucId获取存在地址信息陪诊记录信息")
    @GetMapping("/inner/assistant/getAccompanyRecordInfoByUcPatientId")
    Result<BdAccompanyQueryRes> getAccompanyRecordInfoByUcPatientId(@RequestParam(value = "ucPatientId") Long ucPatientId);

    @ApiOperation("批量更新陪诊记录信息同步状态")
    @PostMapping("/inner/assistant/updateBdAccompanyExtInfoSyncStatusByIds")
    Result<Void> updateBdAccompanyExtInfoSyncStatusByIds(@RequestBody List<Long> ids);

    @ApiOperation("根据处方sn获取陪诊信息")
    @GetMapping("/inner/assistant/getBdAccompanyByPrescriptionSn")
    Result<BdAccompanyQueryRes> getBdAccompanyByPrescriptionSn(@RequestParam(value = "prescriptionSn") String prescriptionSn);
}
