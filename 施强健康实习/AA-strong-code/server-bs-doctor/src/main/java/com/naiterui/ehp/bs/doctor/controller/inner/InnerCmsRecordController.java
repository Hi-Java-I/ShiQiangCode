package com.naiterui.ehp.bs.doctor.controller.inner;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.mvc.RequestHeaderDecode;
import com.naiterui.ehp.bs.doctor.enums.StagingStatusEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IRecordInfoService;
import com.naiterui.ehp.bs.doctor.vo.record.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author guoyongxiang
 * @date 2020/2/17 16:32
 * @since 1.0.0
 */
@Slf4j
@RequestMapping("inner/cms/record")
@RestController
public class InnerCmsRecordController {

    @Autowired
    @Qualifier("recordInfoDoctorServiceImpl")
    private IRecordInfoService recordInfoDrService;
    @Autowired
    @Qualifier("recordInfoPharmacistServiceImpl")
    private IRecordInfoService recordInfoPhService;
    @Autowired
    private RecordHospitalVO recordHospitalVO;

    /**
     * 更新医生备案信息
     * @param recordInfoVO
     * @param operator
     * @return
     * @throws BusinessException
     */
    @PostMapping("doctor/update")
    public ResponseVO<Void> doctorUpdate(@RequestBody RecordInfoVO recordInfoVO, @RequestHeaderDecode String operator) throws BusinessException {
        log.info("更新医生备案信息 data:{}, operator:{}", JSON.toJSON(recordInfoVO), operator);
        this.recordInfoDrService.updateUserInfo(recordInfoVO, operator);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 更新医生备案信息（新）
     */
    @PostMapping("doctor/update/new")
    public ResponseVO<Void> doctorUpdate(@RequestBody RecordRequest recordInfo, @RequestHeaderDecode String operator) throws BusinessException {
        log.info("更新医生备案信息 data:{}, operator:{}", JSON.toJSON(recordInfo), operator);
        this.recordInfoDrService.updateUserInfoNew(recordInfo, operator);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @PostMapping("pharmacist/update")
    public ResponseVO<Void> pharmacistUpdate(@RequestBody RecordInfoVO recordInfoVO, @RequestHeaderDecode String operator) throws BusinessException {
        log.info("更新药师信息 data:{}, operator:{}", JSON.toJSON(recordInfoVO), operator);
        this.recordInfoPhService.updateUserInfo(recordInfoVO, operator);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @GetMapping("hospital/info")
    public ResponseVO<RecordHospitalVO> hospitalInfo(){
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recordHospitalVO);
    }

    /**
     * 上传医生备案审核
     *
     * @param audit param
     * @return
     * @throws BusinessException
     */
    @PostMapping("/uploadToRecord")
    public ResponseVO<Void> saveToRecord(@RequestHeaderDecode String operator, @RequestBody List<RecordInfoVO> docDatalist) throws BusinessException {
        log.info("操作人:{} 上传医生备案审核 {}", operator, JSON.toJSONString(docDatalist));
        recordInfoDrService.saveToRecord(operator, docDatalist);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
    
    /**
     * 上传医生同意备案
     * @param audit param
     * @return
     * @throws BusinessException
     */
    @PostMapping("/uploadToAgreeRecord")
    public ResponseVO<Void> uploadToAgreeRecord(@RequestHeaderDecode String operator, @RequestBody List<Long> docDatalist) throws BusinessException {
        log.info("操作人:{} 上传医生同意备案 {}", operator, JSON.toJSONString(docDatalist));
        recordInfoDrService.uploadToAgreeRecord(operator, docDatalist);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 获取审核日志
     */
    @PostMapping("/getAuditRecordLogs")
    public ResponseVO<List<AuditRecordVOForCms>> getAuditRecordLogs(@RequestParam("doctorId") Long doctorId, @RequestParam("auditType") Integer auditType, @RequestParam List<Long> auditStatusList) throws BusinessException {
        log.info("获取审核日志 doctorId:{},auditType:{},auditStatusList:{}", doctorId, auditType, auditStatusList);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recordInfoDrService.getAuditRecordLogs(doctorId, auditType, auditStatusList));
    }

    /**
     * 获取审核日志
     */
    @PostMapping("/getAllAuditRecordLogs")
    public ResponseVO<List<RecordExportCmsVO>> getAllAuditRecordLogs() throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recordInfoDrService.getAllAuditRecordLogs());
    }

    /**
     * 获取暂存信息
     */
    @GetMapping("/getStagingInformation")
    public ResponseVO<String> getStagingInformation(@RequestParam("doctorId") Long doctorId, @RequestParam("source") String source) throws BusinessException {
        log.info("获取暂存信息 doctorId:{},source:{}", doctorId, source);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recordInfoDrService.getStagingInformation(doctorId, source, StagingStatusEnum.STAGING.getValue()));
    }
}
