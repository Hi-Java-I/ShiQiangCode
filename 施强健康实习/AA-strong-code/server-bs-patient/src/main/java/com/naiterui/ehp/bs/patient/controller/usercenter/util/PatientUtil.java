package com.naiterui.ehp.bs.patient.controller.usercenter.util;

import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.naiterui.ehp.bp.constants.AgencyEnum;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author: zkp
 * @date: 2021/9/29
 */
public class PatientUtil {

    /**
     * @description: 通过患者信息列表获取对应的机构id
     * @param: patientList 患者信息列表
     * @author: Mars
     * @date: 2021/9/9 19:24
     */
    public static Integer getPatientAgencyId(List<SimplePatientVO> patientList) {
        Integer agencyId = AgencyEnum.TONGLU.getCode();
        List<Integer> agencyIdList = patientList.stream().map(SimplePatientVO::getAgencyId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (agencyIdList.size() == 1) {
            agencyId = agencyIdList.get(0);
        }
        return agencyId;
    }

    /**
     * @description: 从患者信息列表中获取最近的一条患者信息（优先找桐庐）
     * @param: patientList 患者信息列表
     * @author: Mars
     * @date: 2021/9/9 19:59
     */
    public static SimplePatientVO getLatestPatient(List<SimplePatientVO> patientList) {
        return patientList.stream().filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst()
                .orElse(patientList.get(0));
    }

}
