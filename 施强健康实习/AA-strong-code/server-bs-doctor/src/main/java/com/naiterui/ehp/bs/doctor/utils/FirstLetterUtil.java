package com.naiterui.ehp.bs.doctor.utils;

/**
 * @Description 获取中文首字母

 * @version 2015年6月22日 下午5:40:22 by chenlin
 */
public class FirstLetterUtil {

    /**
     * 获取字符串的首字母的大写
     * FirstLetterUtil.getPatientFristChar()
     * @Author chenlin
     * @Date 2016年4月24日
     * @since 1.0.0
     * @param patientName
     * @return
     */
    public static String getNameFristChar(String name) {
        if (name == null || "".equals(name)) {
            return "#";
        }
        String pyStr = PinYinUtil.getInstance().translateFirstCharUpper(name);
        if (pyStr != null && !"".equals(pyStr)) {
            char letter = pyStr.charAt(0);
            if (letter >= 'A' && letter <= 'Z') {
                return String.valueOf(letter);
            }
        }
        return "#";
    }

}