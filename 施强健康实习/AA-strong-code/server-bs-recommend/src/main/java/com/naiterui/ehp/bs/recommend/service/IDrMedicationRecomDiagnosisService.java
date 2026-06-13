package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.PatientDiagnosisInfoVO;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bo.AddRecomDiagnosisBO;
import com.naiterui.ehp.bs.recommend.bo.DrMedicationRecomInfoBO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 处方诊断详情表
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
public interface IDrMedicationRecomDiagnosisService extends IService<DrMedicationRecomDiagnosis> {

    /**
     * 查询诊断列表
     *
     * @param presOfflineId
     * @param presType      0: 线上  1：线下
     * @return
     */
    List<DrMedicationRecomDiagnosis> listByPresIdAndType(Long presOfflineId, int presType);

    /**
     * 查询诊断列表
     *
     * @param recommendIds
     * @param presType     0: 线上  1：线下
     * @return
     */
    List<DrMedicationRecomDiagnosis> listByPresIdsAndType(Collection<Long> recommendIds, int presType);


    /**
     * 批量保存开方诊断
     *
     * @return
     */
    boolean batchSaveRecommendDiagnosis(List<AddRecomDiagnosisBO> diagnosisList);

    /**
     * 根据处方号查询诊断
     *
     * @param instanceSns
     * @return
     */
    List<DrMedicationRecomDiagnosis> listDiagnosisBySerialNumber(List<String> instanceSns);

    /**
     * 根据处方号批量查询诊断
     *
     * @param instanceSns
     * @return
     */
    Map<String, List<DrMedicationRecomInfoBO>> mapDiagnosisBySerialNumbers(List<String> instanceSns);

    /**
     * 患者最近诊断
     *
     * @param ucPatientId
     * @return
     */
    PatientDiagnosisInfoVO getLastPatientDiagnosisInfoByUcPatientId(Long ucPatientId);

    /**
     * 根据父处方SN查询诊断详情
     *
     * @param instanceSnList
     * @return
     */
    List<DiagnosisVO> queryDiagnosisVOByInstanceIdList(List<Long> instanceSnList);
}