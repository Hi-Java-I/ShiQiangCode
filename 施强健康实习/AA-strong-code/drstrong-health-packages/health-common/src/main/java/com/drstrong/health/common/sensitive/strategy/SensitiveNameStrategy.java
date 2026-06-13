package com.drstrong.health.common.sensitive.strategy;

import cn.hutool.core.util.DesensitizedUtil;

/**
 * 姓名脱敏
 * 用户***21
 * 李**
 */
public class SensitiveNameStrategy implements IStrategy {

    @Override
    public String desensitization(String source) {
        return DesensitizedUtil.chineseName(source);
    }
}
