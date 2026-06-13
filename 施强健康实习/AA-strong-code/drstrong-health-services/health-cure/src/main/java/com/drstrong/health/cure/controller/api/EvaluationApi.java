package com.drstrong.health.cure.controller.api;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.ef.EvaluationQueryDTO;
import com.drstrong.health.cure.service.IEfEvaluationService;
import com.drstrong.health.cure.vo.ef.EvaluationScoreVO;
import com.drstrong.health.cure.vo.reserve.CureReserveOrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@Api(tags = "问诊内部服务调用")
@RequestMapping("/cure/inner/evaluation")
public class EvaluationApi {

    @Autowired
    private IEfEvaluationService efEvaluationService;


    @PostMapping("/score")
    @ApiOperation(value = "三个月评分及满意度 type 1三个月 2 6个月 0 全部", httpMethod = "GET")
    public CommonResponse<EvaluationScoreVO> score(Integer type, Long ucDoctorId) {
        return CommonResponse.success(efEvaluationService.score(type,ucDoctorId));
    }


    @PostMapping("/doctor/avgEvaluationScore")
    @ApiOperation(value = "医生平均评价分", httpMethod = "POST")
    public CommonResponse<Map<Long, Double>> getDoctorAvgEvaluationScore(@RequestBody EvaluationQueryDTO evaluationQueryDTO) {
        return efEvaluationService.getDoctorAvgEvaluationScore(evaluationQueryDTO);
    }


}
