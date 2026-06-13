package com.naiterui.ehp.bs.emr.controller.inner;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.request.bd.BdSupplementMedicalRecordDTO;
import com.drstrong.health.common.request.bd.BdSupplementMedicalRecordVO;
import com.drstrong.health.common.request.patient.PatientDiseaseCountRequest;
import com.drstrong.health.common.vo.PatientDiseaseCountInfoVo;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.emr.service.offlinecase.IPatientDiseaseService;
import com.naiterui.ehp.bs.emr.vo.offlinecase.SupplementMedicalRecordDTO;
import com.naiterui.ehp.bs.emr.vo.offlinecase.SupplementMedicalRecordVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author zws
 * 线下病历内部接口
 */
@Slf4j
@Api(tags = "线下病历统一接口")
@RestController
@RequestMapping("/inner/offline/case")
public class InnerOfflineCaseController {

    @Autowired
    private IPatientDiseaseService patientDiseaseServiceImpl;

    @ApiOperation(value = "病历数据查询")
    @RequestMapping("selectByPatientDiseaseRequest")
    public ResponseVO<List<PatientDiseaseDTO>> selectByPatientDiseaseRequest(@RequestBody PatientDiseaseRequest patientDiseaseRequest) {
        List<PatientDiseaseDTO> patientDiseaseDTOList = patientDiseaseServiceImpl.selectByPatientDiseaseRequest(patientDiseaseRequest);
        return PublicService.returnResponseVO(patientDiseaseDTOList);
    }

    @ApiOperation(value = "病历关联的复诊预约单状态查询")
    @RequestMapping("getCureReserveStateByPatientDiseaseId")
    public Result<Integer> getCureReserveStateByPatientDiseaseId(@RequestParam("patientDiseaseId") String patientDiseaseId) {
        Integer cureReserveState = patientDiseaseServiceImpl.getCureReserveStateByPatientDiseaseId(patientDiseaseId);
        return Result.success(cureReserveState);
    }

    @ApiOperation(value = "病历数据查询（新）")
    @RequestMapping("/v2/selectByPatientDiseaseRequest")
    public Result<List<PatientDiseaseDTO>> selectByPatientDiseaseRequestV2(@RequestBody PatientDiseaseRequest patientDiseaseRequest) {
        List<PatientDiseaseDTO> patientDiseaseDTOList = patientDiseaseServiceImpl.selectByPatientDiseaseRequest(patientDiseaseRequest);
        return Result.success(patientDiseaseDTOList);
    }

    @ApiOperation(value = "病历数据查询", httpMethod = "POST")
    @PostMapping("/v2/selectByPatientDiseaseRequestRemote")
    public ResponseVO<List<PatientDiseaseDTO>> selectByPatientDiseaseRequestV2Remote(@RequestBody PatientDiseaseRequest patientDiseaseRequest) {
        List<PatientDiseaseDTO> patientDiseaseDTOList = patientDiseaseServiceImpl.selectByPatientDiseaseRequest(patientDiseaseRequest);
        return PublicService.returnResponseVO(patientDiseaseDTOList);
    }


    @ApiOperation(value = "病历详情查询")
    @RequestMapping("/getPatientDiseaseById")
    public Result<PatientDiseaseDTO> getPatientDiseaseById(@RequestParam("patientDiseaseId") String patientDiseaseId) {
        return Result.success(patientDiseaseServiceImpl.getPatientDiseaseById(patientDiseaseId));
    }

    @ApiOperation(value = "需求跟踪-患者补充诊疗记录无复诊日期")
    @GetMapping("/selectSupplementSetCancelCure")
    public Result<List<PatientDiseaseDTO>> selectSupplementSetCancelCure(@RequestParam("localDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss", iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createTime) {
        List<PatientDiseaseDTO> patientDiseaseDTOList = patientDiseaseServiceImpl.selectSupplementSetCancelCure(createTime);
        return Result.success(patientDiseaseDTOList);
    }

    @ApiOperation(value = "根据医患查询最后一次的补充诊疗记录")
    @GetMapping("/selectSupplementRecently")
    public Result<PatientDiseaseDTO> selectSupplementRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        PatientDiseaseDTO patientDiseaseDTO = patientDiseaseServiceImpl.selectSupplementRecently(ucPatientId, ucDoctorId);
        return Result.success(patientDiseaseDTO);
    }

    @ApiOperation(value = "根据医患查询最后一次的补充诊疗记录")
    @GetMapping("/selectSupplementRecentlyResponseVO")
    public ResponseVO<PatientDiseaseDTO> selectSupplementRecentlyResponseVO(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        PatientDiseaseDTO patientDiseaseDTO = patientDiseaseServiceImpl.selectSupplementRecently(ucPatientId, ucDoctorId);
        return PublicService.returnResponseVO(patientDiseaseDTO);
    }

    @ApiOperation(value = "补充诊疗记录无鉴权")
    @PostMapping("/supplementMedicalRecordNotAuth")
    public Result<BdSupplementMedicalRecordVO> supplementMedicalRecordNotAuth(@RequestBody BdSupplementMedicalRecordDTO bdSupplementMedicalRecordDTO) {
        log.info("补充诊疗记录无鉴权 bdSupplementMedicalRecordDTO 请求参数：role={}, userId={}, param={}", bdSupplementMedicalRecordDTO.getRole(), bdSupplementMedicalRecordDTO.getBdUserUcId(), bdSupplementMedicalRecordDTO);
        SupplementMedicalRecordDTO supplementMedicalRecordDTO = BeanUtil.copyProperties(bdSupplementMedicalRecordDTO, SupplementMedicalRecordDTO.class);
        SupplementMedicalRecordVO supplementMedicalRecordVO = patientDiseaseServiceImpl.supplementMedicalRecordNotAuth(supplementMedicalRecordDTO);
        // 补充诊疗记录,在事务提交完成后执行一些操作
        patientDiseaseServiceImpl.supplementMedicalRecordPostProcessor(supplementMedicalRecordVO);
        BdSupplementMedicalRecordVO bdSupplementMedicalRecordVO = BeanUtil.copyProperties(supplementMedicalRecordVO, BdSupplementMedicalRecordVO.class);
        return Result.success(bdSupplementMedicalRecordVO);
    }

    /**
     * 获取患者的诊断次数信息
     *
     * @return
     */
    @PostMapping("/patient_disease/count")
    public ResponseVO<PatientDiseaseCountInfoVo> patientDiseaseCount(@RequestBody PatientDiseaseCountRequest patientDiseaseCountRequest) {
        PatientDiseaseCountInfoVo patientDiseaseCountInfoVo = patientDiseaseServiceImpl.patientDiseaseCount(patientDiseaseCountRequest);
        return PublicService.returnResponseVO(patientDiseaseCountInfoVo);
    }
}
