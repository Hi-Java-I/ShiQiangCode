package com.naiterui.ehp.bs.cms.modules.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.doctor.DoctorAuditParamBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorInfoParamBO;
import com.naiterui.ehp.bp.bo.doctor.RecordParamAuditBO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.RecordInfoBO;
import com.naiterui.ehp.bs.cms.modules.user.request.DoctorAuthRecordRequest;
import com.naiterui.ehp.bs.cms.modules.user.request.RecordRequest;
import com.naiterui.ehp.bs.cms.modules.user.vo.AuditRecordLogsVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.RecordExportVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordHospitalVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.uploadRecord.UploadRecordInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;

@RequestMapping("inner")
//@FeignClient(name = "health-doctor", url = "${ehp.domain.ad}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.DOCTOR, configuration = BusinessFeignClientsConfiguration.class)
public interface DoctorFeignClient {

    @PostMapping("/audit/auth/save")
    void authAudit(@RequestBody DoctorAuditParamBO param) throws BusinessException;
    @PostMapping("/audit/auth/store")
    void authStore(@RequestBody DoctorInfoParamBO paramBO) throws BusinessException;

    @PostMapping("/audit/record/save")
    void recordAudit(@RequestBody RecordParamAuditBO param) throws BusinessException;

    @PostMapping("/cms/record/uploadToRecord")
    void uploadToRecord(@RequestBody List<UploadRecordInfoVO> docDatalist);
    
    @PostMapping("/cms/record/uploadToAgreeRecord")
    void uploadToAgreeRecord(@RequestBody List<Long> doclist);
    
    @GetMapping("/doctor/{doctorId}/{status}")
    void accountStatus(@PathVariable("doctorId") Long doctorId,
                       @PathVariable("status")
                       @Max(value = 1, message = "状态不正确")
                       @Min(value = 0, message = "状态不正确") Integer status) throws BusinessException;

    @PostMapping("/cms/record/doctor/update")
    void updateRecordInfoDr(@RequestBody RecordInfoBO recordInfo) throws BusinessException;

    @PostMapping("/cms/record/doctor/update/new")
    void updateRecordInfoDrNew(@RequestBody RecordRequest recordInfo) throws BusinessException;

    @PostMapping("/cms/record/pharmacist/update")
    void updateRecordInfoPh(@RequestBody RecordInfoBO recordInfo) throws BusinessException;

    @GetMapping("/cms/record/hospital/info")
    RecordHospitalVO hospitalInfo();

    @PostMapping("/audit/auth/save/new")
    void authAuditNew(@RequestBody DoctorAuthRecordRequest audit) throws BusinessException;

    @PostMapping("/cms/record/getAuditRecordLogs")
    List<AuditRecordLogsVO> getAuditRecordLogs(@RequestParam("doctorId") Long doctorId, @RequestParam("auditType") Integer auditType, @RequestParam List<Integer> auditStatusList);

    @PostMapping("/cms/record/getAllAuditRecordLogs")
    List<RecordExportVO> getAllAuditRecordLogs();

    @GetMapping("/cms/record/getStagingInformation")
    String getStagingInformation(@RequestParam("doctorId") Long doctorId, @RequestParam("source") String source);
}
