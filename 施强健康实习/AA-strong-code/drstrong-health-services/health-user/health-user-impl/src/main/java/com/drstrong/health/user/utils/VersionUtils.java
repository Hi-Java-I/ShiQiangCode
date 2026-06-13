package com.drstrong.health.user.utils;

import com.drstrong.health.common.web.RequestContextHolderUtil;
import org.apache.commons.lang3.StringUtils;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/8 19:05
 */
public class VersionUtils {
    private VersionUtils() {

    }

    public static Boolean checkOldVersion(Integer limitVersion) {
        String v = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (StringUtils.isBlank(v)) {
            return Boolean.FALSE;
        }
        String replace = v.replace(".", "");
        int version = Integer.parseInt(replace);
        if (version >= limitVersion) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }
}
