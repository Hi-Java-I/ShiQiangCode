package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.response.prescription.ReasonablePharmacyResponse;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionEffectiveness;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;

import java.util.List;

/**
 * @author zws
 * 操作日志
 */
public interface ILogService {

    /**
     * 调用日志服务，存储处方操作日志
     * @param recom
     */
    void pushMedicationRecomLog(MedicationRecom recom);


    /**
     * 存储健康辅助方日志
     * @param prescription
     * */
    void pushHealthPrescriptionLog(DrHealthPrescription prescription);

    /**
     * 处方价格变更日志
     * @param
     * */
    void pushPrescriptionPriceChangeLog(ProtocolPrescriptionDTO dto);

    /**
     * 记录判定日志
     *
     * @param prescriptionEffectivenessList
     */
    void batchSavePrescriptionEffectivenessLog(Integer operationType, List<PrescriptionEffectiveness> prescriptionEffectivenessList
            , Long createdById, String createdBy, Integer uploaderType);

    void saveReasonablePharmacyLog(RecomParamVO vo, List<ReasonablePharmacyResponse> result);
}
