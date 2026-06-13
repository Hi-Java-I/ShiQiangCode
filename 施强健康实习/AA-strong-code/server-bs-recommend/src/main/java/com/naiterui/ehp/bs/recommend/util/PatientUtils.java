package com.naiterui.ehp.bs.recommend.util;


import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;

import java.math.BigDecimal;

public class PatientUtils {

    /**
     * 校验患者id是否为空
     *
     * @param patientId
     * @return
     */
    public static Boolean checkPatientIdExist(Long patientId) {
        return ObjectUtil.isNotNull(patientId) && NumberUtil.isGreater(BigDecimal.valueOf(patientId), BigDecimal.ZERO);
    }
}
