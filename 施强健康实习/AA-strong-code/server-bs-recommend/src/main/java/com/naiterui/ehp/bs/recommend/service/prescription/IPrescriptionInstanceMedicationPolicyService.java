package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.recommend.WesternMedicationDrugCycleDTO;
import com.drstrong.health.common.vo.recom.WesternMedicationDrugCycleVO;
import com.drstrong.health.common.request.prescription.CompensationPrescriptionPolicyRequest;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDrugCycleVO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 处方实例药品政策表 服务类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024-08-28
 */
public interface IPrescriptionInstanceMedicationPolicyService extends IService<PrescriptionInstanceMedicationPolicy> {

    List<PrescriptionInstanceMedicationPolicy> getPolicyListByInstanceSnList(Set<String> instanceSnList);

    List<PrescriptionInstanceMedicationPolicy> getPolicyListByInstanceIdList(List<Long> instanceIdList, Integer instanceType);

    void batchSaveMedicationPolicy(List<PrescriptionInstanceMedicationPolicy> policyList);

    List<PrescriptionInstanceMedicationPolicy> getPolicyByInstanceIdAndType(Long instanceId, Integer instanceType);

    void compensationPrescriptionPolicy(CompensationPrescriptionPolicyRequest request);

    List<WesternMedicationDrugCycleVO> getWesternMedicationDrugCycle(List<WesternMedicationDrugCycleDTO> cycleDTOList);
}
