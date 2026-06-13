package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DhDoctorHelperFacade;
import com.drstrong.health.user.dto.HelperBindDoctorDTO;
import com.drstrong.health.user.dto.HelperBindInfoDTO;
import com.drstrong.health.user.service.doctorhelper.IDhDoctorHelperService;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * huangpeng
 * 2023/7/27 17:07
 */
@RequestMapping("/user/doctor/helper")
@RestController
public class DhDoctorHelperController implements DhDoctorHelperFacade {

    @Autowired
    private IDhDoctorHelperService doctorHelperService;

    @Override
    @PostMapping("/login/verify")
    public CommonResponse<DoctorHelperInfoVO> loginVerify(@RequestParam("userName") String userName, @RequestParam("password") String password) {
        return CommonResponse.success(doctorHelperService.loginVerify(userName, password));
    }

    @Override
    public Result<List<DoctorHelperInfoVO>> queryByPhones(List<String> phones) {
        return Result.success(doctorHelperService.queryByPhones(phones));
    }

    @Override
    public Result<List<HelperBindInfoDTO>> queryIfBindDoctorByPhones(List<String> phones) {
        return Result.success(doctorHelperService.queryIfBindDoctorByPhones(phones));
    }

    @Override
    public Result<Boolean> batchBindDoctor(@Valid List<HelperBindDoctorDTO> bindDoctorList) {
        return doctorHelperService.batchBindDoctor(bindDoctorList);
    }

    @Override
    public Result<DoctorHelperInfoVO> queryByUcUserId(Long ucUserId) {
        return Result.success(doctorHelperService.queryByUcUserId(ucUserId));
    }

    @Override
    public Result<List<DoctorHelperInfoVO>> queryByUcUserIdList(List<Long> ucUserIdList) {
        return Result.success(doctorHelperService.queryByUcUserIdList(ucUserIdList));
    }

    @Override
    public Result<DoctorHelperInfoVO> queryById(Long id) {
        return Result.success(doctorHelperService.queryById(id));
    }

    @Override
    public Result<Void> updateAccountStatus(String phone, Integer accountStatus) {
        doctorHelperService.updateAccountStatusByPhone(phone, accountStatus);
        return Result.success();
    }

    @Override
    public Result<List<DoctorHelperInfoVO>> queryHelperInfoByUcDoctorId(Long ucDoctorId) {
        return Result.success(doctorHelperService.queryHelperInfoByUcDoctorId(ucDoctorId));
    }
}
