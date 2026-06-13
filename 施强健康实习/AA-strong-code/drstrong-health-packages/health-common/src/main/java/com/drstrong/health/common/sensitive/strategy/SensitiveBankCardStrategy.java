package com.drstrong.health.common.sensitive.strategy;

import cn.hutool.core.util.DesensitizedUtil;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/27 9:40
 */
public class SensitiveBankCardStrategy implements IStrategy {
    @Override
    public String desensitization(String source) {
        return DesensitizedUtil.bankCard(source);
    }
}
