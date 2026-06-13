package com.naiterui.ehp.bs.doctor.utils;

import jodd.util.StringUtil;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Administrator
 */
public class StringDealUtil {

    private StringDealUtil(){

    }


    public static final String CHINESE_PATTERN="[\u4e00-\u9fa5]";
    public static final String NUMBER_PATTERN="\\d+";

    /**
     * 移除掉中文字符
     * @param word 单词
     * @return String
     */
    public static String removeChineseCharacter(String word) {
        if (StringUtil.isNotEmpty(word)) {
            Pattern pat = Pattern.compile("[\u4e00-\u9fa5]");
            Matcher mat = pat.matcher(word);
            return mat.replaceAll("");
        }
        return "";
    }

    /**
     * 分隔中文字符串
     * @param word 输入字符串
     * @return String
     */
    public static String extractChinese(String word){
        StringBuilder stringBuilder= new StringBuilder();
        Pattern pat = Pattern.compile(CHINESE_PATTERN);
        Matcher matcher = pat.matcher(word);
        while (matcher.find()){
            stringBuilder.append(matcher.group());
        }
        return stringBuilder.toString();
    }

    /**
     * 分隔数字
     * @param word
     * @return String
     */
    public static String extractNumber(String word){
        StringBuilder stringBuilder= new StringBuilder();
        Pattern pat = Pattern.compile(NUMBER_PATTERN);
        Matcher matcher = pat.matcher(word);
        while (matcher.find()){
            stringBuilder.append(matcher.group());
        }
        return stringBuilder.toString();
    }


    /**
     * 判断是否包含中文字符
     * @param word
     * @return Boolean
     */
    public static Boolean isContainsChineseCharacter(String word) {
        boolean isExist=false;

        if(!com.drstrong.health.common.utils.StringUtils.isEmpty(word)) {
            Pattern pat = Pattern.compile("[\u4e00-\u9fa5]");
            Matcher mat = pat.matcher(word);
            isExist=mat.find();
        }
        return isExist;
    }

    /**
     * 判断是否为正整数
     * @param word 单词
     * @return Boolean
     */
    public static Boolean isPositiveNumber(String word) {
        if (StringUtil.isNotEmpty(word)) {
            Pattern pat = Pattern.compile("^[1-9]\\d*$");
            Matcher mat = pat.matcher(word);
            return mat.matches();
        }
        return false;
    }

    /**
     * 判断输入的是否为整数
     * @param word
     * @return Boolean
     */
    public static Boolean isNumber(String word){
        if (StringUtil.isNotEmpty(word)) {
            Pattern pat = Pattern.compile("^[0-9]\\d*$");
            Matcher mat = pat.matcher(word);
            return mat.matches();
        }
        return false;
    }

    /**
     * 判断是否为小数
     * @param str
     * @return
     */
    public static boolean isNumeric(String str) {
        Pattern pattern = Pattern.compile("\\d+(\\.\\d+)?");
        Matcher isNum = pattern.matcher(str);

        if (!isNum.matches()) {
            return false;
        }
        return true;
    }


    /**
     * 判断是否为字母
     * @return
     */
    public static Boolean isLetter(String word){
        if (StringUtil.isNotEmpty(word)) {
            Pattern pat = Pattern.compile("^[a-zA-Z]+$");
            Matcher mat = pat.matcher(word);
            return mat.matches();
        }
        return false;
    }

    /**
     * 判断只有字母数字
     */
    public static Boolean isNumberOrLetter(String word) {
        if (!com.drstrong.health.common.utils.StringUtils.isEmpty(word)) {
            Pattern pat = Pattern.compile("^[a-z0-9A-Z]+$");
            Matcher mat = pat.matcher(word);
            return mat.matches();
        }
        return false;
    }

    /**
     * 特殊字符过滤
     * @param keyword 关键字
     * @return String 返回过滤字符串
     */
    public static String escapeExprSpecialWord(String keyword) {
        if (!com.drstrong.health.common.utils.StringUtils.isEmpty(keyword)) {

            String[] fbsArr = { "\\", "$", "(", ")", "*", "+", ".", "[", "]", "?", "^", "{", "}", "|" };
            for (String key : fbsArr) {
                if (keyword.contains(key)) {
                    keyword = keyword.replace(key, "\\" + key);
                }
            }
        }
        return keyword;
    }
}
