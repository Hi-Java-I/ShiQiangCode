package com.drstrong.health.file.util;

import java.util.UUID;

public class UUIDUtils {

    /**
     * 获取没有-的uuid字符串
     * @return
     */
    public static String getUUID(){
        return UUID.randomUUID().toString().replace("-", "");
    }
}
