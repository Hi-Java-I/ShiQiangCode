package com.naiterui.ehp.bs.recommend.controller.diagnosis;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.domain.activity.request.UploadActivityDiseaseReq;
import com.naiterui.ehp.bs.recommend.service.diagnosis.ActivityDiseaseService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


/**
 * @author huangpeng
 * @description ActivityDiseaseController
 * @since 2024/8/7
 */
@RestController
@RequestMapping("/activity/disease")
public class ActivityDiseaseController {

    @Resource
    private ActivityDiseaseService activityDiseaseService;

    @ApiOperation(value = "上传临观病例")
    @PostMapping("/upload")
    public Result<Void> upload(@RequestBody UploadActivityDiseaseReq uploadActivityDiseaseReq) {
        activityDiseaseService.upload(uploadActivityDiseaseReq);
        return Result.success();
    }

}
