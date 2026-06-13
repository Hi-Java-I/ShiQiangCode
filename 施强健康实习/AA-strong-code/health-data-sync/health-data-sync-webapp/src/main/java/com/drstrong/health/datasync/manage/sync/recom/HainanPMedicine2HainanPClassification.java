package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.PClassification;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanPClassification;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanPMedicine;
import com.drstrong.health.datasync.service.ehp.PClassificationService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanPClassificationService;
import org.springframework.stereotype.Component;

@Component
public class HainanPMedicine2HainanPClassification extends BaseSyncByImplManage<HaiNanPMedicine, PClassification,HaiNanPClassification, PClassificationService, HaiNanPClassificationService> {
    public HainanPMedicine2HainanPClassification(PClassificationService d, HaiNanPClassificationService e) {
        super(d, e);
    }
}
