package com.naiterui.ehp.bs.doctor.controller.inner;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.doctor.dto.DoctorServiceRecordDTO;
import com.naiterui.ehp.bs.doctor.dto.DoctorWeeklyRequest;
import com.naiterui.ehp.bs.doctor.mq.SystemAlarmProducer;
import com.naiterui.ehp.bs.doctor.service.HospitalDoctorMappingService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IDrServiceRecordService;
import com.naiterui.ehp.bs.doctor.service.IMessagePushHistoryService;
import com.naiterui.ehp.bs.doctor.service.user.IDoctorRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2023/10/23
 */
@RestController
@Slf4j
@RequestMapping("/inner/timedTask/doctor")
public class XxlJobController {

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private IDrServiceRecordService recordService;

    @Autowired
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private HospitalDoctorMappingService hospitalDoctorMappingService;

    @Resource
    private IMessagePushHistoryService messagePushHistoryService;

    @PostMapping("/serviceRecordAndEvaluationStatistics")
    public Result<Void> serviceRecordAndEvaluationStatistics(String param) {
        log.info("start running serviceRecordAndEvaluationStatistics task");
        try {
            doctorService.serviceRecordAndEvaluationStatistics(param);
        } catch (Exception e) {
            systemAlarmProducer.sendSystemAlarm("定时任务统计医生综合评价/服务记录异常", "/health-doctor/inner/timedTask/doctor/serviceRecordAndEvaluationStatistics", e.getMessage(), 1);
            log.info("serviceRecordAndEvaluationStatistics fail", e);
            return Result.failed("serviceRecordAndEvaluationStatistics fail");
        }
        log.info("running serviceRecordAndEvaluationStatistics task success");
        return Result.success();
    }


    @GetMapping("/test/EvaluationStatistics")
    public Result<Void> testEvaluationStatistics(@RequestParam("doctorId") Long doctorId,
                                                 @RequestParam("level") String level,
                                                 @RequestParam("month") String month) throws BusinessException {
        doctorService.testEvaluationStatistics(doctorId, level, month);
        return Result.success();
    }

    @PostMapping("/test/serviceRecordStatistics")
    public Result<Void> serviceRecordStatistics(@RequestBody @Valid List<DoctorServiceRecordDTO> recordDTOS) throws BusinessException {
        recordService.batchServiceRecord(recordDTOS);
        return Result.success();
    }

    @PostMapping("/doctorSunshineIncomeRemind")
    public Result<Void> doctorSunshineIncomeRemind(String param) {
        log.info("start running doctorSunshineIncomeRemind task");
        try {
            doctorService.doctorSunshineIncomeRemind(param);
        } catch (Exception e) {
            log.info("doctorSunshineIncomeRemind fail", e);
            return Result.failed("doctorSunshineIncomeRemind fail");
        }
        log.info("running doctorSunshineIncomeRemind task success");
        return Result.success();
    }

    @PostMapping("/syncDoctorsWithHospital")
    public Result<Void> syncDoctorsWithHospital() {
        log.info("start running syncDoctorsWithHospital task");
        try {
            hospitalDoctorMappingService.syncDoctorsWithHospital();
        } catch (Exception e) {
            log.error("syncDoctorsWithHospital fail", e);
            return Result.failed("syncDoctorsWithHospital fail");
        }
        log.info("running syncDoctorsWithHospital task success");
        return Result.success();
    }

    @PostMapping("/sendProjectCommonDataWeekly")
    public Result<Void> sendProjectCommonDataWeekly(@RequestBody(required = false) DoctorWeeklyRequest request) {
        log.info("running sendProjectCommonDataWeekly task start");
        try {
            messagePushHistoryService.sendProjectCommonDataWeekly(request);
        } catch (Exception e) {
            log.error("running sendProjectCommonDataWeekly task error", e);
            return Result.failed("sendProjectCommonDataWeekly fail");
        }
        log.info("running sendProjectCommonDataWeekly task success");
        return Result.success();
    }


}
