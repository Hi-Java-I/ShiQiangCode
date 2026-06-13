package com.drstrong.health.datasync.manage.sync.cure;


import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.CureConsult;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanCureConsult;
import com.drstrong.health.datasync.service.ehp.CureConsultService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanCureConsultService;
import org.springframework.stereotype.Component;

@Component
public class CureConsult2HaiNanCureConsult extends BaseSyncByImplManage<CureConsult, CureConsult, HaiNanCureConsult, CureConsultService, HaiNanCureConsultService> {

    public CureConsult2HaiNanCureConsult(CureConsultService cureConsultService, HaiNanCureConsultService haiNanCureConsultService) {
        super(cureConsultService, haiNanCureConsultService);
    }
}
