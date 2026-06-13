package com.naiterui.ehp.bs.cms.modules.supervision.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomEffectiveService;
import com.naiterui.ehp.bs.cms.modules.supervision.service.SuperScheduleService;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.HisResponseTO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description: 定时向监管平台推送数据
 */
@Slf4j
@RestController
@RequestMapping("schedule")
public class SuperScheduleController {
    @Autowired
    private SuperScheduleService superScheduleService;
    @Autowired
    private IPrescriptionRecomEffectiveService prescriptionRecomEffectiveService;

    @ApiOperation("推荐方有效状态定时任务")
    @SysLog("推荐方有效状态定时任务")
    @PostMapping("/effectiveSchedule")
    public ResponseEntity<Boolean> effectiveSchedule() {
//        prescriptionRecomEffectiveService.effectiveSchedule();
        log.info("effectiveSchedule执行");
        return ResponseEntity.ok(true);
    }

    @SysLog("在线咨询信息推送接口")
    @PostMapping("/uploadConsultIndicators")
    public ResponseEntity uploadConsultIndicators() {
        return superScheduleService.uploadConsultIndicators();
    }
    
    @SysLog("在线复诊信息推送接口")
    @PostMapping("/uploadReferralIndicators")
    public ResponseEntity uploadReferralIndicators() {
        return superScheduleService.uploadReferralIndicators();
    }
    
    @SysLog("在线处方信息推送接口")
    @PostMapping("/uploadRecipeIndicators")
    public ResponseEntity uploadRecipeIndicators() {
        return superScheduleService.uploadRecipeIndicators();
    }
    
    @SysLog("在线处方核销（配送、发药、购药）推送接口")
    @PostMapping("/uploadRecipeVerificationIndicators") 
    public ResponseEntity<HisResponseTO> uploadRecipeVerificationIndicators() {
        return superScheduleService.uploadRecipeVerificationIndicators();
    }
    
    @SysLog("在线处方核销（配送、发药、购药）推送接口")
    @PostMapping("/uploadBusinessInfoAfter")
    public ResponseEntity<HisResponseTO> uploadBusinessInfoAfter() throws Exception{
        return superScheduleService.uploadBusinessInfoAfter();
    }

    @SysLog("发送监管之前自己看数据")
    @GetMapping("/exportData")
    public ResponseEntity<HisResponseTO> exportData(HttpServletResponse response) throws Exception{
        superScheduleService.exportData(response);
        return ResponseEntity.ok();
    }
}