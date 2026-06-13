package com.naiterui.ehp.bs.recommend.util;


import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/12/23 17:40
 */
public class PrescriptionUtil {

    /**
     * 协定方编码前缀
     */
    private static final String XDF_PRESCRIPTION_SN_PRE = "XZ";

    /**
     * 推荐处方编码
     */
    private static final String RECOMMEND_PRESCRIPTION_SN_PRE = "R";

    private PrescriptionUtil() {

    }


    public static Boolean checkPrescriptionSn(String prescriptionSn, Integer prescriptionBusinessType) {
        if (ObjectUtil.equals(prescriptionBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            return prescriptionSn.startsWith(XDF_PRESCRIPTION_SN_PRE);
        } else if (ObjectUtil.equals(prescriptionBusinessType, PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
            return prescriptionSn.startsWith(RECOMMEND_PRESCRIPTION_SN_PRE);
        }
        return Boolean.FALSE;
    }
}
