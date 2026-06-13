package com.naiterui.ehp.bs.cms.modules.supervision.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Auther: lw
 * @Date: 2020/6/16
 * @Description:
 */
public class ErrorMsgUtil {
    public ErrorMsgUtil() {
    }

    public static String getErrorMsg(String errorMsg) {
        if (null != errorMsg && !"".equals(errorMsg)) {
            StringBuilder sb = new StringBuilder();
            sb.append("sql");
            sb.append("|Sql");
            sb.append("|exception");
            sb.append("|Exception");
            sb.append("|server");
            sb.append("|Server");
            sb.append("|\"二进制\"");
            sb.append("|response");
            sb.append("|http");
            sb.append("|ORA");
            Pattern pattern = Pattern.compile(sb.toString());
            Matcher m1 = pattern.matcher(errorMsg);
            if (m1.find()) {
                return "his系统错误";
            }
        }

        return errorMsg;
    }
}