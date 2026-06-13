package com.naiterui.ehp.bs.emr.remote.plus;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.Patient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.List;

@Component
@Slf4j
public class PatientFacadePlus {

    @Resource
    private PatientFacade patientFacade;

    /**
     * 根据ucPatientId查询患者信息
     * @param ucPatientId 患者ucUserId
     * @return 患者信息
     */
    public PatientVO queryPatientByUcUserId(Long ucPatientId) {
        try {
            Result<PatientVO> result = patientFacade.selectByUcUserId(ucPatientId);
            log.info("queryPatientByUcUserId,ucPatientId：{} result:{}", ucPatientId, JSON.toJSONString(result));
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("根据ucPatientId查询患者信息失败 e:{}", e.toString());
        }
        return new PatientVO();
    }
}
