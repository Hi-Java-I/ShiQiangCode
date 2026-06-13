package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.extra.spring.SpringUtil;
import com.naiterui.ehp.bs.recommend.service.PatientLastDiagnosisService;
import org.springframework.util.Assert;

import java.util.List;

/**
 * <pre>
 *    患者智能标签
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/7/30 下午2:27
 * @since 1.0.0
 */
public class PatientIntelligentLabelUtil {

    /**
     * 设置诊断结果
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     * @param diagnosis 诊断结果
     */
    public static void putDiagnosis(Long doctorId, Long patientId, List<String> diagnosis) {
        if (!PatientUtils.checkPatientIdExist(patientId)) {
            return;
        }
        Assert.notNull(patientId, "设置复诊时间失败，患者ID不能为null");
        Assert.notNull(diagnosis, String.format("设置结果失败，复诊时间不能为null，医生id:%s 患者id:%s", doctorId, patientId));
        // 这里直接存入 DB,不在使用 redis
        SpringUtil.getBean(PatientLastDiagnosisService.class).putDiagnosisAsLock(doctorId, patientId, diagnosis);
    }
}
