package com.naiterui.ehp.bs.doctor.controller.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.service.DoctorServiceSettingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/inner/service/setting")
public class InnerDoctorServiceSettingController {

    @Resource
    private DoctorServiceSettingService doctorServiceSettingService;

    /**
     * 查询授权续方开关
     *
     * @return
     */
    @GetMapping("/queryAuthXufang")
    public ResponseVO<Boolean> queryAuthXufang(@RequestParam("ucDoctorId") Long ucDoctorId) {
        return PublicService.returnResponseVO(doctorServiceSettingService.queryAuthXufang(ucDoctorId));
    }
}
