package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.CommonDiagnosisDTO;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionDiagnosisEntity;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 处方关联诊断表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
public interface IPrescriptionDiagnosisService extends IService<PrescriptionDiagnosisEntity> {


    /**
     * 批量保存处方诊断
     *
     * @param prescriptionSn
     * @param dtos
     */
    void batchSavePrescriptionDiagnosis(String prescriptionSn, List<CommonDiagnosisDTO> dtos);


    /**
     * 删除处方诊断
     *
     * @param prescriptionSn
     */
    void delPrescriptionDiagnosisBySn(String prescriptionSn);


    /**
     * 查询处方诊断
     *
     * @param prescriptionSn
     * @return
     */
    List<PrescriptionDiagnosisEntity> queryByPrescriptionSn(String prescriptionSn);


    /**
     * 批量查询处方诊断
     *
     * @param prescriptionSnList
     * @return
     */
    Map<String, List<PrescriptionDiagnosisEntity>> queryDiagnosisMap(List<String> prescriptionSnList);

    void batchDelPrescriptionBySn(List<String> prescriptionSnList);
}
