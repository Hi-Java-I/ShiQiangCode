package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.RemarkRemoteRequest;
import com.drstrong.health.user.dto.request.remarkInfo.QueryRemarkRequest;
import com.drstrong.health.user.dto.request.remarkInfo.SetRemarkRequest;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import com.drstrong.health.user.vo.remark.PatientRemarkVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author liping
 * @since 2022/8/8
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/remark")
@Api(tags = "用户中心备注信息API")
public interface RemarkInfoFacade {

    @ApiOperation(value = "查询备注信息", notes = "查询备注信息", httpMethod = "POST")
    @PostMapping("/getRemarklist")
    Result<List<PatientRemarkVO>> getRemarklist(@RequestBody QueryRemarkRequest request);

    @ApiOperation(value = "根据用户中心id查询备注信息", notes = "根据用户中心id查询备注信息", httpMethod = "POST")
    @PostMapping("/getRemarklistByUcUserId")
    Result<List<PatientRemarkVO>> getRemarklistByUcUserId(@RequestBody QueryRemarkRequest request);

    @ApiOperation(value = "BD/健管给患者添加备注", notes = "添加备注信息", httpMethod = "POST")
    @PostMapping("/workbench/remarkPatient")
    Result<Void> remarkPatient(@RequestBody SetRemarkRequest request);

    @ApiOperation(value = "BD/健管给患者添加备注无鉴权信息", notes = "添加备注信息", httpMethod = "POST")
    @PostMapping("/workbench/remarkPatientNotAuth")
    Result<Void> remarkPatientNotAuth(@RequestBody SetRemarkRequest request);

    // 有协同备注的存里面，没有的不存
    @ApiOperation(value = "获取所有医生协同备注List", notes = "所有医生协同备注", httpMethod = "GET")
    @ApiImplicitParam(paramType = "query", name = "ucDoctorIds", value = "医生用户中心ID集合", dataType = "List")
    @GetMapping("/getDoctorRemarkList")
    Result<List<Long>> getDoctorRemarkList(@RequestParam("ucDoctorIds") List<Long> ucDoctorIds);

    @ApiOperation(value = "获取所有医生协同备注具体信息", notes = "所有医生协同备注具体信息", httpMethod = "GET")
    @ApiImplicitParam(paramType = "query", name = "ucDoctorIds", value = "医生用户中心ID集合", dataType = "List")
    @GetMapping("/getDoctorRemarkInfoList")
    Result<List<DoctorRemarkVO>> getDoctorRemarkInfoList(@RequestParam("ucDoctorIds") List<Long> ucDoctorIds);

    @ApiOperation(value = "查询患者协同备注", notes = "查询患者协同备注", httpMethod = "POST")
    @PostMapping("/getPatientTogetherRemarkRemote")
    Result<PatientRemarkVO> getPatientTogetherRemarkRemote(@RequestBody RemarkRemoteRequest remarkRemoteRequest);

    @ApiOperation(value = "根据患者ucUserIds查询最新备注信息")
    @PostMapping("/getRemarkListByUcUserIds")
    Result<List<PatientRemarkVO>> getRemarkListByUcUserIds(@RequestBody RemarkRemoteRequest remarkRemoteRequest);

}
