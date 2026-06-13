package com.drstrong.health.third.party.middle.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.middle.feign.plus.TutorFeignApiPlus;
import com.drstrong.health.third.party.model.middle.AddStudentWithDoctorRequest;
import com.drstrong.health.third.party.remote.api.middle.LeTaoMiddlePlatformRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 中台远程接口
 *
 * @author liuqiuyi
 * @date 2025/5/8 16:09
 */
@RestController
@RequestMapping("/letao/middle")
@Slf4j
@Validated
public class LeTaoMiddlePlatformController implements LeTaoMiddlePlatformRemoteApi {

    @Resource
    TutorFeignApiPlus tutorFeignApiPlus;

    /**
     * 通过健康医生添加学生
     *
     * @param addStudentWithDoctorRequest
     * @author liuqiuyi
     * @date 2025/5/8 16:08
     */
    @Override
    public Result<Void> addStudentWithDoctor(@Valid @RequestBody AddStudentWithDoctorRequest addStudentWithDoctorRequest) {
        tutorFeignApiPlus.addStudentWithDoctor(addStudentWithDoctorRequest);
        return Result.success();
    }
}
