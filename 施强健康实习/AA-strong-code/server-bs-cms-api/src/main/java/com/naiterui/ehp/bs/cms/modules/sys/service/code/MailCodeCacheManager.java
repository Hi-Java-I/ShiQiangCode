package com.naiterui.ehp.bs.cms.modules.sys.service.code;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RandomUtil;
import com.naiterui.common.redis.RedisUtil;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/10/11 15:46
 */
@Component
public class MailCodeCacheManager {
    public static final String CMS_MAIL_CODE = "CMS:MAIL:CODE:%s";
    public static final String CMS_MAIL_VERIFY = "CMS:MAIL:VERIFY:%s";

    public void setCaptcha(Long userId, String code) {
        RedisUtil.valueOps().set(generateCacheKey(userId), code, 300);
    }

    public String getRandomCode() {
        return RandomUtil.randomNumbers(4);
    }

    public void delCaptcha(Long userId) {
        RedisUtil.keyOps().delete(generateCacheKey(userId));
    }


    public String getCaptcha(Long userId) {
        return String.valueOf(RedisUtil.valueOps().getString(generateCacheKey(userId)));
    }

    public String generateCacheKey(Long userId) {
        return String.format(CMS_MAIL_CODE, userId);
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
        RedisUtil.valueOps().set(generateVerifyCacheKey(userId), 1, 300);
    }

    public Boolean getVerify(Long userId) {
        return RedisUtil.keyOps().existsKey(generateVerifyCacheKey(userId));
    }

    public String generateVerifyCacheKey(Long userId) {
        return String.format(CMS_MAIL_VERIFY, userId);
    }
}
