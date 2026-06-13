package com.naiterui.ehp.bs.patient.utils;

import java.util.Date;

import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.utils.date.DateUtil;

/**
 * 年龄工具类

 * @Date:2018/11/28
 * @Time:10:20
 * @Version:V1.0
 */
public class AgeUtil {


    /**
     * 根据时间获得年龄
     * @param birthday
     * @param endDay
     * @return
     */
    public static int getPatientAge(Date birthday, Date endDay) {
        if (endDay == null) {
            endDay = new Date();
        }
        int differDays = DateUtil.getTotalDay(birthday, endDay);
        int age = 0;
        if (differDays >= 365) {
            age = differDays / 365;
        } else if (differDays >= 30 && differDays < 365) {
            double dage = differDays / 30.0;
            age = (int) Math.rint(dage);
        } else if (differDays >= 0 && differDays < 30) {
            double dage = differDays / 7.0;
            age = (int) Math.rint(dage);
            if (age == 0) {
                age = 1;
            }
        }

        return age;
    }

    /**
     * 根据时间获得年龄单位  周，个月，岁
     * @param birthday
     * @param endDay
     * @return
     */
    public static String getPatientAgeUnit(Date birthday, Date endDay) {
        if (endDay == null) {
            endDay = new Date();
        }
        int differDays = DateUtil.getTotalDay(birthday, endDay);
        String ageUnit = RecomPatientBO.AgeUnitEunm.YEAR.getUnit();
        if (differDays >= 365) {
            differDays = DateUtil.getTotalDay(birthday, endDay);
        } else if (differDays >= 30 && differDays < 365) {
            double dage = differDays / 30.0;
            ageUnit = RecomPatientBO.AgeUnitEunm.MONTH.getUnit();
        } else if (differDays >= 0 && differDays < 30) {
            double dage = differDays / 7.0;
            ageUnit = RecomPatientBO.AgeUnitEunm.WEEK.getUnit();
        }

        return ageUnit;
    }
}
