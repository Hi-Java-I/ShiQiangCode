package com.drstrong.health.message.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.model.response.dto.AnalyzeDTO;
import com.drstrong.health.message.properties.SmsProperties;
import com.drstrong.health.message.service.IConfigurationService;
import com.drstrong.health.redis.utils.RedisUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


@RestController
@RequestMapping("/configuration")
public class ConfigurationController {

    @Value("${personalization.configuration.flag:false}")
    private Boolean personalizationConfigurationFlag;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private SmsProperties smsProperties;

    @Resource
    private IConfigurationService configurationService;

    /**
     * 个性化推荐设置
     */
    @PostMapping("/personalization/set")
    public Result<Boolean> personalizationSet() {
        return Result.success(personalizationConfigurationFlag,"");
    }

    /**
     * 解析短链接
     */
    @GetMapping("/analyze/short-links")
    public Result<String> analyzeShortLinks(@RequestParam("shortLinkUrl") String shortLinkUrl,
                                            @RequestParam(value = "appType", required = false) Integer appType) {
        if (ObjectUtil.isNull(appType)) {
            // 兼容老逻辑。默认患者端小程序
            appType = AccountTypeEnum.PATIENT.getValue();
        }
        Object longLinkStr = redisUtils.get(SmsConstant.SMS_SHORT_URL_BD + shortLinkUrl);
        if (ObjectUtil.isEmpty(longLinkStr)) {
            return Result.success();
        }
        String longResultLink = "";
        if (ObjectUtil.equals(AccountTypeEnum.PATIENT.getValue(), appType)) {
            longResultLink = smsProperties.getWechatProgramIndexUrl() + longLinkStr;
        } else if (ObjectUtil.equals(AccountTypeEnum.DOCTOR.getValue(), appType)) {
            longResultLink = smsProperties.getDoctorAppIndexUrl() + longLinkStr;
        }
        // 后续可以兼容BD端

        return Result.success(longResultLink, "");
    }

    /**
     * 解析咨询问诊key
     */
    @GetMapping("/analyze/consult-reservation-key")
    public Result<AnalyzeDTO> analyzeConsultReservationKey(@RequestParam("consultReservationKey") String consultReservationKey) {
        Object consultReservationKeyStr = redisUtils.get(SmsConstant.SMS_SHORT_URL_BD + consultReservationKey);
        if (ObjectUtil.isEmpty(consultReservationKeyStr)) {
            return Result.success();
        }
        return Result.success(configurationService.analyzeConsultReservationKey(consultReservationKeyStr));
    }
}
