package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.PrescriptionInstanceRelationReq;
import com.drstrong.health.common.request.prescription.TreatmentPlanPriceRequest;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.response.prescription.TreatmentPlanPriceResponse;
import com.drstrong.health.common.vo.PrescriptionInstanceServicePolicyVO;
import com.drstrong.health.common.vo.prescription.TreatmentPlanFeeInfo;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceServicePolicyEntity;
import com.naiterui.ehp.bs.recommend.bo.AddPreServicePolicyBO;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 联合处方政策费用表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-01-08
 */
public interface IPrescriptionInstanceServicePolicyService extends IService<PrescriptionInstanceServicePolicyEntity> {

    List<PrescriptionInstanceServicePolicyEntity> getByInstanceSnList(List<String> instanceSnList);

    /**
     * 治疗方案价格查询
     *
     * @return
     */
    TreatmentPlanPriceResponse queryTreatmentPlanPrice(TreatmentPlanPriceRequest request);

    /**
     * 通过父处方查询
     *
     * @param instanceSn
     * @return
     */
    PrescriptionInstanceServicePolicyEntity queryByInstanceSn(String instanceSn);

    /**
     * 保存联合处方政策费用
     *
     * @param addPreServicePolicyBO
     */
    void savePrescriptionInstanceServicePolicy(AddPreServicePolicyBO addPreServicePolicyBO);


    /**
     * 计算联合处方价格、药费
     *
     * @param prescriptionSn
     */
    void calculationTreatmentPlanPrice(String prescriptionSn, Boolean repairDataFlag);

    /**
     * 获取诊后病程服务费列表
     *
     * @param policyFee
     * @return
     */
    List<ServicePackageDetailVO> queryCourseDiseaseServiceFee(BigDecimal policyFee, String lastParentSn, Long ucDoctorId);

    List<TreatmentPlanFeeInfo> getTreatmentPlanFeeInfo(List<String> instanceSnList);

    /**
     * 是否存在联合处方政策
     *
     * @param instanceSn
     * @return
     */
    Boolean existServicePolicyByInstanceSn(String instanceSn);

    /**
     * 获取sku政策，无政策企微告警
     *
     * @param instanceSn
     * @param skuCode
     * @param skuPolicyCode
     * @param commonPolicyInfoResponses
     * @return
     */
    CommonPolicyInfoResponse checkSystemAlarm(String instanceSn, String skuCode, String skuPolicyCode, List<CommonPolicyInfoResponse> commonPolicyInfoResponses);

    List<String> getInstanceSnByDoctorId(List<Long> doctorIds);

    BigDecimal getPrescriptionDoctorSelfSetFee(Long recomId);

    /**
     * 修复处方药品政策数据
     *
     * @param instanceSn
     */
    void repairRecommendPolicyData(String instanceSn);

    List<PrescriptionInstanceRelationResponse> getUnPurchasePrescription(PrescriptionInstanceRelationReq req);

    List<PrescriptionInstanceServicePolicyVO> getTreatmentPlanPrice(List<String> instanceSnList);
}
