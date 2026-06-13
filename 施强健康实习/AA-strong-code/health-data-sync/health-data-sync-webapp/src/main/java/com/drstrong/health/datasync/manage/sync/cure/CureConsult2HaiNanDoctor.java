package com.drstrong.health.datasync.manage.sync.cure;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.CureConsult;
import com.drstrong.health.datasync.model.ehp.entity.Doctor;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDoctor;
import com.drstrong.health.datasync.service.ehp.DoctorService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanDoctorService;
import org.springframework.stereotype.Component;

@Component
public class CureConsult2HaiNanDoctor extends BaseSyncByImplManage<CureConsult, Doctor, HaiNanDoctor, DoctorService, HaiNanDoctorService> {
    public CureConsult2HaiNanDoctor(DoctorService d, HaiNanDoctorService e) {
        super(d, e);
    }
}
