package com.drstrong.health.user.cache;

import cn.hutool.core.date.DateUtil;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/6/25
 */
public class PatientCacheUtil {

    /**
     * redis key 新患者有效扫码信息处理
     */
    public static String NEW_PATIENT_EFFECTIVE_SCAN = "PATIENT:effective_scan_key_";

    /**
     * redis key 新患者有效扫码信息处理
     */
    public static String NEW_PATIENT_EFFECTIVE_SCAN_VALUE = "canBeInitScan";

    /**
     * 新患者有效扫码信息处理生命周期（秒）
     */
    public static int getEffectiveScanDurarion() {
        Date now = new Date(); // 当前时间
        Date endOfDay = DateUtil.endOfDay(now); // 当天的24:00:00
        return (int) ((endOfDay.getTime() - now.getTime()) / 1000); // 计算秒数
    }
}
