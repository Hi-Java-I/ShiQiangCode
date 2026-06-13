package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.AuthorizeXufangRequest;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.service.DoctorServiceSettingService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/service/setting")
public class DoctorServiceSettingController {

    @Resource
    private DoctorServiceSettingService doctorServiceSettingService;

    /**
     * 是否展示开关
     *
     * @return
     */
    @GetMapping("/isShowAuthXufang")
    public Result<Boolean> isShowAuthXufang() {
        return Result.success(doctorServiceSettingService.isShowAuthXufang(UserUtil.getUserId()));
    }

    /**
     * 查询授权续方开关
     *
     * @return
     */
    @GetMapping("/queryAuthXufang")
    public Result<Boolean> queryAuthXufang() {
        return Result.success(doctorServiceSettingService.queryAuthXufang(UserUtil.getUserId()));
    }

    /**
     * 修改授权续方开关
     *
     * @param authorizeXufangRequest
     * @return
     */
    @PostMapping("/updateAuthXufang")
    public Result<Void> updateAuthXufang(@RequestBody AuthorizeXufangRequest authorizeXufangRequest) {
        doctorServiceSettingService.updateAuthXufang(UserUtil.getUserId(), authorizeXufangRequest);
        return Result.success();
    }
}
