package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.dto.PatientBaseInfoDTO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.request.OldOrNewPatientRequest;
import com.drstrong.health.user.dto.request.PatientBaseParam;
import com.drstrong.health.user.dto.request.QueryPatientReq;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.dto.request.patient.LastUseDoctorRequest;
import com.drstrong.health.user.dto.response.DoctorStudioVO;
import com.drstrong.health.user.dto.response.FindDoctorTitleVO;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.dto.response.SkipFlagInfoVO;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.service.doctor.IPatientPersonalDoctorService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.vo.OldOrNewPatientVO;
import com.drstrong.health.user.vo.patient.PatientActivityInfoVO;
import com.drstrong.health.user.vo.patient.PatientIdCardVO;
import com.drstrong.health.user.vo.patient.PatientIdVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:07:45
 */
@RestController
@RequestMapping("/user/patient")
@Slf4j
public class PatientController implements PatientFacade {

    @Autowired
    private IPatientService patientService;

    @Autowired
    private IPatientPersonalDoctorService patientPersonalDoctorService;


    /**
     * 批量更新patient患者表的unionId
     */
    @ApiIgnore
    @PostMapping("/batchupdate-wxunionid")
    public Result<Void> batchSaveUnionId(@RequestParam Integer agencyId, Integer size, Integer cancel) throws InterruptedException {
        patientService.batchSaveUnionId2(agencyId, size, cancel);
        return Result.success();
    }

    @Override
    @Deprecated
    public Result<List<PatientVO>> selectByUcUserIds(List<Long> ucUserIdList) {
        return patientService.selectByUcUserIds(ucUserIdList);
    }

    @Override
    public Result<List<PatientVO>> selectByUcUserIdsWithBody(List<Long> ucUserIdList) {
        return patientService.selectByUcUserIds(ucUserIdList);
    }

    /**
     *
     * 获取患者个人信息
     */
    @Override
    public Result<PatientVO> getPatientBaseInfo(){
        return patientService.getPatientBaseInfo();
    }


    /**
     * 修改患者个人信息
     * @param patientBaseParam
     * @return
     */
    @Override
    public Result saveBaseInfo(@RequestBody PatientBaseParam patientBaseParam){
        return patientService.saveBaseInfo(patientBaseParam);
    }

    /**
     * 患者认证
     * @param patientBaseParam
     * @return
     */
    @Override
    public Result patientVerified(@RequestBody PatientBaseParam patientBaseParam){
        return patientService.patientVerified(patientBaseParam);
    }

    @Override
    public Result<Void> improveInformation(ImproveInformationRequest improveInformationRequest) {
        patientService.improveInformation(improveInformationRequest);
        return Result.success();
    }

    @Override
    public Result<Void> improveInformationNoBirthday(ImproveInformationRequest improveInformationRequest) {
        patientService.improveInformationNoBirthday(improveInformationRequest);
        return Result.success();
    }

    @Override
    public Result<Void> improveInformationFromProfile(ImproveInformationRequest improveInformationRequest) {
        patientService.improveInformationFromProfile(improveInformationRequest);
        return Result.success();
    }

    @Override
    public Result<Boolean> isImprovedInformation(@RequestParam("ucUserId") Long ucUserId) {
        return Result.success(patientService.isImprovedInformation(ucUserId));
    }

    /**
     * 根据患者id获取患者信息
     * @param patientIds
     * @return
     */
    @Override
    public Result<List<PatientVO>> selectByPatientIds(List<Long> patientIds) {
        return patientService.selectByPatientIds(patientIds);
    }

    @Override
    public Result<List<PatientVO>> selectPatientByPatientIds(List<Long> patientIds) {
        return patientService.selectByPatientIds(patientIds);
    }

    @Override
    public Result<List<PatientIdVO>> selectUcPatientIdsByPatientIds(List<Long> patientIds) {
        return patientService.selectUcPatientIdsByPatientIds(patientIds);
    }

    @Override
    public Result<Void> updatePatientBaseInfo(PatientBaseInfoDTO baseInfoDTO) {
        return patientService.updatePatientBaseInfo(baseInfoDTO);
    }

    @Override
    public Result<List<PatientVO>> selectByUcUserIdsPost(@RequestBody List<Long> ucUserIdList) {
        return patientService.selectByUcUserIds(ucUserIdList);
    }


    @Override
    public Result<PatientVO> selectByUcUserId(Long ucUserId) {
        return patientService.selectOneByUcUserId(ucUserId);
    }

    @Override
    public Result<PatientIdCardVO> selectByIdCardUnEncrypt(String idCard) {
        return patientService.selectByIdCardUnEncrypt(idCard);
    }

    @Override
    public Result<PatientIdCardVO> selectByUcUserIdUnEncrypt(Long ucUserId) {
        return patientService.selectByUcUserIdUnEncrypt(ucUserId);
    }

    @Override
    public Result<PatientVO> selectById(Long patientId) {
        return patientService.selectOneById(patientId);
    }

    @Override
    public Result<List<PatientBaseInfoDTO>> selectByDoctorIdAndName(Long doctorId, String patientName) {
        return patientService.getByDoctorIdAndName(doctorId, patientName);
    }

    @Override
    public Result<List<PatientBaseInfoDTO>> getDoctorNameByKey(Long doctorId, String key) {
        return patientService.getDoctorNameByKey(doctorId, key);
    }

    @Override
    public PatientPersonalDoctorDTO selectDoctorAndPatientRelation(Long ucPatientId, Long ucDoctorId) {
       return  patientPersonalDoctorService.selectDoctorAndPatientRelation(ucPatientId, ucDoctorId);
    }

    @Override
    public Result<List<Long>> selectUcUserIdByLikeName(String name) {
        return patientService.selectUcUserIdByLikeName(name);
    }

    @Override
    public Result<Void> readFollowPage() {
        patientService.readFollowPage();
        return Result.success();
    }

    @Override
    public Result<List<PatientVO>> selectByUnionIds(List<String> unionIdList) {
        return patientService.selectByUnionIds(unionIdList);
    }

    @Override
    public Result<List<PatientVO>> selectPatientUnBindingDoctorByDate(LocalDateTime createTime){
        return patientService.selectPatientUnBindingDoctorByDate(createTime);
    }

    @Override
    public Result<List<CureConsultPatientDateVO>> selectConsultUnRecommend(LocalDateTime createTime){
        return patientService.selectConsultUnRecommend(createTime);
    }

    @Override
    public Result<PatientVO> selectPatientById(Long id) {
        return Result.success(patientService.selectPatientById(id));
    }

    @Override
    public Result patientRealVerified(PatientBaseParam patientBaseParam) {
        return patientService.patientRealVerified(patientBaseParam);
    }

    @Override
    public Result<PatientVO> selectPatientInfoById(Long id) {
        return Result.success(patientService.selectPatientInfoById(id));
    }

    @Override
    public Result<PatientActivityInfoVO> getPatientActivityInfo() {
        return patientService.getPatientActivityInfo(UserUtil.getUserId());
    }

    @Override
    public Result<ActivityManageInfoResponse> getWomenProjectJoinInfo() {
        return patientService.getWomenProjectJoinInfo();
    }

    @Override
    public Result<Void> saveLastUseDoctor(LastUseDoctorRequest request) {
        return patientService.saveLastUseDoctor(request);
    }

    @Override
    public Result<DoctorStudioVO> getDoctorWork() {
        return patientService.getDoctorWork();
    }

    @Override
    public Result<SkipFlagInfoVO> getSkipInfo(Long projectId) {
        return patientService.getSkipInfo(projectId);
    }

    @Override
    public Result<List<PatientVO>> selectUcUserIdByLikeNameAndUcId(NameAndUcIdListResponse response) {
        return Result.success(patientService.selectUcUserIdByLikeNameAndUcId(response));
    }

    @ApiModelProperty("判断医生团队待接诊横幅是否展示")
    @GetMapping("/getFindDoctorBanner")
    public Result<FindDoctorTitleVO> getFindDoctorBanner(){
        return Result.success(patientService.getFindDoctorBanner());
    }

    @Override
    public Result<Map<String, OldOrNewPatientVO>> matchOldOrNewPatientMapByPhoneList(OldOrNewPatientRequest request) {
        return Result.success(patientService.matchOldOrNewPatientMapByPhoneList(request));
    }

    @Override
    public Result<List<PatientIdCardVO>> getPatientInfoByPhones(List<String> phones) {
        return Result.success(patientService.getPatientInfoByPhones(phones));
    }

    @Override
    public Result<PatientVO> selectPatientInfoByPhone(String phone) {
        return Result.success(patientService.selectPatientInfoByPhone(phone));
    }

    @Override
    public Result<List<PatientVO>> queryPatientByParame(QueryPatientReq queryPatientReq) {
        return Result.success(patientService.queryPatientByParame(queryPatientReq));
    }
}
