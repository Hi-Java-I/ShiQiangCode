package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.prescription.DeleteUnionUseDrugReq;
import com.drstrong.health.common.request.prescription.RepairUnionUseDrugReq;
import com.drstrong.health.common.vo.prescription.PrescriptionUnionUseDrugVO;
import com.drstrong.health.common.vo.prescription.UnionUseDrugVO;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionUnionUseDrug;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/12/19 10:16
 * @ClassName: IPrescriptionUnionUseDrugService
 */
public interface IPrescriptionUnionUseDrugService extends IService<PrescriptionUnionUseDrug> {

    Integer repairUnionUseDrugForPrescription(RepairUnionUseDrugReq req);

    PrescriptionUnionUseDrugVO unionUseDrugList(String prescriptionCode);

    void delByUnionUseDrugId(Long unionUseDrugId, List<String> prescriptionSns, List<PrescriptionBusinessRelation> businessRelations);

    List<PrescriptionUnionUseDrug> selectListByBusinessCodes(List<String> prescriptionSns);

    void delByIds(List<Long> removeIds);

    void deleteUnionUseDrug(DeleteUnionUseDrugReq req);

    Map<String, List<UnionUseDrugVO>> unionUseDrugMap(List<String> prescriptionSns);
}
