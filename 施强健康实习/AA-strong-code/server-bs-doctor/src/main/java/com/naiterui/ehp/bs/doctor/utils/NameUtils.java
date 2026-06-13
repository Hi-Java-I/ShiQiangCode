/**
 *
 */
package com.naiterui.ehp.bs.doctor.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * ClientId、Topic命名工具类
 * @author Gaoll
 * @since HDZ1.0.0
 */
public class NameUtils {


    /**
     * 获取医生是否授权医助key
     */
    public static String getDoctorAssistantKey(Long doctorId) {
        return "authorize_dr_" + doctorId;
    }


}
