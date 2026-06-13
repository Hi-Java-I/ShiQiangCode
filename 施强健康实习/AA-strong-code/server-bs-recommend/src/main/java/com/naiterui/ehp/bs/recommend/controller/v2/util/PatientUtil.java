package com.naiterui.ehp.bs.recommend.controller.v2.util;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.naiterui.ehp.bp.constants.AgencyEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author Mars
 * @description 患者用户工具类
 * @createDate 2021/9/9 19:24
 */
@Component
@Slf4j
public class PatientUtil {

    private static UcUserFacade ucUserFacade;

    @Autowired
    public PatientUtil(UcUserFacade ucUserFacade) {
        PatientUtil.ucUserFacade = ucUserFacade;
    }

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
        if (CollectionUtils.isEmpty(patientList)){
            return null;
        }
        return patientList.stream().filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst()
                .orElse(patientList.get(0));
    }



    public static SimplePatientVO getLatestPatient(Long ucUserId) {
        if (Objects.isNull(ucUserId)) {
            return null;
        }
        if (ucUserFacade == null) {
            log.error("注入ucUserFacade失败！");
            return null;
        }

        try {
            List<SimplePatientVO> simplePatientVOS = ucUserFacade.ucId2Patient(ucUserId).getData();
            return getLatestPatient(simplePatientVOS);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("PatientUtil getLatestPatient出现异常, msg={}", e.getMessage());
        }

        return null;
    }


    public static Long getDoctorIdByUcDoctorId(Long ucDoctorId) {
        if (Objects.isNull(ucDoctorId)) {
            return 0L;
        }
        if (ucUserFacade == null) {
            log.error("注入ucUserFacade失败！");
            return 0L;
        }
        try {
            Result<BusinessUserIdVO> result = ucUserFacade.ucId2businessId(UcUserIdDTO.builder().ucDoctorId(ucDoctorId).build());
            Long doctorId = result.getData().getDoctorId();
            return Objects.isNull(doctorId) ? 0L : doctorId;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("DoctorUtil getUcDoctorIdByDoctorId出现异常, msg={}", e.getMessage());
        }
        return 0L;
    }

}
