package com.naiterui.ehp.bs.recommend.controller.job;

import com.naiterui.ehp.bs.recommend.service.job.PrescriptionEffectivenessExtraJob;
import com.naiterui.ehp.bs.recommend.service.job.TreatmentXuFangRemindJob;
import com.naiterui.ehp.bs.recommend.service.job.StockNotEnoughJob;
import com.xxl.job.core.biz.model.ReturnT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/inner/timeTask/recommend")
@Slf4j
public class XxlJobController {

    @Resource
    private PrescriptionEffectivenessExtraJob prescriptionEffectivenessExtraJob;

    @Resource
    private TreatmentXuFangRemindJob treatmentXuFangRemindJob;

    @Resource
    private StockNotEnoughJob stockNotEnoughJob;

    @RequestMapping("/dealEffectiveExtraCompensationData")
    public ReturnT<String> dealEffectiveExtraCompensationData() {
        return prescriptionEffectivenessExtraJob.dealCompensationData();
    }

    @RequestMapping("/createXuFangRemindPatientBacklog")
    public ReturnT<String> createXuFangRemindPatientBacklog(String param) {
        return treatmentXuFangRemindJob.createXuFangRemindPatientBacklog(param);
    }

    @RequestMapping("/invalidXuFangRemindPatientBacklog")
    public ReturnT<String> invalidXuFangRemindPatientBacklog(String param) {
        return treatmentXuFangRemindJob.invalidXuFangRemindPatientBacklog(param);
    }

    @RequestMapping("/dealStockNotEnoughWarning")
    public ReturnT<String> dealStockNotEnoughWarning() {
        return stockNotEnoughJob.dealStockNotEnoughWarning();
    }
}
