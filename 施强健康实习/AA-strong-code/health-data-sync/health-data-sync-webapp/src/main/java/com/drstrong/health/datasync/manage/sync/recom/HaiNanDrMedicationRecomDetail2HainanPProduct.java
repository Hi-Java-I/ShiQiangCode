package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.PProduct;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrMedicationRecomDetail;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanPProduct;
import com.drstrong.health.datasync.service.ehp.PProductService;
import com.drstrong.health.datasync.service.hainanehp.HaiNanPProductService;
import org.springframework.stereotype.Component;

@Component
public class HaiNanDrMedicationRecomDetail2HainanPProduct extends BaseSyncByImplManage<HaiNanDrMedicationRecomDetail, PProduct, HaiNanPProduct, PProductService, HaiNanPProductService> {
    public HaiNanDrMedicationRecomDetail2HainanPProduct(PProductService d, HaiNanPProductService e) {
        super(d, e);
    }
}
