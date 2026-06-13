package com.naiterui.ehp.bs.recommend.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/15 17:50
 */
@FeignClient(name = ServiceNameConstants.PATIENT)
public interface IPatientNewFeignClient {

    @PostMapping("/inner/patient/bindDoctorWithSource")
    Result<String> bindDoctorWithSource(@RequestBody BindDoctorRequest BindDoctorRequest);

    @GetMapping({"/inner/config/mobile/get"})
    @ApiOperation("获取客服电话号码")
    Result<String> getMobile();

    @PostMapping("/inner/patient/backlog/queryPatientBacklogList")
    Result<List<PatientBacklogVO>> queryPatientBacklogList(@RequestBody QueryPatientBacklogReq queryPatientBacklogReq);

    @PostMapping("inner/patient/listPatientProfileInfo")
    @ApiOperation(value = "批量查询关联就诊人接口(不过滤删除禁用状态)", httpMethod = "POST")
    Result<List<PatientProfileCommonVO>> listPatientProfileInfo(@RequestBody List<Long> patientProfileIds);

    @PostMapping("inner/patient/getBusinessPatientProfileInfo")
    @ApiOperation(value = "查询业务关联就诊人", httpMethod = "POST")
    Result<PatientProfileCommonVO> getBusinessPatientProfileInfo(@RequestBody PatientProfileBusinessDTO dto);

    @PostMapping("inner/patient/listPatientProfileInfoByUcPatientIds")
    Result<List<PatientProfileCommonVO>> listPatientProfileInfoByUcPatientIds(@RequestBody List<Long> ucPatientIds);

    @PostMapping("inner/patient/searchPatientProfileIds")
    @ApiOperation(value = "搜索就诊人：不区分禁用状态", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<List<Long>> searchPatientProfileIds(@RequestBody PatientProfileSearchDTO dto);

    @PostMapping("/inner/patient/listPatientProfileCommon/batch")
    @ApiOperation(value = "批量查询就诊人列表公共方法", httpMethod = "POST")
    Result<List<PatientProfileCommonVO>> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto);

    @PostMapping("/inner/patient/patientProfile/synSelf")
    @ApiOperation(value = "患者信息变更同步到本人就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<Void> synPatientToProfileSelf(@RequestBody PatientProfileCommonDTO dto);
}
