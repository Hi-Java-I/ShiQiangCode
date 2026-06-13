package com.naiterui.ehp.bs.cms.modules.recommend.service;

import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecom;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecomDetail;

import java.util.List;

public interface IPrescriptionRecomEffectiveService {

    /**
     * 查看推荐方详情时触发有效、失效状态
     * @param prescriptionRecom
     * @param detailList
     */
    void effectivePrescriptionRecom(PrescriptionRecom prescriptionRecom, List<PrescriptionRecomDetail> detailList);

    /**
     * 定时任务触发推荐有效、失效状态
     */
    void effectiveSchedule();

}
