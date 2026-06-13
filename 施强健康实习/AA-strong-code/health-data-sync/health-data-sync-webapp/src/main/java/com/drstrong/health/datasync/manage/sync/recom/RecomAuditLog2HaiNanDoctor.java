package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.Doctor;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDoctor;
import com.drstrong.health.datasync.service.ehp.DoctorService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDoctorService;
import org.springframework.stereotype.Component;

@Component
public class RecomAuditLog2HaiNanDoctor extends BaseSyncByImplManage<RecomAuditLog, Doctor, HaiNanDoctor, DoctorService, HaiNanDoctorService> {
    public RecomAuditLog2HaiNanDoctor(DoctorService d, HaiNanDoctorService e) {
        super(d, e);
    }
}
