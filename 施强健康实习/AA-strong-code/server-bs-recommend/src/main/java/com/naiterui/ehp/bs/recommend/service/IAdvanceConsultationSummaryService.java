package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.common.vo.AdvanceConsultationSummaryVO;
import com.naiterui.ehp.bs.recommend.bean.AdvanceConsultationSummary;
import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.recommend.dto.AdvanceConsultationSummaryDTO;

/**
* @author Zan421
* @description 针对表【advance_consultation_summary(预问诊小结)】的数据库操作Service
* @createDate 2025-04-30 16:32:26
*/
public interface IAdvanceConsultationSummaryService extends IService<AdvanceConsultationSummary> {

    /**
     * 保存预问诊小结
     *
     * @param advanceConsultationSummaryDTO
     */
    void saveAdvanceConsultationSummary(AdvanceConsultationSummaryDTO advanceConsultationSummaryDTO);

    /**
     * 获取预问诊小结详情
     *
     * @param advanceMedicalRecordId 预病历ID
     * @return
     */
    AdvanceConsultationSummary queryAdvanceConsultationSummary(Long advanceMedicalRecordId);

    /**
     * 根据最近一次的治疗方案，填充预问诊小结
     *
     * @param ucDoctorId    医生用户中心ID
     * @param ucPatientId   患者用户中心ID（如果没有，传null）
     * @return
     */
    AdvanceConsultationSummaryVO queryLastTreatmentPlanForAdvanceConsultationSummary(Long ucDoctorId, Long ucPatientId);
}
