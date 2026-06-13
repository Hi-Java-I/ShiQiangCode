package com.drstrong.health.common.sensitive.strategy;

/**
 * 脱敏策略
 */
public interface IStrategy {

    /**
     * 脱敏的具体实现方法
     */
    default String desensitization(final String source) {
        return source;
    }
}
