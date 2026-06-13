package com.naiterui.ehp.bs.emr.controller.patient;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.emr.dto.HealthInfoDTO;
import com.naiterui.ehp.bs.emr.service.ILifeStyleRecordService;
import com.naiterui.ehp.bs.emr.service.IPhrHealthInfoService;
import com.naiterui.ehp.bs.emr.vo.LifeStyleVO;
import com.naiterui.ehp.bs.emr.vo.health.DiseaseHistoryVO;
import com.naiterui.ehp.bs.emr.vo.health.HealthInfoVO;
import com.naiterui.ehp.bs.emr.vo.health.PartPatientVO;
import com.naiterui.ehp.bs.emr.vo.health.PatientHealthInfoVO;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zws
 */
@Validated
@RestController
@Slf4j
@RequestMapping("/health-info")
@Api(tags = "healthInfoApi", value = "患者健康相关接口")
public class HealthInfoController {

    @Autowired
    private IPhrHealthInfoService phrHealthInfoService;

    @Autowired
    private ILifeStyleRecordService lifeStyleRecordService;


    @GetMapping("/detail")
    @ApiOperation(value = "【医生助手/患者】查看患者健康信息", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ucPatientId", value = "患者用户中心id", paramType = "query", dataType = "Long"),
    })
    public CommonResponse<HealthInfoVO> getPatientHealthInfoDetail(@RequestParam(required = false) Long ucPatientId) {
        log.info("查看患者健康档案 请求参数：patientId={}", ucPatientId);
        return phrHealthInfoService.getPatientHealthInfoDetail(ucPatientId);
    }

    @GetMapping("/detail-by-ucPatientId")
    @ApiOperation(value = "【医生】查看患者健康信息", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ucPatientId", value = "患者用户中心id", required = true, paramType = "query", dataType = "String"),
    })
    public CommonResponse<PatientHealthInfoVO> getPatientHealthInfoDetailByUcPatientId(@RequestParam String ucPatientId) {
        log.info("查看患者健康档案 请求参数：patientId={}", ucPatientId);
        return phrHealthInfoService.getPatientHealthInfoDetailByUcPatientId(ucPatientId);
    }

    @GetMapping("/patient-info")
    @ApiOperation(value = "查看患者基本信息", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ucPatientId", value = "患者用户中心id", required = false, paramType = "query", dataType = "Long"),
    })
    public CommonResponse<PartPatientVO> getPatientInfo(@RequestParam(required = false) Long ucPatientId) {
        log.info("查看患者基本信息 请求参数：patientId={}", ucPatientId);
        return phrHealthInfoService.getPatientInfo(ucPatientId);
    }

    @PostMapping("/save")
    @ApiModelProperty("【医生助手/患者】保存患者健康信息")
    public CommonResponse<Long> save(@RequestBody HealthInfoDTO healthInfoDTO) {
        log.info("查看患者健康档案 请求参数：healthInfoDTO={}", healthInfoDTO);
        return phrHealthInfoService.saveOrUpdatePatientHealthInfo(healthInfoDTO);
    }

    @GetMapping("/list/life-style")
    @ApiOperation(value = "【医助】生活方式列表", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ucPatientId", value = "患者用户中心id", required = true, paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "current", value = "当前页", required = false, paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "size", value = "每页显示条数", required = false, paramType = "query", dataType = "Integer")
    })
    public CommonResponse<PageResult<LifeStyleVO>> getListLifeStyle(@RequestParam Long ucPatientId,
                                                                    @RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                                                    @RequestParam(value = "size", defaultValue = "10", required = false) Integer size) {
        log.info("生活方式列表 请求参数：ucPatientId={}", ucPatientId);
        return lifeStyleRecordService.getListLifeStyle(ucPatientId, current, size);
    }

    @GetMapping("/list/disease-history")
    @ApiOperation(value = "【医助】疾病史列表", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ucPatientId", value = "患者用户中心id", required = false, paramType = "query", dataType = "Long"),
    })
    public CommonResponse<List<DiseaseHistoryVO>> listDiseaseHistory(@RequestParam(required = false) Long ucPatientId) {
        log.info("生活方式列表 请求参数：ucPatientId={}", ucPatientId);
        return phrHealthInfoService.listDiseaseHistory(ucPatientId);
    }
}
