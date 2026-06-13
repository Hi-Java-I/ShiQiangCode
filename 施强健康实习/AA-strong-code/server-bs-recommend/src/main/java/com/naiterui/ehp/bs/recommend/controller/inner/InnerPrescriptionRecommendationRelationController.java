package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.RecommendationModifiedReq;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendationRelationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/inner/recommendation/relation")
public class InnerPrescriptionRecommendationRelationController {

    @Resource
    private IPrescriptionRecommendationRelationService prescriptionRecommendationRelationService;

    @PostMapping("/updateModified")
    public Result<Void> updateModified(@RequestBody RecommendationModifiedReq req) {
        prescriptionRecommendationRelationService.updateModified(req);
        return Result.success();
    }
}
