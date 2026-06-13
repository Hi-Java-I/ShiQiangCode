package com.drstrong.health.cure.controller;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.dto.cure.PatientClaimPrescriptionDTO;
import com.drstrong.health.common.dto.cure.RevisitRemindInfoAndPatientInfoDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.cure.CompleteReserveDetailResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.PatientClaimPrescriptionVO;
import com.drstrong.health.common.vo.workBench.CompleteDetailAgainVO;
import com.drstrong.health.common.vo.workBench.UnCompleteDetailVO;
import com.drstrong.health.cure.dto.CureReserveLogDTO;
import com.drstrong.health.cure.dto.ReConsultRemindCreateDTO;
import com.drstrong.health.cure.service.ICureReConsultRemindService;
import com.drstrong.health.cure.service.ICureReserveOrderService;
import com.drstrong.health.cure.vo.SimpleRecomDiagnosisVO;
import com.drstrong.health.cure.vo.consult.ReConsultRemindVO;
import com.drstrong.health.cure.vo.consult.UpdateRevisitInfoAndPatientInfoVO;
import com.drstrong.health.cure.vo.reserve.CureReserveDayVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 复诊提醒 前端控制器
 * </p>
 *
 * @author lx
 * @since 2021-12-08
 */
@RestController
@RequestMapping("/cure/re-consult-remind")
@Api(tags = "复诊提醒")
public class CureReConsultRemindController {
    @Autowired
    ICureReConsultRemindService iCureReConsultRemindService;
    @Resource
    ICureReserveOrderService iCureReserveOrderService;

    /**
     * 医生给患者批量设置处方的复诊提醒
     *
     * @param reConsultRemindCreateDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/12/8 14:42
     */
    @PostMapping("/batch-insert")
    @ApiOperation(value = "医生给患者批量设置处方的复诊提醒", httpMethod = "POST")
    CommonResponse<Void> batchInsert(@RequestBody @Valid ReConsultRemindCreateDTO reConsultRemindCreateDTO){
        return iCureReConsultRemindService.batchInsert(reConsultRemindCreateDTO);
    }

    /**
     * 获取复诊提醒模板，当前所有医生公用一个模板
     *
     * @param
     * @return {@link CommonResponse< ReConsultRemindVO>}
     * @author lx
     * @date 2021/12/8 14:43
     */
    @GetMapping("/get-template")
    @ApiOperation(value = "获取复诊提醒模板", httpMethod = "GET")
    CommonResponse<ReConsultRemindVO> getReConsultRemindTemplate(){
        return iCureReConsultRemindService.getReConsultRemindTemplate();
    }

    /**
     * 根据医生和患者id获取近一个月的处方诊断信息(去除已经生成复诊的)
     *
     * @param doctorId
     * @param patientId
     * @return {@link CommonResponse< List<SimpleRecomDiagnosisVO>>}
     * @author lx
     * @date 2021/12/9 19:12
     */
    @GetMapping("/recom/list")
    @ApiOperation(value = "根据医生和患者id获取近一个月的处方诊断信息", httpMethod = "GET")
    CommonResponse<List<SimpleRecomDiagnosisVO>> getRecomDiagnosisByDoctorIdAndPatientId(@RequestParam("doctorId") Long doctorId,
                                                                                         @RequestParam("patientId") Long patientId){
        return iCureReConsultRemindService.getRecomDiagnosisByDoctorIdAndPatientId(doctorId, patientId);
    }



    @GetMapping("/follow/day")
    @ApiOperation(value = "根据医生和患者id获取中间态的复诊日期", httpMethod = "GET")
    CommonResponse<CureReserveDayVO> queryCureByUcDoctorUcPatient(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                  @RequestParam("ucPatientId") Long ucPatientId){
        return CommonResponse.success(iCureReserveOrderService.queryCureByUcDoctorUcPatient(ucDoctorId, ucPatientId));
    }

    @PostMapping("/update/cureday")
    @ApiOperation(value = "已就诊-修改复诊日期", httpMethod = "POST")
    CommonResponse<Void> updateCureDate(@RequestBody @Valid CureReserveLogDTO cureReserveLogDTO){
        iCureReserveOrderService.updateCureDate(cureReserveLogDTO);
        return CommonResponse.success();
    }
    @GetMapping("/follow/detail")
    public ResponseEntity<List<CompleteReserveDetailResponse>> getReserveDetails(@RequestParam("reserveIds") List<Long> reserveIds,
                                                                         @RequestParam("reType") Integer reType) {
        List<CompleteReserveDetailResponse> details =iCureReserveOrderService.getCompleteReserveDetails(reserveIds,reType);
        if (details.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(details);
    }
    @GetMapping("/follow-reserve/details")
    public ResponseEntity<List<CompleteDetailAgainVO>> getReserveDetails(@RequestParam List<Long> reserveIds) {
        List<CompleteDetailAgainVO> detailAgains=iCureReserveOrderService.fetchCompleteDetails(reserveIds);
        return ResponseEntity.ok(detailAgains);
    }
    @GetMapping("/follow-unreserve/details")
    public ResponseEntity<List<UnCompleteDetailVO>> getUnReserveDetails(@RequestParam List<Long> reserveIds) {
        List<UnCompleteDetailVO> details=iCureReserveOrderService.fetchUnCompleteDetails(reserveIds);
        return ResponseEntity.ok(details);
    }

    @PostMapping("/updateRevisitInfoToPatient")
    @ApiOperation("【患者端】修改复诊日期和患者信息")
    public Result<UpdateRevisitInfoAndPatientInfoVO> updateRevisitInfoAndPatientInfo(@RequestBody RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO) {
        if (ObjectUtil.isNull(revisitRemindInfoAndPatientInfoDTO.getUcPatientId())) {
            revisitRemindInfoAndPatientInfoDTO.setUcPatientId(UserUtil.getUserId());
        }
        return Result.success(iCureReConsultRemindService.updateRevisitInfoAndPatientInfo(revisitRemindInfoAndPatientInfoDTO, true));
    }

    @PostMapping("/patientClaimPrescription")
    @ApiOperation("合并处理认领和完善个人信息")
    public Result<PatientClaimPrescriptionVO> patientClaimPrescription(@RequestBody PatientClaimPrescriptionDTO request) {
        if (ObjectUtil.isNull(request.getRevisitRemindInfoAndPatientInfoDTO().getUcPatientId())) {
            request.getRevisitRemindInfoAndPatientInfoDTO().setUcPatientId(UserUtil.getUserId());
            request.getPatientCommonHandleReq().setPatientUcUserId(UserUtil.getUserId());
        }
        return Result.success(iCureReConsultRemindService.patientClaimPrescription(request));
    }

    @GetMapping("/patientClaimPrescription/status")
    @ApiOperation("查询认领处理状态")
    public Result<Integer> patientClaimPrescriptionStatus(@RequestParam("prescriptionSn") String prescriptionSn) {
        if (StrUtil.isEmpty(prescriptionSn)) {
            return Result.failed(ResultStatus.PARAM_ERROR);
        }
        return Result.success(iCureReConsultRemindService.patientClaimPrescriptionStatus(prescriptionSn));
    }

}
