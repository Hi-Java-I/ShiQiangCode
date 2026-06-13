package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomInfo;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrMedicationRecomInfo;
import com.drstrong.health.datasync.service.ehp.DrMedicationRecomInfoService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDrMedicationRecomInfoService;
import org.springframework.stereotype.Component;

@Component
public class RecomAuditLog2HainanDrMedicationRecomInfo extends BaseSyncByImplManage<RecomAuditLog, DrMedicationRecomInfo, HaiNanDrMedicationRecomInfo, DrMedicationRecomInfoService, HaiNanDrMedicationRecomInfoService> {
    public RecomAuditLog2HainanDrMedicationRecomInfo(DrMedicationRecomInfoService d, HaiNanDrMedicationRecomInfoService e) {
        super(d, e);
    }
}
