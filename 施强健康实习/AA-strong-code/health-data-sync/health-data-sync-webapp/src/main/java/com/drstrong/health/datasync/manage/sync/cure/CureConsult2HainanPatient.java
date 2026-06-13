package com.drstrong.health.datasync.manage.sync.cure;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.CureConsult;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanPatient;
import com.drstrong.health.datasync.service.ehp.PatientService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanPatientService;
import org.springframework.stereotype.Component;

@Component
public class CureConsult2HainanPatient extends BaseSyncByImplManage<CureConsult, Patient, HaiNanPatient, PatientService, HaiNanPatientService> {
    public CureConsult2HainanPatient(PatientService d, HaiNanPatientService e) {
        super(d, e);
    }
}
