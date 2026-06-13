package com.naiterui.ehp.bs.patient.service.wechat;

import com.naiterui.ehp.bp.bo.patient.wechat.PatientCheckAttentionRequest;
import com.naiterui.ehp.bp.bo.patient.wechat.PatientCheckAttentionVO;

/**
 * 患者微信公众号相关内容
 *
 * @author liuqiuyi
 * @date 2024/4/18 10:53
 */
public interface PatientOfficialAccountService {
    /**
     * 校验患者是否关注公众号
     *
     * @author liuqiuyi
     * @date 2024/4/18 10:54
     */
    PatientCheckAttentionVO checkAttention(PatientCheckAttentionRequest patientCheckAttentionRequest, Long ucUserId);

    /**
     * 保存患者点击链接事件
     *
     * @author liuqiuyi
     * @date 2024/4/18 15:30
     */
    void saveGetAttentionEvent(PatientCheckAttentionRequest patientCheckAttentionRequest, Long userId);
}
