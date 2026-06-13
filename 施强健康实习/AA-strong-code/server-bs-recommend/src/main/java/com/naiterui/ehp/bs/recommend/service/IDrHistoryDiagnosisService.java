package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.domain.DrHistoryDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.CommonlyUseDiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisDTO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisHistoryVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.HistoryDiagnosisParam;

import java.util.List;

/**
 * <p>
 * 医生历史诊断
 * </p>
 *
 * @author xushaohua
 * @since 2021-12-08
 */
public interface IDrHistoryDiagnosisService extends IService<DrHistoryDiagnosis> {

    /**
     * 批量保存历史诊断
     * @param doctorId
     * @param ucDoctorId
     * @param diagnoses
     * @param medicationType 1 西药处方 2 中药处方
     */
    void saveDrHistoryDiagnosis(Long doctorId, Long ucDoctorId, List<DrMedicationRecomDiagnosis> diagnoses, int medicationType, String serialNumber);

    /**
     * 线下病历保存历史诊断
     * @param userId
     * @param diagnoses
     * @param medicationType
     */
    void saveDrHistoryDiagnosisByRole(Long userId, List<DiagnosisDTO> diagnoses, Integer medicationType, Integer role);

    /**
     * 医生端上传线下病历时保存历史诊断
     *
     * @param param 参数
     */
    void saveDoctorHistoryDiagnosis(HistoryDiagnosisParam param);

    /**
     * 获取诊断历史记录列表：区分中西处方诊断
     * @param doctorId
     * @param medicationType
     * @return
     */
    List<DiagnosisHistoryVO> getDiagnosisHistoryList(Long doctorId, Integer medicationType);

    /**
     * 获取指定角色诊断历史记录列表：不区分中西医
     * @param userId
     * @param medicationType
     * @param role
     * @return
     */
    List<DiagnosisHistoryVO> getDiagnosisHistoryListByRole(Long userId, Integer medicationType, Integer role);

    /**
     * 清除历史诊断列表：区分中西处方诊断
     * @param doctorId
     * @param medicationType
     */
    void clearDiagnosisHistory(Long doctorId, Integer medicationType);
    /**
     * 清除指定角色历史诊断列表：不区分中西处方诊断
     * @param userId
     * @param medicationType
     * @param role
     */
    void clearDiagnosisHistoryByRole(Long userId, Integer medicationType, Integer role);

    /**
     * 升级了最新的ICD-10西医诊断之后，需要根据名称替换一下原有的诊断id
     *
     * @author liuqiuyi
     * @date 2023/5/18 19:51
     */
    void replaceWesternDiagnosisId(List<DiagnosisHistoryVO> vos);

    /**
     * 获取常用诊断列表
     *
     * @param doctorId
     * @param medicationType
     * @return
     */
    List<CommonlyUseDiagnosisVO> getCommonlyUseDiagnosisList(Long doctorId, Integer medicationType);
}
