package com.naiterui.ehp.bs.cms.modules.sys.service.code;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RandomUtil;
import com.naiterui.common.redis.RedisUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/10/11 15:46
 */
@Component
public class MobileCodeCacheManager {

    @Value("${mobile.code.expire:600}")
    private Integer mobileCodeExpire;
    @Value("${mobile.verify.expire:86400}")
    private Integer mobileVerifyExpire;

    public static final String CMS_MOBILE_CODE = "CMS:MOBILE:CODE:%s";
    public static final String CMS_MOBILE_VERIFY = "CMS:MOBILE:VERIFY:%s";

    public void setCaptcha(Long userId, String code) {
        RedisUtil.valueOps().set(generateCacheKey(userId), code, mobileCodeExpire);
    }

    public String getRandomCode() {
        return RandomUtil.randomNumbers(4);
    }

    public void delCaptcha(Long userId) {
        RedisUtil.keyOps().delete(generateCacheKey(userId));
    }


    public String getCaptcha(Long userId) {
        return RedisUtil.valueOps().getString(generateCacheKey(userId));
    }

    public String generateCacheKey(Long userId) {
        return String.format(CMS_MOBILE_CODE, userId);
    }

    // 验证码默认只校验一次
    public boolean verify(Long userId, String captcha) {
        boolean result = CharSequenceUtil.isNotEmpty(captcha) && captcha.equals(getCaptcha(userId));
        if (result) {
            delCaptcha(userId);
        }
        return result;
    }


    public void setVerify(Long userId) {
        RedisUtil.valueOps().set(generateVerifyCacheKey(userId), 1, mobileVerifyExpire);
    }

    public Boolean getVerify(Long userId) {
        return RedisUtil.keyOps().existsKey(generateVerifyCacheKey(userId));
    }

    public String generateVerifyCacheKey(Long userId) {
        return String.format(CMS_MOBILE_VERIFY, userId);
    }
}
