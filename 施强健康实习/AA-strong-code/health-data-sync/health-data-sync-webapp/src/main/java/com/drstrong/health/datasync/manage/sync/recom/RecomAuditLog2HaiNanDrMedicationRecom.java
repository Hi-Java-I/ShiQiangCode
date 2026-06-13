package com.drstrong.health.datasync.manage.sync.recom;


import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecom;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrMedicationRecom;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.service.ehp.DrMedicationRecomService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDrMedicationRecomService;
import org.springframework.stereotype.Component;

@Component
public class RecomAuditLog2HaiNanDrMedicationRecom extends BaseSyncByImplManage<RecomAuditLog, DrMedicationRecom, HaiNanDrMedicationRecom, DrMedicationRecomService, HaiNanDrMedicationRecomService> {

    public RecomAuditLog2HaiNanDrMedicationRecom(DrMedicationRecomService drMedicationRecomService, HaiNanDrMedicationRecomService haiNanDrMedicationRecomService) {
        super(drMedicationRecomService,haiNanDrMedicationRecomService);
    }
}
