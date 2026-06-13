package com.drstrong.health.common.sensitive.strategy;

import cn.hutool.core.util.DesensitizedUtil;

/**
 * 手机号码脱敏
 **/
public class SensitiveMobileStrategy implements IStrategy {


    @Override
    public String desensitization(String source) {
        return DesensitizedUtil.mobilePhone(source);
    }
}
