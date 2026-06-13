package com.drstrong.health.datasync.manage.sync.recom;

import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.model.ehp.entity.PSku;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrMedicationRecom;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrMedicationRecomDetail;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanPSku;
import com.drstrong.health.datasync.service.ehp.impl.PSkuServiceImpl;
import com.drstrong.health.datasync.service.hainanehp.Impl.HaiNanPSkuServiceImpl;
import org.springframework.stereotype.Component;

@Component
public class HaiNanDrMedicationRecomDetail2HaiNanPSku extends BaseSyncByImplManage<HaiNanDrMedicationRecomDetail, PSku, HaiNanPSku, PSkuServiceImpl, HaiNanPSkuServiceImpl> {
    public HaiNanDrMedicationRecomDetail2HaiNanPSku(PSkuServiceImpl d, HaiNanPSkuServiceImpl e) {
        super(d, e);
    }
}
