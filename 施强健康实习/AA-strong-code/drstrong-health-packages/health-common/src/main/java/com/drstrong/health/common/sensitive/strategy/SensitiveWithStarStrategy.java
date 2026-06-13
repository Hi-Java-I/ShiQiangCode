package com.drstrong.health.common.sensitive.strategy;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/27 9:40
 */
public class SensitiveWithStarStrategy implements IStrategy {
    @Override
    public String desensitization(String source) {
        return "**";
    }
}
