package com.naiterui.ehp.bs.recommend.service.facade.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceMedicationPolicyResponse;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.service.facade.PrescriptionInstanceMedicationPolicyFacade;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2024/10/12 11:39
 */
@Slf4j
@Service
public class PrescriptionInstanceMedicationPolicyFacadeImpl implements PrescriptionInstanceMedicationPolicyFacade {
    @Resource
    IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Override
    public List<PrescriptionInstanceMedicationPolicyResponse> getPolicyListByInstanceSnList(Set<String> instanceSnList) {
        log.info("根据处方实例编号查询政策信息的入参为：{}", JSONUtil.toJsonStr(instanceSnList));
        List<PrescriptionInstanceMedicationPolicy> policyListByInstanceSnList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList);
        if (CollectionUtil.isEmpty(policyListByInstanceSnList)) {
            return Lists.newArrayList();
        }
        return BeanUtil.copyToList(policyListByInstanceSnList, PrescriptionInstanceMedicationPolicyResponse.class);
    }
}
