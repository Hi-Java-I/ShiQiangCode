package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.ActivityDiseaseVO;
import com.naiterui.ehp.bs.recommend.service.diagnosis.ActivityDiseaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description InnerActivityDiseaseController
 * @since 2024/8/13
 */
@RestController
@RequestMapping("/inner/activityDisease")
@Slf4j
public class InnerActivityDiseaseController {

    @Resource
    private ActivityDiseaseService activityDiseaseService;

    @GetMapping("/pageList")
    public PageResult<ActivityDiseaseVO> getActivityDiseasePage(@RequestParam(value = "patientUcId", required = true) Long patientUcId,
                                                                @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
                                                                @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        return activityDiseaseService.getActivityDiseasePage(patientUcId, pageNo, pageSize);
    }

}
