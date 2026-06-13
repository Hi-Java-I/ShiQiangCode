package com.naiterui.ehp.bs.cms.common.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessListDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author gaoliangliang
 * @date 2019-06-24 14:57
 * @since 1.0.0
 */
@FeignClient(name = ServiceNameConstants.PATIENT)
public interface IPatientFeignClient {

    @PostMapping("/inner/patient/listPatientProfileInfoByUcPatientIds")
    @ApiOperation(value = "批量查询关系为本人的就诊人信息", httpMethod = "POST")
    Result<List<PatientProfileCommonVO>> listPatientProfileInfoByUcPatientIds(@RequestBody List<Long> ucPatientIds);

    @PostMapping("/inner/patient/listPatientProfileInfo")
    @ApiOperation(value = "批量查询关联就诊人接口", httpMethod = "POST")
    Result<List<PatientProfileCommonVO>> listPatientProfileInfo(@RequestBody List<Long> patientProfileIds);

    @PostMapping("/inner/patient/getBusinessPatientProfileInfo")
    @ApiOperation(value = "后端查询业务关联就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<PatientProfileCommonVO> getBusinessPatientProfileInfo(@RequestBody PatientProfileBusinessDTO dto);

    @PostMapping("/patientProfile/listBusinessPatientProfile")
    @ApiOperation(value = "查询业务关联就诊人列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<List<PatientProfileCommonVO>> listBusinessPatientProfile(@RequestBody PatientProfileBusinessListDTO dto);

    @PostMapping("/inner/patient/listPatientProfileCommon/batch")
    @ApiOperation(value = "批量查询就诊人列表公共方法", httpMethod = "POST")
    Result<List<PatientProfileCommonVO>> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto);

    @PostMapping("/inner/patient/searchPatientProfileIds")
    @ApiOperation(value = "搜索就诊人：不区分禁用状态", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<List<Long>> searchPatientProfileIds(@RequestBody PatientProfileSearchDTO dto);

}
