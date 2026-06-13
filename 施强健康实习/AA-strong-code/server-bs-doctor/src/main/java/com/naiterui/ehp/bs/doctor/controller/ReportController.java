package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.enums.ReportTypeEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * @description: 对客户端和前端提供服务
 * @author: xushaohua
 * @date: 2021-8-10
 */
@Api(tags = "投诉举报")
@RequestMapping("/report")
@RestController
@Slf4j
public class ReportController {

    /**
     * 举报投诉接口
     *
     * @param
     * @return
     */
    @PostMapping("/doctorReport")
    @ApiOperation(value = "举报投诉接口", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "reportType", value = "举报种类:1 发布色情等不适内容  2 存在欺诈行为 3 存在侵权行为 4 账号盗用"
            , required = true, dataType = "int", paramType = "query") })
    public CommonResponse<String> doctorReport(@RequestParam("reportType") Integer reportType) {

        Long ucDoctorId = UserUtil.getUserId();
        log.info("收到投诉，ucDoctorId={}, reportType={}", ucDoctorId, ReportTypeEnum.typeFromValue(reportType));
        return CommonResponse.success();
    }
}
