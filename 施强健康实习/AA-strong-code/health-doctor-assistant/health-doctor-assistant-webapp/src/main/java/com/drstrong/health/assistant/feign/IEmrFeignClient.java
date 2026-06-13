package com.drstrong.health.assistant.feign;

import com.drstrong.health.assistant.model.response.DiseaseVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liping
 * @since 2022/5/30
 */
@FeignClient(name = ServiceNameConstants.EMR)
public interface IEmrFeignClient {

    /**
     * 查询就医记录详情
     * @param id
     * @return
     * @throws BusinessException
     */
    @GetMapping("/doctor-assistant/record/detail")
    ResponseVO<DiseaseVO> getRecordDetail(@RequestParam("id") String id) throws BusinessException;

    /**
     * 医助推送病历
     */
    @GetMapping("/health-archives/pushOfflineCase")
    Result<Void> pushOfflineCase(@RequestParam("patientDiseaseId") String patientDiseaseId,
                                 @RequestParam("ucUserId") Long ucUserId,
                                 @RequestParam("uploadType") Integer uploadType);

    /**
     * 查询最近的线下病历
     */
    @GetMapping("/doctor-assistant/offline/getRecentOfflineCase")
    ResponseVO<DiseaseVO> getRecentOfflineCase(@RequestParam("ucDoctorId") Long ucDoctorId,
                                               @RequestParam("ucPatientId") Long ucPatientId);


    @GetMapping("/inner/offline/case/selectByPatientDiseaseRequest")
    ResponseVO<PatientDiseaseDTO> selectByPatientDiseaseRequest(@RequestBody PatientDiseaseRequest patientDiseaseRequest);

    /**
     * 根据门诊病历id查询关联复诊预约单状态
     */
    @GetMapping("/inner/offline/case/getCureReserveStateByPatientDiseaseId")
    Result<Integer> getCureReserveStateByPatientDiseaseId(@RequestParam("patientDiseaseId") String patientDiseaseId);

    @PostMapping("/inner/offline/case/v2/selectByPatientDiseaseRequest")
    Result<List<PatientDiseaseDTO>> selectByPatientDiseaseRequestV2(@RequestBody PatientDiseaseRequest patientDiseaseRequest);

    @ApiOperation(value = "需求跟踪-患者补充诊疗记录无复诊日期")
    @GetMapping("/inner/offline/case/selectSupplementSetCancelCure")
    Result<List<PatientDiseaseDTO>> selectSupplementSetCancelCure(@RequestParam("localDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createTime);

    @ApiOperation(value = "根据医患查询最后一次的补充诊疗记录")
    @GetMapping("/inner/offline/case/selectSupplementRecently")
    Result<PatientDiseaseDTO> selectSupplementRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);


    @ApiOperation(value = "病历详情查询")
    @GetMapping("/inner/offline/case/getPatientDiseaseById")
    Result<PatientDiseaseDTO> getPatientDiseaseById(@RequestParam("patientDiseaseId") String patientDiseaseId);
}
