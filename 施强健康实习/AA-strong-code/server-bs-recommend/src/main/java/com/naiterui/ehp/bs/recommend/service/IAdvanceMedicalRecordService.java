package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.mq.AutoAdvanceMedicalRecordMqMsg;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.vo.AmrRelationPrescriptionVO;
import com.drstrong.health.common.vo.PendingProcessingAmrVO;
import com.drstrong.health.common.vo.prescription.AdvanceMedicalRecordDetailVO;
import com.drstrong.health.common.vo.prescription.SimpleAdvanceMedicalRecordInfoVO;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.bean.AdvanceMedicalRecord;
import com.naiterui.ehp.bs.recommend.dto.*;
import com.naiterui.ehp.bs.recommend.vo.ShareMedicationRecommendationVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;

import java.util.List;

/**
 * <p>
 * 预病历表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-04-29
 */
public interface IAdvanceMedicalRecordService extends IService<AdvanceMedicalRecord> {

    /**
     * 保存预病历
     *
     * @param medicalRecordDTO
     */
    SaveAdvanceMedicalRecordDTO saveAdvanceMedicalRecord(AdvanceMedicalRecordDTO medicalRecordDTO);

    /**
     * 取消预病历
     *
     * @param id
     * @param recordState
     */
    PendingProcessingAmrVO updateAdvanceMedicalRecordStateById(Long id, Integer recordState);

    /**
     * 预病历详情
     *
     * @param id
     * @return
     */
    AdvanceMedicalRecordDetailVO getAdvanceMedicalRecordInfoById(Long id);

    /**
     * 通过陪诊ID批量获取预病历信息
     *
     * @param accompanyPatientsRecordIds
     */
    List<SimpleAdvanceMedicalRecordInfoVO> getByAccompanyPatientsRecordIds(List<Long> accompanyPatientsRecordIds);

    /**
     * 根据量表结果ID获取预病历信息
     *
     * @param advanceScaleResultIds
     * @return
     */
    List<SimpleAdvanceMedicalRecordInfoVO> getAdvanceByScaleResultIds(List<Long> advanceScaleResultIds);

    /**
     * 通过陪诊ID获取预病历数量
     *
     * @param accompanyPatientsRecordIds
     * @return
     */
    List<SimpleAdvanceMedicalRecordInfoVO> countByAccompanyPatientsRecordIds(List<Long> accompanyPatientsRecordIds);

    /**
     * 获取未付款的陪诊ID
     *
     * @param accompanyPatientsRecordIds
     * @return
     */
    List<SimpleAdvanceMedicalRecordInfoVO> getPatientNoPayRecordIds(List<Long> accompanyPatientsRecordIds);

    /**
     * 根据ID查询未处理的用药建议
     *
     * @param medicationAdviceId
     * @return
     */
    AdvanceMedicalRecord queryMedicationAdviceById(Long medicationAdviceId, Integer recordState);

    /**
     * 保存用药建议
     *
     * @param medicationRecommendationDTO
     * @return
     */
    Long saveMedicationRecommendation(AdvanceMedicationRecommendationDTO medicationRecommendationDTO);

    /**
     * 失效预病历
     *
     * @param id
     */
    void loseEfficacyAdvanceMedicalRecordById(Long id);

    /**
     * 分享用药建议
     *
     * @param medicationRecommendationDTO
     */
    ShareMedicationRecommendationVO shareMedicationRecommendation(ShareMedicationRecommendationDTO medicationRecommendationDTO);

    /**
     * 获取已确认预病历数量
     *
     * @param req
     * @return
     */
    Integer countConfirmedAdvanceMedicalRecord(BdAccompanyQueryReq req);

    Integer getAdvanceMedicalRecordTypeById(Long id);

    /**
     * 获取药品详情（用药建议）
     *
     * @param recomParamVO
     * @return
     */
    List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> getMedicalDetailVOForAdvice(RecomParamVO recomParamVO);

    /**
     * 合并预病历
     *
     * @param accompanyPatientsRecordIds
     */
    void margeAdvanceMedicalRecord(List<Long> accompanyPatientsRecordIds);

    /**
     * 根据陪诊ID获取关联的处方单
     *
     * @param accompanyPatientsRecordIds
     * @return
     */
    List<AmrRelationPrescriptionVO> getPrescriptionSnListByAccompanyPatientsRecordIds(List<Long> accompanyPatientsRecordIds);

    /**
     * 判断用药建议是否已认领
     *
     * @param medicationRecommendationId 用药建议ID
     * @return true-已认领，false-未认领
     */
    Boolean checkMedicationRecommendationClaimed(Long medicationRecommendationId);

    /**
     * 新建量表测评预病历
     *
     * @param dto
     */
    void saveScaleCenterAdvanceMedicalRecord(ScaleCenterAdvanceMedicalRecordDTO dto);

    /**
     * 自动审核预病历MQ发送
     *
     * @author liuqiuyi
     * @date 2025/11/19 10:30
     */
    void sendAutoAdvanceMedicalRecordMq(SaveAdvanceMedicalRecordDTO saveAdvanceMedicalRecordDTO);

    /**
     * 自动审核预病历
     *
     * @author liuqiuyi
     * @date 2025/11/19 10:46
     */
    void autoAdvanceMedicalRecord(AutoAdvanceMedicalRecordMqMsg autoAdvanceMedicalRecordMqMsg);
}
