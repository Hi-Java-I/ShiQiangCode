package com.naiterui.ehp.bs.cms.modules.oms.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.cure.CureConsultOrderVO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.EvaluationUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.request.CureReserveOrderRequest;
import com.naiterui.ehp.bs.cms.modules.oms.dto.request.HospitalAppointmentStatisticsRequest;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.*;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderNewVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderStatisticsVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.EvaluationScoreVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderConsultExcelVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceNameConstants.CURE,path = "cure")
public interface ConsultOrderFeignClient {

    @PostMapping("/ef-evaluation/page")
    @ApiOperation(value = "【cms】评价记录", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "第几页", required = true, paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "size", value = "每页多少条", required = true, paramType = "query", dataType = "Integer")
    })
    CommonResponse<PageResult<EvaluationConsultVO>> pageEvaluation(@RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                                                   @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
                                                                   @RequestBody ConsultEvaluationQueryDTO queryDTO);


    @PostMapping("/ef-evaluation/list")
    CommonResponse<List<EvaluationConsultVO>> listEvaluation(@RequestBody ConsultEvaluationQueryDTO queryDTO);

    @GetMapping("/ef-evaluation/detail-with-consult")
    @ApiOperation(value = "【cms】评价详情", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "evaluationId", value = "评价id", required = true, paramType = "query", dataType = "Long")
    })
   CommonResponse<EvaluationConsultDetailVO> consultEvaluateDetail(@RequestParam("evaluationId") Long evaluationId);


    /**
     * 需要导出的问诊订单列表
     *
     * @param queryDTO
     * @return
     */
    @PostMapping("/consult-order/export-list")
    @ApiOperation(value = "需要导出的问诊订单列表", httpMethod = "POST")
    CommonResponse<List<OrderConsultExcelVO>> listMyConsultsExports(@RequestBody ConsultOrderQueryDTO queryDTO);

    /**
     * 预约详情
     * @param reserveId
     * @return
     */
    @PostMapping("/reservation/detail")
    @ApiOperation(value = "需要导出的问诊订单列表", httpMethod = "POST")
    CureReserveOrderNewVO detail(@RequestParam(value = "reserveId") Long reserveId);

    /**
     * 预约列表
     * @author gujiadi@cnstrong.cn
     * @date 2022/4/6
     */
    @PostMapping("/reservation/list")
    @ApiOperation(value = "预约列表", httpMethod = "POST")
    PageResult<CureReserveOrderNewVO> queryPage(@RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                       @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
                                       @RequestBody CureReserveOrderRequest cureReserveOrderRequest);


    @PostMapping("/ef-evaluation/evaluation/audit")
    @ApiOperation("cms 审核评价")
    CommonResponse<Boolean> auditEvaluation(@RequestBody EvaluationUpdateDTO auditEvaluationDTO);


    @PostMapping("/ef-evaluation/evaluation/chosen")
    @ApiOperation("cms 审核评价")
    CommonResponse<Boolean> chosenEvaluation(@RequestBody EvaluationUpdateDTO auditEvaluationDTO);

    @PostMapping("/ef-evaluation/evaluation/batchScore")
    @ApiOperation(value = "三个月评分及满意度 type 1三个月 2 6个月 0 全部", httpMethod = "GET")
    CommonResponse<List<EvaluationScoreVO>> batchScore(@RequestParam(value = "doctorIds") List<Long> doctorIds);

    @PostMapping(value = "/doctor/statistics")
    @ApiOperation(value = "预约挂号统计", httpMethod = "GET")
    CommonResponse<List<CureReserveOrderStatisticsVO>> queryAppointRegisterstatistics(@RequestBody HospitalAppointmentStatisticsRequest request);

    @PostMapping("/cure/consult/getConsultOrderInfoList")
    @ApiOperation("获取问诊订单记录")
    Result<List<CureConsultOrderVO>> getConsultOrderInfoList(@RequestBody List<Long> consultIdList);
}
