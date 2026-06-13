package com.naiterui.ehp.bs.emr.utils;

import java.util.Arrays;
import java.util.Optional;

import cn.hutool.core.text.StrPool;
import org.apache.commons.lang3.StringUtils;

import com.naiterui.ehp.bp.utils.biz.NameUtils;

/**
 * @author wangzehao
 * @date 2018/11/19 3:42 PM
 * @since 1.0.0
 */
public class StringUtil {
    /**
     * 字符串处理，去除特殊字符
     * ConsultRoomServiceImpl.handleString()
     *
     * @param str
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年9月26日
     * @since 1.0.0
     */
    public static String handleString(String str) {
        // 去掉ios特殊空格字符，去掉空格
        return str.replaceAll("\u2006", "").replaceAll(" ", "");
    }

    /**
     * 字符串处理、去除回车符
     *
     * @param str
     *
     * @return
     */
    public static String handleStringEnter(String str) {
        return str.replaceAll("\r|\n|\\s", "");
    }

    /**
     * 校验表情符号
     *
     * @param params
     *
     * @return
     *
     * @Description true校验通过 false校验未通过
     * @History 2017年6月15日 by wangchuan
     * @since v2.8
     */
    public static boolean validateEmoji(String... params) {
        if (params == null || params.length <= 0) {
            return true;
        }
        return Arrays.stream(params).noneMatch(content -> StringUtils.isNotEmpty(content) && !content.matches(NameUtils.VALIDATE_REGEX_OTHERS));
    }

    /**
     * 去除角色
     * eg: 医生助手-张三 --> 张三
     */
    public static String getName(String name) {
        name = Optional.ofNullable(name).orElse("");
        String[] split = name.split(StrPool.DASHED);
        return split.length > 0 ? split[split.length - 1] : "";
    }
}
