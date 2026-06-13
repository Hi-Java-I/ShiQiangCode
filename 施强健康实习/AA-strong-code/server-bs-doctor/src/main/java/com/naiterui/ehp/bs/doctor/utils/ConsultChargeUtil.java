package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.naiterui.ehp.bs.doctor.vo.PatientVo;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 获取诊费工具类
 */
public class ConsultChargeUtil {

    /**
     * 获取患者的诊费
     */
    public static Integer getConsultCharge(Map<Long, Integer> consultCostMap, Long patientId) {
        Integer consultCharge = consultCostMap.get(patientId);
        if (consultCharge != null) {
            return consultCharge;
        }
        consultCharge = consultCostMap.get(0L);
        if (consultCharge != null) {
            return consultCharge;
        }
        return 0;
    }

    /**
     * 获取患者单独设置的诊费
     */
    public static void getConsultChargePersonal(Map<Long, Integer> consultCostMap, PatientVo patient) {
        Integer consultCharge = consultCostMap.get(patient.getId());
        if (consultCharge != null) {
            patient.setConsultCost(consultCharge);
            //非默认
            patient.setDefaultConsultCost(0);
            return;
        }
        patient.setDefaultConsultCost(1);
        consultCharge = consultCostMap.get(0L);
        if (consultCharge != null) {
            patient.setConsultCost(consultCharge);
            return;
        }
        patient.setConsultCost(0);
    }

    /**
     * 设置患者咨询费用
     *
     * @author liuqiuyi
     * @date 2025/10/30 15:18
     */
    public static void buildPatientCureConsultFeeConfig(List<CureConsultFeeResponse> cureConsultFeeResponseList, List<PatientVo> voList) {
        if (CollectionUtil.isEmpty(cureConsultFeeResponseList) || CollectionUtil.isEmpty(voList)) {
            return;
        }
        // 按照患者分组，目前一对医患仅有一个配置规则
        Map<Long, List<CureConsultFeeResponse>> patientFeeConfigListMap = cureConsultFeeResponseList.stream().collect(Collectors.groupingBy(CureConsultFeeResponse::getUcPatientId));
        for (PatientVo patientVo : voList) {
            if (!patientFeeConfigListMap.containsKey(patientVo.getUcUserId())) {
                continue;
            }
            CureConsultFeeResponse cureConsultFeeResponse = patientFeeConfigListMap.get(patientVo.getUcUserId()).get(0);
            cureConsultFeeResponse.setCharge(cureConsultFeeResponse.getCharge() / 100);
            cureConsultFeeResponse.setDuration(cureConsultFeeResponse.getDuration() / 60);
            patientVo.setCureConsultFeeResponse(cureConsultFeeResponse);
        }
    }

    /**
     * 单位转换
     *
     * @author liuqiuyi
     * @date 2025/10/30 16:49
     */
    public static CureConsultFeeResponse unitConverConsultFeeConfig(CureConsultFeeResponse cureConsultFeeResponse) {
        if (Objects.isNull(cureConsultFeeResponse)) {
            return null;
        }
        cureConsultFeeResponse.setCharge(cureConsultFeeResponse.getCharge() / 100);
        cureConsultFeeResponse.setDuration(cureConsultFeeResponse.getDuration() / 60);
        return cureConsultFeeResponse;
    }
}
