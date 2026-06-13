package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO.AgeUnitEunm;
import com.naiterui.ehp.bp.constants.AgencyEnum;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.vo.PatientVo;
import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * 患者姓名、性别等信息操作工具类
 * @Description

 * @version 2017年6月20日 by wangchuan
 */
public class PatientUtil {
    /**
     * 患者姓名通用优先级。remarkInfo为null时，不取备注名
     * @since 2.8.0
     * @Description 备注名>姓名>昵称
     * @param patient 患者基本信息
     * @param remarkInfo 备注信息
     * @return
     * @History 2017年6月19日 by wangchuan
     */
    public static String getPatientName(Patient patient, DrPatientRemarkname remarkInfo) {
        if (patient == null) {
            return null;
        }
        String name = StringUtils.isNotBlank(patient.getName()) ? patient.getName()
                : StringUtils.isEmpty(patient.getNickName()) ? "患者" + patient.getId() : patient.getNickName();
        String patientName = remarkInfo != null && StringUtils.isNotEmpty(remarkInfo.getRemarkName()) ? remarkInfo.getRemarkName() : name;
        return patientName;
    }

    /**
     * 根据性别编号获取性别描述
     * @Author guoyongxiang
     * @Date 2017年2月16日
     * @since 1.0.0
     * @param gender
     * @return
     */
    public static String getGenderName(Integer gender) {
        if (gender == null) {
            return "未知";
        }
        String genderStr;
        switch (gender) {
            case Patient.GENDER_FEMALE:
                genderStr = "女";
                break;
            case Patient.GENDER_MALE:
                genderStr = "男";
                break;
            default:
                genderStr = "未知";
                break;
        }
        return genderStr;
    }

    /**
     * 截止到endDay，患者年龄：xx岁, xx个月, xx周
     * ScaleServiceImpl.getPatientAge()
     * @author wangchuan
     * @Date 2018年6月29日
     * @since V2.19.0
     * @param birthday 出生日期
     * @param endDay 截止日期，可空；为空时，则取当天
     * @return
     */
    public static String getPatientAge(Date birthday, Date endDay) {
        if (endDay == null) {
            endDay = new Date();
        }
        int differDays = DateUtil.getTotalDay(birthday, endDay);
        int age = 0;
        String ageUnit = AgeUnitEunm.YEAR.getUnit();
        if (differDays >= 365) {
            age = differDays / 365;
        } else if (differDays >= 30 && differDays < 365) {
            double dage = differDays / 30.0;
            age = (int) Math.rint(dage);
            ageUnit = AgeUnitEunm.MONTH.getUnit();
        } else if (differDays >= 0 && differDays < 30) {
            double dage = differDays / 7.0;
            age = (int) Math.rint(dage);
            if (age == 0) {
                age = 1;
            }
            ageUnit = AgeUnitEunm.WEEK.getUnit();
        }

        return age + ageUnit;
    }

    /**
     * @description: 从患者信息列表中获取最近的一条患者信息（优先找桐庐）
     * @param: patientList 患者信息列表
     * @author: Mars
     * @date: 2021/9/17 15:53
     */
    public static PatientVo getLatestPatient(List<PatientVo> patientList) {
        return patientList.stream().sorted(Comparator.comparing(PatientVo::getId).reversed())
                .filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst()
                .orElse(patientList.get(0));
    }

    public static Patient getLatestPatientByList(List<Patient> patientList) {
        return patientList.stream().sorted(Comparator.comparing(Patient::getId).reversed())
                .filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst()
                .orElse(patientList.get(0));
    }

    /**
     * 校验患者id是否为空
     *
     * @param patientId
     * @return
     */
    public static Boolean checkPatientIdExist(Long patientId) {
        return ObjectUtil.isNotNull(patientId) && !NumberUtil.equals(patientId, 0);
    }
}
