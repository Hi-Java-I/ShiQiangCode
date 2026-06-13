package com.naiterui.ehp.bs.recommend.controller.v2.medication;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.MedicationRequireDetailReq;
import com.drstrong.health.common.request.prescription.PrescriptionRequireReq;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.controller.v2.util.PatientUtil;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.MedicationRequireExpireVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IMedicationRequireService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 患者购药请求控制层
 *
 * @author guoyongxiang
 * @since 2.3.0
 */
@Api(tags = Tags.REQUIRE)
@RestController
@RequestMapping("recommend/prescription")
public class MedicationRequireControllerV2 {
    private static final Logger LOGGER = LoggerFactory.getLogger(MedicationRequireControllerV2.class);

    @Autowired
    private IMedicationRequireService medicationRequireService;

    @Autowired
    private UcUserFacade ucUserFacade;

    @RequestMapping("require")
    @ApiOperation(value = "患者端申请再次购买", notes = "患者端失效和已购买处方再次求药接口", httpMethod = "POST", tags = {Tags.REQUIRE_APPLY + Tags.WX})
    @ApiImplicitParams({@ApiImplicitParam(name = "recommendId", value = "原推荐单ID", required = true, dataType = "long", paramType = "query")})
    @Deprecated
    public ResponseVO<Void> againRequire(@RequestParam Long recommendId) throws BusinessException {
        Long ucUserId = UserUtil.getUserId();
        List<SimplePatientVO> listResult = ucUserFacade.ucId2Patient(ucUserId).getData();
        SimplePatientVO latestPatient = PatientUtil.getLatestPatient(listResult);
        Long patientId = latestPatient.getPatientId();
        if (recommendId == null) {
            LOGGER.error("againRequire ERROR ; illegal param : patientId={},recommendId={}", recommendId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        try {
            medicationRequireService.addAgainRequireRecom(patientId, recommendId);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        } catch (BusinessException e) {
            throw new BusinessException(e.getCode());
        }
    }


    @RequestMapping("/suspend")
    @ApiOperation(value = "暂停用药", notes = "医生端操作暂停用药", httpMethod = "POST", tags = {Tags.REQUIRE_APPLY + Tags.APP})
    @ApiImplicitParams({@ApiImplicitParam(name = "requireId", value = "求药id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "remark", value = "暂停用药备注", required = true, dataType = "string", paramType = "query")})
    @ResponseBody
    public ResponseVO<Void> suspend(Long requireId, String remark, Long doctorId) throws BusinessException {
        medicationRequireService.requireSuspend(requireId, remark, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 医生处理续方申请前的检查
     *
     * @param requireId 续方申请id
     * @return {@link Result}<{@link MedicationRequireExpireVO}>
     */
    @RequestMapping("/checkBeforeProcessMedicationRequire")
    @ResponseBody
    public Result<MedicationRequireExpireVO> checkBeforeDoctorProcessMedicationRequire(@RequestParam("requireId") Long requireId) {
        LOGGER.info("checkBeforeDoctorProcessMedicationRequire, requireId={}", requireId);
        return medicationRequireService.checkBeforeDoctorProcessMedicationRequire(requireId);
    }


    @RequestMapping("/applyRequireRecom")
    @ResponseBody
    public Result<Void> againRequire(@RequestBody PrescriptionRequireReq requireReq) throws BusinessException {
        LOGGER.info("againRequire, requireReq={}", JSONUtil.toJsonStr(requireReq));
        medicationRequireService.saveApplyRequireRecom(requireReq);
        return Result.success();
    }

    /**
     * 患者发起续方
     *
     * @param requireReq
     * @return
     * @throws Exception
     */
    @RequestMapping("/applyRequireRecomV2")
    @ResponseBody
    public Result<Long> againRequireV2(@RequestBody PrescriptionRequireReq requireReq) throws Exception {
        LOGGER.info("againRequireV2, requireReq={}", JSONUtil.toJsonStr(requireReq));
        return Result.success(medicationRequireService.saveApplyRequireRecomV2(requireReq));
    }
    @GetMapping("/checkInstanceSn")
    public Result<Map<String,Boolean>> checkInstanceSn(@RequestParam String parentSn) {
        boolean exists = medicationRequireService.hasInstanceSnToday(parentSn);
        boolean hasUnPay = medicationRequireService.hasUnPayRequire(parentSn);
        Map<String,Boolean> resultMap = new HashMap<>();
        resultMap.put("exists", exists);
        resultMap.put("hasUnPay", hasUnPay);
        return Result.success(resultMap, "查询成功");
    }

    @PostMapping("/require/detail")
    @ApiOperation(value = "获取续方详情")
    public Result<UnitePrescriptionDetailVO> getMedicationRequireDetail(@RequestBody MedicationRequireDetailReq req) {
        UnitePrescriptionDetailVO unitePrescriptionDetailVO = medicationRequireService.getMedicationRequireDetail(req);
        return Result.success(unitePrescriptionDetailVO);
    }

    @PostMapping("/requireing/check")
    @ApiOperation(value = "检查是否有正在处理的续方申请")
    public Result<Map<String, Boolean>> checkHasInProgressRequire(@RequestBody List<String> parentSns) {
        Map<String, Boolean> resultMap = medicationRequireService.checkHasInProgressRequire(parentSns);
        return Result.success(resultMap);
    }

}
