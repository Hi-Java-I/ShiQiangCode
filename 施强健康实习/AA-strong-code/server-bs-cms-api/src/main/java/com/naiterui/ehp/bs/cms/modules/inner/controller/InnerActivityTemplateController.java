package com.naiterui.ehp.bs.cms.modules.inner.controller;


import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.activity.service.ActivityTemplateService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * @author xushaohua
 * 处方模板相关
 */
@Slf4j
@Api(tags = "处方模板相关")
@RequestMapping("inner/activityTemplate")
@RestController
public class InnerActivityTemplateController {

    @Autowired
    private ActivityTemplateService activityTemplateService;

    @PostMapping("/expiredExitGroup/check")
    public ResponseVO<Boolean> expiredExitGroupCheck(@RequestParam("activityTemplateId") Long activityTemplateId) {
        log.info("inner/activityTemplate 查询处方模板是否到期:activityTemplateId:{}", activityTemplateId);
        boolean flag = activityTemplateService.expiredExitGroupCheck(activityTemplateId);
        return PublicService.returnResponseVO(flag);
    }
}
