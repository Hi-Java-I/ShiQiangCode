package com.naiterui.ehp.bs.emr.utils;

import java.util.Optional;

import org.apache.commons.lang3.StringUtils;

import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;

/**
 * 用户工具类
 *
 * @author wangzehao
 * @date 2018/11/15 8:49 PM
 * @since 1.0.0
 */
public class UserUtil {

    /**
     * 获取医生的一级科室（自定义除外）
     *
     * @param doctor
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年10月26日
     * @since 1.0.0
     */
    public static String getOneDepartName(RecomDoctorBO doctor) {
        String departName = doctor.getDepartmentName();
        if (StringUtils.isNotBlank(doctor.getParentDepartmentName())) {
            departName = doctor.getParentDepartmentName();
        }
        return Optional.ofNullable(departName).orElse("");
    }
}
