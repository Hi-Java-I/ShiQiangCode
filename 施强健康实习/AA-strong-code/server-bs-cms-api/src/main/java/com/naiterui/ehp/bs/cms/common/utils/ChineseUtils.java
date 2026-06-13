package com.naiterui.ehp.bs.cms.common.utils;

import java.util.Objects;

/**
 * @author liping
 * @since 2022/1/14
 */
public class ChineseUtils {

    /**
     * 统计字符串中中文数量
     * @param text
     * @return
     */
    public static Integer chineseNumCount(String text) {
        int result = 0;
        if (!Objects.equals("", text)) {
            //正则匹配中文字数
            String Reg = "^[\u4e00-\u9fa5]{1}$";
            for (int i = 0; i < text.length(); i++) {
                String b = Character.toString(text.charAt(i));
                if (b.matches(Reg)) {
                    result++;
                }
            }
        }
        return result;
    }

}
