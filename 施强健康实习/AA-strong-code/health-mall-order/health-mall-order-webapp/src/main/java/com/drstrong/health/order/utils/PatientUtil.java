package com.drstrong.health.order.utils;

import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.naiterui.ehp.bp.constants.AgencyEnum;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author Mars
 * @description 患者用户工具类
 * @createDate 2021/9/9 19:24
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

    /**
     * @description: 从患者信息列表中获取最近的一条患者信息（优先找桐庐）
     * @param: patientList 患者信息列表
     * @author: Mars
     * @date: 2021/9/9 19:59
     */
    public static SimplePatientVO getLatestPatient(List<SimplePatientVO> patientList, Integer recomAgencyId, Long patientId) {
        if (Objects.isNull(recomAgencyId)) {
            return getLatestPatient(patientList);
        }

        if (Objects.isNull(patientId)) {
            return getPatientByAgencyId(patientList, recomAgencyId);
        }

        return patientList.stream()
                .filter(p -> recomAgencyId.equals(p.getAgencyId()) && patientId.equals(p.getPatientId())).findFirst()
                .orElse(getPatientByAgencyId(patientList, recomAgencyId));
    }

    /**
     * @description: 组装下单时的所需患者信息
     * @author: Mars
     * @date: 2021/12/23 10:39
     */
    private static SimplePatientVO getPatientByAgencyId(List<SimplePatientVO> patientList, Integer recomAgencyId) {
        SimplePatientVO simplePatientVO = patientList.stream()
                .filter(p -> recomAgencyId.equals(p.getAgencyId())).findFirst()
                .orElse(patientList.get(0));
        // 根据处方的归属机构获取患者信息，如果没有取到该归属机构的患者，将取到的患者的归属机构改为处方的归属机构
        simplePatientVO.setAgencyId(recomAgencyId);
        return simplePatientVO;
    }

}
