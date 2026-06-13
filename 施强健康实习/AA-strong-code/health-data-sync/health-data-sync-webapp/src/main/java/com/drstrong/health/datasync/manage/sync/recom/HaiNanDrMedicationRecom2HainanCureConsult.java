package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.CureConsult;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanCureConsult;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrMedicationRecom;
import com.drstrong.health.datasync.service.ehp.CureConsultService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanCureConsultService;
import org.springframework.stereotype.Component;

@Component
public class HaiNanDrMedicationRecom2HainanCureConsult extends BaseSyncByImplManage<HaiNanDrMedicationRecom, CureConsult, HaiNanCureConsult, CureConsultService, HaiNanCureConsultService> {

    public HaiNanDrMedicationRecom2HainanCureConsult(CureConsultService d, HaiNanCureConsultService e) {
        super(d, e);
    }
}
