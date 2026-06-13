package com.drstrong.health.datasync.controller.disease;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.datasync.model.requests.DiseaseCourseCycleInitRequest;
import com.drstrong.health.datasync.service.disease.DiseaseCourseCycleService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Set;

/**
 * 医患全病程周期
 *
 * @author liuqiuyi
 * @date 2024/11/19 15:52
 */
@RestController
@RequestMapping("/doctor-patient")
public class DiseaseCourseCycleController {

    @Resource
    DiseaseCourseCycleService diseaseCourseCycleService;

    /**
     * 新五项数据 - 历史医患全病程周期初始化
     * <p/> 新五项数据上线完成后，该接口可以删除
     *
     * @author liuqiuyi
     * @date 2024/11/19 9:52
     */
    @PostMapping("/disease-course-cycle/init")
    public Result<Void> diseaseCourseCycleInit(@Valid @RequestBody DiseaseCourseCycleInitRequest diseaseCourseCycleInitRequest) {
        diseaseCourseCycleService.diseaseCourseCycleInit(diseaseCourseCycleInitRequest);
        return Result.success();
    }

    /**
     * 历史扫码数据关联全病程id - 数据初始化
     * <p/> 新五项数据上线完成后，该接口可以删除
     *
     * @author liuqiuyi
     * @date 2024/11/20 20:01
     */
    @PostMapping("/scan-history-id/init")
    public Result<Void> scanHistoryIdInit(@RequestBody Set<Long> effectiveScanIds) {
        diseaseCourseCycleService.scanHistoryIdInit(effectiveScanIds);
        return Result.success();
    }
}
