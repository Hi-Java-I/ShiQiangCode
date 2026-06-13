package com.naiterui.ehp.bs.emr.remote;

import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.imapi.domain.vo.CreateGroupVO;
import com.naiterui.ehp.bp.bo.patient.FamilyBO;
import com.naiterui.ehp.bp.bo.patient.PersonalDoctorBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.redisson.api.RList;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author gaoliangliang
 * @date 2019-06-24 14:57
 * @since 1.0.0
 */
//@FeignClient(name = "health-patient", url = "${ehp.domain.ap}", configuration = FeignConfiguration.class)
@FeignClient(name = "health-patient", configuration = FeignConfiguration.class)
public interface IPatientFeignClient {




    @Async
    @RequestMapping("inner/push")
    void patientPush(@RequestParam("platformId") Integer platformId,
                     @RequestParam("templateId") Integer templateId,
                     @RequestParam("paramData") String paramDate);


    @RequestMapping("inner/family/detail")
    FamilyBO detail(@RequestParam Long familyId) throws BusinessException;


    @RequestMapping("inner/personal/doctor/list")
    List<PersonalDoctorBO> count(@RequestParam Long patientId);

    @RequestMapping("inner/family/judgeFamily")
    Integer judgeFamily(@RequestParam Long patientId, @RequestParam String name, @RequestParam Integer gender, @RequestParam Integer age, @RequestParam String ageUnit) throws BusinessException;

    @RequestMapping("inner/patient/private/chat-group")
    CreateGroupVO getPrivateChatGroupInfo(@RequestParam Long ucDoctorId);

    @PostMapping("inner/patient/listPatientProfileInfoByUcPatientIds/responseVO")
    @ApiOperation(value = "批量查询关系为本人的就诊人信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    List<PatientProfileCommonVO> listPatientProfileInfoByUcPatientIdsResponseVO(List<Long> ucPatientIds);


    @PostMapping("inner/patient/getBusinessPatientProfileInfo/responseVO")
    @ApiOperation(value = "后端查询业务关联就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    PatientProfileCommonVO getBusinessPatientProfileInfoResponseVO(PatientProfileBusinessDTO dto);

    @PostMapping("inner/patient/listPatientProfileInfo/responseVO")
    @ApiOperation(value = "批量查询关联就诊人接口(不过滤删除禁用状态)", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    List<PatientProfileCommonVO> listPatientProfileInfoResponseVO(List<Long> patientProfileIds);


    @PostMapping("inner/patient/listPatientProfileCommon/batch/responseVO")
    @ApiOperation(value = "批量查询就诊人列表公共方法", httpMethod = "POST")
    List<PatientProfileCommonVO> listPatientProfileCommonBatchResponseVO(PatientProfileListCommonDTO dto);

    @PostMapping("inner/patient/searchPatientProfileIds/responseVO")
    @ApiOperation(value = "搜索就诊人：不区分禁用状态", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    List<Long> searchPatientProfileIdsResponseVO(@RequestBody PatientProfileSearchDTO dto);

}
