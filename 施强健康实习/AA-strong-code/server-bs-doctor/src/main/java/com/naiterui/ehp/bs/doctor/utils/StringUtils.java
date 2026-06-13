/**
* 
*/
package com.naiterui.ehp.bs.doctor.utils;

import java.util.Date;

import com.naiterui.ehp.bp.utils.biz.IdcardUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.encypt.MD5;

/**
 * @author guoyongxiang
 * @since 1.0.0
 */
public class StringUtils {

    /** 身份证号码最大长度 */
    private static final int CARD_ID_MAX_LENGTH = 18;

    /**
     * 获取银行卡尾号
     * StringUtils.getCardTailNum()
     * @Author guoyongxiang
     * @Date 2016年1月14日
     * @since 2.0.0
     * @param cardNum
     * @return
     */
    public static String getCardTailNum(String cardNum) {
        String num = "";
        int length = 4;
        if (cardNum != null && cardNum.length() > length) {
            int lastIndex = cardNum.length();
            num = cardNum.substring(lastIndex - 4, lastIndex);
        }
        return num;
    }

    /**
     * 获取患者端接口调用秘钥
     * 固定串{接口固定token串}和当天零点的unix时间戳拼成的值取md5
     * StringUtils.getPatientWeixinKey()

     * @Date 2016年3月23日
     * @since 2.2.1
     * @return
     */
    public static String getPatientWeixinKey(String tokenStr) {

        String result = "";
        if (org.apache.commons.lang3.StringUtils.isNotEmpty(tokenStr)) {
            Date todayZero = DateUtil.parseStrToDate(DateUtil.getCurrentFormatDate());
            String sourceStr = tokenStr + (todayZero.getTime() / 1000);
            result = MD5.md5(sourceStr);
        }
        return result;
    }

    /**
     * 隐藏身份证号中间部分 保留前四位后四位
     * StringUtils.getHiddenIdCardNum()
     * @Author Ldl
     * @Date 2017年8月2日
     * @since 1.0.0
     * @param idCardNum
     * @return
     */
    public static String getHiddenIdCardNum(String idCardNum) {
        if (idCardNum == null) {
            return null;
        }

        if (idCardNum.length() == 18) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < idCardNum.length(); i++) {
                if (i < 4 || i > 13) {
                    sb.append(idCardNum.charAt(i));
                } else {
                    sb.append("*");
                }
            }
            return sb.toString();
        }
        if (idCardNum.length() == 15) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < idCardNum.length(); i++) {
                if (i < 4 || i > 10) {
                    sb.append(idCardNum.charAt(i));
                } else {
                    sb.append("*");
                }
            }
            return sb.toString();
        }
        return null;
    }

    /**
     * 根据身份编号获取性别
     * @param idCard 身份编号
     * @return 性别(0 女 1 男 2 未知)
     */
    public static Integer getGenderByIdCard(String idCard) {
        if (idCard == null || "".equals(idCard)) {
            return 2;
        }

        if (!IdcardUtils.validateCard(idCard)) {
            return 2;
        }

        String sCardNum;
        if (idCard.length() == CARD_ID_MAX_LENGTH) {
            sCardNum = idCard.substring(16, 17);
        } else {
            sCardNum = idCard.substring(14, 15);
        }

        Integer gender;
        if (Integer.parseInt(sCardNum) % 2 != 0) {
            gender = 1;
        } else {
            gender = 0;
        }
        return gender;
    }

}
