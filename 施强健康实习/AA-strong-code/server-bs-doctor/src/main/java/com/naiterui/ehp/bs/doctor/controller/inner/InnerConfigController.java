package com.naiterui.ehp.bs.doctor.controller.inner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.api.TencentApi;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.ITencentDetectService;

/**
 * @author guoyongxiang
 * @date 2020/6/18 18:26
 * @since 1.0.0
 */
@RequestMapping("inner/config")
@RestController
public class InnerConfigController {

    @Autowired
    private ITencentDetectService tencentDetectService;

    /**
     * 医生端人脸登录开关
     *
     * @param enable 0:关闭(默认),1:启用
     * @param limit  医生端人脸每日校验次数
     *
     * @return
     */
    @RequestMapping("face/switch")
    public ResponseVO<Void> faceLoginSwitch(Integer enable, Integer limit) {
        tencentDetectService.setSwitch(enable, limit);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @RequestMapping("bank/switch")
    public ResponseVO<Void> bankAuthSwitch(Integer enable, Integer limit) {
        TencentApi.setSwitch(enable, limit);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

}
