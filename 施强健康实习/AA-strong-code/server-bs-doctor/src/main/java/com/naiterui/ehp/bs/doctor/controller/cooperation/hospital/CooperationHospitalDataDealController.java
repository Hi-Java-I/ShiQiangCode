package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalConfigFacade;
import com.naiterui.ehp.bs.doctor.handler.CooperationHospitalDataDealHandler;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.AreaDoctorInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

/**
 * 合作医院历史数据处理
 *
 * @author lsx
 * @date 2024/03/19 15:00
 */
@Slf4j
@RestController
@RequestMapping("/cooperation/data/handle")
@Validated
public class CooperationHospitalDataDealController {

    @Resource
    private CooperationHospitalDataDealHandler cooperationHospitalDataDealHandler;

    @GetMapping("/fix")
    public Result<String> fixData() {
        cooperationHospitalDataDealHandler.fixData();
        return Result.success("处理完成");
    }
}
