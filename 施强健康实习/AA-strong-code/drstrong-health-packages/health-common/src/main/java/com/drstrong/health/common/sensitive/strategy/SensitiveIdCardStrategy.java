package com.drstrong.health.common.sensitive.strategy;

import cn.hutool.core.util.DesensitizedUtil;

/**
 * 身份证号脱敏
 **/
public class SensitiveIdCardStrategy implements IStrategy {

    @Override
    public String desensitization(String idCardNum) {
        return DesensitizedUtil.idCardNum(idCardNum, 4, 4);
    }
}
