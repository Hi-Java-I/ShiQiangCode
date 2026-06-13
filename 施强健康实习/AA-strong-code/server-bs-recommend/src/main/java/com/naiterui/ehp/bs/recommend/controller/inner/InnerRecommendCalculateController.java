package com.naiterui.ehp.bs.recommend.controller.inner;


import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.recommend.service.IRecommendCalculateService;
import com.naiterui.ehp.bs.recommend.vo.RecommendInfoVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author guoyongxiang
 * @date 2019-06-28 19:53
 * @since 1.0.0
 */
@RequestMapping("/inner/calculation")
@RestController
public class InnerRecommendCalculateController {

    @Resource
    private IRecommendCalculateService recommendCalculateService;


    @GetMapping("/specialDataConfiguration/getBusinessByScene")
    Result<List<String>> getBusinessByScene(@RequestParam("businessScene") String businessScene){
        return Result.success(recommendCalculateService.getBusinessByScene(businessScene));
    }




    @PostMapping("/recommend/getRecommendInfoByBusinessIds")
    Result<Map<Long, RecommendInfoVO>> getRecommendInfoByBusinessIds(@RequestBody List<Long> businessIds){
        return Result.success(recommendCalculateService.getRecommendInfoByBusinessIds(businessIds));
    }
}


