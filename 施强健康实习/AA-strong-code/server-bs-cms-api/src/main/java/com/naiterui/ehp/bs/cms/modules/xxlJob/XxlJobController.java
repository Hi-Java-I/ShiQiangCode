package com.naiterui.ehp.bs.cms.modules.xxlJob;

import cn.strong.common.base.Result;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.active.job.ActiveJob;
import com.naiterui.ehp.bs.cms.modules.combination.job.CombinationPrescriptionJob;
import com.naiterui.ehp.bs.cms.modules.dataCenter.job.BannerJob;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.job.DoctorLabelJob;
import com.naiterui.ehp.bs.cms.modules.doctorNotice.service.IDoctorNoticeService;
import com.naiterui.ehp.bs.cms.modules.excel.job.ExcelDealJob;
import com.naiterui.ehp.bs.cms.modules.oms.service.IEvaluationService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.represent.job.ApprovalProcessJob;
import com.naiterui.ehp.bs.cms.modules.represent.job.OpenReservationHistoryDoctorJob;
import com.xxl.job.core.biz.model.ReturnT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/9
 */
@RestController
@Slf4j
@RequestMapping("/inner/timedTask/cms")
public class XxlJobController {

    @Autowired
    private DoctorLabelJob doctorLabelJob;

    @Autowired
    private BannerJob bannerJob;

    @Autowired
    private ActiveJob activeJob;

    @Autowired
    private IEvaluationService evaluationService;

    @Resource
    private IPrescriptionRecomService prescriptionRecomService;

    @Autowired
    private IDoctorNoticeService doctorNoticeService;

    @Autowired
    private ApprovalProcessJob approvalProcessJob;

    @Autowired
    private OpenReservationHistoryDoctorJob openReservationHistoryDoctorJob;

    @Resource
    private ExcelDealJob excelDealJob;

    @Resource
    private CombinationPrescriptionJob combinationPrescriptionJob;

    @RequestMapping("/startLabelSalesMonth")
    public ReturnT<String> startLabelSalesMonth() {
        return doctorLabelJob.startLabelSalesMonth();
    }

    @RequestMapping("/startLabelConRateMonth")
    public ReturnT<String> startLabelConRateMonth() {
        return doctorLabelJob.startLabelConRateMonth();
    }

    @RequestMapping("/startLabelInactiveDay")
    public ReturnT<String> startLabelInactiveDay() {
        return doctorLabelJob.startLabelInactiveDay();
    }

    @RequestMapping("/startLabelRecallDay")
    public ReturnT<String> startLabelRecallDay() {
        return doctorLabelJob.startLabelRecallDay();
    }

    @RequestMapping("/startLabelGunnerMonth")
    public ReturnT<String> startLabelGunnerMonth() {
        return doctorLabelJob.startLabelGunnerMonth();
    }

    @RequestMapping("/changeAllActivityTimeStatus")
    public ReturnT<String> changeAllActivityTimeStatus(String param) {
        return bannerJob.changeAllActivityTimeStatus(param);
    }

    @RequestMapping("/statisticalActivity")
    public ReturnT<String> statisticalActivity() {
        return activeJob.statisticalActivity();
    }

    @RequestMapping("/evaluation/autoAudit")
    public ReturnT<String> evaluationAutoAudit(@RequestParam("param") String param) {
        return evaluationService.evaluationAutoAudit(param);
    }

    @RequestMapping("/recom/pollingPrescriptionRecom")
    public ReturnT<String> pollingPrescriptionRecom(@RequestParam("param") String param) {
        log.info("pollingPrescriptionRecom param:{}",param);
        prescriptionRecomService.pollingPrescriptionRecom();
        return ReturnT.SUCCESS;
    }

    /*@RequestMapping("/evaluation/handleAgencyId")
    public ReturnT<String> handleEvaluationAgencyId(@RequestParam("param") String param) {
        return evaluationService.handleEvaluationAgencyId(param);
    }*/

    @RequestMapping("/doctor/identityCard/expire/notify")
    public ReturnT<String> noticeDoctorIdentityCardExpire(@RequestBody List<Integer> param) {
        log.info("noticeDoctorIdentityCardExpire param:{}", param);
        doctorNoticeService.noticeDoctorIdentityCardExpire(param);
        return ReturnT.SUCCESS;
    }

    @RequestMapping("/updateApprovalProcess")
    public Result<Void> updateApprovalProcess() throws BusinessException {
        log.info("updateApprovalProcess" );
        approvalProcessJob.updateApprovalProcess();
        return Result.ok();
    }

    @RequestMapping("/openReservationHistoryDoctor")
    public ReturnT<String> openReservationHistoryDoctor() {
        log.info("openReservationHistory");
        openReservationHistoryDoctorJob.generateWaitDealHistoryDoctorData();
        return ReturnT.SUCCESS;
    }

    @RequestMapping("/deleteExcel")
    public ReturnT<String> deleteExcel() {
        log.info("deleteExcel");
        return excelDealJob.deleteExcelTask();
    }

    @RequestMapping("/combination/dealData")
    public ReturnT<String> combinationDealData() {
        log.info("combinationDealData");
        return combinationPrescriptionJob.combinationDealData();
    }

    @RequestMapping("/combination/alertAbnormal")
    public ReturnT<String> combinationAlertAbnormal() {
        log.info("combinationAlertAbnormal");
        return combinationPrescriptionJob.combinationAlertAbnormal();
    }

}
