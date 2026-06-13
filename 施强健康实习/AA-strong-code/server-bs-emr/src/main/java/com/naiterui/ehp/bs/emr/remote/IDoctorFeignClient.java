package com.naiterui.ehp.bs.emr.remote;


import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.emr.vo.InnerBindBdInfoVO;
import com.naiterui.ehp.bs.emr.vo.doctor.RecordHospitalVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 医生服务远程调用
 */
//@FeignClient(name = "health-doctor", url = "${ehp.domain.ad}", configuration = FeignConfiguration.class)
@FeignClient(name = "health-doctor", configuration = FeignConfiguration.class)
public interface IDoctorFeignClient {



    /**
     * 是否中医
     * @param doctorId
     * @return
     */
    @RequestMapping("inner/chinese/doctor/ifChinese")
    Boolean ifChinese(@RequestParam("doctorId") Long doctorId);


    /**
     * 根据ucPatientId 获取patientId
     * @param doctorId
     * @param ucPatientId
     * @return
     */
    @GetMapping("/inner/userinfo/patientMerge/getPatientId")
    Long getPatientIdPatientMerge(@RequestParam Long doctorId, @RequestParam Long ucPatientId);



    @RequestMapping("/inner/userinfo/recom")
    RecomUserInfoBO getUserInfoForRecom(@RequestParam Long doctorId, @RequestParam Long patientId, @RequestParam Integer fetchNickname);


    @RequestMapping("/inner/token/check")
    Boolean checkToken(@RequestParam Long doctorId, @RequestParam String token) throws BusinessException;


    @RequestMapping("inner/userinfo/save/remarkname")
    Boolean saveRemarkName(@RequestParam Long doctorId, @RequestParam Long patientId, @RequestParam String patientName, @RequestParam Integer gender, @RequestParam Integer age, @RequestParam String ageUnit)
            throws BusinessException;

    /**
     * 获取医生互联网医院信息
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    @GetMapping("/inner/recordHospital/info/byDoctor")
    RecordHospitalVO getRecordHospitalByDoctor(@RequestParam Long doctorId) throws BusinessException;

    @ApiOperation("检查患者是否在临观组")
    @PostMapping(value = "/inner/activity/group/checkCanInGroupByPatientId")
    Boolean checkCanInGroupByPatientId(@RequestParam("patientId") Long patientId);

    @PostMapping(value = "/inner/activity/group/uploadMedicalRecordMaintainGroupSerialNumber")
    void uploadMedicalRecordMaintainGroupSerialNumber(@RequestParam("serialNumber") String serialNumber, @RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId);

    @GetMapping(value = "/inner/doctor/getDoctorBindBdByDoctorId")
    InnerBindBdInfoVO getDoctorBindBdByDoctorId(@RequestParam("doctorId") Long doctorId);
}
