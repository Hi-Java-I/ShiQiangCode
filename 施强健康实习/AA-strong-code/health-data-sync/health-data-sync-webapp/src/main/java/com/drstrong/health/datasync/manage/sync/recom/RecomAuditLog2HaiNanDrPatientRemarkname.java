package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.DrPatientRemarkname;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrPatientRemarkname;
import com.drstrong.health.datasync.service.ehp.DrPatientRemarknameService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDrPatientRemarknameService;
import org.springframework.stereotype.Component;

@Component
public class RecomAuditLog2HaiNanDrPatientRemarkname extends BaseSyncByImplManage<RecomAuditLog, DrPatientRemarkname, HaiNanDrPatientRemarkname, DrPatientRemarknameService, HaiNanDrPatientRemarknameService> {
    public RecomAuditLog2HaiNanDrPatientRemarkname(DrPatientRemarknameService d, HaiNanDrPatientRemarknameService e) {
        super(d, e);
    }
}
