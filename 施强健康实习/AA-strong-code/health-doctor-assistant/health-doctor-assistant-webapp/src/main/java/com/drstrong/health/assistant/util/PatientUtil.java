package com.drstrong.health.assistant.util;

import com.drstrong.health.user.vo.patient.PatientVO;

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
     * @description: 从患者信息列表中获取最近的一条患者信息（优先找桐庐）
     * @param: patientList 患者信息列表
     * @author: Mars
     * @date: 2021/9/17 15:53
     */
    public static PatientVO getLatestPatient(List<PatientVO> patientList) {
        return patientList.stream().sorted(Comparator.comparing(PatientVO::getId).reversed())
                .filter(p -> 2 == p.getAgencyId()).findFirst()
                .orElse(patientList.get(0));
    }

    public static PatientVO getLatestPatientByList(List<PatientVO> patientList) {
        return patientList.stream().sorted(Comparator.comparing(PatientVO::getId).reversed())
                .filter(p -> 2 == p.getAgencyId()).findFirst()
                .orElse(patientList.get(0));
    }
}
