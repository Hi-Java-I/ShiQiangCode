package com.drstrong.health.uaa.service.captcha.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.lang.UUID;
import com.drstrong.health.uaa.cache.CaptchaCacheManager;
import com.drstrong.health.uaa.domain.captcha.Captcha;
import com.drstrong.health.uaa.properties.UaaProperties;
import com.drstrong.health.uaa.service.captcha.ICaptchaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class CaptchaServiceImpl implements ICaptchaService {

    @Resource
    private CaptchaCacheManager captchaCacheManager;

    @Resource
    private UaaProperties uaaProperties;

    @Override
    public Captcha getCaptcha() {
        // 生成本次获取验证码的序列号
        String uuid = UUID.fastUUID().toString();

        // 生成验证码
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(uaaProperties.getCaptchaConfig().getWidth(), uaaProperties.getCaptchaConfig().getHeight(), uaaProperties.getCaptchaConfig().getCodeCount(), uaaProperties.getCaptchaConfig().getLineCount());
        captchaCacheManager.setCaptcha(uuid, lineCaptcha.getCode());
        log.info("uuid:{}, 获取验证码:{}", uuid, lineCaptcha.getCode());
        return Captcha.builder().img(lineCaptcha.getImageBase64Data())
                .uuid(uuid)
                .build();
    }
}
