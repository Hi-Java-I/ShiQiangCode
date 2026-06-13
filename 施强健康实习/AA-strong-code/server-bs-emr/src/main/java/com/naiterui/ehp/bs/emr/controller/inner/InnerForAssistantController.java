package com.naiterui.ehp.bs.emr.controller.inner;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Api(tags = "销售使用内部接口")
@RestController
@RequestMapping("/inner/ad-assistant")
public class InnerForAssistantController {

    @Autowired
    private IPatientCaseService patientCaseService;

    /**
     * 销售端，获取患者线下病历是否建档
     *
     * @param doctorId  医生id
     * @param patientId 患者id
     * @return <{@link String}>
     */
    @GetMapping("/getIsPatientDiseaseArchiveByDoctorPatientId")
    public Result<String> getIsPatientDiseaseArchiveByDoctorPatientId(@RequestParam("doctorId") Long doctorId,
                                                                      @RequestParam("patientId") Long patientId) {
        log.info("获取患者线下病历是否建档：patientId:{}, doctorId：{}", patientId, doctorId);
        Integer archive = patientCaseService.getIsPatientDiseaseArchiveByDoctorPatientId(doctorId, patientId);
        Result<String> stringResult = new Result<>(ResultStatus.SUCCESS.getCode(), "", archive.toString(), true);
        return stringResult;
    }


    /**
     * 销售端，获取患者线下病历是否建档
     *
     * @param doctorId  医生id
     * @param patientId 患者id
     * @return {@link Result}<{@link Map}<{@link String}, {@link Integer}>>
     */
    @GetMapping("/getIsPatientDiseaseArchiveMapByDoctorPatientId")
    public Result<Map<String,Integer>> getIsPatientDiseaseArchiveMapByDoctorPatientId(@RequestParam("doctorId") Long doctorId,
                                                                                      @RequestParam("patientId") Long patientId) {
        log.info("获取患者线下病历是否建档map：patientId:{}, doctorId：{}", patientId, doctorId);
        Integer archive = patientCaseService.getIsPatientDiseaseArchiveByDoctorPatientId(doctorId, patientId);
        Map<String, Integer> map = new HashMap<>();
        map.put("archive", archive);
        Result<Map<String, Integer>> success = Result.success(map);
        log.info("获取患者线下病历是否建档map结果:{}", success);
        return success;
    }

    @GetMapping("/getIsPatientDiseaseArchiveMapByUcDoctorPatientId")
    public Result<Map<String,Integer>> getIsPatientDiseaseArchiveMapByUcDoctorPatientId(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                                       @RequestParam("ucPatientId") Long ucPatientId) {
        log.info("根据ucId获取患者线下病历是否建档map：ucPatientId:{}, ucDoctorId：{}", ucPatientId, ucDoctorId);
        Integer archive = patientCaseService.getIsPatientDiseaseArchiveMapByUcDoctorPatientId(ucDoctorId, ucPatientId);
        Map<String, Integer> map = new HashMap<>();
        map.put("archive", archive);
        Result<Map<String, Integer>> success = Result.success(map);
        log.info("根据ucId获取患者线下病历是否建档map结果:{}", success);
        return success;
    }

    /**
     * 获取医生的线下病历已建档的患者
     */
    @GetMapping("/getPatientIdArchiveByDoctorId")
    public ResponseVO<List<Long>> getPatientIdArchiveByDoctorId(@RequestParam(value = "doctorId") Long doctorId) {
        log.info("获取医生的线下病历已建档的患者：doctorId:{}", doctorId);
        List<Long> patientIdArchiveByDoctorId = patientCaseService.getPatientIdArchiveByDoctorId(doctorId);
        log.info("医生线下病历已建档的患者id:{}", patientIdArchiveByDoctorId);
        return PublicService.returnResponseVO(patientIdArchiveByDoctorId);
    }
}
