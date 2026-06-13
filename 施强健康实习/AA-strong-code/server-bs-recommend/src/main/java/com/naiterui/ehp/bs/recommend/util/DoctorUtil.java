package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;

/**
 * @Author Zan
 * @Create 2025/8/5 9:50
 * @ClassName: DoctorUtil
 * @Description : 医生基础字段工具类
 */
public class DoctorUtil {

    /**
     * 校验医生id是否为空
     *
     * @param doctorId
     * @return
     */
    public static Boolean checkDoctorIdExist(Long doctorId) {
        return ObjectUtil.isNotNull(doctorId) && !NumberUtil.equals(doctorId, 0);
    }
}
