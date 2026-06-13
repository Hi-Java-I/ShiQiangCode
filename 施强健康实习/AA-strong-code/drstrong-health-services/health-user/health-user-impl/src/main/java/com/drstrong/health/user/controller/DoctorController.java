package com.drstrong.health.user.controller;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.dto.DoctorTeamPatientInfoDTO;
import com.drstrong.health.user.dto.DoctorUpdatePinyinDTO;
import com.drstrong.health.user.dto.request.DoctorTeamChatRecordRequest;
import com.drstrong.health.user.dto.request.DoctorTeamVestRequest;
import com.drstrong.health.user.dto.request.activity.DoctorTeamPatientInfoListRequest;
import com.drstrong.health.user.dto.response.DoctorContractUserInfoResponse;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.dto.response.DoctorTeamVestResponse;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IProjectPatientInfoService;
import com.drstrong.health.user.vo.DoctorTeamChatRecordResponse;
import com.drstrong.health.user.vo.StatusVO;
import com.drstrong.health.user.vo.doctor.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;

@RestController
@RequestMapping("/user/doctor")
public class DoctorController implements DoctorFacade {
    @Autowired
    private IDoctorService doctorService;
    @Resource
    private IProjectPatientInfoService projectPatientInfoService;

    /**
     * 获取医生团队聊天记录入参
     *
     * @param
     * @return
     */
    @PostMapping("/doctorTeamChatRecordTime")
    public Result<DoctorTeamChatRecordResponse> doctorTeamChatRecordTime(@RequestBody @Valid DoctorTeamChatRecordRequest request) {
        return Result.success(doctorService.doctorTeamChatRecordTime(request));
    }

    /**
     * 获取医生团队马甲信息
     *
     * @param
     * @return
     */
    @PostMapping("/doctorTeamVest")
    public Result<DoctorTeamVestResponse> doctorTeamVest(@RequestBody DoctorTeamVestRequest request) {
        return Result.success(doctorService.doctorTeamVest(request));
    }

    /**
     * 批量获取医生团队马甲信息
     *
     * @param
     * @return
     */
    @Override
    public Result<List<DoctorTeamVestResponse>> batchDoctorTeamVest(@RequestBody List<DoctorTeamVestRequest> requests) {
        return Result.success(doctorService.batchDoctorTeamVest(requests));
    }

    @Override
    public Result<List<DoctorVO>> selectByUcUserIds(@RequestParam("ucUserIdList") List<Long> ucUserIdList) {
        return doctorService.selectByUcUserIds(ucUserIdList);
    }

    @Override
    public Result<List<DoctorVO>> selectByIds(@RequestParam("doctorIds") List<Long> doctorIds) {
        return doctorService.selectByIds(doctorIds);
    }

    @Override
    public Result<List<DoctorVO>> selectByDoctorIdList(@RequestBody List<Long> doctorIds) {
        return doctorService.selectByIds(doctorIds);
    }

    @Override
    public Result<DoctorVO> selectByUcUserId(@RequestParam("ucUserId") Long ucUserId) {
        Result<List<DoctorVO>> listResult = doctorService.selectByUcUserIds(Collections.singletonList(ucUserId));
        Result<DoctorVO> doctorVOResult = Result.success();
        if (null != listResult && CollUtil.isNotEmpty(listResult.getData())) {
            return doctorVOResult.data(Optional.of(listResult).map(Result::getData).map(x -> x.get(0)).orElse(null));

        }
        return doctorVOResult;
    }

    @Override
    public Result<List<PartDoctorVO>> selectByDoctorName(String doctorName, Long ucAssistantId) {
        return doctorService.selectByDoctorName(doctorName, ucAssistantId);
    }

    @Override
    public Result<List<DoctorVO>> selectByUcUserIdsPost(@RequestBody List<Long> ucUserIdList) {
        return doctorService.selectByUcUserIds(ucUserIdList);
    }

    @Override
    public Result<Map<Long, DoctorVO>> selectMapByUcUserIds(List<Long> ucUserIdList) {
        return Result.success(doctorService.selectMapByUcUserIds(ucUserIdList));
    }

    @Override
    public Result<DoctorVO> selectById(@RequestParam("doctorId") Long doctorId) {
        Result<List<DoctorVO>> listResult = doctorService.selectByIds(Collections.singletonList(doctorId));
        // 20250414 原代码中 get(0) 可能存在数组越界的问题,增加返回值非空判断,避免线上一直刷报错日志
        Result<DoctorVO> doctorVoResult = Result.success();
        if (Objects.nonNull(listResult) && listResult.isSuccess() && CollUtil.isNotEmpty(listResult.getData())) {
            return doctorVoResult.data(listResult.getData().get(0));
        } else {
            return doctorVoResult.data(null);
        }
    }

    @Override
    public Result<Long> selectUcUserIdByDoctorId(Long doctorId) {
        return Result.success(doctorService.getUcDoctorIdByDoctorId(doctorId));
    }

    @Override
    public Result<DoctorVO> selectByUcUserIdAndAccountStatus(Long ucUserId, Integer accountStatus) {
        return Result.success(doctorService.selectByUcUserIdAndAccountStatus(ucUserId, accountStatus));
    }

    @Override
    public Result<Map<String, List<Long>>> selectDoctorUcUserIDsByIdCard(@RequestBody List<String> idCard) {
        return Result.success(doctorService.selectDoctorUcUserIDsByIdCard(idCard));
    }

    @Override
    public Result<List<DoctorSimpleUserInfoResponse>> selectDoctorSimpleUserInfoByUcUserId(List<Long> ucUserIdList) {
        return Result.success(doctorService.selectDoctorSimpleUserInfoByUcUserIds(ucUserIdList));
    }

    @Override
    public Result<DoctorContractUserInfoResponse> selectDoctorContractUserInfoByUcUserId(Long ucUserId) {
        return Result.success(doctorService.selectDoctorContractUserInfoByUcUserId(ucUserId));
    }

    @Override
    public Result<DoctorSimpleUserInfoResponse> selectDoctorSimpleUserInfoByUcUserId(Long ucUserId) {
        List<DoctorSimpleUserInfoResponse> doctorSimpleUserInfoResponses = doctorService.selectDoctorSimpleUserInfoByUcUserIds(Collections.singletonList(ucUserId));
        if (CollUtil.isNotEmpty(doctorSimpleUserInfoResponses)) {
            return Result.success(doctorSimpleUserInfoResponses.get(0));
        }
        return Result.success();
    }


    @Override
    public Result<List<DoctorCityVO>> getCityList() {
        return doctorService.getCityList();
    }

    @Override
    public Result<List<DoctorDepartmentVO>> getDepartmentList() {
        return doctorService.getDepartmentList();
    }

    @Override
    public Result<List<DoctorDepartmentVO>> getDepartmentListNew(Integer careerType) {
        return Result.success(doctorService.getDepartmentListNew(careerType));
    }

    @Override
    public Result<List<StatusVO>> getCareerTypeList() {
        return Result.success(doctorService.getCareerTypeList());
    }

    @Override
    public Result<PageResult<SearchDoctorResult>> searchDoctor(SearchDoctorRequest request) {
        return doctorService.searchDoctor(request);
    }

    @Override
    public Result<DoctorVO> queryDoctorByIdOrUcUserId(Long doctorId, Long ucDoctorId) {
        return Result.success(doctorService.queryDoctorByIdOrUcUserId(doctorId,ucDoctorId));
    }

    @Override
    public Result<List<DoctorVO>> selectByDoctorNameAndUcIdList(NameAndUcIdListResponse response) {
        return Result.success(doctorService.selectByDoctorNameAndUcIdList(response));
    }

    @Override
    public Result<DoctorVO> queryDoctorInfoByPhone(String phone) {
        return Result.success(doctorService.queryDoctorInfoByPhone(phone));
    }

    @Override
    public Result<Void> updatePinyin(DoctorUpdatePinyinDTO request) {
        doctorService.updatePinyin(request);
        return Result.success();
    }

    @Override
    public Result<Long> initDoctorTeamPatientInfo(DoctorTeamPatientInfoDTO dto) {
        return Result.success(projectPatientInfoService.initDoctorTeamPatientInfo(dto));
    }

    @Override
    public Result<Void> updateBindStatus(DoctorTeamPatientInfoDTO dto) {
        projectPatientInfoService.updateBindStatus(dto);
        return Result.success();
    }

    @Override
    public Result<Void> updateBatchBindStatus(DoctorTeamPatientInfoDTO dto) {
        projectPatientInfoService.updateBatchBindStatus(dto);
        return Result.success();
    }

    @Override
    public Result<Void> bindDoctorId(DoctorTeamPatientInfoDTO dto) {
        projectPatientInfoService.bindDoctorId(dto);
        return Result.success();
    }

    @Override
    public Result<List<DoctorTeamPatientInfoVO>> queryDoctorTeamPatientInfo(DoctorTeamPatientInfoListRequest request) {
        return Result.success(projectPatientInfoService.queryDoctorTeamPatientInfo(request));
    }

    @Override
    public Result<List<DoctorTeamPatientInfoVO>> queryDoctorTeamPatientInfoByIds(List<Long> ids) {
        return Result.success(projectPatientInfoService.queryDoctorTeamPatientInfoByIds(ids));
    }

    @Override
    public Result<List<DoctorVO>> queryDoctorByContent(String content) {
        return Result.success(doctorService.queryDoctorByContent(content));
    }

    @Override
    public Result<List<DoctorHospitalVO>> queryDoctorMedicalRecordHospital(List<Long> ucDoctorIds, String type) {
        return Result.success(doctorService.queryDoctorMedicalRecordHospital(ucDoctorIds, type));
    }
}
