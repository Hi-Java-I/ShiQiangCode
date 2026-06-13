package com.naiterui.ehp.bs.recommend.controller.v2.medication;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IHealthPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomVO;
import com.naiterui.ehp.bs.recommend.vo.UnitePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionProductVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author: zkp
 * @date: 2021/12/15
 */

@Slf4j
@Api(tags = "医生助手接口")
@RequestMapping("/doctor-assistant")
@RestController
public class DoctorAssistantController {


    @Autowired
    private IPrescriptionService prescriptionService;
    @Autowired
    private IHealthPrescriptionService healthPrescriptionService;

    @GetMapping("/prescription/list")
    @ApiOperation(value = "获取患者处方列表", notes = "获取患者处方列表", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "page", value = "页码", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "num", value = "页记录数", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "queryType", value = "查询类型：-1/全部 0/未购买,1/已购买,2/已失效 3/已取消 4/部分购 5/已作废", required = true, dataType = "int", paramType = "query")})
    public ResponseVO<PageVO<MedicationRecomVO>> getPtPrescriptionList(@RequestParam Long userId, Integer queryType, PageParamVO pageParamVO){
        log.info("------prescription list param; patientId={}, queryType:{}, page={}, num={}",  userId, queryType,pageParamVO.getPage(), pageParamVO.getNum());
        PageVO<MedicationRecomVO> list = prescriptionService.getListByPatientDoctorAssistant(userId, pageParamVO.getPage(), pageParamVO.getNum(), queryType);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }

    @GetMapping("/unite/prescription/list")
    @ApiOperation(value = "获取患者联合处方列表", notes = "获取患者联合处方列表", httpMethod = "GET")
    public ResponseVO<PageVO<UnitePrescriptionVO>> getPtUnitePrescriptionList(@RequestParam Long userId, PageParamVO pageParamVO) {
        log.info("invoke getPtUnitePrescriptionList,userId:{},pageParamVO:{}", userId, pageParamVO);
        PageVO<UnitePrescriptionVO> list = prescriptionService.getPtUnitePrescriptionList(userId, pageParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }

    @GetMapping("/prescription/detail")
    @ApiOperation(value = "获取处方笺详情", notes = "获取处方笺详情", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "prescriptionId", value = "医生ID", dataType = "long", paramType = "query")})
    @ResponseBody
    public ResponseVO<PrescriptionDetailVO> getPtPrescriptionDetail(@RequestParam Long prescriptionId)
            throws BusinessException {
        log.info("------prescription detail param recommendId={}", prescriptionId);
        PrescriptionDetailVO prescriptionDetail = prescriptionService.getPrescriptionDetailByIdOrNumber(prescriptionId, null);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescriptionDetail);
    }

    @GetMapping("/prescription/note/detail")
    @ApiOperation(value = "获取处方笺详情", notes = "获取处方笺详情", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "serialNumber", value = "处方笺编号", dataType = "String", paramType = "query")})
    @ResponseBody
    public ResponseVO<PrescriptionDetailVO> getPrescriptionDetailByNote(@RequestParam String serialNumber) throws BusinessException {
        log.info("------prescription detail param serialNumber={}", serialNumber);
        PrescriptionDetailVO prescriptionDetail = prescriptionService.getPrescriptionDetailByIdOrNumber(null, serialNumber);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescriptionDetail);
    }

    @ApiOperation(value = "健康辅助方列表", notes = "获取未购或者已购的健康辅助方列表")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "integer", paramType = "query"),
            @ApiImplicitParam(name = "isBought", value = "购买状态 -1/全部 0/未购 1/已购 2/取消 3/删除 4/部分购", required = true, dataType = "integer", paramType = "query"),
            @ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "integer", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "页大小", required = true, dataType = "integer", paramType = "query")
    })
    @GetMapping("/health/list")
    public ResponseVO<PageVO<HealthPrescriptionProductVO>> healthPrescriptionList(@RequestParam Long userId, Integer isBought, PageParamVO pageParamVO) {
        log.info("[myHealthPrescriptionList] isBought:{}, patientId:{}, pageNum:{}, pageSize:{}", isBought, userId, pageParamVO.getPage(), pageParamVO.getNum());
        return PublicService.returnResponseVO(healthPrescriptionService.getMyHealthPrescription(userId, isBought,  pageParamVO.getPage(), pageParamVO.getNum()));
    }

    @ApiOperation("健康辅助方详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "serialNumber", value = "健康辅助处方笺", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping("/health/note/detail")
    public ResponseVO<HealthPrescriptionDetailVO> detailByNote(@RequestParam String serialNumber) throws BusinessException {
        return PublicService.returnResponseVO(healthPrescriptionService.getDetailByNote(serialNumber));
    }

    @ApiOperation("健康辅助方详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "prescriptionId", value = "健康辅助方ID", required = true, dataType = "long", paramType = "query")
    })
    @GetMapping("/health/detail")
    public ResponseVO<HealthPrescriptionDetailVO> detail(@RequestParam Long prescriptionId) throws BusinessException {
        return PublicService.returnResponseVO(healthPrescriptionService.getDetail(prescriptionId));
    }


}
