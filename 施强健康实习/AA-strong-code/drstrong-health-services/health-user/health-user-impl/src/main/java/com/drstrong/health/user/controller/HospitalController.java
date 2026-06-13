package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.HospitalFacade;
import com.drstrong.health.user.dto.response.HospitalResponse;
import com.drstrong.health.user.service.doctor.IDrHospitalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author liping
 * @since 2022/4/28
 */
@RestController
@RequestMapping("/user/hospital")
@Slf4j
public class HospitalController implements HospitalFacade {

    @Autowired
    private IDrHospitalService drHospitalService;

    /**
     * 根据医院ID获取医院信息
     * @param hospitalId
     * @return
     */
    @Override
    public Result<String> selectById(Integer hospitalId) {
        return Result.success(drHospitalService.getHospitalNameById(hospitalId));
    }

    @Override
    public Result<List<HospitalResponse>> selectByIds(List<Integer> hospitalIds) {
        return Result.success(drHospitalService.getByIds(hospitalIds));
    }

}
