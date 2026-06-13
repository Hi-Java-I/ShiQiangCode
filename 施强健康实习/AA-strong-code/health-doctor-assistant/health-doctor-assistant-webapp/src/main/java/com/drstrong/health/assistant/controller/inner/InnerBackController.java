package com.drstrong.health.assistant.controller.inner;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.request.PerformanceRequest;
import com.drstrong.health.assistant.model.response.PerformanceResponse;
import com.drstrong.health.assistant.performance.workorder.BackWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.utils.DateUtils;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/inner/doctor-assistant/back")
@Slf4j
public class InnerBackController {


    @Resource
    private BackWorkOrderPerformance backWorkOrderPerformance;


    @ApiOperation(value = "有效&积分判断后门接口")
    @PostMapping("/backChangeEffectiveAndPoints")
    public Result<List<PerformanceResponse>> backChangeEffectiveAndPoints(@RequestBody WorkOrderInfoQueryReq request,
                                                                 @RequestParam(value = "isUpdateEffective", required = true) Integer isUpdateEffective,
                                                                 @RequestParam(value = "isUpdatePoints", required = true) Integer isUpdatePoints
    ) {
        return  Result.success(backWorkOrderPerformance.backChangeEffectiveAndPoints(request,isUpdateEffective,isUpdatePoints));
    }



}
