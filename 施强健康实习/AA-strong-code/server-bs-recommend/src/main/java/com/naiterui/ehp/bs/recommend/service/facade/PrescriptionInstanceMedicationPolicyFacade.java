package com.naiterui.ehp.bs.recommend.service.facade;

import com.drstrong.health.common.response.prescription.PrescriptionInstanceMedicationPolicyResponse;

import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2024/10/12 11:39
 */
public interface PrescriptionInstanceMedicationPolicyFacade {
    List<PrescriptionInstanceMedicationPolicyResponse> getPolicyListByInstanceSnList(Set<String> instanceSnList);
}
