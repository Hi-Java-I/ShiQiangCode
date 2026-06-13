package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;

public class VersionComparator implements Comparator<String> {
    @Override
    public int compare(String version1, String version2) {
        String[] parts1 = version1.split("\\.");
        String[] parts2 = version2.split("\\.");

        int length = Math.max(parts1.length, parts2.length);
        for (int i = 0; i < length; i++) {
            int value1 = (i < parts1.length) ? Integer.parseInt(parts1[i]) : 0;
            int value2 = (i < parts2.length) ? Integer.parseInt(parts2[i]) : 0;
            int comparison = Integer.compare(value1, value2);
            if (comparison != 0) {
                return comparison;
            }
        }

        return 0;
    }

    public static Boolean checkOldVersion(String limitVersion) {
        String v = RequestContextHolderUtil.getRequest().getHeader("_v");
        VersionComparator comparator = new VersionComparator();
        int result = comparator.compare(v, limitVersion);
        if (result < 0){
            return Boolean.TRUE;
        }else{
            return Boolean.FALSE;
        }
    }

    public static void main(String[] args) {
        VersionComparator comparator = new VersionComparator();
        String version1 = "0";
        String version2 = "4.0.0";
        int result = comparator.compare(version1, version2);
        if (result < 0) {
            System.out.println(version1 + " is smaller than " + version2);
        } else if (result > 0) {
            System.out.println(version1 + " is greater than " + version2);
        } else {
            System.out.println(version1 + " is equal to " + version2);
        }
    }
}