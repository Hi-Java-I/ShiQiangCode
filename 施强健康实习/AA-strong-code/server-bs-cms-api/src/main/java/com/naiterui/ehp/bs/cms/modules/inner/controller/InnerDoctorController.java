package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.activity.service.ActivityTemplateService;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityMedicationVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityReleationVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityTemplateVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RequestMapping("inner/activity")
@RestController
public class InnerDoctorController {

    @Autowired
    private ActivityTemplateService activityTemplateService;
    @Deprecated
    @GetMapping("/ifExistValidActivity")
    public ResponseVO<Boolean> getCurrentIfExistValidActivity(Integer type){
        return PublicService.returnResponseVO(activityTemplateService.getCurrentIfExistValidActivity(type));
    }
    @Deprecated
    @GetMapping("/validActivityList")
    public ResponseVO<List<ActivityTemplateVO>> validActivityList(Integer type){
        return PublicService.returnResponseVO(activityTemplateService.getValidActivityList(type));
    }
    @Deprecated
    @GetMapping("/medication/list")
    public ResponseEntity<List<ActivityReleationVO>> activityMedicationList(Long activityTemplateId){
        return ResponseEntity.ok(activityTemplateService.activityMedicationList(activityTemplateId));
    }
}
