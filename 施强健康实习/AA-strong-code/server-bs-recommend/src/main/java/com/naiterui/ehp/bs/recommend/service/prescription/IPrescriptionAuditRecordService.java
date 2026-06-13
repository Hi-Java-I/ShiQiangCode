package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.prescription.AuditPrescriptionReq;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionAuditRecordEntity;

import java.util.List;

/**
 * @author huangpeng
 * @description IPrescriptionAuditRecordService
 * @since 2024/10/9
 */

public interface IPrescriptionAuditRecordService extends IService<PrescriptionAuditRecordEntity> {

    String auditPrescription(AuditPrescriptionReq auditPrescriptionReq);

    List<PrescriptionAuditRecordEntity> getByBussinessSnList(List<String> bussinessSnList);

    PrescriptionAuditRecordEntity getLastByBussinessSn(String bussinessSn);
}
