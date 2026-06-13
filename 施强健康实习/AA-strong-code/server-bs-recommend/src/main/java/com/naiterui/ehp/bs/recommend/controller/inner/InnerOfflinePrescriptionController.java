package com.naiterui.ehp.bs.recommend.controller.inner;

import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.common.dto.prescription.OfflinePrescriptionTimeDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.BeanMapper;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomOffline;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineSubmitDTO;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomOfflineService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionSimpleVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * @author zkp
 */
@RestController
@RequestMapping("/inner/offline-prescription")
@Slf4j
public class InnerOfflinePrescriptionController {

    @Autowired
    IDrMedicationRecomOfflineService offlineService;

    /**
     * 关联生成线下处方
     * @param param
     */
    @PostMapping("/save")
    public CommonResponse<String> saveOfflinePrescription(@RequestBody PresOfflineSubmitDTO  param){
        log.info("关联生成线下处方 param:{}", param);
        CommonResponse<String> voidCommonResponse = offlineService.prescriptionOfflineRelation(param);
        return voidCommonResponse;
    }

    /**
     * 关联生成线下处方
     * @param param
     */
    @PostMapping("/emrSave")
    public ResponseVO<String> emrSaveOfflinePrescription(@RequestBody PresOfflineSubmitDTO  param){
        log.info("关联生成线下处方 param:{}", param);
        CommonResponse<String> voidCommonResponse = offlineService.prescriptionOfflineRelation(param);
        return PublicService.returnResponseVO(voidCommonResponse.getData());
    }

    @PostMapping("/emr/save")
    public ResponseVO<PresOfflineSubmitDTO> emrSaveOfflineRecommend(@RequestBody PresOfflineSubmitDTO param){
        log.info("emr关联生成线下处方 param:{}", param);
        return PublicService.returnResponseVO(offlineService.prescriptionOfflineGetPresOfflineSubmitDTO(param));
    }


    @PostMapping("/update")
    public void updateOfflinePrescription(@RequestBody PresOfflineSubmitDTO  param) throws BusinessException {
        log.info("更新线下处方 param:{}", param);
        offlineService.updateOfflinePrescription(param);
    }

    @PostMapping("/emr/update")
    public ResponseVO<PresOfflineSubmitDTO> emrUpdateOfflinePrescription(@RequestBody PresOfflineSubmitDTO  param) {
        log.info("emr关联更新线下处方 param:{}", param);
        return PublicService.returnResponseVO(offlineService.emrUpdateOfflinePrescription(param));
    }

    /**
     * 获取处方笺
     * @param param
     * @throws BusinessException
     */
    @PostMapping("/getSerialNumber")
    public ResponseVO<String> getSerialNumber(@RequestBody PresOfflineSubmitDTO  param) throws BusinessException {
        log.info("获取处方笺 param:{}", param);
       return PublicService.returnResponseVO(offlineService.getSerialNumber(param));
    }

    /**
     * 校验线下病历是否发送过随访
     * @param caseIds
     * @return
     */
    @PostMapping("/checkSurvey")
    public ResponseVO<List<String>> checkSurvey(@RequestBody List<String> caseIds){
        log.info("校验线下病历是否添加过随访 caseIds:{}", caseIds);
        List<String> result = offlineService.checkSurvey(caseIds);
        return PublicService.returnResponseVO(result);
    }

    /**
     * 根据处方笺获取线下处方
     */
    @GetMapping("/getRecommend/serialNumber")
    public ResponseVO<OfflinePrescriptionSimpleVO> getRecommendBySerialNumber(@RequestParam("serialNumber") String serialNumber) {
        DrMedicationRecomOffline presBySerialNumber = offlineService.getPresBySerialNumber(serialNumber);
        return PublicService.returnResponseVO(BeanMapper.map(presBySerialNumber, OfflinePrescriptionSimpleVO.class));
    }


    /**
     * 通过时间段查询 患者 线下处方 SN
     * @param timeFrom 开始时间
     * @param timeTo 结束时间
     * @param ucPatientId 患者用户中心ID
     * @param businessId 记录人ID
     * @param uploadType 上传人类型 1-患者 2-医生 3-销售 4-医生助手
     * @return 编号List
     */
    @GetMapping("/getRecommend/getSnByTime")
    public CommonResponse<List<String>> getSnByTime(
            @RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
            ,@RequestParam("ucPatientId")Long ucPatientId
            ,@RequestParam(value = "businessId",required = false)Long businessId
            ,@RequestParam(value = "uploadType",required = false) Integer uploadType){
        //查询线下处方
        return CommonResponse.success(offlineService.getSnByTime(timeFrom,timeTo,ucPatientId,businessId,uploadType));
    }

    /**
     * 通过SN查询用药时间
     * @param snList 线下处方编号
     * @return 用药时间
     */
    @PostMapping("/getRecommend/getOfflinePrescriptionTimeDTOBySn")
    public CommonResponse<List<OfflinePrescriptionTimeDTO>> getOfflinePrescriptionTimeDTOBySn(@RequestBody Collection<String> snList){
        Assert.isTrue(CollectionUtils.isNotEmpty(snList), ResultStatus.PARAM_ERROR.getMessage());
        return CommonResponse.success(offlineService.getOfflinePrescriptionTimeDTOBySn(snList));
    }

    /**
     * 通过SN查询用药时间
     *
     * @param offlineCaseId 线下病历id
     * @return 用药时间
     */
    @PostMapping("/getRecommend/getOfflinePrescriptionByOfflineCaseId")
    public CommonResponse<DrMedicationRecomOffline> getOfflinePrescriptionByOfflineCaseId(@RequestParam("offlineCaseId") String offlineCaseId) {
        return CommonResponse.success(offlineService.getOfflinePrescriptionByOfflineCaseId(offlineCaseId));
    }
}
