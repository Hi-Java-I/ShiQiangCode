package cn.strong.letao.work.order.utils;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.common.utils.CollectionUtils;

import java.util.Collections;
import java.util.Set;

/**
 * 字符串工具类
 *
 * @author Mars
 * @date 2023/9/12 11:05
 */
public class StringUtil {
    private static final String QUOTE_STR = "\"";

    private StringUtil() {}

    public static String addSymbol(String input, String prefix, String suffix) {
        return prefix + input + suffix;
    }

    public static String addQuoteSymbol(String input) {
        return addSymbol(input, QUOTE_STR, QUOTE_STR);
    }

    public static Set<String> addQuoteSymbol(Set<String> inputs) {
        if (CollectionUtils.isEmpty(inputs)) {
            return Collections.emptySet();
        }
        return CollectionUtils.convertSet(inputs, StringUtil::addQuoteSymbol);
    }

    public static String removeQuoteSymbol(String str) {
        return str.replace(QUOTE_STR, CharSequenceUtil.EMPTY);
    }

}
