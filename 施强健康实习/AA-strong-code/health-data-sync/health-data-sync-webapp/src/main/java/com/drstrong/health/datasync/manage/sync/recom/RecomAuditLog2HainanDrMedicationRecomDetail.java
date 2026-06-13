package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomDetail;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrMedicationRecomDetail;
import com.drstrong.health.datasync.service.ehp.DrMedicationRecomDetailService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDrMedicationRecomDetailService;
import org.springframework.stereotype.Component;

@Component
public class RecomAuditLog2HainanDrMedicationRecomDetail extends BaseSyncByImplManage<RecomAuditLog, DrMedicationRecomDetail, HaiNanDrMedicationRecomDetail, DrMedicationRecomDetailService, HaiNanDrMedicationRecomDetailService> {
    public RecomAuditLog2HainanDrMedicationRecomDetail(DrMedicationRecomDetailService d, HaiNanDrMedicationRecomDetailService e) {
        super(d, e);
    }
}
