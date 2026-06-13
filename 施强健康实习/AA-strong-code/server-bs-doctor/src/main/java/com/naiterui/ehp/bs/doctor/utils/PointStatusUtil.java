package com.naiterui.ehp.bs.doctor.utils;

import org.apache.commons.lang3.StringUtils;

public class PointStatusUtil {
    /**
     * 医生端积分状态描述
     * @param status
     * @param remark
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015-10-26 下午4:29:27 by guoyongxiang
     */
    public static String getDrPointDesc(int status, String reason) {
        String desc = "";
        if (status == 0) {// 锁定
            desc = "预计7天后可提现";
        } else if (status == 1) {
            desc = "可提现";
        } else if (status == 2) {
            desc = "提现中";
        } else if (status == 3) {
            desc = "已提现";
        } else if (status == 4) { // 取消
            desc = "服务已取消，积分无效";
        } else if (status == 5) {// 作废
            desc = "作废";
            if (StringUtils.isNotBlank(reason)) {
                desc += ":" + reason;
            }
        }
        return desc;
    }

    /**
     * 小七联盟积分状态描述
     * @param status
     * @return
     * @Throws 异常信息
     * @History 2017年3月8日 by wangchuan
     */
    public static String getBsPointDesc(int status) {
        String desc = "";
        if (status == 0) {// 锁定
            desc = "服务中";
        } else if (status == 1) {
            desc = "可提现";
        } else if (status == 2) {
            desc = "提现中";
        } else if (status == 3) {
            desc = "已提现";
        } else if (status == 4) { // 取消
            desc = "服务已取消，积分无效";
        } else if (status == 5) {// 作废
            desc = "作废";
        }
        return desc;
    }
}
