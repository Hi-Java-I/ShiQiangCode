package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.PatientBaseInfoDTO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.request.OldOrNewPatientRequest;
import com.drstrong.health.user.dto.request.PatientBaseParam;
import com.drstrong.health.user.dto.request.QueryPatientReq;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.dto.request.patient.LastUseDoctorRequest;
import com.drstrong.health.user.dto.response.DoctorStudioVO;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.vo.OldOrNewPatientVO;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.dto.response.SkipFlagInfoVO;
import com.drstrong.health.user.vo.patient.PatientActivityInfoVO;
import com.drstrong.health.user.vo.patient.PatientIdCardVO;
import com.drstrong.health.user.vo.patient.PatientIdVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import io.swagger.annotations.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/patient")
@Api(tags = "用户中心患者API")
public interface PatientFacade {

    @Deprecated
    @PostMapping("/selectByUcUserIds")
    @ApiOperation("根据用户中心ID获取患者用户信息 -- 逐步废弃，使用selectByUcUserIdsWithBody方法，通过body传参")
    @ApiImplicitParam(paramType = "query", name = "ucUserIdList", value = "用户中心ID集合", dataType = "List")
    Result<List<PatientVO>> selectByUcUserIds(@RequestParam("ucUserIdList") List<Long> ucUserIdList);

    @PostMapping("/selectByUcUserIdsWithBody")
    @ApiOperation("根据用户中心ID获取患者用户信息")
    @ApiImplicitParam(paramType = "query", name = "ucUserIdList", value = "用户中心ID集合", dataType = "List")
    Result<List<PatientVO>> selectByUcUserIdsWithBody(@RequestBody List<Long> ucUserIdList);


    /**
     *
     * 获取患者个人信息
     */
    @PostMapping("base")
    @ApiOperation(value = "获取患者个人信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<PatientVO> getPatientBaseInfo();

    /**
     * 修改患者个人信息
     * @param patientBaseParam
     * @return
     */
    @PostMapping("save")
    @ApiOperation(value = "患者修改基础信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "nickName", value = "昵称", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "photo", value = "头像", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "phone", value = "手机号", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "code", value = "手机验证码", required = false, dataType = "string", paramType = "query")})
    Result saveBaseInfo(@RequestBody PatientBaseParam patientBaseParam);


    /**
     * 患者认证
     * @param patientBaseParam
     * @return
     */
    @PostMapping("verified")
    @ApiOperation(value = "患者实名认证", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "name", value = "姓名", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "idCard", value = "身份证号", required = true, dataType = "string", paramType = "query")})
    Result patientVerified(@RequestBody PatientBaseParam patientBaseParam);

    /**
     * 患者完善信息
     * @param improveInformationRequest
     * @return
     */
    @PostMapping("improve-information")
    @ApiOperation(value = "患者完善信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<Void> improveInformation(@RequestBody ImproveInformationRequest improveInformationRequest);

    /**
     * 患者完善信息（无生日）
     * @param improveInformationRequest
     * @return
     */
    @PostMapping("improve-informationNoBirthday")
    @ApiOperation(value = "患者完善信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<Void> improveInformationNoBirthday(@RequestBody ImproveInformationRequest improveInformationRequest);

    @PostMapping("improve-informationFromProfile")
    @ApiOperation(value = "本人就诊人更新时患者完善信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<Void> improveInformationFromProfile(@RequestBody ImproveInformationRequest improveInformationRequest);

    @GetMapping("is-improved-information")
    @ApiOperation(value = "患者是否完善信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<Boolean> isImprovedInformation(@RequestParam("ucUserId") Long ucUserId);

    /**
     * 根据患者id获取患者信息
     * @param patientIds
     * @return
     */
    @PostMapping("/selectByPatientIds")
    @ApiOperation("根据患者id获取患者信息")
    @ApiImplicitParam(paramType = "query", name = "patientIds", value = "用户ID集合", dataType = "List")
    Result<List<PatientVO>> selectByPatientIds(@RequestParam("patientIds") List<Long> patientIds);

    @PostMapping("/selectPatientByPatientIds")
    @ApiOperation("根据患者id获取患者patient信息")
    @ApiImplicitParam(paramType = "query", name = "patientIds", value = "用户ID集合", dataType = "List")
    Result<List<PatientVO>> selectPatientByPatientIds(@RequestBody List<Long> patientIds);

    /**
     * 批量根据患者id获取患者用户中心id
     * @param patientIds
     * @return
     */
    @PostMapping("/selectUcPatientIdsByPatientIds")
    @ApiOperation("批量根据患者id获取患者用户中心id")
    @ApiImplicitParam(paramType = "query", name = "patientIds", value = "用户ID集合", dataType = "List")
    Result<List<PatientIdVO>> selectUcPatientIdsByPatientIds(@RequestBody List<Long> patientIds);


    @PostMapping("/updatePatientBaseInfo")
    @ApiOperation("更新患者基本信息")
    Result<Void> updatePatientBaseInfo(@RequestBody PatientBaseInfoDTO baseInfoDTO);

    @PostMapping("/selectByUcUserIdsPost")
    @ApiOperation("根据用户中心ID获取患者用户信息-post请求")
    Result<List<PatientVO>> selectByUcUserIdsPost(@RequestBody List<Long> ucUserIdList);

    @PostMapping("/selectByUcUserId")
    @ApiOperation("根据用户中心ID获取患者用户信息")
    @ApiImplicitParam(paramType = "query", name = "ucUserId", value = "用户中心ID", dataType = "long")
    Result<PatientVO> selectByUcUserId(@RequestParam("ucUserId") Long ucUserId);

    @PostMapping("/selectByIdCardUnEncrypt")
    @ApiOperation("根据用户身份证号获取患者用户信息,身份证号不加密,移动医保支付需要")
    @ApiImplicitParam(paramType = "query", name = "idCard", value = "身份证号", dataType = "String")
    Result<PatientIdCardVO> selectByIdCardUnEncrypt(@RequestParam("idCard") String idCard);

    @PostMapping("/selectByUcUserIdUnEncrypt")
    @ApiOperation("根据用户身份证号获取患者用户信息,身份证号不加密,移动医保支付需要")
    @ApiImplicitParam(paramType = "query", name = "ucUserId", value = "用户 id", dataType = "Long")
    Result<PatientIdCardVO> selectByUcUserIdUnEncrypt(@RequestParam("ucUserId") Long ucUserId);

    @PostMapping("/selectById")
    @ApiOperation("根据患者ID获取患者用户信息")
    @ApiImplicitParam(paramType = "query", name = "patientId", value = "患者ID", dataType = "long")
    Result<PatientVO> selectById(@RequestParam("patientId") Long patientId);

    @GetMapping("/selectByDoctorIdAndName")
    @ApiOperation("根据医生id患者姓名查询")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "doctorId", value = "医生id", required = true, dataType = "long"),
            @ApiImplicitParam(name = "patientName", value = "患者姓名", required = false, dataType = "string", paramType = "query")})
    Result<List<PatientBaseInfoDTO>> selectByDoctorIdAndName(@RequestParam("doctorId") Long doctorId, @RequestParam(value = "patientName", required = false)String patientName);

    @GetMapping("/getDoctorNameByKey")
    Result<List<PatientBaseInfoDTO>> getDoctorNameByKey(@RequestParam("doctorId") Long doctorId, @RequestParam("key") String key);


    @GetMapping("/selectDoctorAndPatientRelation")
    @ApiOperation("获取医患关系")
    PatientPersonalDoctorDTO selectDoctorAndPatientRelation(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam(value = "ucDoctorId")Long ucDoctorId);


    @ApiModelProperty("模糊查询患者 name nikeName ucUserId , (如果name 为空返回空list)")
    @GetMapping("/selectUcUserIdByLikeName")
    Result<List<Long>> selectUcUserIdByLikeName(@RequestParam("name") String name);

    @ApiModelProperty("记录用户已读关注页")
    @GetMapping("/readFollowPage")
    Result<Void> readFollowPage();

    @PostMapping("/selectByUnionIds")
    @ApiOperation("根据unionId获取患者用户信息")
    Result<List<PatientVO>> selectByUnionIds(@RequestBody List<String> unionIdList);

    @GetMapping("/selectPatientUnBindingDoctorByDate")
    @ApiOperation("需求跟踪-患者未绑定医生")
    Result<List<PatientVO>> selectPatientUnBindingDoctorByDate(@RequestParam("localDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createTime);

    @GetMapping("/selectConsultUnRecommend")
    @ApiOperation("需求跟踪-患者问诊后未开具处方")
    Result<List<CureConsultPatientDateVO>> selectConsultUnRecommend(@RequestParam("localDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createTime);

    @PostMapping("/selectPatientById")
    @ApiOperation("根据患者ID获取患者信息")
    @ApiImplicitParam(paramType = "query", name = "patientId", value = "患者ID", dataType = "long")
    Result<PatientVO> selectPatientById(@RequestParam("id") Long id);

    /**
     * 健管帮助患者实名认证
     * @param patientBaseParam
     * @return
     */
    @PostMapping("/realverified")
    @ApiOperation(value = "患者实名认证", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "name", value = "姓名", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "idCard", value = "身份证号", required = true, dataType = "string", paramType = "query")})
    Result patientRealVerified(@RequestBody PatientBaseParam patientBaseParam);

    @GetMapping("/patient/info")
    @ApiOperation("根据患者ID获取患者信息，年龄，性别根据身份证获取")
    @ApiImplicitParam(paramType = "query", name = "id", value = "患者ID", dataType = "long")
    Result<PatientVO> selectPatientInfoById(@RequestParam("id") Long id);

    @GetMapping("/getPatientActivityInfo")
    @ApiOperation("获取患者活动信息")
    Result<PatientActivityInfoVO> getPatientActivityInfo();

    @GetMapping("/getWomenProjectJoinInfo")
    @ApiOperation("职业女性项目优先级加入展示")
    Result<ActivityManageInfoResponse> getWomenProjectJoinInfo();

    /**
     * 保存最后一次使用的医生云工作室
     * @param request
     * @return
     */
    @PostMapping("/saveLastUseDoctor")
    @ApiOperation(value = "保存最后一次使用的医生云工作室", httpMethod = "POST")
    Result<Void> saveLastUseDoctor(@RequestBody LastUseDoctorRequest request);

    /**
     * 获取患者的医生云工作室信息
     *
     * @return
     */
    @GetMapping("/getDoctorWork")
    @ApiOperation(value = "获取患者的医生云工作室信息", httpMethod = "POST")
    Result<DoctorStudioVO> getDoctorWork();

    /**
     * 获取跳转信息
     *
     * @return
     */
    @GetMapping("/getSkipInfo")
    @ApiOperation(value = "获取跳转信息", httpMethod = "POST")
    Result<SkipFlagInfoVO> getSkipInfo(@RequestParam("projectId") Long projectId);

    @ApiModelProperty("模糊查询患者 name nikeName ucUserId")
    @PostMapping("/selectUcUserIdByLikeNameAndUcId")
    Result<List<PatientVO>> selectUcUserIdByLikeNameAndUcId(@RequestBody NameAndUcIdListResponse response);


    @ApiOperation(value = "根据手机号匹配新老患者（批量）")
    @PostMapping("/matchOldOrNewPatientMapByPhoneList")
    Result<Map<String, OldOrNewPatientVO>> matchOldOrNewPatientMapByPhoneList(@RequestBody OldOrNewPatientRequest request);


    @ApiOperation(value = "根据手机号匹配患者（批量）")
    @PostMapping("getPatientInfoByPhones")
    Result<List<PatientIdCardVO>> getPatientInfoByPhones(@RequestBody List<String> phones);

    @ApiOperation(value = "根据手机号查询患者信息")
    @GetMapping("/selectPatientInfoByPhone")
    Result<PatientVO> selectPatientInfoByPhone(@RequestParam("phone") String phone);

    @ApiOperation(value = "查询患者信息")
    @PostMapping("/queryPatientByParame")
    Result<List<PatientVO>> queryPatientByParame(@RequestBody QueryPatientReq queryPatientReq);

}
