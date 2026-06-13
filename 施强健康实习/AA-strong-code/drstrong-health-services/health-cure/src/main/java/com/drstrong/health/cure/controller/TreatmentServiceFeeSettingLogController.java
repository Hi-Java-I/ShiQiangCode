package com.drstrong.health.cure.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.cure.service.TreatmentServiceFeeSettingLogService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 诊疗服务费设置记录表 前端控制器
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-12-20
 */
@Slf4j
@RestController
@RequestMapping("/treatment-service-fee-setting-log")
public class TreatmentServiceFeeSettingLogController {

    @Resource
    private TreatmentServiceFeeSettingLogService treatmentServiceFeeSettingLogService;


    @PostMapping("/inner/insert")
    @ApiOperation(value = "插入诊疗服务费设置记录", httpMethod = "POST")
    public Result<Void> insert(@RequestBody @Valid TreatmentServiceFeeSettingLogAddRequest request) {
        log.info("invoke treatmentServiceFeeSettingLogService insert request:{}",request);
        treatmentServiceFeeSettingLogService.insert(request);
        return Result.success();
    }

    @PostMapping("/inner/selectByCureId")
    @ApiOperation(value = "通过问诊ID查询", httpMethod = "POST")
    public Result<TreatmentServiceFeeSettingLogResponse> selectByCureId(@RequestBody @Valid TreatmentServiceFeeSettingLogRequest request) {
        log.info("invoke treatmentServiceFeeSettingLogService selectByCureId request:{}",request);
        return Result.success(treatmentServiceFeeSettingLogService.selectByCureId(request));
    }

    @PostMapping("/inner/queryTreatmentServiceFeeSettingLogs")
    @ApiOperation(value = "通过参数查询", httpMethod = "POST")
    public Result<List<TreatmentServiceFeeSettingLogResponse>> queryTreatmentServiceFeeSettingLogs(@RequestBody @Valid TreatmentServiceFeeSettingLogRequest request) {
        log.info("invoke treatmentServiceFeeSettingLogService queryTreatmentServiceFeeSettingLogs request:{}",request);
        return Result.success(treatmentServiceFeeSettingLogService.queryTreatmentServiceFeeSettingLogs(request));
    }

    @PostMapping("/inner/getByRecommendIds")
    @ApiOperation(value = "根据处方id查询", httpMethod = "POST")
    @Deprecated
    public Result<Map<Long, TreatmentServiceFeeSettingLogResponse>> getByRecommendIds(@RequestBody List<Long> recommendIds) {
        log.info("invoke treatmentServiceFeeSettingLogService getByRecommendIds request:{}", recommendIds);
        return Result.success(treatmentServiceFeeSettingLogService.getByRecommendIds(recommendIds));
    }

    @PostMapping("/inner/getByRecommendIdAndRecomType")
    @ApiOperation(value = "根据处方id查询", httpMethod = "POST")
    public Result<List<TreatmentServiceFeeSettingLogResponse>> getByRecommendIdAndRecomType(@RequestBody List<TreatmentServiceFeeSettingLogRequest> request) {
        log.info("invoke treatmentServiceFeeSettingLogService getByRecommendIdAndType request:{}", JsonUtils.toJSONString(request));
        return Result.success(treatmentServiceFeeSettingLogService.getByRecommendIdAndRecomType(request));
    }

    @PostMapping("/inner/getByParentSnList")
    @ApiOperation(value = "根据联合处方编号查询", httpMethod = "POST")
    public Result<List<TreatmentServiceFeeSettingLogResponse>> getByParentSnList(@RequestBody List<String> parentSnList) {
        log.info("invoke treatmentServiceFeeSettingLogService getByParentSnList request:{}", parentSnList);
        return Result.success(treatmentServiceFeeSettingLogService.getByParentSnList(parentSnList));
    }

}
