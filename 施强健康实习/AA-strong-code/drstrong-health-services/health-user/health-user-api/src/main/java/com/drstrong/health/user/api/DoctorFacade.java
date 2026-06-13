package com.drstrong.health.user.api;


import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.DoctorTeamPatientInfoDTO;
import com.drstrong.health.user.dto.DoctorUpdatePinyinDTO;
import com.drstrong.health.user.dto.request.DoctorTeamVestRequest;
import com.drstrong.health.user.dto.request.activity.DoctorTeamPatientInfoListRequest;
import com.drstrong.health.user.dto.response.DoctorContractUserInfoResponse;
import com.drstrong.health.user.dto.response.DoctorTeamVestResponse;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.vo.StatusVO;
import com.drstrong.health.user.vo.doctor.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/doctor")
@Api(tags = "用户中心医生API")
public interface DoctorFacade {

    @GetMapping("/selectByUcUserIds")
    @ApiOperation("根据用户中心ID列表获取医生用户信息")
    @ApiImplicitParam(paramType = "query", name = "ucUserIdList", value = "用户中心ID集合", dataType = "List")
    Result<List<DoctorVO>> selectByUcUserIds(@RequestParam("ucUserIdList") List<Long> ucUserIdList);

    @Deprecated
    @GetMapping("/selectByDoctorIds")
    @ApiOperation("根据医生ID列表获取医生用户信息")
    @ApiImplicitParam(paramType = "query", name = "doctorIds", value = "医生ID集合", dataType = "List")
    Result<List<DoctorVO>> selectByIds(@RequestParam("doctorIds") List<Long> doctorIds);

    @PostMapping("/selectByDoctorIdList")
    @ApiOperation("根据医生ID列表获取医生用户信息")
    @ApiImplicitParam(paramType = "query", name = "doctorIds", value = "医生ID集合", dataType = "List")
    Result<List<DoctorVO>> selectByDoctorIdList(@RequestBody List<Long> doctorIds);

    @GetMapping("/selectByUcUserId")
    @ApiOperation("根据用户中心ID获取医生用户信息")
    @ApiImplicitParam(paramType = "query", name = "ucUserId", value = "用户中心ID", dataType = "Long")
    Result<DoctorVO> selectByUcUserId(@RequestParam("ucUserId") Long ucUserId);

    @GetMapping("/selectByDoctorName")
    @ApiOperation(value = "根据医生模糊查询", httpMethod = "GET")
    Result<List<PartDoctorVO>> selectByDoctorName(@RequestParam(value = "doctorName") String doctorName, @RequestParam(value = "ucAssistantId", required = false) Long ucAssistantId);


    @PostMapping("/selectByUcUserIdsPost")
    @ApiOperation("根据用户中心ID列表获取医生用户信息-post请求")
    Result<List<DoctorVO>> selectByUcUserIdsPost(@RequestBody List<Long> ucUserIdList);

    @PostMapping("/selectMapByUcUserIds")
    @ApiOperation("根据用户中心ID列表查询医生用户信息Map")
    Result<Map<Long, DoctorVO>> selectMapByUcUserIds(@RequestBody List<Long> ucUserIdList);

    @GetMapping("/selectById")
    @ApiOperation("根据医生ID获取医生用户信息")
    @ApiImplicitParam(paramType = "query", name = "doctorId", value = "医生ID", dataType = "Long")
    Result<DoctorVO> selectById(@RequestParam("doctorId") Long doctorId);

    @GetMapping("/selectUcUserIdByDoctorId")
    @ApiOperation("根据医生ID获取用户中心ID")
    @ApiImplicitParam(paramType = "query", name = "doctorId", value = "医生ID", dataType = "Long")
    Result<Long> selectUcUserIdByDoctorId(@RequestParam("doctorId") Long doctorId);

    @GetMapping("/selectByUcUserIdAndAccountStatus")
    @ApiOperation("根据用户中心ID及状态获取医生用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ucUserId", value = "用户中心ID", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "accountStatus", value = "账户状态", dataType = "Integer")
    })
    Result<DoctorVO> selectByUcUserIdAndAccountStatus(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountStatus") Integer accountStatus);


    @GetMapping("/selectDoctorUcUserIDsByIdCard")
    @ApiOperation("根据身份证获取医生的用户中心ID")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "idCard", value = "身份证", dataType = "String")
    })
    Result<Map<String, List<Long>>> selectDoctorUcUserIDsByIdCard(@RequestBody List<String> idCard);


    @PostMapping("/selectDoctorSimpleUserInfoByUcUserIds")
    @ApiOperation("根据用户中心ID集合获取简单医生用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ucUserIdList", value = "用户中心Id集合", dataType = "Long")
    })
    Result<List<DoctorSimpleUserInfoResponse>> selectDoctorSimpleUserInfoByUcUserId(@RequestBody List<Long> ucUserIdList);

    @GetMapping("/selectDoctorSimpleUserInfoByUcUserId")
    @ApiOperation("根据用户中心ID集合获取简单医生用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ucUserIdList", value = "用户中心Id集合", dataType = "Long")
    })
    Result<DoctorSimpleUserInfoResponse> selectDoctorSimpleUserInfoByUcUserId(@RequestParam("ucUserId") Long ucUserId);

    @GetMapping("/selectDoctorContractUserInfoByUcUserId")
    @ApiOperation("根据用户中心ID集合获取医生合同信息")
    Result<DoctorContractUserInfoResponse> selectDoctorContractUserInfoByUcUserId(@RequestParam("ucUserId") Long ucUserId);



    @GetMapping("/cityList")
    @ApiOperation("获取城市列表")
    Result<List<DoctorCityVO>> getCityList();


    @GetMapping("/departmentList")
    @ApiOperation("获取科室列表")
    Result<List<DoctorDepartmentVO>> getDepartmentList();

    @GetMapping("/departmentList/new")
    @ApiOperation("获取科室列表")
    Result<List<DoctorDepartmentVO>> getDepartmentListNew(@RequestParam("careerType") Integer careerType);

    @GetMapping("/careerTypeList")
    @ApiOperation("获取职业类型列表")
    Result<List<StatusVO>> getCareerTypeList();


    @PostMapping("/searchDoctor")
    @ApiOperation("搜索医生")
    Result<PageResult<SearchDoctorResult>> searchDoctor(@RequestBody SearchDoctorRequest request);

    @GetMapping("/querydoctor")
    @ApiOperation("根据医生ID或ucUserId获取医生信息")
    Result<DoctorVO> queryDoctorByIdOrUcUserId(@RequestParam(value = "doctorId",required = false) Long doctorId, @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId);

    @PostMapping("/selectByDoctorName")
    @ApiOperation(value = "根据医生名称、ucId列表模糊查询", httpMethod = "POST")
    Result<List<DoctorVO>> selectByDoctorNameAndUcIdList(@RequestBody NameAndUcIdListResponse response);

    @GetMapping("/queryDoctorInfoByPhone")
    @ApiOperation(value = "根据手机号查询医生信息")
    Result<DoctorVO> queryDoctorInfoByPhone(@RequestParam(value = "phone") String phone);

    @PostMapping("/updatePinyin")
    @ApiOperation("初始化医生姓名拼音")
    Result<Void> updatePinyin(@RequestBody DoctorUpdatePinyinDTO request);

    @PostMapping("/initDoctorTeamPatientInfo")
    @ApiOperation("初始化医生团队绑定患者信息")
    Result<Long> initDoctorTeamPatientInfo(@RequestBody DoctorTeamPatientInfoDTO dto);

    @PostMapping("/updateBindStatus")
    @ApiOperation("修改绑定状态")
    Result<Void> updateBindStatus(@RequestBody DoctorTeamPatientInfoDTO dto);

    @PostMapping("/updateBatchBindStatus")
    @ApiOperation("批量修改绑定状态")
    Result<Void> updateBatchBindStatus(@RequestBody DoctorTeamPatientInfoDTO dto);

    @PostMapping("/bindDoctorId")
    @ApiOperation("绑定项目医生个人")
    Result<Void> bindDoctorId(@RequestBody DoctorTeamPatientInfoDTO dto);

    @PostMapping("/queryDoctorTeamPatientInfo")
    @ApiOperation("查询医生团队患者池")
    Result<List<DoctorTeamPatientInfoVO>> queryDoctorTeamPatientInfo(@RequestBody DoctorTeamPatientInfoListRequest request);

    @PostMapping("/batchDoctorTeamVest")
    @ApiOperation("批量查询队名")
    Result<List<DoctorTeamVestResponse>> batchDoctorTeamVest(@RequestBody List<DoctorTeamVestRequest> requests);

    @GetMapping("/queryDoctorTeamPatientInfoByIds")
    @ApiOperation("根据ID获取医生团队绑定记录")
    Result<List<DoctorTeamPatientInfoVO>> queryDoctorTeamPatientInfoByIds(@RequestParam("ids") List<Long> ids);

    @GetMapping("/queryDoctorByContent")
    @ApiOperation("查询医生根据id/姓名/首字母模糊搜索")
    Result<List<DoctorVO>> queryDoctorByContent(@RequestParam("content") String content);

    @GetMapping("/queryMedicalHospital")
    @ApiOperation("查询医生对接病历的医院")
    Result<List<DoctorHospitalVO>> queryDoctorMedicalRecordHospital(@RequestParam("ucDoctorIds") List<Long> ucDoctorIds, @RequestParam("type") String type);
}
