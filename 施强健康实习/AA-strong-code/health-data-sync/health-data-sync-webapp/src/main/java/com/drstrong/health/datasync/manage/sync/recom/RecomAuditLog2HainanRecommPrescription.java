package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.model.ehp.entity.RecommPrescription;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanRecommPrescription;
import com.drstrong.health.datasync.service.ehp.RecommPrescriptionService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanRecommPrescriptionService;
import org.springframework.stereotype.Component;

@Component
public class RecomAuditLog2HainanRecommPrescription extends BaseSyncByImplManage<RecomAuditLog, RecommPrescription, HaiNanRecommPrescription, RecommPrescriptionService, HaiNanRecommPrescriptionService> {
    public RecomAuditLog2HainanRecommPrescription(RecommPrescriptionService d, HaiNanRecommPrescriptionService e) {
        super(d, e);
    }
}
