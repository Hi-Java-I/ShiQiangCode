package com.drstrong.ai.assistant.core.tools;

import java.util.function.Function;

/**
 * 工具类接口
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:07 2025/7/3
 * @description ：工具类接口
 */
public interface Tool<T,R> extends Function<T,R> {
}
