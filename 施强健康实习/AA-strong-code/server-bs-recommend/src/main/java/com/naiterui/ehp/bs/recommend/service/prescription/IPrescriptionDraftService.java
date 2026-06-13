package com.naiterui.ehp.bs.recommend.service.prescription;

import cn.strong.erp.query.model.StaffVo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.request.prescription.BdModifyInvalidAgreementAuditReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.vo.prescription.PrescriptionDraftVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionDraftEntity;

import java.util.List;

/**
 * @author huangpeng
 * @description IPrescriptionDraftService
 * @since 2024/10/9
 */

public interface IPrescriptionDraftService extends IService<PrescriptionDraftEntity> {

    /**
     * 保存协定方快照信息
     *
     * @param dto
     * @return
     */
    String saveProtocolDraft(ProtocolPrescriptionDTO dto, Boolean auditFlag);

    /**
     * 审核完成后向线上协定方方库进入数据同步
     *
     * @param bussinessCode
     */
    String syncProtocolDraft(String bussinessCode);

    PrescriptionDraftEntity getByBussinessCode(String bussinessCode);

    PrescriptionDraftEntity getLastByprescriptionSn(String prescriptionSn);

    List<PrescriptionVO> queryList(QueryPrescriptionRequest request);

    void associationById(Long prescriptionId, String associationId);

    void delByPrescriptionSn(ProtocolPrescriptionDTO dto);

    PrescriptionDraftVO prescriptionDraftDatail(String prescriptionSn, Long recordId);

    void invalidWorkOrderAndBackLog(String prescriptionSn);

    StaffVo checkSystemAlarm(PrescriptionDraftEntity prescriptionDraftEntity);

    void bdModifyInvalidAgreementAudit(BdModifyInvalidAgreementAuditReq bdModifyInvalidAgreementAuditReq);

    List<StaffVo> getBdLeaderInfoList(String erpId);

    StaffVo getProvincialStaffVo(String erpId);

    void bdBindCreateAgreementAudit(Long doctorId, String erpId);

    void synOldPolicy(String synOldPolicyPrescription);
}
