package com.naiterui.ehp.bs.cms.modules.bigData.controller;

import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.bigData.service.BigDataService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

@Slf4j
@Validated
@Api(tags = "大数据统计-处方有效率-内部")
@RestController
@RequestMapping("inner/data-analyse/effectiveness")
public class InnerDataAnalyseEffectivenessController {
    @Resource
    private BigDataService bigDataService;

    @ApiOperation("有效率查询 by 处方模版ID")
    @PostMapping("/selectPrescriptionEffectivenessDTORateByPrescriptionRecomId")
    public ResponseVO<List<PrescriptionEffectivenessDTO>> selectPrescriptionEffectivenessDTORateByPrescriptionRecomId(@RequestBody Set<Long> prescriptionRecomId){
        return PublicService.returnResponseVO(bigDataService.selectPrescriptionEffectivenessDTORateByPrescriptionRecomId(prescriptionRecomId));
    }

    @ApiOperation("有效率查询 by 处方编号")
    @PostMapping("/getPrescriptionEffectivenessRateByPrescriptionSn")
    public ResponseVO<List<PrescriptionEffectivenessDTO>> getPrescriptionEffectivenessRateByPrescriptionSn(@RequestBody Set<String> prescriptionSnList){
        return PublicService.returnResponseVO(bigDataService.getPrescriptionEffectivenessRateByPrescriptionSn(prescriptionSnList));
    }
}
