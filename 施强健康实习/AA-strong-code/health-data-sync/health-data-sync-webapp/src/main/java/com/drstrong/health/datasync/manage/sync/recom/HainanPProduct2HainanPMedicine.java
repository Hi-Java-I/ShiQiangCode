package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.PMedicine;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanPMedicine;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanPProduct;
import com.drstrong.health.datasync.service.ehp.PMedicineService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanPMedicineService;
import org.springframework.stereotype.Component;

@Component
public class HainanPProduct2HainanPMedicine extends BaseSyncByImplManage<HaiNanPProduct, PMedicine, HaiNanPMedicine, PMedicineService, HaiNanPMedicineService> {
    public HainanPProduct2HainanPMedicine(PMedicineService d, HaiNanPMedicineService e) {
        super(d, e);
    }
}
