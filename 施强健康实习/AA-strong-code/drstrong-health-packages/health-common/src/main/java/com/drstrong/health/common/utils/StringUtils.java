package com.drstrong.health.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @description: 字符串工具类
 * @author: Mars
 * @date: 2021/9/8 16:36
 */
public class StringUtils {

    private static Random random = new Random();
    
    public static String randomString() {
        int nextInt = random.nextInt(9999);
        if (nextInt < 1000) {
            nextInt += 1000;
        }
        
        return nextInt + "";
    }
    
    public static String getRandomCode() {
        double r = Math.random() * 9999;
        if (r < 1000) {
            r += 1000;
        }
        
        int i = (int) r;
        return i + "";
    }
    
    public static boolean isEmpty(String s) {
        return s == null || s.length() == 0;
    }
    
    /**
     * 判断多个字符串是否为空（只要存在一个为空返回true）
     *
     * @param strs
     * @return
     */
    public static boolean isEmpty(String... strs) {
        for (String s : strs) {
            if (isEmpty(s)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 判断字符串s是不是全部由英文字母组成
     *
     * @param s
     * @return
     */
    public static boolean isEnglishLetters(String s) {
        if (StringUtils.isEmpty(s)) {
            return false;
        }
        
        for (int i = 0, size = s.length(); i < size; i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_') {
            
            } else {
                return false;
            }
        }
        
        return true;
    }
    
    public static boolean isEmptyJson(String s) {
        if (isEmpty(s)) {
            return true;
        }
        
        if ("{}".equals(s)) {
            return true;
        }
        
        return false;
    }
    
    /**
     * 返回字符串在字符串数组中的位置，没有匹配则返回 0
     *
     * @param s
     * @param array
     * @return
     */
    public static int getIndex(String s, String[] array) {
        for (int i = 0; i < array.length; i++)
			if (s.equals(array[i])) {
				return i;
			}
        return 0;
    }
    
    /**
     * 去掉字符串中所有空格（包括中文空格）
     *
     * @param s
     * @return
     */
    public static String trim(String s) {
        if (s == null) {
            return null;
        }
        
        String[][] ptns = new String[][] {{" ", ""}, // 英文空格
                                          {"　", ""}, // 中文空格
                                          {" ", ""}}; // 半角空格
        
        for (String[] ptn : ptns) {
            s = s.replaceAll(ptn[0], ptn[1]);
        }
        
        return s;
    }
    
    public static String escapeSpecialSqlChars(String str) {
        if (isEmpty(str)) {
            return str;
        } else {
            str = str.replaceAll("%", "/%");
            return str;
        }
    }
    
    public static String handleRegexChar(String value) {
        if (!isEmpty(value)) {
            if (value.contains("*")) {
                value = value.replace("*", "\\*");
            }
            if (value.contains("+")) {
                value = value.replace("+", "\\+");
            }
            if (value.contains("(")) {
                value = value.replace("(", "\\(");
            }
            if (value.contains(")")) {
                value = value.replace(")", "\\)");
            }
//			if (value.contains("-")) {
//				value = value.replace("-", "\\-");
//			}
        }
        return value;
    }
    
    public static String substring(String string, String split) {
        int i = string.indexOf(split);
        return string.substring(0, i);
    }
    
    public static String getUUID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString().replaceAll("-", "");
    }
    
    public static String toString(int length, int number) {
        String num = String.valueOf(number);
        int len = length - num.length();
		if (len < 0) {
			len = 0;
		}
        char[] ca = new char[len];
        Arrays.fill(ca, '0');
        return new StringBuffer(new String(ca)).append(num).toString();
    }

    public static String valueOf(Object obj) {
        return (obj == null) ? null : obj.toString();
    }

    public static String valueOf(BigDecimal bd) {
        return (bd == null) ? null : bd.toPlainString();
    }

    public static String valueOf(BigDecimal bd, int scale) {
        return (bd == null) ? null : bd.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 判断是否含有特殊字符
     *
     * @param str
     * @return true为包含，false为不包含
     */
    public static boolean containsSpecialChar(String str) {
        String regEx = "[ _`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]|\n|\r|\t";
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(str);
        return m.find();
    }

    /**
     * @Description 字符串向左截取
     */
    public static String left(String str, int len) {
        if (str == null) {
            return null;
        }
        if (len < 0) {
            return "";
        }
        if (str.length() <= len) {
            return str;
        }
        return str.substring(0, len);

    }

    /**
     * @Description 字符串向右截取
     */
    public static String right(String str, int len) {
        if (str == null) {
            return null;
        }
        if (len < 0) {
            return "";
        }
        if (str.length() <= len) {
            return str;
        }
        return str.substring(str.length() - len);
    }

}
