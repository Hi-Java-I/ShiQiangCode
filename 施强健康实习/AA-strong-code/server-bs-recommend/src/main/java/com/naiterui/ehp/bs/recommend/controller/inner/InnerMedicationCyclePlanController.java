package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ValidCaseRecordGenerate;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanOfflineReq;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanOnlineReq;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanReq;
import com.naiterui.ehp.bs.recommend.dto.InitValidCaseRecordDTO;
import com.naiterui.ehp.bs.recommend.dto.MedicationCyclePlanDTO;
import com.naiterui.ehp.bs.recommend.handler.CommonSurveyHandler;
import com.naiterui.ehp.bs.recommend.service.IDoctorPatientValidCaseRecordService;
import com.naiterui.ehp.bs.recommend.service.IMedicationCyclePlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zkp
 */
@RestController
@RequestMapping("/inner/medicationCyclePlan")
@Slf4j
public class InnerMedicationCyclePlanController {

    @Autowired
    IMedicationCyclePlanService medicationCyclePlanService;

    @Resource
    private IDoctorPatientValidCaseRecordService doctorPatientValidCaseRecordService;

    @Autowired
    CommonSurveyHandler commonSurveyHandler;

    /**
     * 处理线上药品购买完成 更新用药周期计划
     */
    @PostMapping("/onlinePurchase")
    public Result<Void> handleOnlineMedicationCyclePlanPurchase(@RequestBody List<MedicationCyclePlanOnlineReq> reqs) {

        MedicationCyclePlanDTO response = medicationCyclePlanService.handleOnlineMedicationCyclePlanPurchase(reqs);

        // 发送mq 延时处理有效病历
        medicationCyclePlanService.delayHandleValidCaseRecord(response);

        return Result.success();
    }

    /**
     * 处理线上药品签收 更新用药周期计划
     *
     * @param medicationCyclePlanReqs
     */
    @PostMapping("/onlineSign")
    public Result<Void> handleOnlineMedicationCyclePlanSign(@RequestBody List<MedicationCyclePlanReq> medicationCyclePlanReqs) {
        medicationCyclePlanService.handleOnlineMedicationCyclePlanSign(medicationCyclePlanReqs);
        return Result.success();
    }

    /**
     * 处理线上药品签收 更新用药周期计划
     *
     * @param medicationCyclePlanReqs
     */
    @PostMapping("/onlinePostSale")
    public Result<Void> handleOnlineMedicationCyclePlanPostSale(@RequestBody List<MedicationCyclePlanReq> medicationCyclePlanReqs) {
        medicationCyclePlanService.handleOnlineMedicationCyclePlanPostSale(medicationCyclePlanReqs);
        return Result.success();
    }

    /**
     * 处理入组后的 触发 0 2 4阶段 预生成逻辑
     * @param req
     * @return
     */
    @PostMapping("/preSendAfterInGroupOffline")
    public Result<Void> handlePreSendAfterInGroupOffline(@RequestBody MedicationCyclePlanOfflineReq req) {
        medicationCyclePlanService.handlePreSendAfterInGroupOffline(req);
        return Result.success();
    }

    /**
     * 处理线上药品购买完成 更新用药周期计划
     */
    @PostMapping("/handleValidCaseRecord")
    public Result<Void> handleValidCaseRecord(@RequestBody ValidCaseRecordGenerate request) {
        // 处理有效病例
        doctorPatientValidCaseRecordService.handleValidCaseRecord(request);
        return Result.success();
    }

    /**
     * 处理历史数据  用药周期数据和有效病例
     */
    @PostMapping("/initValidCaseData")
    public Result<String> initValidCaseData(@RequestBody InitValidCaseRecordDTO dto) {

        if (!dto.getPermission().equals("initValidCaseDataRandomPermission")) {
            return Result.failed("权限错误");
        }
        // 更新基础信息 处理有效病例
        String result = medicationCyclePlanService.initMedicationCycleDataAndValidCaseRecord(dto);
        return Result.success(result);
    }

}
