package com.naiterui.ehp.bs.patient.controller.inner;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.api.TencentApi;
import com.naiterui.ehp.bs.patient.config.BindDoctorHelpMsgConfig;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author guoyongxiang
 * @date 2020/6/18 18:26
 * @since 1.0.0
 */
@RequestMapping("inner/config")
@RestController
public class InnerConfigController {

    @Resource
    private BindDoctorHelpMsgConfig bindDoctorHelpMsgConfig;

    @RequestMapping("user/auth/switch")
    public ResponseVO<Void> bankAuthSwitch(Integer enable, Integer limit) {
        TencentApi.setSwitch(enable, limit);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @GetMapping({"/mobile/get"})
    @ApiOperation("获取客服电话号码")
    public Result<String> getMobile() {
        return Result.success(bindDoctorHelpMsgConfig.getPhone(), ResultStatus.SUCCESS.getMessage());
    }

    @GetMapping({"/mobile/get-as-oldVo"})
    @ApiOperation("获取客服电话号码，兼容旧版VO的接口")
    public ResponseVO<String> getMobileToList() {
        return PublicService.returnResponseVO(bindDoctorHelpMsgConfig.getPhone());
    }
}
